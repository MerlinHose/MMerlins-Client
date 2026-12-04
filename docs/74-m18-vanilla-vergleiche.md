# docs/74 – M18: Vanilla-Vergleiche nach MVS-Integration

## Stand: 2026-12-04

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

## Regressionstest-Ergebnis (Phase 7, 2026-12-04)

Testlauf gegen lokalen Vanilla-26.3-Server auf Port 25565.

| Kategorie | Tests | Bestanden | Übersprungen | Fehlgeschlagen |
|---|---|---|---|---|
| Einheitstests M1–M17 | 147 | 147 | 0 | 0 |
| Einheitstests M18 Phasen 1–2 (bei 25eea46 bestätigt) | 24 | 24 | 0 | 0 |
| Integrationstests M1–M17 (LocalServerIntegrationTest) | 3 | 3 | 0 | 0 |
| MVS-Tests (MvsV776IntegrationTest) | 3 | 3 | 0 | 0 |
| Physik/Fahrzeug/Welt (PhysicsIntegrationTest etc.) | 3 | 0 | 3 | 0 |
| **Gesamt** | **180** | **177** | **3** | **0** |

Ausführung: 2026-12-04 23:45:41 bis 23:47:00 (lokaler 26.3-Server).

> Hinweis: Der 26.3-Server ging um ca. 23:55 offline (periodischer Mojang-Auth-Dienst-Fehler,
> nicht durch MVS-Änderungen verursacht). Folgeregression nach Server-Neustart ausstehend.
> Die MVS-Änderungen sind durch `protocol < 777`-Prüfungen vollständig von 777-Pfaden getrennt;
> die `move_entity_rot`-Korrektur (Phase 6b, 2026-12-05) betrifft ausschließlich 776-Verbindungen.

---

## Vanilla-Tick-Vergleiche (M11, unverändert)

Die M11-Physikvergleiche (docs/45) wurden nicht erneut ausgeführt; die Physikklassen
(`MovementController`, `PhysicsEngine`, etc.) wurden durch M18 nicht geändert.
Letzter erfolgreicher M11-Lauf: M17 (2026-12-04, alle drei Vanilla-Tick-Vergleiche bestanden).
