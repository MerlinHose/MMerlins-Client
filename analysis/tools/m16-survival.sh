#!/usr/bin/env bash
# M16-Spielbarkeitstest (docs/64): Vollständiger Survival-Spielablauf (Phase 2–3).
# Aufruf im Projektwurzelverzeichnis: bash analysis/tools/m16-survival.sh <label> <szenariodatei>
# Jede Szenariodatei enthält Shell-Code, der nach dem Client-Login gesourct wird.
# Beispiele: analysis/tools/m16/s1-basics.sh, s2-crafting.sh, s3-blocks.sh, s4-combat.sh, s5-reconnect.sh
set -u
LABEL="$1"; SCEN="$2"
ROOT="$(pwd)"; SERVER="$ROOT/server"; OUT="$ROOT/analysis/runtime-logs/m16-$LABEL"
NAME="ProtoBotM16"
mkdir -p "$OUT"; : > "$OUT/transcript.txt"; : > "$OUT/client.in"
log() { echo "$(date +%H:%M:%S.%3N) $*" | tee -a "$OUT/transcript.txt"; }
w() { cygpath -m "$1"; }

FREE_MB=$(powershell -NoProfile -Command "[int]((Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1024)" | tr -dc 0-9)
log "=== M16 $LABEL ($SCEN), free $FREE_MB MB"
if [ "${FREE_MB:-0}" -lt "${M16_MIN_FREE_MB:-6800}" ]; then
  log "ABORT: less than ${M16_MIN_FREE_MB:-6800} MB free"; exit 2
fi

ORIG_DIFFICULTY=$(grep '^difficulty=' "$SERVER/server.properties" | cut -d= -f2)
ORIG_THRESHOLD=$(grep '^network-compression-threshold=' "$SERVER/server.properties" | cut -d= -f2)
restore() {
  echo quit >> "$OUT/client.in"; sleep 2; echo "" >> "$OUT/client.in"
  if ! grep -q "Stopping server" "$SERVER/logs/stdout.txt" 2>/dev/null; then
    echo "stop" >> "$SERVER/console.in"; sleep 8
  fi
  echo "" >> "$SERVER/console.in"
  sed -i "s/^difficulty=.*/difficulty=$ORIG_DIFFICULTY/" "$SERVER/server.properties"
  sed -i "s/^network-compression-threshold=.*/network-compression-threshold=$ORIG_THRESHOLD/" "$SERVER/server.properties"
  powershell -NoProfile -ExecutionPolicy Bypass -File "$(cygpath -w "$ROOT/analysis/tools/stopmon.ps1")" \
    -OutDir "$(cygpath -w "$OUT")" > /dev/null 2>&1
}
trap restore EXIT

T="${M16_THRESHOLD:-256}"
sed -i "s/^difficulty=.*/difficulty=easy/" "$SERVER/server.properties"
sed -i "s/^network-compression-threshold=.*/network-compression-threshold=$T/" "$SERVER/server.properties"
grep -E "^(difficulty|network-compression-threshold|online-mode|server-ip)=" "$SERVER/server.properties" \
  | tee -a "$OUT/transcript.txt"

: > "$SERVER/console.in"; : > "$SERVER/logs/stdout.txt"
( cd "$SERVER" && tail -n 0 -f console.in \
    | java -Xms512M -Xmx${M16_SERVER_XMX:-1G} \
      -Dminecraft.api.discovery.host=http://127.0.0.1:9/discovery \
      -jar server.jar nogui > logs/stdout.txt 2>&1 ) > /dev/null 2>&1 &
T0=$SECONDS; while [ $((SECONDS - T0)) -lt 120 ]; do
  grep -q "Done (" "$SERVER/logs/stdout.txt" 2>/dev/null && break; sleep 1
done
log "$(grep -o 'Done ([^)]*)' "$SERVER/logs/stdout.txt")"
SERVER_LOG_START=$(wc -l < "$SERVER/logs/latest.log")

powershell -NoProfile -ExecutionPolicy Bypass \
  -File "$(cygpath -w "$ROOT/analysis/tools/netmon.ps1")" \
  -Seconds 3600 -Out "$(cygpath -w "$OUT/netmon.txt")" > /dev/null 2>&1 &
powershell -NoProfile -ExecutionPolicy Bypass \
  -File "$(cygpath -w "$ROOT/analysis/tools/memmon.ps1")" \
  -Seconds 3600 -Out "$(cygpath -w "$OUT/memory.txt")" > /dev/null 2>&1 &

