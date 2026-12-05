# docs/73 – M18: Protokollunterschiede 776 → 777

## Stand: 2026-12-05 (aktualisiert: Protokoll 772 abgeschlossen)

Enthält empirisch ermittelte Unterschiede für alle unterstützten Protokollübergänge:
- Protokoll 772 → 773 (Minecraft 1.21.7/1.21.8 → 1.21.9/1.21.10)
- Protokoll 774 → 775 (Minecraft 1.21.11 → 26.1.x)
- Protokoll 776 → 777 (Minecraft 26.2 → 26.3)

---

## Protokoll 771 → 772 (Minecraft 1.21.6 → 1.21.7/1.21.8)

Paket-ID-Vergleich: **identisch** (244 Pakete, keine Unterschiede in IDs oder Namen).
Protokollunterschiede 771→772 betreffen ausschließlich interne Spiellogik (keine Netzwerkformate).
`ProtocolAdapterV771` und `ProtocolAdapterV772` verwenden dieselbe Paket-Registrierung (strukturell),
aber getrennte Ressourcendateien (`packets-771.txt` und `packets-772.txt`) zur klaren Versionszuordnung.

**Dekodierungsverhalten:** Alle V772-kompatiblen Decoder gelten unverändert für V771:
- `add_entity`: 3-Shorts-Format (protocol < 773)
- `set_entity_motion`: 3-Shorts-Format (protocol < 773)
- Chunk/Lichtdaten: `levelChunkCompat`-Pfad (protocol < 777)

---

## Protokoll 772 → 773 (Minecraft 1.21.7/1.21.8 → 1.21.9/1.21.10)

### 1. `play:add_entity` – Geschwindigkeitsformat geändert

**Protokoll 772:** Felder nach x/y/z: `xRot(byte), yRot(byte), headYaw(byte), data(VarInt), xa(Short), ya(Short), za(Short)` (Geschwindigkeit als 3 × Short, Einheit 1/8000 m/Tick)
**Protokoll 773+:** Felder nach x/y/z: `lpVec3(velocity), xRot(byte), yRot(byte), headYaw(byte), data(VarInt)` (komprimierte Vektordarstellung)

**Fix:** `EntityPacketDecoder` wählt Format via `protocol < 773`:
```java
if (protocol < 773) {
    xRot = angle(r.readByte());
    yRot = angle(r.readByte());
    head = angle(r.readByte());
    data = r.readVarInt();
    dx = r.readShort() / 8000.0;
    dy = r.readShort() / 8000.0;
    dz = r.readShort() / 8000.0;
} else {
    double[] v = lpVec3(r);
    dx = v[0]; dy = v[1]; dz = v[2];
    xRot = angle(r.readByte());
    yRot = angle(r.readByte());
    head = angle(r.readByte());
    data = r.readVarInt();
}
```

**Ermittlung:** Empirisch via temporärem Logging. Reale V772-Server senden für alle Entity-Typen 10 Bytes nach x/y/z (3 Winkel + 1 VarInt + 3 Shorts).

### 2. `play:set_entity_motion` – Geschwindigkeitsformat geändert

**Protokoll 772:** `entityId(VarInt), xa(Short), ya(Short), za(Short)` (3 × Short)
**Protokoll 773+:** `entityId(VarInt), lpVec3(velocity)`

**Fix:** Gleiche `protocol < 773`-Bedingung in `EntityPacketDecoder.setEntityMotion()`.

---

## Protokoll 773 → 774 (Minecraft 1.21.9/1.21.10 → 1.21.11)

### 1. `play:clientbound:horse_screen_open` → `mount_screen_open` – Umbenennung

**Protokoll 773:** Paket heißt `minecraft:horse_screen_open` (ID 40, play clientbound)
**Protokoll 774:** Gleiche ID 40, Paket heißt `minecraft:mount_screen_open`

**Auswirkung:** Beide Pakete sind im Decoder nicht explizit behandelt → `Clientbound.Skipped`. Kein Decoder-Anpassungsbedarf.

### 2. Paket-Registrierungen 1.21.9 vs 1.21.10

Datengenerator-Vergleich: **251 Pakete in beiden Versionen, keine Unterschiede.**
`ProtocolAdapterV773` gilt ohne Sonderfälle für 1.21.9 und 1.21.10.

---

## Protokoll 774 → 775 (Minecraft 1.21.11 → 26.1.x)

### 1. `play:set_time` – Format komplett geändert

**Protokoll 775+:** worldAge(long) + Map(VarInt-Anzahl; Uhr-Registry-ID VarInt → VarLong ticks, float fraction, float rate)

**Protokoll 774:** worldAge(long) + timeOfDay(long) + tickFrozen(bool) = 17 Byte

**Symptom ohne Fix:** `Packet minecraft:set_time has 8 unexpected trailing bytes`
(worldAge gelesen; erstes Byte von timeOfDay als VarInt=0 interpretiert → 0 Einträge gelesen; 7 restliche Bytes von timeOfDay + 1 Byte tickFrozen = 8 Bytes übrig)

**Fix:** `ClientboundDecoder.setTime(PacketReader, int protocol)`:
```java
if (protocol < 775) {
    r.readLong(); // timeOfDay
    r.readBoolean(); // tickFrozen
    return new Clientbound.SetTime(gameTime, List.of());
}
```

### 2. Neue Pakete in 775 (nicht in 774)

774 hat 251 Pakete; 775 hat 256 Pakete. Die 5 neuen Pakete in 775:

| Paket | Richtung | ID in 775 |
|---|---|---|
| `attack` | play serverbound | 1 |
| `set_game_rule` | play serverbound | 57 |
| `spectate_entity` | play serverbound | 62 |
| `game_rule_values` | play clientbound | 39 |
| `low_disk_space_warning` | play clientbound | 50 |

Alle anderen Paketnamen aus 774 sind in 775 erhalten; ihre IDs haben sich durch Einfügeverschiebungen geändert.
Die `PacketRegistry`-Klasse liest IDs aus den versionsspezifischen Tabellen (`packets-774.txt`, `packets-775.txt`),
daher sind keine manuellen ID-Übersetzungen nötig.

---

## Protokoll 776 → 777 (Minecraft 26.2 → 26.3)

Empirisch ermittelte Unterschiede.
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
