# docs/75 – M18: Tests und Kompatibilität

## Stand: 2026-12-06 (Einheitstests 669/669; V771-V776 Regression 30/30; V770 5/5; V777 3/3 bestanden)

---

## Einheitstests BlockStateTranslator (BlockStateTranslatorTest, 11/11 bestanden, 2026-12-06)

Testklasse: `BlockStateTranslatorTest` (Tag: kein, läuft immer)

| Test | Beschreibung | Status |
|---|---|---|
| `v777ReturnsNull` | Protokoll 777 braucht keine Übersetzungstabelle | BESTANDEN |
| `v770TableHasCorrectLength` | 27.914 Einträge in V770-Tabelle | BESTANDEN |
| `v772TableHasCorrectLength` | 27.946 Einträge in V772-Tabelle | BESTANDEN |
| `v773TableHasCorrectLength` | 29.671 Einträge in V773/V774-Tabelle | BESTANDEN |
| `v774UsesV773Table` | V773 und V774 teilen identische Tabelle | BESTANDEN |
| `v770StoneTranslatesTo1` | V770 Stone ID 1 → V777 Stone ID 1 | BESTANDEN |
| `v770BedrockTranslatesTo88` | V770 Bedrock ID 85 → V777 Bedrock ID 88 | BESTANDEN |
| `v770GrassAndDirtStable` | Grass (8/9) und Dirt (10) stabil über alle Versionen | BESTANDEN |
| `translateWithNullReturnsOriginal` | null-Tabelle lässt ID unverändert (Protokoll 777) | BESTANDEN |
| `translateOutOfBoundsReturnsAir` | ID außerhalb Tabelle → 0 (Luft) | BESTANDEN |
| `v771UsesV772Table` | V771 verwendet V772-Tabelle als Fallback | BESTANDEN |

---

## MVS-Integrationstests V770 (MvsV770IntegrationTest, ausstehend)

Testklasse: `MvsV770IntegrationTest` (Tag: `integration`, Port 25573)

Server: `server/server-1.21.5/server.jar` (SHA1 verifiziert: e6ec2f64e6080b9b5d9b471b291c33cc7f509733)
Aktivierung: `./gradlew test -PintegrationTest` (benötigt ≥ 6.800 MB freier RAM)