server_cmd() { echo "$1" >> "$SERVER/console.in"; }

# Serverantwort abwarten (bis 6 s); gibt die erste passende Zeile zurück
server_query() {
  local before; before=$(wc -l < "$SERVER/logs/latest.log")
  server_cmd "$1"
  local t0=$SECONDS line=""
  while [ $((SECONDS - t0)) -lt 6 ]; do
    line=$(tail -n +$((before + 1)) "$SERVER/logs/latest.log" \
      | grep -E "has the following|Found no elements|No entity was found|Test (passed|failed)|matching item|No items|No block entity|Teleported|Summoned|Modified|Gamerule|is currently set|value of" \
      | head -1)
    [ -n "$line" ] && break; sleep 0.1
  done
  echo "$line"
}

# Client-Befehl senden und Ausgabe bis zur Markierung zurückgeben
start_client() {
  [ -s "$OUT/client.out" ] && cp "$OUT/client.out" "$OUT/client-session-$(( $1 - 1 )).out"
  : > "$OUT/client.out"
  ( cd "$ROOT/client" && tail -n 0 -f "$OUT/client.in" \
      | ./gradlew -q --console=plain run \
        --args="--interactive --username $NAME ${CLIENT_ARGS:-}--packet-log $(w "$OUT/client-packets-$1.log")" \
      >> "$OUT/client.out" 2>&1 ) > /dev/null 2>&1 &
  T0=$SECONDS
  while [ $((SECONDS - T0)) -lt 120 ]; do
    grep -q "> ready" "$OUT/client.out" 2>/dev/null && break; sleep 0.5
  done
  grep -q "> ready" "$OUT/client.out" || { log "client not ready"; exit 1; }
}

client() {
  local before; before=$(wc -l < "$OUT/client.out")
  local m="m$(date +%s%N)$RANDOM"
  echo "$1" >> "$OUT/client.in"; echo "mark $m" >> "$OUT/client.in"
  local t0=$SECONDS
  while [ $((SECONDS - t0)) -lt 60 ]; do
    tail -n +$((before + 1)) "$OUT/client.out" | tr -d '\r' | grep -q "^MARK $m\$" && break
    sleep 0.1
  done
  tail -n +$((before + 1)) "$OUT/client.out" | tr -d '\r' \
    | awk -v m="MARK $m" '$0 == m { exit } { print }'
}

# Letzten Client-Aufruf + Ausgabe protokollieren
act() { local out; out=$(client "$1"); log "CLIENT> $1"; echo "$out" | grep -E "^  |^SURVIVAL|^WALK|^JUMP" \
  | sed 's/^/    /' | tee -a "$OUT/transcript.txt" > /dev/null; LAST="$out"; }

STEP=0; OKS=0; FAILS=0

verdict() {
  if [ "$1" = OK ]; then OKS=$((OKS + 1)); else FAILS=$((FAILS + 1)); fi
  log "RESULT $1 $2"
}

expect() {
  local name="$1" pattern="$2" text="$3"
  if echo "$text" | grep -qE "$pattern"; then
    verdict OK "$name"
  else
    verdict FAIL "$name (expected /$pattern/)"
    echo "$text" | sed 's/^/    | /' >> "$OUT/transcript.txt"
  fi
}

expect_num() {
  if node -e 'const [a,b,t]=process.argv.slice(1).map(Number); process.exit(Number.isFinite(a)&&Number.isFinite(b)&&Math.abs(a-b)<=t?0:1)' \
      -- "$2" "$3" "$4"; then
    verdict OK "$1 (actual $2, expected $3 ± $4)"
  else
    verdict FAIL "$1 (actual '$2', expected $3 ± $4)"
  fi
}

client_field() { client "survival" | grep -o " $1=[^ ]*" | head -1 | cut -d= -f2; }
server_num()   { server_query "data get entity $NAME $1" \
  | sed -n 's/.*has the following entity data: \(-\{0,1\}[0-9.E-]*\)[fdbsL]\{0,1\}$/\1/p'; }

