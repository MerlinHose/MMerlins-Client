#!/usr/bin/env bash
# M17: Vollständige Regression M1–M17 (docs/70 §Regression).
# Enthält alle 47 Schritte aus m16-regression.sh und ergänzt M17-Controller-Tests (Schritte 48–52).
# Aufruf im Projektwurzelverzeichnis: bash analysis/tools/m17-regression.sh [ab-schritt] [bis-schritt]
set -u
ROOT="$(pwd)"; SUM="$ROOT/analysis/runtime-logs/m17-regression.txt"
MIN_FREE="${MIN_FREE:-6800}"; FROM="${1:-1}"; TO="${2:-999}"
[ "$FROM" = 1 ] && : > "$SUM"
log() { echo "$(date +%H:%M:%S) $*" | tee -a "$SUM"; }
free_mb() { powershell -NoProfile -Command "[int]((Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1024)" | tr -dc 0-9; }
stop_gradle() {
  (cd "$ROOT/client" && ./gradlew --stop > /dev/null 2>&1)
  (cd "$ROOT/research" && ./gradlew --stop > /dev/null 2>&1)
  sleep 3
}
N=0
step() {
  N=$((N + 1)); [ "$N" -lt "$FROM" ] && return 0; [ "$N" -gt "$TO" ] && return 0
  local name="$1"; shift
  local f; f=$(free_mb)
  if [ "${f:-0}" -lt "$MIN_FREE" ]; then
    log "STEP $N $name: ABORT, only $f MB free (< $MIN_FREE); restart with: bash analysis/tools/m17-regression.sh $N"
    exit 3
  fi
  log "STEP $N $name: start (free $f MB)"
  "$@" > "$ROOT/analysis/runtime-logs/m17-regression-step$N.out" 2>&1
  log "STEP $N $name: exit=$?"
  stop_gradle
}

# --- M1–M16 (Schritte 1–47, identisch zu m16-regression.sh) ---
export M7_SERVER_XMX=1G M7_CLIENT_XMX=1536M M7_MIN_FREE_MB=3000 M5_MIN_FREE_MB=3000 \
       M5_SERVER_XMX=1G M5_CLIENT_XMX=1536M M6_SERVER_XMX=1G M9_MIN_FREE_MB=3000