| Test | Methode | Status |
|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol770()` | **BESTANDEN** |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV770Adapter()` | **BESTANDEN** |
| Test B – Login | `loginWithProtocol770Succeeds()` | **BESTANDEN** |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect770()` | **BESTANDEN** |
| Test D – Bewegung | `movementAcceptedByServer770()` | **BESTANDEN** |

### Unterstützte Funktionen V770 (nachgewiesen, 2026-12-06)

| Feature | Status | Nachweis |
|---|---|---|
| Status-Ping | Funktioniert | Test A1 |
| Versionserkennung (ServerVersionDetector) | Funktioniert | Test A2 |
| Login und Configuration-Phase | Funktioniert | Test B, C |
| PLAY-Zustand (Weltbeitritt) | Funktioniert | Test B, C, D |
| Keep-Alive (Heartbeat) | Funktioniert | Test C (implicit: timeInPlay 20 s) |
| Teleportannahme (Spawn) | Funktioniert | Test C (`teleportsAccepted >= 1`) |
| Spielerbewegung (serverbound) | Funktioniert | Test D (keine Korrekturen) |
| Tick-Heartbeat | Funktioniert | Test C (`ticksSent >= 300`) |
| Kontrollierter Disconnect | Funktioniert | Test C |
| `add_entity` (altes Format: Shorts statt LpVec3) | Funktioniert | Test C (kein ProtocolException) |
| `set_entity_motion` (altes Format: Shorts) | Funktioniert | Test C (kein ProtocolException) |
| BlockState-Übersetzung (770→777) | Implementiert | BlockStateTranslatorTest 11/11 |
| Chunk-Dekodierung (Trailing-Bytes übersprungen) | Funktioniert | Test B, C (kein ProtocolException) |

### Implementierte Protokollunterschiede V770 (1.21.5)

V770 (1.21.5) verwendet 236 Pakete (V771: 244). 8 Pakete wurden erst in V771 eingeführt.
V770 sendet nach 24 Sektionen kompakte Metadaten-Bytes (alle null, kein Datenverlust beim Überspringen).
Alle anderen Unterschiede identisch mit V771/V772 (3-Shorts-Entity-Format, 15-Bit-GlobalPalette, kein FluidCount).

---

## MVS-Integrationstests V771 (MvsV771IntegrationTest, 5/5 bestanden, 2026-12-05)

Testklasse: `MvsV771IntegrationTest` (Tag: `integration`, Port 25572)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol771()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV771Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol771Succeeds()` | BESTANDEN | ca. 10 s |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect771()` | BESTANDEN | ca. 20 s |
| Test D – Bewegung | `movementAcceptedByServer771()` | BESTANDEN | ca. 5 s |

Aktivierung: `./gradlew test -PintegrationTest`

### Unterstützte Funktionen V771 (nachgewiesen)

| Feature | Status | Nachweis |
|---|---|---|
| Status-Ping | Funktioniert | Test A1 |
| Versionserkennung (ServerVersionDetector) | Funktioniert | Test A2 |
| Login und Configuration-Phase | Funktioniert | Test B, C |
| PLAY-Zustand (Weltbeitritt) | Funktioniert | Test B, C, D |
| Keep-Alive (Heartbeat) | Funktioniert | Test C (implicit: timeInPlay 20 s) |
| Teleportannahme (Spawn) | Funktioniert | Test C (`teleportsAccepted >= 1`) |
| Spielerbewegung (serverbound) | Funktioniert | Test D (keine Korrekturen) |
| Tick-Heartbeat | Funktioniert | Test C (`ticksSent >= 300`) |
| Kontrollierter Disconnect | Funktioniert | Test C |
| `add_entity` (altes Format: Shorts statt LpVec3) | Funktioniert | Test C (kein ProtocolException) |
| `set_entity_motion` (altes Format: Shorts) | Funktioniert | Test C (kein ProtocolException) |

### Nicht getestete Funktionen V771

| Feature | Status |
|---|---|
| BlockState-Übersetzung gegen Vanilla | Nicht getestet |
| Lichtdaten-Strukturverarbeitung | Nicht getestet (Trailing-Bytes toleriert) |
| Blockabbau und Platzierung | Nicht getestet |
| Inventar und Crafting | Nicht getestet |
| Entity-Erkennung und Kampf | Nicht getestet |
| Chunkwechsel und Weltnavigation | Nicht getestet |

---

## MVS-Integrationstests V772 (MvsV772IntegrationTest, 5/5 bestanden, 2026-12-05)

Testklasse: `MvsV772IntegrationTest` (Tag: `integration`, Port 25571)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol772()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV772Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol772Succeeds()` | BESTANDEN | ca. 10 s |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect772()` | BESTANDEN | ca. 20 s |
| Test D – Bewegung | `movementAcceptedByServer772()` | BESTANDEN | ca. 5 s |

Aktivierung: `./gradlew test -PintegrationTest`

### Unterstützte Funktionen V772 (nachgewiesen)

| Feature | Status | Nachweis |
|---|---|---|
| Status-Ping | Funktioniert | Test A1 |
| Versionserkennung (ServerVersionDetector) | Funktioniert | Test A2 |
| Login und Configuration-Phase | Funktioniert | Test B, C |
| PLAY-Zustand (Weltbeitritt) | Funktioniert | Test B, C, D |
| Keep-Alive (Heartbeat) | Funktioniert | Test C (implicit: timeInPlay 20 s) |
| Teleportannahme (Spawn) | Funktioniert | Test C (`teleportsAccepted >= 1`) |
| Spielerbewegung (serverbound) | Funktioniert | Test D (keine Korrekturen) |
| Tick-Heartbeat | Funktioniert | Test C (`ticksSent >= 300`) |
| Kontrollierter Disconnect | Funktioniert | Test C |
| `add_entity` (altes Format: Shorts statt LpVec3) | Funktioniert | Test C (kein ProtocolException) |
| `set_entity_motion` (altes Format: Shorts) | Funktioniert | Test C (kein ProtocolException) |

### Implementierte Protokollunterschiede V772 (1.21.7–1.21.8)

V772-Server senden `add_entity` und `set_entity_motion` mit Geschwindigkeit als 3 Shorts
(je 1/8000 m/Tick), während V773+ eine komprimierte LpVec3-Darstellung verwenden.
`EntityPacketDecoder` wählt das Format via `protocol < 773`.

---

## MVS-Integrationstests V773 (MvsV773IntegrationTest, 5/5 bestanden, 2026-12-05)

Testklasse: `MvsV773IntegrationTest` (Tag: `integration`, Port 25569)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol773()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV773Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol773Succeeds()` | BESTANDEN | ca. 10 s |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect773()` | BESTANDEN | ca. 20 s |
| Test D – Bewegung | `movementAcceptedByServer773()` | BESTANDEN | ca. 5 s |

### V773 Kompatibilitätstests 1.21.9 (MvsV773v1219IntegrationTest, 3/3 bestanden, 2026-12-05)

Testklasse: `MvsV773v1219IntegrationTest` (Tag: `integration`, Port 25570)

| Test | Methode | Ergebnis |
|---|---|---|
| Status-Ping 1.21.9 | `statusQueryDetectsProtocol773on1219()` | BESTANDEN |
| Versionsdetektor 1.21.9 | `serverVersionDetectorReturnsV773AdapterFor1219()` | BESTANDEN |
| Login 1.21.9 | `loginAndPlayWith1219Succeeds()` | BESTANDEN |

---

## MVS-Integrationstests V774 (MvsV774IntegrationTest, 5/5 bestanden, 2026-12-05)

Testklasse: `MvsV774IntegrationTest` (Tag: `integration`, Port 25568)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol774()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV774Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol774Succeeds()` | BESTANDEN | ca. 10 s |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect774()` | BESTANDEN | ca. 20 s |
| Test D – Bewegung | `movementAcceptedByServer774()` | BESTANDEN | ca. 5 s |

Aktivierung: `./gradlew test -PintegrationTest`

### Unterstützte Funktionen V774 (nachgewiesen)

| Feature | Status | Nachweis |
|---|---|---|
| Status-Ping | Funktioniert | Test A1 |
| Versionserkennung (ServerVersionDetector) | Funktioniert | Test A2 |
| Login und Configuration-Phase | Funktioniert | Test B, C |
| PLAY-Zustand (Weltbeitritt) | Funktioniert | Test B, C, D |
| Keep-Alive (Heartbeat) | Funktioniert | Test C (implicit: timeInPlay 20 s) |
| Teleportannahme (Spawn) | Funktioniert | Test C (`teleportsAccepted >= 1`) |
| Spielerbewegung (serverbound) | Funktioniert | Test D (keine Korrekturen) |
| Tick-Heartbeat | Funktioniert | Test C (`ticksSent >= 300`) |
| Kontrollierter Disconnect | Funktioniert | Test C |
| `set_time` (altes Format) | Funktioniert | Test C (kein ProtocolException) |

---

## MVS-Integrationstests (MvsV776IntegrationTest, 5/5 bestanden, 2026-12-05)

Testklasse: `MvsV776IntegrationTest` (Tag: `integration`, Port 25566)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol776()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV776Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol776Succeeds()` | BESTANDEN | ca. 10 s |
| Test C – Stabile Session | `stableSessionAndControlledDisconnect776()` | BESTANDEN | ca. 20 s |
| Test D – Bewegung | `movementAcceptedByServer776()` | BESTANDEN | ca. 5 s |

