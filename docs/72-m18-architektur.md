# docs/72 – M18: MVS-Architektur

## Stand: 2026-12-04

---

## Überblick

Das Merlin Multi Version System (MVS) erweitert den Client um die Fähigkeit,
zu Servern mit älteren Protokollversionen zu verbinden, ohne die bestehende
26.3-Kompatibilität zu beeinträchtigen.

```
Server
  → ServerVersionDetector (Status-Ping → Protokollnummer)
  → AdapterRegistry (Protokollnummer → ProtocolAdapter)
  → ProtocolAdapter.packetRegistry() (Paket-ID-Tabelle)
  → Connection (ID ↔ Name via versionsabhängiger PacketRegistry)
  → Serverbound.Intention (sendet targetProtocol im Handshake)
  → Bestehende ClientSession, Dekodierung, Spielmechanik
```

---

## Paket: `dev.mcresearch.protocolclient.protocol.mvs`

### ProtocolVersion

Enum aller bekannten Protokollnummern im MVS-Bereich (764–777).
Versionen, die dieselbe Protokollnummer teilen, sind zusammengefasst.

```java
ProtocolVersion.V777  // 26.3 – nativ
ProtocolVersion.V776  // 26.2
ProtocolVersion.fromNumber(777) // → V777
```

### ProtocolAdapter

Interface mit zwei Methoden:

| Methode | Rückgabewert | Zweck |
|---|---|---|
| `version()` | `ProtocolVersion` | Welche Protokollversion dieser Adapter abdeckt |
| `packetRegistry()` | `PacketRegistry` | Paket-ID-Tabelle für diese Version |

Zukünftige Erweiterungen können versionsabhängige Paketdekodierung
(geänderte Feldreihenfolgen, neue/entfernte Felder) als weitere
Methoden ergänzen.

### ProtocolAdapterV777

Native 26.3-Implementierung: delegiert `packetRegistry()` an `PacketRegistry.get()`.

### ProtocolAdapterV776

26.2-Implementierung: `static final PacketRegistry` initialisiert via `PacketRegistry.loadFrom("/protocol/packets-776.txt")`
(bei Klassen-Load durch `AdapterRegistry`). Die Tabelle enthält 256 Paket-Zuordnungen für Protokoll 776.

### AdapterRegistry

Statische Tabelle registrierter Adapter, initialisiert beim Laden der Klasse.

```java
AdapterRegistry.isSupported(777)             // true
AdapterRegistry.isSupported(776)             // true
AdapterRegistry.forProtocol(777)             // Optional[ProtocolAdapterV777]
AdapterRegistry.forProtocolOrThrow(776)      // ProtocolAdapterV776
AdapterRegistry.all()                        // {777 → V777, 776 → V776}
```

Neue Adapter werden hier eingetragen, sobald `packets-{n}.txt` verfügbar ist.

### ServerVersionDetector

Führt einen Status-Ping durch und liefert ein `DetectionResult`:

| Feld | Typ | Inhalt |
|---|---|---|
| `protocol` | `int` | Protokollnummer vom Server |
| `serverVersionName` | `String` | Versionsstring aus dem Status-JSON |
| `pingMillis` | `long` | Roundtrip-Zeit |
| `knownVersion` | `Optional<ProtocolVersion>` | Bekannte MVS-Version, falls vorhanden |
| `adapter` | `Optional<ProtocolAdapter>` | Adapter, falls implementiert |
| `compatibilityNote` | `String` | Verständliche Kurzaussage |

```java
ServerVersionDetector.DetectionResult r = ServerVersionDetector.detect(channel, host, port);
if (r.supported()) {
    ProtocolAdapter adapter = r.adapter().get();
    // Verbindung mit adapter.packetRegistry() und
    // Serverbound.Intention(..., adapter.version().number()) aufbauen
}
```

---

## Geänderte bestehende Klassen

### Serverbound.Intention (Handshake-Paket)

Das Handshake-Paket trägt die Protokollversion des Zielservers.
Der neue Canonical Constructor enthält `targetProtocol`; alle bestehenden
3-Arg-Aufrufe bleiben ohne Änderung lauffähig (Fallback auf 777).

```java
// Bestehende Aufrufe – unverändert, senden 777
new Serverbound.Intention(host, port, Serverbound.Intention.LOGIN)

// MVS-Aufrufe – senden die Zielversion
new Serverbound.Intention(host, port, Serverbound.Intention.LOGIN, adapter.version().number())
```

### Connection (Netzwerkverbindung)