m5() { rm -f client/build/test-results/test/*.xml; bash analysis/tools/m5-run.sh 256
  local r=$?; sed -i 's/^network-compression-threshold=.*/network-compression-threshold=-1/' server/server.properties; return $r; }
step "M1-M5 JUnit, physics 896 ticks, M4 world (m5-run 256)" m5
step "M6 full" bash analysis/tools/m6-run.sh analysis/tools/m6-full.txt m17-regress-m6full
step "M7 picks survival" bash analysis/tools/m7-pick-run.sh m17-regress-picks-survival survival
step "M7 picks creative" bash analysis/tools/m7-pick-run.sh m17-regress-picks-creative creative
step "M7 interaction" bash analysis/tools/m7-interact.sh m17-regress-interact
step "M7 light" bash analysis/tools/m7-light.sh m17-regress-light
step "M7 graphics" bash analysis/tools/m6-run.sh analysis/tools/m7-gfx.txt m17-regress-m7gfx
for s in s1-leftclick s2-clicks s3-containers s4-crafting s5-robustness s6-world; do
  step "M8 $s" bash analysis/tools/m8-inv.sh m17-regress-$s analysis/tools/m8/$s.sh
done
step "M8 graphics" bash analysis/tools/m6-run.sh analysis/tools/m8-gfx.txt m17-regress-m8gfx
step "M9 e1" bash analysis/tools/m9-ent.sh m17-regress-e1-basic analysis/tools/m9/e1-basic.sh
step "M9 e2" bash analysis/tools/m9-ent.sh m17-regress-e2-players-items analysis/tools/m9/e2-players-items.sh
step "M9 entity picks survival" env M7_PICKS="$ROOT/analysis/tools/m9-picks.txt" M7_PICK_CMD=epicks M7_DIFFICULTY=easy bash analysis/tools/m7-pick-run.sh m17-regress-epicks-survival survival
step "M9 entity picks creative" env M7_PICKS="$ROOT/analysis/tools/m9-picks.txt" M7_PICK_CMD=epicks M7_DIFFICULTY=easy bash analysis/tools/m7-pick-run.sh m17-regress-epicks-creative creative
step "M9 graphics" env M6_DIFFICULTY=easy M6_COMPANION=ProtoBotM9B bash analysis/tools/m6-run.sh analysis/tools/m9-gfx.txt m17-regress-m9gfx
step "M9 performance" env M6_DIFFICULTY=easy bash analysis/tools/m6-run.sh analysis/tools/m9-perf.txt m17-regress-m9perf "--render-distance 6"
step "M9 long run" env M6_DIFFICULTY=easy M6_COMPANION=ProtoBotM9B bash analysis/tools/m6-run.sh analysis/tools/m9-long.txt m17-regress-m9long "--render-distance 4"
for k in k1-attacks k2-damage k3-food-effects k4-death; do
  step "M10 $k" bash analysis/tools/m10-combat.sh m17-regress-$k analysis/tools/m10/$k.sh
done
step "M10 Vanilla comparison" bash analysis/tools/m10-vanilla.sh m17-regress-vanilla
step "M10 graphics" env M6_DIFFICULTY=easy bash analysis/tools/m6-run.sh analysis/tools/m10-gfx.txt m17-regress-m10gfx
for c in move fluid blocks; do
  step "M11 course $c (Vanilla tick comparison)" bash analysis/tools/m11-run.sh analysis/tools/m11-$c.txt m17-regress-$c 256
done
step "M11 graphics" bash analysis/tools/m6-run.sh analysis/tools/m11-gfx.txt m17-regress-m11gfx
m5t() { bash analysis/tools/m5-run.sh "$1"; local r=$?
  sed -i 's/^network-compression-threshold=.*/network-compression-threshold=-1/' server/server.properties; return $r; }
step "M2-M5 integration + physics, threshold -1" m5t -1
step "M2-M5 integration + physics, threshold 0" m5t 0
step "M12 function test" bash analysis/tools/m6-run.sh analysis/tools/m12-func.txt m17-regress-m12func "--render-distance 4"
step "M12 HUD 1280 px" bash analysis/tools/m6-run.sh analysis/tools/m12-hud.txt m17-regress-m12hud "--width 1280 --height 720"
step "M12 visual suite" env M12_VANILLA_FROM=v2 bash analysis/tools/m12-visual.sh m17-regress-visual own
step "M13 encrypted login vs. Vanilla server" bash analysis/tools/m13-sim-vanilla.sh
step "M14 graphics" bash analysis/tools/m14-gfx-run.sh m17-regress-gfx
step "M14 vehicles vs. Vanilla" bash analysis/tools/m14-vehicle-run.sh m17-regress-vehicle
step "M14 performance rd 2" env M6_DIFFICULTY=easy bash analysis/tools/m6-run.sh analysis/tools/m14-perf.txt m17-regress-perf-rd2 "--render-distance 2"
step "M14 performance rd 8" env M6_DIFFICULTY=easy bash analysis/tools/m6-run.sh analysis/tools/m14-perf.txt m17-regress-perf-rd8 "--render-distance 8"
step "M14 entity images" env M12_SCENES="$ROOT/analysis/tools/m14-scenes.txt" M12_DIFFICULTY=easy M6_DIFFICULTY=easy M12_VANILLA_FROM=m14-visual5 bash analysis/tools/m12-visual.sh m17-regress-m14visual own
export M16_MIN_FREE_MB=6800 M16_SERVER_XMX=1G M16_THRESHOLD=256
step "M16 s1 basics (Verbinden, Bewegung, Holz)" bash analysis/tools/m16-survival.sh m17-regress-s1 analysis/tools/m16/s1-basics.sh
step "M16 s2 crafting (2x2, 3x3, Werkzeuge)" bash analysis/tools/m16-survival.sh m17-regress-s2 analysis/tools/m16/s2-crafting.sh
step "M16 s3 blocks (Abbau, Platzieren, Kiste)" bash analysis/tools/m16-survival.sh m17-regress-s3 analysis/tools/m16/s3-blocks.sh
step "M16 s4 combat (Kampf, Schaden, Respawn)" bash analysis/tools/m16-survival.sh m17-regress-s4 analysis/tools/m16/s4-combat.sh
step "M16 s5 reconnect (Trennen, Weltzustand)" bash analysis/tools/m16-survival.sh m17-regress-s5 analysis/tools/m16/s5-reconnect.sh

# --- M17 Controller-Tests (Schritte 48–52, kein Server erforderlich) ---
step "M17 Alle Unit-Tests (Controller-Bindings, Inventar, Fokus, Profile, Simulation)" \
  bash -c 'cd "$1/client" && ./gradlew test --rerun 2>&1 | tail -5' _ "$ROOT"

step "M17 Kontext-Isolation (kein Server)" \
  bash -c 'cd "$1/client" && ./gradlew test --tests "dev.mcresearch.protocolclient.input.ControllerFocusTest" --rerun 2>&1 | tail -3' _ "$ROOT"

step "M17 Inventar-Sicherheitstests (kein Server)" \
  bash -c 'cd "$1/client" && ./gradlew test --tests "dev.mcresearch.protocolclient.input.ControllerInventorySafetyTest" --rerun 2>&1 | tail -3' _ "$ROOT"

step "M17 Performance-Benchmark (kein Server)" \
  bash -c 'cd "$1/client" && ./gradlew test --tests "dev.mcresearch.protocolclient.input.ControllerPollingBenchmarkTest" --rerun 2>&1 | tail -3' _ "$ROOT"

step "M17 Stabilitaetstest 50.000 Iterationen (kein Server)" \
  bash -c 'cd "$1/client" && ./gradlew test --tests "dev.mcresearch.protocolclient.input.ControllerStabilityTest" --rerun 2>&1 | tail -3' _ "$ROOT"

log "config: $(grep -E '^(difficulty|network-compression-threshold|online-mode)=' server/server.properties | tr '\n' ' ')"
log "=== M17-Regression abgeschlossen (Schritte 1-$N) ==="
log "=== WICHTIG: Manueller Hardware-Controller-Test noch ausstehend (docs/69-m17-hardware-test-anleitung.md) ==="
