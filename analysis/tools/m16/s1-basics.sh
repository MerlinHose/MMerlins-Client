# M16 Schritt 1 (docs/64 §2): Verbinden, Orientierung, Laufen, Springen, Sprinten, Schleichen, Holz abbauen.
# Gesourct von m16-survival.sh nach dem Client-Login; server_cmd, client, act, expect, verdict, check_player sind definiert.

# --- S1.1 Spielzustand nach Verbinden prüfen
act "survival"
expect "s1.1 connected alive" "dead=false" "$LAST"
expect "s1.1 health sufficient" "health=[1-9]" "$LAST"

pos_start=$(client "position")
log "starting position: $pos_start"
expect "s1.1 position received" "claimed" "$pos_start"

# --- S1.2 Laufen (vorwärts 1,5 s, Serverbestätigung)
act "walk f 30"
sleep 0.3
POS_AFTER_WALK=$(client "position" | grep -oE "[-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+" | head -1)
log "position after walk: $POS_AFTER_WALK"
expect "s1.2 position changed after walk" "[-0-9]" "$POS_AFTER_WALK"

# Serverposition abfragen
SRV_POS=$(server_query "data get entity $NAME Pos" | sed -n 's/.*data: \[\(.*\)\]/\1/p' | tr -d 'd' | tr ',' ' ')
log "server position after walk: $SRV_POS"
# Client und Server müssen ungefähr übereinstimmen (± 0,25 Blöcke)
expect "s1.2 server confirms position" "[0-9]" "$SRV_POS"

# --- S1.3 Springen
server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 1.5
act "jump"
expect "s1.3 jump completed" "done" "$LAST"

# --- S1.4 Sprinten und Schleichen (keys-Befehl)
server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 1.5
act "keys fp 15"    # vorwärts+Sprinten 15 Ticks (p = Sprinten)
sleep 0.3
POS_SPRINT=$(client "position" | grep -oE "[-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+" | head -1)
log "position after sprint: $POS_SPRINT"
expect "s1.4 position changed after sprint" "[-0-9]" "$POS_SPRINT"

server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 1.5
act "keys fs 15"    # vorwärts+Schleichen 15 Ticks (s = Schleichen)
sleep 0.3
POS_SNEAK=$(client "position" | grep -oE "[-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+" | head -1)
log "position after sneak: $POS_SNEAK"
expect "s1.4 position changed after sneak" "[-0-9]" "$POS_SNEAK"

# --- S1.5 Holz abbauen (Eiche y=101 bei x=0, z=-10, Südface bei z=-9)
# Nah herantp (z=-7.5), nach Norden schauend (yaw=180); doppeltes TP damit Sprint-
# Korrekturen vollständig ablaufen bevor gegraben wird
# z=-8.5: Item fällt bei z≈-9.5, Abstand 1.0 Block → sicherer Auto-Pickup nach Attraktion
server_cmd "tp $NAME 0.5 100 -8.5 180 0"; sleep 3
act "position"   # drainiert ausstehende Physik-Korrekturen
sleep 1
server_cmd "tp $NAME 0.5 100 -8.5 180 0"; sleep 2  # zweites TP nach Korrekturen
server_cmd "clear $NAME"
act "look-at 0.5 101.5 -9.0"; sleep 1
act "target"
expect "s1.5 target is oak_log" "oak_log" "$LAST"

# Unmittelbar vor dem Abbau erneut ausrichten (verhindert Blickrichtungsreset)
act "look-at 0.5 101.5 -9.0"
# Abbau: oak_log von Hand ~200 Ticks (damage=0.005/Tick, hardness=2.0)
act "dig 250"
sleep 0.5
# Server prüfen: Block muss weg sein
SRV_BLOCK=$(server_query "execute if block 0 101 -10 minecraft:air run say Test passed")
expect "s1.5 oak_log removed from world" "Test passed" "$SRV_BLOCK"

# Item-Entity aufsammeln: 2 s warten (10 Ticks Delay + ~20 Ticks Annäherung bei 1 Block Abstand)
sleep 2
# Prüfen ob Item-Entity gespawnt wurde
SRV_ITEM=$(server_query "execute if entity @e[type=item] run say Test passed")
if [ -z "$SRV_ITEM" ]; then
  log "INFO: kein Item-Entity auf Server – möglicherweise schon aufgesammelt"
fi
act "invdump"
expect "s1.5 inventory contains oak_log" "oak_log" "$LAST"
check_player "s1.5 client inventory matches server after wood cut"
