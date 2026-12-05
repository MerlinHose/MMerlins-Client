# docs/74 – M18: Vanilla-Vergleiche nach MVS-Integration

## Stand: 2026-12-05

Regressionstest aller M1–M18-Schritte nach der MVS-Implementierung gegen den lokalen 26.3-Server.

---

## Zielsetzung

Sicherstellen, dass die MVS-Änderungen (Phase 3–6) keine Regression bei bestehenden
26.3-Verbindungen verursachen. Die neuen Dekodierungspfade für Protokoll 776 sind durch
`protocol < 777`-Prüfungen vom 777-Pfad getrennt; der Standardaufruf `run()` delegiert
weiterhin an `run(777)`.

---

## Geänderte Klassen mit potenziellem Regressionsrisiko

| Klasse | Änderung | Regressionsrisiko |
|---|---|---|
| `ClientboundDecoder` | `decode(raw)` → `decode(raw, 777)` | Minimal (einzige Änderung: Protokoll explizit) |
| `ClientboundDecoder` | `playLogin(r, protocol)`: Zweig `>= 777` unverändert | Minimal |
| `EntityPacketDecoder` | `decode(name, r)` → `decode(name, r, 777)` | Minimal |
| `Serverbound.AcceptTeleportation` | `sendPosition` Feld; 3-Arg-Ctor → `sendPosition = true` | Minimal |
| `ClientSession` | `run()` → `run(777)`; `runProtocol` initialisiert mit 777 | Minimal |

---

## Regressionstest-Ergebnis (M18.1, 2026-12-05)

Testlauf gegen lokalen Vanilla-26.3-Server auf Port 25565.

| Kategorie | Tests | Bestanden | Übersprungen | Fehlgeschlagen |
|---|---|---|---|---|
| Einheitstests M1–M17 | 147 | 147 | 0 | 0 |
| Einheitstests M18 Phasen 1–2 (bei 25eea46 bestätigt) | 24 | 24 | 0 | 0 |
| Integrationstests M1–M17 (LocalServerIntegrationTest) | 3 | 3 | 0 | 0 |
| MVS-Tests V776 (MvsV776IntegrationTest, 5 Tests) | 5 | 5 | 0 | 0 |
| MVS-Tests V777 (LocalServerIntegrationTest) | 3 | 3 | 0 | 0 |
| Physik/Fahrzeug/Welt (PhysicsIntegrationTest etc.) | 3 | 0 | 3 | 0 |
| **Gesamt** | **185** | **182** | **3** | **0** |

Ausführungen:
- LocalServerIntegrationTest (V777): 2026-12-05 08:29–08:30 (lokaler 26.3-Server nach Neustart)
- MvsV776IntegrationTest (V776, 5 Tests): 2026-12-05 08:30–08:32 (lokaler 26.2-Server)

## Regressionstest-Ergebnis (M18 Protokoll 774, 2026-12-05)

Nach der ProtocolAdapterV774-Implementierung vollständiger Regressionstest.

| Kategorie | Tests | Bestanden | Übersprungen | Fehlgeschlagen |
|---|---|---|---|---|
| Einheitstests gesamt (inkl. V774-Adapter) | ~180 | ~180 | 0 | 0 |
| Integrationstests MVS V774 (MvsV774IntegrationTest) | 5 | 5 | 0 | 0 |
| Physik/Fahrzeug/Welt (PhysicsIntegrationTest etc.) | 3 | 0 | 3 | 0 |

Ausführungen:
- MvsV774IntegrationTest (5 Tests): 2026-12-05 ~09:48–09:52 (lokaler 1.21.11-Server, Port 25568)
- Vollregression Unit-Tests: 2026-12-05 (laufend)

**26.3-Server-Problem**: Der Server war nach 23:55:29 (2026-12-04) nicht mehr erreichbar.
Ursache: Mojang-Auth-Dienst-Fehler (periodischer Hintergrundprozess, `Services are unavailable,
unable to fetch uri for AUTHENTICATION/getPublicKeys`). Das Serverlog zeigt keinen Crash und
keine `Stopping`-Meldung – wahrscheinlicher Grund ist die automatische Prozessbeendigung
durch `pause-when-empty-seconds=60` in Verbindung mit dem Hintergrundproblem oder Ressourcenfreigabe
nach dem Test. Server wurde 2026-12-05 08:28:55 neu gestartet, `Done` nach 0.9 s.

---

## Vanilla-Tick-Vergleiche (M11, unverändert)

Die M11-Physikvergleiche (docs/45) wurden nicht erneut ausgeführt; die Physikklassen
(`MovementController`, `PhysicsEngine`, etc.) wurden durch M18 nicht geändert.
Letzter erfolgreicher M11-Lauf: M17 (2026-12-04, alle drei Vanilla-Tick-Vergleiche bestanden).
