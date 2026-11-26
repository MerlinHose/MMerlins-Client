# M16 Schritt 4 (docs/64 §2): Kampf, Schaden, Heilen, Nahrung, Tod und Respawn.
# Gesourct von m16-survival.sh. Vorbereitung: easy, spawn_mobs wieder erlaubt für diesen Schritt.
# Verwendet gesummonte, getaggte Entities (kein zufälliges Spawning nötig).

for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:iron_sword 1" \
  "item replace entity $NAME hotbar.1 with minecraft:bread 8" \
  "gamemode survival $NAME" \
  "effect clear $NAME" \
  "kill @e[type=!player]" \
  "kill @e[type=item]" \
  "tp $NAME 0.5 100 5.5 0 0"; do server_cmd "$c"; done
sleep 2

# --- S4.1 Kampf: Zombie bekämpfen
SRV=$(server_query "summon minecraft:zombie -3.0 100 3.0 {Tags:['m16combat'],NoAI:true,PersistenceRequired:true}")
expect "s4.1 zombie summoned" "Summoned\|summon" "$SRV"
sleep 1

act "survival"
H_BEFORE=$(client_field health)
expect "s4.1 health full before combat" "20\|19" "$H_BEFORE"

# Angriff: Schwert in hotbar.0
server_cmd "tp $NAME -1.5 100 3.0 180 0"; sleep 1.5
act "slot 1"
act "look-at -3.0 101 3.0"
ZOMBIE_UUID=$(server_query "execute as @e[tag=m16combat,type=zombie] run data get entity @s UUID" \
  | grep -oE "\[[-0-9I]+,[-0-9I]+,[-0-9I]+,[-0-9I]+\]" | head -1)
log "zombie UUID: $ZOMBIE_UUID"

# 3 Treffer (iron_sword ~6 Schaden, Zombie hat 20 HP)
for i in 1 2 3; do
  act "hitnext -3.0 101 3.0"; sleep 1.2
done

# Prüfen: Zombie hat Schaden genommen
ZOMBIE_HP=$(server_query "execute as @e[tag=m16combat] run data get entity @s Health" \
  | sed -n 's/.*data: \(-\{0,1\}[0-9.E-]*\)[f].*/\1/p')
log "zombie health after 3 hits: $ZOMBIE_HP"
if node -e 'const h=parseFloat(process.argv[1]); process.exit(Number.isFinite(h)&&h<20?0:1)' -- "${ZOMBIE_HP:-20}"; then
  verdict OK "s4.1 zombie took damage (HP=$ZOMBIE_HP)"
else
  verdict FAIL "s4.1 zombie should have taken damage (HP=$ZOMBIE_HP)"
fi

# Zombie töten
for i in 1 2 3 4 5; do act "hitnext -3.0 101 3.0"; sleep 1.2; done
sleep 1
ZOMBIE_COUNT=$(client "edump zombie" | grep -c "^  ENT ")
if [ "$ZOMBIE_COUNT" -eq 0 ]; then
  verdict OK "s4.1 zombie removed from client after kill"
else
  verdict FAIL "s4.1 zombie still tracked on client ($ZOMBIE_COUNT entities)"
fi

# --- S4.2 Schaden erhalten und heilen
server_cmd "clear $NAME"; sleep 0.5
server_cmd "item replace entity $NAME hotbar.1 with minecraft:bread 8"
server_cmd "effect clear $NAME"
server_cmd "effect give $NAME minecraft:hunger 5 2"   # Hunger III → schnell hungrig
sleep 1

# Spieler auf 10 HP bringen
server_cmd "damage $NAME 10 minecraft:generic"
sleep 1
H_AFTER=$(client_field health)
log "health after taking 10 damage: $H_AFTER"
if node -e 'const h=parseFloat(process.argv[1]); process.exit(Number.isFinite(h)&&h<=10.5?0:1)' -- "${H_AFTER:-20}"; then
  verdict OK "s4.2 player took damage (HP=$H_AFTER)"
else
  verdict FAIL "s4.2 player should have taken damage (HP=$H_AFTER)"
fi
server_query "data get entity $NAME Health" | sed 's/.*data: //' | log "server health:" || true

# Hunger: Brot essen
server_cmd "effect clear $NAME"
server_cmd "attribute $NAME minecraft:max_health base set 20"
# Nahrungsleiste leeren
server_query "data merge entity $NAME {FoodLevel:0,FoodSaturationLevel:0.0f}" > /dev/null 2>&1 || true
sleep 0.5
act "slot 2"
act "eat 100"    # Brot essen (halten bis Animation abläuft, ~32 Ticks)
sleep 1
F_AFTER=$(server_query "data get entity $NAME FoodLevel" \
  | sed -n 's/.*data: \([0-9]*\)$/\1/p')
log "food level after eating bread: $F_AFTER"
if [ -n "$F_AFTER" ] && [ "$F_AFTER" -gt 0 ] 2>/dev/null; then
  verdict OK "s4.2 food level increased (FoodLevel=$F_AFTER)"
else
  verdict FAIL "s4.2 food level should have increased (FoodLevel=$F_AFTER)"
fi

# Heilen (natürliche Regeneration aktivieren, warten)
server_cmd "gamerule naturalRegeneration true"; sleep 0.5
# Auf volle Nahrung setzen
server_query "data merge entity $NAME {FoodLevel:20,FoodSaturationLevel:5.0f}" > /dev/null 2>&1 || true
sleep 3  # 3 Regenerations-Ticks bei voll satt
H_REGEN=$(server_query "data get entity $NAME Health" \
  | sed -n 's/.*data: \([0-9.]*\)[f]/\1/p')
log "health after regeneration: $H_REGEN"
if node -e 'const h=parseFloat(process.argv[1]); process.exit(Number.isFinite(h)&&h>=10?0:1)' -- "${H_REGEN:-0}"; then
  verdict OK "s4.2 health regenerated or maintained (HP=$H_REGEN)"
else
  verdict FAIL "s4.2 health not regenerated (HP=$H_REGEN)"
fi
server_cmd "gamerule naturalRegeneration false"

# --- S4.3 Tod und Respawn
server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 1
server_cmd "effect clear $NAME"
act "autorespawn off"
server_cmd "kill $NAME"; sleep 2
expect "s4.3 death detected" "dead=true" "$(client survival)"
expect_num "s4.3 client health 0" "$(client_field health)" 0 0.0001
SRV_HP=$(server_num Health)
expect_num "s4.3 server health 0" "${SRV_HP:-0}" 0 0.001

# Respawn anfordern
act "respawn"; sleep 3
expect "s4.3 respawned alive" "dead=false" "$(client survival)"
H_RESP=$(client_field health)
expect_num "s4.3 client health 20 after respawn" "${H_RESP:-0}" 20 0.001
SRV_HP2=$(server_num Health)
expect_num "s4.3 server health 20 after respawn" "${SRV_HP2:-0}" 20 0.001
