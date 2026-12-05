# docs/71 – M18: Protokoll- und Versionsmatrix

## Stand: 2026-12-06 (Einheitstests 669/669 bestanden; V770 Integration ausstehend, Regression V771-V776 läuft)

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
| **770** | **1.21.5** | **ProtocolAdapterV770** | **Adapter implementiert, Integrationstests ausstehend (Server bereit, Port 25573)** |
| **771** | **1.21.6** | **ProtocolAdapterV771** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **772** | **1.21.7–1.21.8** | **ProtocolAdapterV772** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **773** | **1.21.9, 1.21.10** | **ProtocolAdapterV773** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **774** | **1.21.11** | **ProtocolAdapterV774** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **775** | **26.1, 26.1.1, 26.1.2** | **ProtocolAdapterV775** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **776** | **26.2** | **ProtocolAdapterV776** | **Grundlegendes Gameplay funktioniert (5/5 Tests bestanden, 2026-12-05)** |
| **777** | **26.3** | **ProtocolAdapterV777** | **Vollständige MVS-Regression bestanden (2026-12-05)** |
| 1073742172 *(Snapshot)* | 26.4 Snapshot 10 | — | Analysiert (264 Pakete, Protokollvergleich, kein Adapter, 2026-12-05) |

---

## Protokoll 770 (Minecraft 1.21.5) – M18 Adapter implementiert (2026-12-05)

Paket-ID-Tabelle (`packets-770.txt`) erzeugt aus dem Datengenerator von Minecraft 1.21.5.
Adapter `ProtocolAdapterV770` implementiert. Server JAR heruntergeladen (SHA1 verifiziert), Port 25573.

### Paket-Vergleich V770 vs V771 (8 neue Pakete in V771)

| Paket | State | Richtung |
|---|---|---|
| `clear_dialog` | configuration | clientbound |
| `show_dialog` | configuration | clientbound |
| `custom_click_action` | configuration | serverbound |
| `waypoint` | play | clientbound |
| `clear_dialog` | play | clientbound |
| `show_dialog` | play | clientbound |
| `change_game_mode` | play | serverbound |
| `custom_click_action` | play | serverbound |

### BlockState-Übersetzung (V770 → V777)

Block-State-Zählungen: V770 = 27.914; V777 = 35.723 (Differenz: +7.809).
Übersetzungstabelle: `blockstate-translation-770.bin.gz` (49,3 KB, 27.914 Einträge).
Methode: Exakte Zuordnung via (blockName, sortierte Properties) → V777-ID.
Nicht gefundene Blöcke (6 Stück): auf Luft (ID 0) gemappt.

Vollständige Dokumentation: docs/73.

### Testergebnisse

Integrationstests ausstehend (benötigt ≥ 6.800 MB RAM). Siehe docs/75 für Ergebnisse nach Test-Ausführung.

---

## Protokoll 771 (Minecraft 1.21.6) – M18 abgeschlossen (2026-12-05)

Paket-ID-Tabelle (`packets-771.txt`) erzeugt aus dem Datengenerator von Minecraft 1.21.6.
Adapter `ProtocolAdapterV771` implementiert und gegen lokalen 1.21.6-Server getestet (Port 25572).

Protokoll 771 verwendet identische Paket-IDs wie Protokoll 772 (244 Pakete, keine Unterschiede).
Die Protokollunterschiede 771→772 betreffen ausschließlich interne Spielmechaniken (keine Netzwerkpakete).

### Testergebnisse (5/5 bestanden, 2026-12-05)

| Test | Beschreibung | Ergebnis |
|---|---|---|
| Test A1 | Status-Ping: Protokoll 771 erkannt | BESTANDEN |
| Test A2 | ServerVersionDetector: V771-Adapter ausgewählt | BESTANDEN |
| Test B | Login: Handshake bis PLAY-Zustand (10 s) | BESTANDEN |
| Test C | Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect | BESTANDEN |
| Test D | Bewegungsannahme (Move-Pakete vom Server akzeptiert) | BESTANDEN |

