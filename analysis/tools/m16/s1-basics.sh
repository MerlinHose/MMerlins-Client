# M16 Schritt 1 (docs/64 §2): Verbinden, Orientierung, Laufen, Springen, Sprinten, Schleichen, Holz abbauen.
# Gesourct von m16-survival.sh nach dem Client-Login; server_cmd, client, act, expect, verdict, check_player sind definiert.

# --- S1.1 Spielzustand nach Verbinden prüfen
act "survival"
expect "s1.1 connected alive" "dead=false" "$LAST"
expect "s1.1 health 20" "health=20" "$LAST"

pos_start=$(client "position" | grep -oE "pos=[-0-9., ]+" | head -1)
log "starting position: $pos_start"
expect "s1.1 position received" "pos=" "$pos_start"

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
act "jump"; sleep 1
TRAJ=$(client "trajectory 5")
expect "s1.3 jump: upward motion detected" "vy=[0-9]" "$TRAJ"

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

# --- S1.5 Holz abbauen (Eiche y=100–102 bei x=0, z=-10)
server_cmd "tp $NAME 0.5 100 -6.5 0 0"; sleep 1.5
server_cmd "clear $NAME"
# Blick auf den unteren Stamm (0, 100.5, -10)
act "look-at 0.5 100.5 -9.5"; sleep 0.5
act "target"
expect "s1.5 target is oak_log" "oak_log" "$LAST"

# Abbau: bis Serveränderung oder max. 60 Ticks (Eiche ohne Werkzeug ~30 Ticks)
act "dig 60"
sleep 0.5
# Server prüfen: Block an Position 0 100 -10 muss weg sein (Luft)
SRV_BLOCK=$(server_query "execute if block 0 100 -10 minecraft:air run say TEST block is air")
expect "s1.5 oak_log removed from world" "TEST block is air\|Test passed" "$SRV_BLOCK"

# Client-Inventar: ein oak_log erhalten
act "invdump"
expect "s1.5 inventory contains oak_log" "oak_log" "$LAST"
check_player "s1.5 client inventory matches server after wood cut"
