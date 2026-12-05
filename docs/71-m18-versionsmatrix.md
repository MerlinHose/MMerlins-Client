# docs/71 – M18: Protokoll- und Versionsmatrix

## Stand: 2026-12-05 (aktualisiert: M18.1 – V776 erweiterter Test, V777-Vollregression)

Quelle der Protokollnummern: minecraft.wiki/w/Protocol_version (verifiziert 2026-12-04).

---

## Versionsmatrix

Legende:
- **Nicht untersucht** – Datengenerator-Ausgabe noch nicht ausgewertet
- **Analysiert** – Paket-ID-Tabelle bekannt, kein Adapter implementiert
- **Status-Ping funktioniert** – Status-Abfrage getestet
- **Login funktioniert** – Handshake bis login_finished getestet
- **Welt wird geladen** – Join Game und Chunk-Empfang getestet
- **Grundlegendes Gameplay funktioniert** – Bewegung, Blöcke, Inventar getestet
- **Vollständige MVS-Regression bestanden** – alle 14 Pflichtschritte (Phase 9) getestet

| Protokoll | Minecraft-Version(en) | Adapter | Status |
|---|---|---|---|
| 764 | 1.20.2 | — | Nicht untersucht |
| 765 | 1.20.3–1.20.4 | — | Nicht untersucht |
| 766 | 1.20.5–1.20.6 | — | Nicht untersucht |
| 767 | 1.21–1.21.1 | — | Nicht untersucht |
| 768 | 1.21.2–1.21.3 | — | Nicht untersucht |
| 769 | 1.21.4 | — | Nicht untersucht |
| 770 | 1.21.5 | — | Nicht untersucht |
| 771 | 1.21.6 | — | Nicht untersucht |
| 772 | 1.21.7–1.21.8 | — | Nicht untersucht |
| 773 | 1.21.9–1.21.10 | — | Nicht untersucht |
| 774 | 1.21.11 | — | Nicht untersucht |
| 775 | 26.1.x | — | Nicht untersucht |
| **776** | **26.2** | **ProtocolAdapterV776** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **777** | **26.3** | **ProtocolAdapterV777** | **Vollständige MVS-Regression bestanden (2026-12-05)** |

---

## Protokoll 776 (Minecraft 26.2) – M18.1 abgeschlossen (2026-12-05)

Paket-ID-Tabelle (`packets-776.txt`) erzeugt aus dem Datengenerator von Minecraft 26.2.
Adapter `ProtocolAdapterV776` implementiert und gegen lokalen 26.2-Server getestet (Port 25566).

### Testergebnisse (5/5 bestanden, 2026-12-05)

| Test | Beschreibung | Ergebnis |
|---|---|---|
| Test A1 | Status-Ping: Protokoll 776 erkannt | BESTANDEN |
| Test A2 | ServerVersionDetector: V776-Adapter ausgewählt | BESTANDEN |
| Test B | Login: Handshake bis PLAY-Zustand (10 s) | BESTANDEN |
| Test C | Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect | BESTANDEN |
| Test D | Bewegungsannahme (Move-Pakete vom Server akzeptiert) | BESTANDEN |

### Entdeckte Protokollunterschiede 776 → 777

Vollständige Dokumentation der Unterschiede: docs/73.

| Paket | Unterschied |
|---|---|
| `play:login` (`previousGameType`) | 776: signed byte; 777: OptionalVarInt |
| `play:level_chunk_with_light` | 776: 12331 Byte mehr (andere Lichtdaten) |
| `play:light_update` | 776: anderes Format (4107 Byte Differenz) |
| `play:move_entity_pos/pos_rot` | 776: Short-Delta; 777: VecDelta mit Schritten |
| `play:entity_position_sync` | 776: anderes PositionPath-Format |
| `play:accept_teleportation` (serverbound) | 776: nur VarInt-ID; 777: ID + Position (32 Byte) |
| `play:move_entity_rot` | 776: yRot/xRot/onGround; 777: onGround/yRot/xRot |

---

## Versionserkennungs-Infrastruktur (Phase 3, implementiert 2026-12-04)

Die `ServerVersionDetector`-Klasse liefert für jeden lokalen Testserver:

| Protokoll | Versionsname (Server) | Ping | Bekannte Version | Adapter | Kompatibilität |
|---|---|---|---|---|---|
| 777 | 26.3 | < 5 ms | V777 (26.3) | ProtocolAdapterV777 | Unterstützt |
| 776 | 26.2 | < 5 ms | V776 (26.2) | ProtocolAdapterV776 | Unterstützt |
| 764 | 1.20.2 | < 5 ms | V764 (1.20.2) | — | Bekannte Version, Adapter fehlt |

---

## Hinweise zur Versionszuordnung

Mehrere Minecraft-Releases können dieselbe Protokollnummer verwenden, wenn Mojang
keine Breaking Changes im Netzwerkprotokoll eingeführt hat:
- 1.20.3 und 1.20.4 → Protokoll 765
- 1.20.5 und 1.20.6 → Protokoll 766
- 1.21 und 1.21.1 → Protokoll 767
- 1.21.2 und 1.21.3 → Protokoll 768
- 1.21.7 und 1.21.8 → Protokoll 772
- 1.21.9 und 1.21.10 → Protokoll 773
- 26.1, 26.1.1 und 26.1.2 → Protokoll 775
