# docs/73 – M18: Protokollunterschiede 776 → 777

## Stand: 2026-12-04

Empirisch ermittelte Unterschiede zwischen Protokoll 776 (Minecraft 26.2) und 777 (Minecraft 26.3).
Methode: Verbindung zum lokalen 26.2-Server; Vergleich der Paketbytes mit dem 777-Dekoder.

---

## 1. `play:login` – Feld `previousGameType`

**Protokoll 777:** OptionalVarInt
- Wert 0 → kein vorheriger Spielmodus (`-1`)
- Wert n > 0 → Spielmodus `n - 1` (0=Survival, 1=Creative, 2=Adventure, 3=Spectator)

**Protokoll 776:** signed byte
- Wert -1 (`0xFF`) → kein vorheriger Spielmodus
- Wert 0–3 → Spielmodus direkt

**Symptom ohne Fix:** `ProtocolException: Invalid game type 126`
(0xFF als VarInt gelesen: 0xFF = 127 → `previousRaw - 1 = 126` → ungültiger Spielmodus)

**Fix:** `ClientboundDecoder.playLogin(PacketReader, int protocol)`:
```java
if (protocol >= 777) {
    int previousRaw = r.readVarInt();
    previous = previousRaw == 0 ? -1 : gameType(previousRaw - 1);
} else {
    int prevByte = r.readByte();
    previous = prevByte < 0 ? -1 : gameType(prevByte);
}
```

---

## 2. `play:level_chunk_with_light` – Lichtdaten

**Protokoll 777:** Vollständig dekodiert (Chunk-Daten + Lichtdaten in einem Paket).

**Protokoll 776:** 12.331 Byte mehr als der 777-Dekoder erwartet.
Das Lichtdaten-Format wurde zwischen 776 und 777 geändert.

**Fix:** `Skipped` für `protocol < 777`:
```java
case "minecraft:level_chunk_with_light" ->
    protocol >= 777 ? levelChunk(r, size) : new Clientbound.Skipped(name, size);
```

---

## 3. `play:light_update` – Lichtaktualisierung

**Protokoll 777:** Dekodiert via `lightData(r)`.

**Protokoll 776:** 4.107 Byte mehr als erwartet. Format unterscheidet sich.

**Fix:** `Skipped` für `protocol < 777`:
```java
case "minecraft:light_update" ->
    protocol >= 777 ? new Clientbound.LightUpdate(...) : new Clientbound.Skipped(name, size);
```

---

## 4. `play:move_entity_pos` / `play:move_entity_pos_rot` – Bewegungsformat

**Protokoll 777:** VecDelta mit Schritten (Stepped Movement)
- `properties` (VarInt): Bit 0 = onGround, Bits 1–n = Schrittzahl
- Für Schrittzahl > 0: Liste von `(ticks, dx, dy, dz)` je Schritt
- Für Schrittzahl = 0: einzelne `(dx, dy, dz)` Shorts

**Protokoll 776:** Klassisches Format
- Entity-ID (VarInt)
- `dx`, `dy`, `dz` (je Short)
- `onGround` (bool)
- `move_entity_pos_rot` zusätzlich: `yRot`, `xRot` (je byte)

**Symptom ohne Fix:** `ProtocolException: VecDelta with 4799 steps`
(zweite Short-Gruppe der 776-Daten als VarInt-Properties gelesen → Schrittzahl > MAX_STEPS)

**Fix:** Für `protocol < 777` → `null` in `EntityPacketDecoder` → `Skipped`:
```java
case "minecraft:move_entity_pos" -> protocol >= 777 ? move(r, true, false) : null;
case "minecraft:move_entity_pos_rot" -> protocol >= 777 ? move(r, true, true) : null;
```

---

## 5. `play:entity_position_sync` – PositionPath

**Protokoll 777:** PositionPath-Typen 0 (linear) und 1 (gestuft).

**Protokoll 776:** PositionPath-Format unterscheidet sich.

**Symptom ohne Fix:** `ProtocolException: unknown PositionPath type 64`

**Fix:** Für `protocol < 777` → `null` in `EntityPacketDecoder` → `Skipped`.

---

## 6. `play:accept_teleportation` (serverbound) – Positionsfelder

**Protokoll 777:** VarInt teleportId + double x + double y + double z + float yRot + float xRot
(Gesamtgröße: ca. 33–37 Byte je nach VarInt-Länge)

**Protokoll 776:** Nur VarInt teleportId (1–5 Byte)

**Symptom ohne Fix:** Server-seitig:
```
Packet play/serverbound/minecraft:accept_teleportation was larger than I expected,
found 32 bytes extra whilst reading packet
```
Server resettet die Verbindung (TCP RST).

**Fix:** `Serverbound.AcceptTeleportation` mit neuem `boolean sendPosition`-Feld;
`ClientSession.onPlayerPosition()` prüft `runProtocol >= 777`:
```java
boolean sendPos = this.runProtocol >= 777;
send(new Serverbound.AcceptTeleportation(id, x, y, z, yRot, xRot, sendPos));
```

---

## 7. `play:move_entity_rot` – Feldreihenfolge

**Protokoll 777:** entity_id (VarInt), onGround (bool), yRot (byte), xRot (byte)

**Protokoll 776:** entity_id (VarInt), yRot (byte), xRot (byte), onGround (bool)

**Symptom ohne Fix:** `ProtocolException: Invalid boolean value N`
(N = tatsächlicher yRot-Wert, z. B. 19 ≈ 27°)

**Fix:** Für `protocol < 777` → `null` in `EntityPacketDecoder` → `Skipped`:
```java
case "minecraft:move_entity_rot" -> {
    if (protocol < 777) yield null;
    // 777: onGround, yRot, xRot
    ...
}
```

---

## Pakete mit möglicherweise verändertem Format (nicht verifiziert)

Diese Pakete wurden nicht auf Formatunterschiede geprüft, da der Login-Test
ohne sie erfolgreich ist:
- `play:teleport_entity`: Format möglicherweise unterschiedlich.
- `play:add_entity`: Möglicherweise zusätzliche Felder in 777.

---

## Dekodierungsstrategie für 776

Für Pakete mit inkompatiblem Format: `Clientbound.Skipped` oder `null` (→ `Skipped`).
Der Bot verbindet sich stabil und erreicht den PLAY-Zustand; entity tracking und
Licht-Updates sind für 776-Verbindungen deaktiviert.

| Kategorie | Behandlung in 776 |
|---|---|
| Chunk-Daten | Skipped (Weltdarstellung nicht aktiv) |
| Lichtdaten | Skipped |
| Entity-Bewegung (pos/rot) | Skipped (entity tracker ohne Positionsdaten) |
| Entity-Positionssync | Skipped |
| Login, Chat, Inventory, Gameplay | Voll dekodiert |
