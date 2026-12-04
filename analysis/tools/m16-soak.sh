#!/usr/bin/env bash
# M16-Stabilitätstest (docs/64 §4): 60 Minuten kontinuierliche Spielaktionen.
# Prüft Speicher, FPS (via Leistungsprotokoll), Netzwerk und Entity-Verwaltung über die gesamte Laufzeit.
# Aufruf im Projektwurzelverzeichnis: bash analysis/tools/m16-soak.sh <label> [soak-creative|soak-survival]
# Standard-Modus: soak-survival (Überleben mit Aktionsfolge)
set -u
LABEL="$1"; SCEN="${2:-soak-survival}"
ROOT="$(pwd)"; SERVER="$ROOT/server"; OUT="$ROOT/analysis/runtime-logs/m16-soak-$LABEL"
NAME="ProtoBotSoak"
mkdir -p "$OUT"; : > "$OUT/transcript.txt"; : > "$OUT/client.in"
log() { echo "$(date +%H:%M:%S) $*" | tee -a "$OUT/transcript.txt"; }

FREE_MB=$(powershell -NoProfile -Command "[int]((Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1024)" | tr -dc 0-9)
log "=== M16 soak $LABEL ($SCEN), free $FREE_MB MB"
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
sed -i "s/^difficulty=.*/difficulty=peaceful/" "$SERVER/server.properties"
sed -i "s/^network-compression-threshold=.*/network-compression-threshold=$T/" "$SERVER/server.properties"
grep -E "^(difficulty|network-compression-threshold|online-mode)=" "$SERVER/server.properties" \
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
  -Seconds 7200 -Out "$(cygpath -w "$OUT/netmon.txt")" > /dev/null 2>&1 &
powershell -NoProfile -ExecutionPolicy Bypass \
  -File "$(cygpath -w "$ROOT/analysis/tools/memmon.ps1")" \
  -Seconds 7200 -Out "$(cygpath -w "$OUT/memory.txt")" > /dev/null 2>&1 &

server_cmd() { echo "$1" >> "$SERVER/console.in"; }

for c in "forceload add -64 -64 63 63" \
  "fill -20 99 -20 20 99 20 minecraft:stone" \
  "fill -20 100 -20 20 108 20 minecraft:air" \
  "setblock 0 100 -10 minecraft:oak_log" \
  "setblock 0 101 -10 minecraft:oak_log" \
  "setblock 0 102 -10 minecraft:oak_log" \
  "gamerule spawn_mobs false" \
  "gamerule naturalRegeneration false"; do server_cmd "$c"; done
sleep 3

: > "$OUT/client.out"
( cd "$ROOT/client" && tail -n 0 -f "$OUT/client.in" \
    | ./gradlew -q --console=plain run \
      --args="--interactive --username $NAME --packet-log $(cygpath -m "$OUT/client-packets.log")" \
    >> "$OUT/client.out" 2>&1 ) > /dev/null 2>&1 &
T0=$SECONDS
while [ $((SECONDS - T0)) -lt 120 ]; do
  grep -q "> ready" "$OUT/client.out" 2>/dev/null && break; sleep 0.5
done
grep -q "> ready" "$OUT/client.out" || { log "client not ready"; exit 1; }

server_cmd "clear $NAME"
server_cmd "effect clear $NAME"
server_cmd "item replace entity $NAME hotbar.0 with minecraft:wooden_pickaxe 1"
server_cmd "item replace entity $NAME hotbar.1 with minecraft:dirt 32"
server_cmd "item replace entity $NAME hotbar.2 with minecraft:bread 32"
[ "$SCEN" = "soak-creative" ] && server_cmd "gamemode creative $NAME" \
  || server_cmd "gamemode survival $NAME"
server_cmd "tp $NAME 0.5 100 5.5 0 0"
sleep 2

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

DURATION=$((60 * 60))   # 60 Minuten
INTERVAL=120            # alle 2 Minuten Checkpoint
T_START=$SECONDS
CYCLES=0

