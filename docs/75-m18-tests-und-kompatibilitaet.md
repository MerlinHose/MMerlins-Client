# docs/75 – M18: Tests und Kompatibilität

## Stand: 2026-12-04

---

## MVS-Integrationstests (Phase 6)

Testklasse: `MvsV776IntegrationTest` (Tag: `integration`, Port 25566)

| Test | Methode | Ergebnis | Dauer |
|---|---|---|---|
| Test A1 – Status-Ping | `statusQueryDetectsProtocol776()` | BESTANDEN | < 1 s |
| Test A2 – ServerVersionDetector | `serverVersionDetectorReturnsV776Adapter()` | BESTANDEN | < 1 s |
| Test B – Login | `loginWithProtocol776Succeeds()` | BESTANDEN | ca. 10 s |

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
`ClientSession.run(776)`. Verifies that:
- Kein Fehler auftritt (kein `Connection reset`, kein `ProtocolException`)
- Der PLAY-Zustand erreicht wird

Sessionparameter: `playDuration = 10 s`, `acceptKnownPacks = false` (Registrydaten als NBT).

---

## Einheitstests (AdapterRegistry)

Testklasse: `AdapterRegistryTest` (Tag: kein, läuft immer)

| Test | Ergebnis |
|---|---|
| `isSupported_777_true` | BESTANDEN |
| `isSupported_776_true` | BESTANDEN |
| `isSupported_775_false` | BESTANDEN |
| `forProtocolOrThrow_776_returnsAdapter` | BESTANDEN |
| `forProtocolOrThrow_unknownThrows` | BESTANDEN |

---

## Regressionstest (Phase 7)

Nach der MVS-Implementierung wurde der vollständige M1–M18-Regressionstest gegen
den lokalen 26.3-Server ausgeführt (Ergebnis: docs/74).

---

## Bekannte Einschränkungen für Protokoll 776

| Feature | Status | Grund |
|---|---|---|
| Login, Konfiguration, PLAY-Zustand | Voll funktionsfähig | Paketformat identisch |
| Inventar, Gesundheit, Hunger | Voll funktionsfähig | Paketformat identisch |
| Chunk-Darstellung | Deaktiviert (Skipped) | Lichtdatenformat geändert |
| Lichtaktualisierungen | Deaktiviert (Skipped) | Format geändert |
| Entity-Positionsverfolgung | Deaktiviert (Skipped) | VecDelta-Format geändert |
| Entity-Rotationsbewegung | Deaktiviert (Skipped) | Feldreihenfolge geändert (777: onGround zuerst) |
| Entity-Positionssynchronisation | Deaktiviert (Skipped) | PositionPath-Format geändert |
| Survival-Gameplay (Bewegung, Abbau, Inventar) | Grundfunktionen vorhanden | Bewegungspakete nach Skipped |

---

## Testabdeckung

| Ebene | Klasse/Datei | Tests |
|---|---|---|
| Einheit | `AdapterRegistryTest` | 5 |
| Einheit | `ProtocolVersionTest` | (Phase 1) |
| Integration | `MvsV776IntegrationTest` | 3 |
| Integration | `LocalServerIntegrationTest` (26.3) | Vollregression |
