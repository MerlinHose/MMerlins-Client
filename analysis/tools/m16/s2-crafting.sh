# M16 Schritt 2 (docs/64 §2): Crafting-Workflow – Bretter, Stöcke, Werkbank, Werkzeuge.
# Gesourct von m16-survival.sh nach s1-basics.sh (Inventar hat oak_log).

# Vorbereitung: Stamm, Werkbank und ausreichend Material bereitstellen
for c in \
  "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:oak_log 4" \
  "setblock 5 100 0 minecraft:crafting_table"; do
  server_cmd "$c"; done
sleep 2

# --- S2.1 2×2-Crafting: Stamm → Bretter (2×2 im Inventar, Platz 1)
act "slot 1"
act "inv"
# Inventar öffnen → 2×2-Crafting (Plätze 1–4 im Spieler-Inventar)
act "click 36 left"           # Stamm von hotbar.0 in die Hand nehmen (temp)
act "click 1 right"           # ein Stamm in Platz 1 (Raster)
act "click 36 left"           # Rest zurück
act "inv"
expect "s2.1 oak_planks in result slot [0]" "minecraft:oak_planks" "$LAST"
act "click 0 left"
act "close"
act "inv"
expect "s2.1 planks in inventory" "oak_planks" "$LAST"
check_player "s2.1 planks match server"

# --- S2.2 Weitere Bretter durch Shift-Click
# 3 weitere Stämme → jeweils 4 Bretter = 12 Bretter gesamt
for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:oak_log 4"; do server_cmd "$c"; done
sleep 1
act "click 36 left"; act "click 1 left"
# Inventar noch offen: Shift-Click craftet alle 4 Stämme auf einmal → 16 Bretter
act "click 0 left shift"; act "close"
act "inv"
# inv-Format: "[slot] 16· minecraft:oak_planks" – Zähler steht VOR dem Itemnamen
expect "s2.2 at least 12 oak_planks" "] [1-9][0-9].*oak_planks" "$LAST"

# --- S2.3 3×3-Crafting: Werkzeuge an der Werkbank
server_cmd "tp $NAME 4.5 100 -0.5 90 0"; sleep 1.5
for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:oak_planks 12" \
  "item replace entity $NAME hotbar.1 with minecraft:stick 4"; do server_cmd "$c"; done
sleep 1

# Werkbank benutzen
act "look-at 5.5 100.5 0.5"; act "use" 1.5; act "inv"
expect "s2.3 crafting_table opened" "minecraft:crafting" "$LAST"

# Holzspitzhacke: Bretter in Positionen 1, 2, 3; Stöcke in 5 und 8
act "click 37 left"; act "click 1 right"; act "click 2 right"; act "click 3 right"; act "click 37 left"
act "click 38 left"; act "click 5 right"; act "click 8 right"; act "click 38 left"
act "inv"
expect "s2.3 wooden_pickaxe in result slot" "minecraft:wooden_pickaxe" "$LAST"
act "click 0 left"
act "close"
check_player "s2.3 wooden_pickaxe crafted and stored"

# --- S2.4 Weitere Werkzeuge: Holzschwert
for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:oak_planks 8" \
  "item replace entity $NAME hotbar.1 with minecraft:stick 4" \
  "setblock 5 100 0 minecraft:crafting_table"; do server_cmd "$c"; done
sleep 1

server_cmd "tp $NAME 4.5 100 -0.5 90 0"; sleep 1.5
act "look-at 5.5 100.5 0.5"; act "use" 1.5; act "inv"
expect "s2.4 crafting_table still accessible" "minecraft:crafting" "$LAST"

# Holzschwert: Bretter in 2 und 5; Stock in 8
act "click 37 left"; act "click 2 right"; act "click 5 right"; act "click 37 left"
act "click 38 left"; act "click 8 right"; act "click 38 left"
act "inv"
expect "s2.4 wooden_sword in result slot" "minecraft:wooden_sword" "$LAST"
act "click 0 left"
act "close"
check_player "s2.4 wooden_sword crafted"