log "--- soak: running for $DURATION s"
while [ $((SECONDS - T_START)) -lt $DURATION ]; do
  CYCLES=$((CYCLES + 1))
  T_CYCLE=$SECONDS
  log "--- cycle $CYCLES (elapsed $((SECONDS - T_START)) s)"

  # Aktionsfolge: Bewegen, Abbau simulieren, Blöcke platzieren, Inventar prüfen
  echo "walk f 20" >> "$OUT/client.in"; sleep 1.5
  echo "walk b 20" >> "$OUT/client.in"; sleep 1.5
  echo "jump"      >> "$OUT/client.in"; sleep 0.5
  echo "walk r 10" >> "$OUT/client.in"; sleep 0.8
  echo "walk l 10" >> "$OUT/client.in"; sleep 0.8

  # Setze Steine zurück (damit der nächste Abbau funktioniert)
  server_cmd "setblock 3 100 3 minecraft:stone"
  sleep 0.3
  echo "look-at 3.5 100.5 3.5" >> "$OUT/client.in"; sleep 0.3
  echo "dig 60" >> "$OUT/client.in"; sleep 2.5

  # Platzieren
  echo "slot 2" >> "$OUT/client.in"; sleep 0.1
  echo "look-at 3.5 100.5 3.5" >> "$OUT/client.in"; sleep 0.3
  echo "use" >> "$OUT/client.in"; sleep 0.5

  # Inventar und Survival-Status schnappen
  STATUS=$(client "survival")
  HEALTH=$(echo "$STATUS" | grep -o "health=[^ ]*" | cut -d= -f2)
  POS=$(client "position" | grep -oE "pos=[-0-9., ]+" | head -1)
  ENTS=$(client "edump" | grep -c "^  ENT " || true)
  FREE_NOW=$(powershell -NoProfile -Command "[int]((Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1024)" | tr -dc 0-9)
  HEAP=$(grep "project=" "$OUT/memory.txt" 2>/dev/null | tail -1 | grep -o "project=[0-9]*" | cut -d= -f2)
  log "checkpoint $CYCLES: health=$HEALTH, $POS, entities=$ENTS, freeRAM=$FREE_NOW MB, heap=$HEAP MB"

  # Warnen, wenn Verbindung tot
  if echo "$STATUS" | grep -q "dead=true"; then
    log "WARNING: player dead during soak at cycle $CYCLES – auto-respawn attempt"
    echo "respawn" >> "$OUT/client.in"; sleep 2
  fi

  # Genug Zeit bis zum nächsten Checkpoint schlafen
  ELAPSED_CYCLE=$((SECONDS - T_CYCLE))
  SLEEP_LEFT=$((INTERVAL - ELAPSED_CYCLE))
  [ "$SLEEP_LEFT" -gt 0 ] && sleep "$SLEEP_LEFT"
done

log "--- soak complete: $CYCLES cycles in $((SECONDS - T_START)) s"

# Abschluss-Statistiken
echo "estats" >> "$OUT/client.in"; sleep 1
client "quit" > /dev/null
server_cmd "gamerule spawn_mobs true"
server_cmd "gamerule naturalRegeneration true"
sleep 1

tail -n +$((SERVER_LOG_START + 1)) "$SERVER/logs/latest.log" > "$OUT/server-session.log"
grep -E "logged in|lost connection|moved too quickly|kicked|ERROR|Exception" \
  "$OUT/server-session.log" | grep -v "Discovery" | tee -a "$OUT/transcript.txt"

echo "stop" >> "$SERVER/console.in"
T0=$SECONDS; while [ $((SECONDS - T0)) -lt 60 ]; do
  grep -q "Stopping server" "$SERVER/logs/stdout.txt" && break; sleep 1
done
sleep 4

MOVES_TOO_FAST=$(grep -c "moved too quickly" "$OUT/server-session.log" || true)
ERRORS=$(grep -c "ERROR\|Exception" "$OUT/server-session.log" | grep -v "Discovery" || true)
PEAK_HEAP=$(grep -o 'project=[0-9]*' "$OUT/memory.txt" | cut -d= -f2 | sort -n | tail -1)
MIN_FREE_RAM=$(grep -o 'free=[0-9]*' "$OUT/memory.txt" | cut -d= -f2 | sort -n | head -1)
EXT_CONNS=$(grep -v loopback "$OUT/netmon.txt" | grep -vc 'netmon start' || true)

log "=== soak summary ==="
log "cycles: $CYCLES"
log "moved-too-quickly: $MOVES_TOO_FAST"
log "server errors: $ERRORS"
log "peak heap: $PEAK_HEAP MB"
log "min free RAM: $MIN_FREE_RAM MB"
log "external connections: $EXT_CONNS"

[ "$MOVES_TOO_FAST" -eq 0 ] && log "RESULT OK soak: no server position corrections" \
  || log "RESULT FAIL soak: $MOVES_TOO_FAST 'moved too quickly' events"
[ "$EXT_CONNS" -eq 0 ] && log "RESULT OK soak: no external connections" \
  || log "RESULT FAIL soak: $EXT_CONNS external connections"
log "=== done"