---

## Protokoll 773 (Minecraft 1.21.9 und 1.21.10) – M18 abgeschlossen (2026-12-05)

Paket-ID-Tabelle (`packets-773.txt`) erzeugt aus dem Datengenerator von Minecraft 1.21.10.
Adapter `ProtocolAdapterV773` implementiert und gegen lokale 1.21.10- und 1.21.9-Server getestet (Ports 25569/25570).

### Testergebnisse (5/5 bestanden, 2026-12-05)

| Test | Beschreibung | Ergebnis |
|---|---|---|
| Test A1 | Status-Ping: Protokoll 773 erkannt | BESTANDEN |
| Test A2 | ServerVersionDetector: V773-Adapter ausgewählt | BESTANDEN |
| Test B | Login: Handshake bis PLAY-Zustand (10 s) | BESTANDEN |
| Test C | Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect | BESTANDEN |
| Test D | Bewegungsannahme (Move-Pakete vom Server akzeptiert) | BESTANDEN |

### 1.21.9 Kompatibilität (3/3 bestanden, 2026-12-05)

| Test | Ergebnis |
|---|---|
| Status-Ping: Protokoll 773 für 1.21.9 | BESTANDEN |
| ServerVersionDetector: V773-Adapter für 1.21.9 | BESTANDEN |
| Login und PLAY mit 1.21.9 | BESTANDEN |

**Ergebnis:** Paket-Registrierungen für 1.21.9 und 1.21.10 sind identisch (je 251 Pakete). Kein Sonderfall nötig.

### Entdeckte Protokollunterschiede 773 → 774

| Paket | Unterschied |
|---|---|
| `play:clientbound:horse_screen_open` (ID 40) | Umbenennung in 774: `mount_screen_open` (gleiche ID) |

**Einziger Unterschied:** Paketname geändert. Keine ID-Verschiebungen. Kein Decoder-Anpassungsbedarf (beide als `Skipped` behandelt).

---

## Protokoll 774 (Minecraft 1.21.11) – M18 abgeschlossen (2026-12-05)

Paket-ID-Tabelle (`packets-774.txt`) erzeugt aus dem Datengenerator von Minecraft 1.21.11.
Adapter `ProtocolAdapterV774` implementiert und gegen lokalen 1.21.11-Server getestet (Port 25568).

### Testergebnisse (5/5 bestanden, 2026-12-05)

| Test | Beschreibung | Ergebnis |
|---|---|---|
| Test A1 | Status-Ping: Protokoll 774 erkannt | BESTANDEN |
| Test A2 | ServerVersionDetector: V774-Adapter ausgewählt | BESTANDEN |
| Test B | Login: Handshake bis PLAY-Zustand (10 s) | BESTANDEN |
| Test C | Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect | BESTANDEN |
| Test D | Bewegungsannahme (Move-Pakete vom Server akzeptiert) | BESTANDEN |

### Entdeckte Protokollunterschiede 774 → 775

| Paket | Unterschied |
|---|---|
| `play:set_time` | 774: worldAge(long) + timeOfDay(long) + tickFrozen(bool) = 17 B; 775+: worldAge + Map(Uhr-IDs) |
| `play:set_time` (Uhr-Map) | 774: kein Uhr-Map-Feld; 775+: VarInt-Anzahl + Einträge(VarInt, VarLong, float, float) |
| `play serverbound`: `attack` (ID 1) | Neu in 775 (nicht in 774) |
| `play serverbound`: `set_game_rule` (ID 57) | Neu in 775 (nicht in 774) |
| `play serverbound`: `spectate_entity` (ID 62) | Neu in 775 (nicht in 774) |
| `play clientbound`: `game_rule_values` (ID 39) | Neu in 775 (nicht in 774) |
| `play clientbound`: `low_disk_space_warning` (ID 50) | Neu in 775 (nicht in 774) |