# Spieler-Inventar und Server-Inventar gegen m8-compare.js vergleichen (3 Argumente wie m8-inv.sh)
check_player() {
  local name="$1"
  STEP=$((STEP + 1))
  client "invdump" | grep -E "^  (INV|CURSOR) " | sed 's/^  //' > "$OUT/step-$STEP-client.txt"
  server_query "data get entity $NAME Inventory"  > "$OUT/step-$STEP-server-inv.txt"
  server_query "data get entity $NAME equipment"  > "$OUT/step-$STEP-server-eq.txt"
  local res; res=$(node "$ROOT/analysis/tools/m8-compare.js" player \
    "$OUT/step-$STEP-client.txt" "$OUT/step-$STEP-server-inv.txt" "$OUT/step-$STEP-server-eq.txt" 2>&1)
  echo "$res" | sed 's/^/    /' >> "$OUT/transcript.txt"
  if echo "$res" | grep -q "^MATCH"; then
    verdict OK "$name ($(echo "$res" | tail -1))"
  else
    verdict FAIL "$name ($(echo "$res" | tail -1))"
  fi
}

# --- Testbereich vorbereiten (y=99 Steinboden, darüber Luft, Bäume stehen in der Nähe)
log "--- world setup"
for c in \
  "forceload add -64 -64 63 63" \
  "fill -20 99 -20 20 99 20 minecraft:stone" \
  "fill -20 100 -20 20 108 20 minecraft:air" \
  "fill -4 100 -4 4 100 -15 minecraft:grass_block" \
  "setblock 0 100 -10 minecraft:oak_log" \
  "setblock 0 101 -10 minecraft:oak_log" \
  "setblock 0 102 -10 minecraft:oak_log" \
  "setblock 0 103 -10 minecraft:oak_leaves[persistent=true,waterlogged=false]" \
  "setblock 0 103 -11 minecraft:oak_leaves[persistent=true,waterlogged=false]" \
  "setblock -1 103 -10 minecraft:oak_leaves[persistent=true,waterlogged=false]" \
  "setblock 1 103 -10 minecraft:oak_leaves[persistent=true,waterlogged=false]" \
  "setblock 0 103 -9 minecraft:oak_leaves[persistent=true,waterlogged=false]" \
  "setblock 10 100 10 minecraft:chest" \
  "setblock -5 100 5 minecraft:water" \
  "setblock -6 100 5 minecraft:water" \
  "setblock -5 100 6 minecraft:water" \
  "gamerule spawn_radius 0" \
  "gamerule naturalRegeneration false" \
  "gamerule spawnRadius 0" \
  "kill @e[type=item]" \
  "kill @e[type=!player]"; do
  server_cmd "$c"
done
sleep 3

log "--- client"
: > "$OUT/client.out"
start_client 1
ORIG_SPAWN=$(server_query "gamerule spawn_mobs" | grep -oE "(true|false)" | tail -1)
[ -z "$ORIG_SPAWN" ] && ORIG_SPAWN=true
log "gamerule spawn_mobs was $ORIG_SPAWN"
server_cmd "gamerule spawn_mobs false"
server_cmd "clear $NAME"
server_cmd "effect clear $NAME"
server_cmd "gamemode survival $NAME"
server_cmd "tp $NAME 0.5 100 5.5 0 0"
sleep 1
server_cmd "effect give $NAME minecraft:instant_health 1 255 true"
server_cmd "effect give $NAME minecraft:saturation 1 255 true"
sleep 2

source "$SCEN"

act "estats"
client "quit" > /dev/null
server_cmd "gamerule spawn_mobs $ORIG_SPAWN"
server_cmd "gamerule naturalRegeneration true"
server_cmd "kill @e[type=item]"
server_cmd "kill @e[type=!player]"
sleep 1

log "--- server log"
tail -n +$((SERVER_LOG_START + 1)) "$SERVER/logs/latest.log" > "$OUT/server-session.log"
grep -E "logged in|lost connection|moved too quickly|kicked|invalid|ERROR|Exception" \
  "$OUT/server-session.log" | grep -v "Discovery" | tee -a "$OUT/transcript.txt"

echo "stop" >> "$SERVER/console.in"
T0=$SECONDS; while [ $((SECONDS - T0)) -lt 60 ]; do
  grep -q "Stopping server" "$SERVER/logs/stdout.txt" && break; sleep 1
done
sleep 4

log "results: $OKS ok, $FAILS failed"
log "external connections: $(grep -v loopback "$OUT/netmon.txt" | grep -vc 'netmon start')"
log "memory: peak project $(grep -o 'project=[0-9]*' "$OUT/memory.txt" | cut -d= -f2 | sort -n | tail -1) MB, min free $(grep -o 'free=[0-9]*' "$OUT/memory.txt" | cut -d= -f2 | sort -n | head -1) MB"
[ "$FAILS" -eq 0 ] && log "=== done (all $OKS ok)" || { log "=== done ($FAILS FAILED, $OKS ok)"; exit 1; }