Aktivierung: `./gradlew test -PintegrationTest`

### Test A1 – Status-Ping

Verifies that a vanilla Minecraft 26.2 server on port 25566 announces protocol 776 and
that `AdapterRegistry.isSupported(776)` returns true.

```java
StatusQuery.Result r = StatusQuery.query(conn, "127.0.0.1", PORT);
assertEquals(776, r.status().protocol());
assertEquals("26.2", r.status().versionName());
assertTrue(AdapterRegistry.isSupported(776));
```

### Test A2 – ServerVersionDetector

Verifies that `ServerVersionDetector.detect()` returns a supported result with adapter `V776`.

```java
ServerVersionDetector.DetectionResult det = ServerVersionDetector.detect(conn, host, port);
assertTrue(det.supported());
assertEquals(ProtocolVersion.V776, det.adapter().get().version());
assertEquals(776, det.protocol());
```

### Test B – Login

Verbindet zum 26.2-Server mit `ProtocolAdapterV776.packetRegistry()` und
`ClientSession.run(776)`. Prüft:
- Kein Fehler (kein `Connection reset`, kein `ProtocolException`)
- Der PLAY-Zustand wird erreicht

Sessionparameter: `playDuration = 10 s`, `acceptKnownPacks = false` (Registrydaten als NBT).

