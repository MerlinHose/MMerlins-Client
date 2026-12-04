# M16 Schritt 3 (docs/64 §2): Stein abbauen, Blöcke platzieren, Kiste herstellen und verwenden, Gegenstände aufnehmen.
# Gesourct von m16-survival.sh.

for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:wooden_pickaxe 1" \
  "item replace entity $NAME hotbar.1 with minecraft:dirt 8" \
  "setblock 3 100 3 minecraft:stone" \
  "setblock 4 100 3 minecraft:stone" \
  "setblock 5 100 3 minecraft:stone" \
  "setblock 5 100 0 minecraft:crafting_table" \
  "kill @e[type=item]"; do server_cmd "$c"; done
sleep 2

# --- S3.1 Stein abbauen mit Holzspitzhacke (Platz 1)
# Spieler 1,5 Blöcke südlich des Zielblocks → Item nach Abbau aufsammelbar (Attraktion ~10+5 Ticks)
server_cmd "tp $NAME 3.5 100 4.5 0 0"; sleep 1.5
act "slot 1"
act "look-at 3.5 100.5 3.5"
act "target"
expect "s3.1 target is stone" "stone" "$LAST"
act "dig 60"
sleep 1.5   # Abbau abwarten + Item-Attraktion
SRV_AIR=$(server_query "execute if block 3 100 3 minecraft:air run say Test passed")
expect "s3.1 stone block removed" "Test passed" "$SRV_AIR"
act "inv"
expect "s3.1 cobblestone in inventory after mining stone" "cobblestone" "$LAST"
check_player "s3.1 inventory matches server after stone mining"

# --- S3.2 Block platzieren (Erde)
# Spieler bei ~(3.5, 100, 4.5), schaut auf (4,100,3) von Süden → Erde landet auf Südseite: 4 100 4
act "slot 2"
act "look-at 4.5 100.5 3.5"
act "use"
sleep 0.5
SRV_PLACED=$(server_query "execute if block 4 101 3 minecraft:dirt run say Test passed")
expect "s3.2 dirt block placed at 4 101 3" "Test passed" "$SRV_PLACED"
act "inv"
expect "s3.2 7 dirt remaining (1 placed)" "] [1-9].*dirt" "$LAST"

# --- S3.3 Mehrere Steine abbauen (Workflow)
# TP näher an zweiten Stein (5,100,3) → 1,5 Blöcke südlich
server_cmd "tp $NAME 5.5 100 4.5 0 0"; sleep 1.5
act "slot 1"
act "look-at 5.5 100.5 3.5"
act "dig 60"
sleep 1.5   # Abbau abwarten + Item aufsammeln
act "inv"
expect "s3.3 cobblestone in inventory" "] [1-9].*cobblestone" "$LAST"

# --- S3.4 Kiste herstellen und verwenden
server_cmd "tp $NAME 8.5 100 8.5 180 0"; sleep 1.5
for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:oak_planks 8" \
  "setblock 10 100 10 minecraft:air"; do server_cmd "$c"; done
sleep 1

# Werkbank (5 100 0) benutzen: Kiste craften (8 Bretter im Ring, kein Mittelfeld)
server_cmd "tp $NAME 4.5 100 -0.5 90 0"; sleep 1.5
act "look-at 5.5 100.5 0.5"; act "use" 1.5; act "inv"
expect "s3.4 crafting_table open" "minecraft:crafting" "$LAST"
# Bretter sind in Container-Slot 37 (hotbar.0 = inv-Slot 36 → Container-Slot 37 in der Werkbank)
for slot in 1 2 3 4 6 7 8 9; do
  act "click 37 left"; act "click $slot right"; act "click 37 left"
done
act "inv"
expect "s3.4 chest in result slot" "minecraft:chest" "$LAST"
act "click 0 left"
act "close"
check_player "s3.4 chest crafted"

# Kiste platzieren (auf Steinboden y=99, Adjacent y=100)
server_cmd "tp $NAME 10.5 100 11.5 0 0"; sleep 1.5
act "slot 1"; act "look-at 10.5 99.5 10.5"
act "use"
sleep 0.5
SRV_CHEST=$(server_query "execute if block 10 100 10 minecraft:chest run say Test passed")
expect "s3.4 chest placed at 10 100 10" "Test passed" "$SRV_CHEST"

# Kiste öffnen
act "look-at 10.5 100.5 10.5"; act "use" 1.5; act "inv"
expect "s3.4 chest container opened" "container" "$LAST"
act "close"

# --- S3.5 Gegenstände aufnehmen (Item-Drop am Boden einsammeln)
server_cmd "summon minecraft:item 0.5 101 5.5 {Item:{id:'minecraft:apple',Count:3}}"
sleep 1.5

server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 1.5
act "wait 2"
act "walk f 5"
sleep 1
act "inv"
expect "s3.5 apple picked up from ground" "apple" "$LAST"
log "s3.5 pickup check done"

# --- S3.6 Gegenstand fallen lassen (drop)
for c in "clear $NAME" "item replace entity $NAME hotbar.0 with minecraft:cobblestone 5"; do server_cmd "$c"; done
sleep 1
act "slot 1"
act "throw 36"   # hotbar.0 = Inventar-Slot 36 droppen (1 Stück)
sleep 1
SRV_DROP=$(server_query "execute positioned 0.5 100 5.5 if entity @e[type=item,distance=..5] run say Test passed")
expect "s3.6 dropped item exists in world" "Test passed" "$SRV_DROP"
act "inv"
expect "s3.6 4 cobblestone remain after dropping 1" "] 4.*cobblestone" "$LAST"