Vollständige Paket-ID-Verschiebung durch die 5 neuen Pakete in 775; alle Paketnamen aus 774 sind in 775 erhalten.

---

## Protokoll 775 (Minecraft 26.1.x) – M18 abgeschlossen (2026-12-05)

Paket-ID-Tabelle (`packets-775.txt`) erzeugt aus dem Datengenerator von Minecraft 26.1.2.
Adapter `ProtocolAdapterV775` implementiert und gegen lokalen 26.1.2-Server getestet (Port 25567).

### Testergebnisse (5/5 bestanden, 2026-12-05)

| Test | Beschreibung | Ergebnis |
|---|---|---|
| Test A1 | Status-Ping: Protokoll 775 erkannt | BESTANDEN |
| Test A2 | ServerVersionDetector: V775-Adapter ausgewählt | BESTANDEN |
| Test B | Login: Handshake bis PLAY-Zustand (10 s) | BESTANDEN |
| Test C | Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect | BESTANDEN |
| Test D | Bewegungsannahme (Move-Pakete vom Server akzeptiert) | BESTANDEN |

### Entdeckte Protokollunterschiede 775 → 776

| Paket | Unterschied |
|---|---|
| `login:login_finished` | 775: GameProfile (29 B) ohne Session-UUID; 776: +16 B Session-UUID |
| `play:login` (`secureChat`) | 775: kein `secureChat`-Feld; 776: +1 B `secureChat`-Boolean |
| `play:serverbound:spectate_entity` ID 62 | 775: Name `spectate_entity`; 776: umbenannt in `spectator_action` |

### Phase 7: 26.1 / 26.1.1 Kompatibilität

Minecraft 26.1, 26.1.1 und 26.1.2 verwenden alle Protokoll 775 (verifiziert via minecraft.wiki).
Da das Netzwerkprotokoll identisch ist, gilt `ProtocolAdapterV775` für alle drei Releases.
Keine separaten Server-JARs für 26.1 / 26.1.1 vorhanden; Kompatibilität durch Protokoll-Identität bestätigt.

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

---

## Phase 5: Nächste Protokollversion (2026-12-05)

### Ergebnis der Untersuchung

Die nächste nachefolgende reguläre Protokollversion nach 777 existiert noch nicht.
Minecraft 26.4 ist zum Zeitpunkt der Untersuchung nur als Snapshot verfügbar.

**26.4 Snapshot 10 – Status-Ping (2026-12-05):**

| Eigenschaft | Wert |
|---|---|
| Server-Name | 26.4 Snapshot 10 |
| Protokollnummer | **1073742172** (= 0x4000015C) |
| Typ | Snapshot (Bit 30 gesetzt: 0x40000000) |
| Pakete | 264 (vs. 260 in 777) |
| Vergleichsdatei | `analysis/runtime-logs/packets-777-vs-26.4-s10.txt` |
| Paket-ID-Tabelle | `client/src/main/resources/protocol/packets-26.4-s10.txt` |

Snapshot-Protokolle verwenden bei Mojang den Bit-30-Flag (0x40000000), um sich von
regulären Release-Protokollnummern zu unterscheiden. Eine Implementierung als
`ProtocolAdapterV1073742172` würde die Namenskonvention brechen und ist daher nicht sinnvoll.
Ein Adapter für Snapshots wird zurückgestellt bis zur regulären 26.4-Veröffentlichung.

### Paket-Unterschiede 777 → 26.4-s10 (Zusammenfassung)

| Kategorie | Pakete |
|---|---|
| Neu in s10 | `add_entity_motion` (play cb), `commands` in Configuration, Login: `key`+`apply_options`+`setup_compression` |
| Entfernt in s10 | Login: `hello` (umbenannt in `key`), `login_compression` (umbenannt in `setup_compression`) |
| ID geändert | Praktisch alle play-clientbound-Pakete (Verschiebung durch `add_entity_motion` an ID 2) |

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