### Test C – Stabile Session und kontrollierter Disconnect

20-sekündige Verbindung in PLAY-Zustand. Prüft:
- `reachedPlay()` und kein Server-Kick
- `timeInPlay >= 18 s`
- `teleportsAccepted >= 1` (Spawn-Teleport akzeptiert)
- `ticksSent >= 300` (Tick-Heartbeat funktioniert)

### Test D – Bewegungsannahme

Verbindet, wartet auf Bewegungsbereitschaft, führt zwei Bewegungen aus:
- `move(-2, 0, 0)` (seitlich)
- `move(0, 0, 1.5)` (vorwärts)

Prüft: `correctedByServer() == false` (Server akzeptiert Positionen ohne Korrektur),
`corrections() == 0`.

---

## Einheitstests (AdapterRegistry)

Testklasse: `AdapterRegistryTest` (Tag: kein, läuft immer)

| Test | Ergebnis |
|---|---|
| `v771IsSupported` | BESTANDEN |
| `v771AdapterHasCorrectVersion` | BESTANDEN |
| `v771PacketRegistryHas244Packets` | BESTANDEN |
| `v772IsSupported` | BESTANDEN |
| `v772AdapterHasCorrectVersion` | BESTANDEN |
| `v772PacketRegistryHas244Packets` | BESTANDEN |
| `v773IsSupported` | BESTANDEN |
| `v773AdapterHasCorrectVersion` | BESTANDEN |
| `v773PacketRegistryHas251Packets` | BESTANDEN |
| `v774IsSupported` | BESTANDEN |
| `v774AdapterHasCorrectVersion` | BESTANDEN |
| `v774PacketRegistryHas251Packets` | BESTANDEN |
| `v775IsSupported` | BESTANDEN |
| `v775AdapterHasCorrectVersion` | BESTANDEN |
| `v775PacketRegistryHas256Packets` | BESTANDEN |
| `v776IsSupported` | BESTANDEN |
| `v776AdapterHasCorrectVersion` | BESTANDEN |
| `v776PacketRegistryHas256Packets` | BESTANDEN |
| `v776AndV777RegistriesAreDifferent` | BESTANDEN |
| `v777IsSupported` | BESTANDEN |
| `v777PacketRegistryMatchesGet` | BESTANDEN |
| `allContainsV771ToV777` | BESTANDEN |
| `forProtocolV777ReturnsAdapter` | BESTANDEN |
| `forProtocolUnknownReturnsEmpty` | BESTANDEN |
| `forProtocolOrThrowV777Works` | BESTANDEN |
| `forProtocolOrThrowUnknownThrows` | BESTANDEN |
| `unknownProtocolNotSupported` | BESTANDEN |