`Connection.open()` hat eine neue Überlastung, die eine `PacketRegistry` akzeptiert.
Die bestehende Überlastung ohne Registry verwendet weiterhin `PacketRegistry.get()` (777).

```java
// Bestehend – Protokoll 777
Connection.open(addr, port, connectMs, readMs, log)

// MVS – versionsabhängige Registry
Connection.open(addr, port, connectMs, readMs, log, adapter.packetRegistry())
```

Die `Connection` verwendet die übergebene Registry für:
- `receive()`: ID → Name (eingehende Clientbound-Pakete)
- `send()`: Name → ID (ausgehende Serverbound-Pakete)

---

## ProtocolVersions (GUI-Schicht, app-Paket)

`ProtocolVersions.Support` wurde um `MVS_ACTIVE` ergänzt:

| Status | Bedeutung |
|---|---|
| `NATIVE` | Protokoll 777 – direkt unterstützt |
| `MVS_ACTIVE` | Ältere Version mit implementiertem Adapter |
| `PLANNED_MVS` | Ältere Version im Bereich 764–777, kein Adapter vorhanden |
| `TOO_OLD` | Älter als 1.20.2 (< 764) |
| `TOO_NEW` | Neuer als der Client (> 777) |
| `UNKNOWN` | Server nicht erreichbar |

Die KNOWN-Liste enthält jetzt alle 14 Protokollnummern von 764 bis 777.

---

## Protokollbedingte Dekodierung (Phase 6, 2026-12-04)

Beim Testen gegen den lokalen 26.2-Server wurden mehrere Paketformat-Unterschiede zwischen
Protokoll 776 und 777 entdeckt (vollständige Liste: docs/73). Diese erforderten
protokollbedingte Pfade in bestehenden Klassen:

### ClientboundDecoder (erweitert)

Neue Methode `decode(RawPacket, int protocol)` leitet das Protokoll bis zu den einzelnen
Paket-Dekodern weiter. Die ursprüngliche `decode(RawPacket)` delegiert an `decode(raw, 777)`.

Protokollbedingte Entscheidungen:
- `play:login` → `playLogin(r, protocol)`: `previousGameType` als signed byte (776) oder OptionalVarInt (777)
- `play:level_chunk_with_light` → `Skipped` für 776 (anderes Lichtdatenformat)
- `play:light_update` → `Skipped` für 776 (anderes Format)

### EntityPacketDecoder (erweitert)

Neue Methode `decode(String, PacketReader, int protocol)`. Für 776 werden die Pakete mit
inkompatiblem Format als `null` zurückgegeben (→ `Skipped` im Aufrufer):
- `move_entity_pos/pos_rot`: 776 Short-Delta vs. 777 VecDelta mit Schritten
- `move_entity_rot`: 776 Feldreihenfolge yRot/xRot/onGround vs. 777 onGround/yRot/xRot
- `entity_position_sync`: 776 anderes PositionPath-Format

### ClientSession (erweitert)

Neue Methode `run(int targetProtocol)`: setzt `runProtocol` und verwendet
`ClientboundDecoder.decode(raw, targetProtocol)` in der Paketschleife.

Protokollbedingte Ausgangslogik in `onPlayerPosition()`:
- 776: `AcceptTeleportation` sendet nur VarInt-ID (kein Positionsfeld)
- 777+: `AcceptTeleportation` sendet ID + x/y/z/yRot/xRot

### Serverbound.AcceptTeleportation (erweitert)

Neues Feld `boolean sendPosition`; `write()` sendet die Positionsfelder nur wenn `sendPosition = true`.
Der 3-Arg-Konstruktor (Abwärtskompatibilität) setzt `sendPosition = true`.

---

## Implementierungsreihenfolge

| Schritt | Abhängigkeit | Status |
|---|---|---|
| Kern-Abstraktion (ProtocolVersion, Adapter, Registry, Detector) | — | Implementiert (2026-12-04) |
| ProtocolAdapterV777 | PacketRegistry.get() | Implementiert |
| ProtocolAdapterV776 | packets-776.txt | Implementiert (2026-12-04) |
| Protokollbedingte Paketdekodierung V776 | Paketdiff 776→777 | Implementiert (2026-12-04) |
| ClientSession MVS-Integration (`run(int)`) | Adapter vorhanden | Implementiert (2026-12-04) |
| Registry-Übersetzer (Blöcke, Items, Entities) | V776-Analysedaten | Zukünftig |
| Weitere Versionen (775–764) | je Datengenerator | Zukünftig |
