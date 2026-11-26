# M16 Schritt 5 (docs/64 §2): Trennen, erneut verbinden, Weltzustand prüfen.
# Gesourct von m16-survival.sh nach s1–s4.

# Testzustand: Spieler hat bestimmtes Inventar und bekannte Position
for c in "clear $NAME" \
  "item replace entity $NAME hotbar.0 with minecraft:iron_sword 1" \
  "item replace entity $NAME hotbar.1 with minecraft:bread 5" \
  "item replace entity $NAME inventory.0 with minecraft:cobblestone 12" \
  "setblock 10 100 10 minecraft:chest" \
  "tp $NAME 0.5 100 5.5 0 0"; do server_cmd "$c"; done
sleep 2

# Inventar vor der Trennung merken
act "inv"
INV_BEFORE="$LAST"
log "inventory before disconnect: $(echo "$INV_BEFORE" | grep -c 'INV ') slots"
check_player "s5.0 pre-disconnect inventory matches server"

# --- S5.1 Reguläre Trennung
client "quit" > /dev/null; sleep 3; echo "" >> "$OUT/client.in"; sleep 2
log "--- reconnect session 2"

# --- S5.2 Erneut verbinden
start_client 2
server_cmd "tp $NAME 0.5 100 5.5 0 0"; sleep 2
act "survival"
expect "s5.2 alive after reconnect" "dead=false" "$LAST"

# --- S5.3 Inventar nach Reconnect = Inventar davor
check_player "s5.3 inventory preserved across disconnect"
act "inv"
INV_AFTER="$LAST"
# Prüfen: Iron Sword in hotbar.0 noch vorhanden
expect "s5.3 iron_sword still in inventory" "iron_sword" "$INV_AFTER"
# Bread in hotbar.1
expect "s5.3 bread still in inventory" "bread 5" "$INV_AFTER"
# Cobblestone im Inventar
expect "s5.3 cobblestone still in inventory" "cobblestone 12" "$INV_AFTER"

# --- S5.4 Weltänderungen bleiben erhalten
# Kiste aus s3 bei 10 100 10 noch vorhanden
SRV_CHEST=$(server_query "execute if block 10 100 10 minecraft:chest run say TEST chest persisted")
expect "s5.4 chest at 10 100 10 persisted across reconnect" "TEST chest persisted\|Test passed" "$SRV_CHEST"

# --- S5.5 Serverposition stimmt mit Clientposition überein
SRV_POS=$(server_query "data get entity $NAME Pos" | sed -n 's/.*data: \[\(.*\)\]/\1/p' | tr -d 'd' | tr ',' ' ')
CLI_POS=$(client "position" | grep -oE "[-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+, [-0-9]+\.[0-9]+" | head -1)
log "server pos: [$SRV_POS] client pos: $CLI_POS"
expect "s5.5 position received after reconnect" "[0-9]" "$CLI_POS"

# Positions-Abgleich: X und Z müssen innerhalb 2 Blöcke übereinstimmen (Teleport kann Tick später kommen)
SX=$(echo "$SRV_POS" | awk '{print $1}')
SZ=$(echo "$SRV_POS" | awk '{print $3}')
CX=$(echo "$CLI_POS" | sed 's/,//g' | awk '{print $1}')
CZ=$(echo "$CLI_POS" | sed 's/,//g' | awk '{print $3}')
if node -e 'const [sx,sz,cx,cz]=process.argv.slice(1).map(Number); process.exit(Number.isFinite(sx)&&Number.isFinite(cx)&&Math.abs(sx-cx)<2&&Math.abs(sz-cz)<2?0:1)' \
    -- "${SX:-0}" "${SZ:-0}" "${CX:-0}" "${CZ:-0}"; then
  verdict OK "s5.5 client position close to server position"
else
  verdict FAIL "s5.5 position mismatch: server [$SX / $SZ] client [$CX / $CZ]"
fi