---

## Regressionstest (M18.1, 2026-12-05)

Nach der MVS-Implementierung wurde der vollständige M1–M18-Regressionstest gegen
den lokalen 26.3-Server ausgeführt (Ergebnis: docs/74).

V777 (LocalServerIntegrationTest): 3/3 BESTANDEN (2026-12-05 08:29–08:30).

---

## M18 Teil B+C Regression (2026-12-06) – BlockState-Übersetzungsschicht

Nach Einführung der BlockState-Übersetzungsschicht (V770–V776 → V777) werden alle V771–V777
Integrationstests erneut ausgeführt, um Regressionssicherheit nachzuweisen.

### V771–V776 Vollregression (2026-12-06 00:02–00:05) – 30/30 BESTANDEN

| Test-Klasse | Server | Tests | Status |
|---|---|---|---|
| `MvsV771IntegrationTest` | port 25572 (1.21.6) | 5 | **5/5 BESTANDEN** |
| `MvsV772IntegrationTest` | port 25571 (1.21.8) | 5 | **5/5 BESTANDEN** |
| `MvsV773IntegrationTest` | port 25569 (1.21.10) | 5 | **5/5 BESTANDEN** |
| `MvsV773v1219IntegrationTest` | port 25570 (1.21.9) | 3 | **3 ÜBERSPRUNGEN** (Server nicht aktiv) |
| `MvsV774IntegrationTest` | port 25568 (1.21.11) | 5 | **5/5 BESTANDEN** |
| `MvsV775IntegrationTest` | port 25567 (26.1.2) | 5 | **5/5 BESTANDEN** |
| `MvsV776IntegrationTest` | port 25566 (26.2) | 5 | **5/5 BESTANDEN** |

**Ergebnis:** 30/30 bestanden, 3 übersprungen (kein 1.21.9-Server), 0 Fehlschläge.
BUILD SUCCESSFUL in 3m 17s. BlockState-Übersetzungsschicht verursacht keine Regression.

### V770 Integration (port 25573, 5/5 BESTANDEN, 2026-12-06)
Server: `server/server-1.21.5/` (1.21.5, Normal-Welt, Port 25573)
Tests: MvsV770IntegrationTest – 5/5 bestanden. BUILD SUCCESSFUL in 36s.
**Bugfix:** V770 (1.21.5) sendet Trailing-Bytes nach den 24 Sektionen (kompakte Metadaten, alle 0x00).
`ChunkDecoder.hasCompactSectionTrailer = (protocol == 770)` → Bytes werden übersprungen.

### V777 Regression (port 25565, 3/3 BESTANDEN, 2026-12-06)
Server: `server/` (26.3, Port 25565)
Tests: LocalServerIntegrationTest – 3/3 bestanden. BUILD SUCCESSFUL in 1m 18s.
Keine Regressionen durch ChunkDecoder-Fix oder BlockState-Übersetzungsschicht.

---

## Unterstützte Funktionen V776 (nachgewiesen)

| Feature | Status | Nachweis |
|---|---|---|
| Status-Ping | Funktioniert | Test A1 |
| Versionserkennung (ServerVersionDetector) | Funktioniert | Test A2 |
| Login und Configuration-Phase | Funktioniert | Test B, C |
| PLAY-Zustand (Weltbeitritt) | Funktioniert | Test B, C, D |
| Keep-Alive (Heartbeat) | Funktioniert | Test C (implicit: timeInPlay 20 s) |
| Teleportannahme (Spawn) | Funktioniert | Test C (`teleportsAccepted >= 1`) |
| Spielerbewegung (serverbound) | Funktioniert | Test D (keine Korrekturen) |
| Tick-Heartbeat | Funktioniert | Test C (`ticksSent >= 300`) |
| Kontrollierter Disconnect | Funktioniert | Test C |

## Nicht unterstützte / nicht getestete Funktionen V776

| Feature | Status | Grund |
|---|---|---|
| Chunk-Darstellung | Deaktiviert (Skipped) | Lichtdatenformat geändert |
| Lichtaktualisierungen | Deaktiviert (Skipped) | Format geändert |
| Entity-Positionsverfolgung (pos/pos_rot) | Deaktiviert (Skipped) | VecDelta-Format geändert |
| Entity-Rotationsbewegung (rot) | Deaktiviert (Skipped) | Feldreihenfolge geändert |
| Entity-Positionssynchronisation | Deaktiviert (Skipped) | PositionPath-Format geändert |
| Inventar (GUI, Hotbar, Craft) | Nicht getestet | Testklasse fehlt |
| Blockinteraktion | Nicht getestet | Testklasse fehlt |
| Kampf | Nicht getestet | Testklasse fehlt |
| Reconnect nach Trennung | Nicht getestet | Testklasse fehlt |

---

## Testabdeckung

| Ebene | Klasse/Datei | Tests |
|---|---|---|
| Einheit | `AdapterRegistryTest` | 30 (inkl. V770) |
| Einheit | `BlockStateTranslatorTest` | 11 |
| Einheit | `ProtocolVersionTest` | (Phase 1) |
| Einheit | `PacketCodecTest` (loginFinished V774/V775) | 4 |
| Integration V770 | `MvsV770IntegrationTest` | 5 (ausstehend) |
| Integration V771 | `MvsV771IntegrationTest` | 5 |
| Integration V772 | `MvsV772IntegrationTest` | 5 |
| Integration V773 (1.21.10) | `MvsV773IntegrationTest` | 5 |
| Integration V773 (1.21.9) | `MvsV773v1219IntegrationTest` | 3 |
| Integration V774 | `MvsV774IntegrationTest` | 5 |
| Integration V775 | `MvsV775IntegrationTest` | 5 |
| Integration V776 | `MvsV776IntegrationTest` | 5 |
| Integration V777 | `LocalServerIntegrationTest` (26.3) | 3 (Vollregression) |

---

## Bugfixes BlockState-Übersetzungsschicht (2026-12-05)

Beim ersten vollständigen Testlauf (669 Tests, 4 Fehlschläge) wurden zwei Fehler entdeckt und behoben:

### Bug 1: `BlockStateTranslator.translate(null, x) = 0` statt `x`
- **Betroffen:** `BlockStateTranslatorTest.translateWithNullReturnsOriginal()`, `WorldStateTest` (3 Tests)
- **Ursache:** `if (translation == null) return 0` – bei Protokoll 777 (null-Tabelle) wurden ALLE Block-Updates auf Luft (ID 0) gesetzt
- **Fix:** `if (translation == null) return stateId` – keine Tabelle = unverändert durchleiten

### Bug 2: `ControllerLongRunTest` blockierte Unit-Test-Suite (30 Minuten)
- **Betroffen:** Alle Testläufe nach ControllerInventorySafetyTest
- **Ursache:** Test läuft 30 echte Minuten, kein Tag, wurde immer ausgeführt
- **Fix:** `@Tag("longrun")` an `ControllerLongRunTest` + `excludeTags("longrun")` in `build.gradle.kts`

### Hinweis: Korrupter Gradle-Test-Cache
- Beim OOM-Absturz des ersten langen Test-Runs (b3vz5pnm4) wurde der Gradle-Test-Cache beschädigt
- Folgeläufe schlugen sofort mit `java.io.EOFException` beim Lesen der Cache-Datei fehl
- **Lösung:** `./gradlew cleanTest test` löscht den Cache vor dem Lauf
