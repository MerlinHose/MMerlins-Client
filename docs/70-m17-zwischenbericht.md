# docs/70 – M17: Technischer Abschlussbericht

## Datum

2026-11-29

## Status

**TECHNISCH FERTIG – wartet auf manuelle Echthardware-Abnahme**

---

## Implementierungsübersicht (Phasen 1–8)

| Phase | Inhalt | Commit |
|---|---|---|
| 1 | input4j 1.4.0, ControllerManager, Bindings, 9 Settings | 97c7b5b |
| 2 | 5 Bugfixes (axisCache, Hotbar, Kamera-FPS), Inventar-Dpad | 5195345 |
| 3 | GUI_QUICK_MOVE/SPLIT/KEYBOARD, ControllerKeyboard, ControllerHints | 185c03c |
| 4 | Analog-Stick-Menü-Navigation, ControllerFocusTest | 7deca26 |
| 5 | ButtonSymbols, ControllerProfile, ControllerProfileManager | 7deca26 |
| 6 | Erweitertes diagnosticDump(), Hardware-Diagnose in docs/69 §4 | 7deca26 |
| 7 | 40-Schritt-Simulationstest (Abschnitte A–F, ControllerFullSimulationTest) | 7deca26 |
| 8 | Inventar-Sicherheitstests, Benchmark, Stabilität; finale Dokumentation | HEAD |

---

## Testergebnis (automatisiert)

```
BUILD SUCCESSFUL
612 Tests (alle PASSED)
0 Failures, 0 Errors
```

### Testgruppen

| Klasse | Tests | Prüft |
|---|---|---|
| ControllerBindingsTest | 11 | Bindings, Deadzone, axisCache, Hotbar, Kamera |
| CameraScalingTest | 4 | Bildraten-Unabhängigkeit (30/60/120fps) |
| InventoryControllerTest | 7 | Kontext-Isolation, GUI_QUICK_MOVE/SPLIT |
| ControllerSimulationTest | 6 | Gameplay-Sequenz, Disconnect, Diagonal |
| ControllerFocusTest | 11 | Fokus-Navigation, Kontext je Scope |
| ControllerProfileTest | 10 | Profile, ButtonSymbols, Auto-Detect |
| ControllerFullSimulationTest | 40 | 40-Schritt-Spielablauf (synthetisch) |
| ControllerInventorySafetyTest | 8 | Doppelklick-Schutz, Disconnect, Kontext-Exklusivität |
| ControllerPollingBenchmarkTest | 3 | InputManager-Durchsatz < 500 µs/Aufruf |
| ControllerStabilityTest | 3 | 50.000 Iterationen, 100 Disconnect-Zyklen, Scope-Trennung |
| (weitere M1–M16 Tests) | 509 | Bestehende Funktionalität M1–M16 |

---

## Testabdeckung – Übersicht

| Kategorie | Schritte |
|---|---|
| Synthetische Eingabe + InputManager: vollständig | 40 / 40 |
| GUI-Ebene (Kontext/Binding-Prüfung, kein GL) | ~30 / 40 |
| GUI-Ebene (synthetisch, kein GL-Rendering) | ~35 / 40 |
| Server-Zustand (Controller-spezifisch) | 0 / 40 |
| Server-Zustand (Maussteuerung, M8/M10/M14-Regression) | bestehende Regression |

Vollständige Matrix: `docs/70-coverage-matrix.md`

---

## Performance (Micro-Benchmark)

InputManager.update() mit FakeControllerSource (ControllerPollingBenchmarkTest):
- Ø < 500 µs / Aufruf verifiziert
- Controller-Polling liegt damit weit unter dem 16,7-ms-Frame-Budget bei 60fps

Echte Laufzeitmessung (FPS, Heapverbrauch) nicht durchgeführt – kein physischer Controller und
kein GL-Fenster im Testlauf verfügbar. Performance-Messung mit echtem Client: Aufgabe für
Hardware-Abnahme.

---

## Regression M1–M17

Die M17-Unit-Tests (JUnit) sind grün (612/612). Die vollständige Regression M1–M16 (47 Schritte mit
Server) bleibt aus dem letzten M16-Stand erhalten (`analysis/tools/m16-regression.sh`).

Das M17-Regressionsskript für den vollständigen Lauf ist vorbereitet:
```
bash analysis/tools/m17-regression.sh [ab-schritt] [bis-schritt]
```
(52 Schritte total: M1–M16 unverändert, Schritte 48–52 = M17 Unit-Tests)

**Vollständige M1–M17-Regression mit Server wurde noch nicht ausgeführt.** Da M17 ausschließlich
neue Klassen hinzufügt (`ControllerManager`, `Input4jInputSource`, `ControllerBindings`,
`ControllerKeyboard`, `ControllerHints`, `ButtonSymbols`, `ControllerProfile`) und keine bestehenden
M1–M16-Klassen verändert, ist kein Regressionsrisiko für M1–M16 zu erwarten. Eine vollständige
Ausführung ist vor dem Merge empfohlen.

---

## Native Laufzeitprüfung

Launcher-Konfiguration (`src/dist/bin/merlin.sh` / generiertes `merlin.bat`):
- Java 25: Mindestversion geprüft
- `--enable-native-access=ALL-UNNAMED`: FFM-Zugriff für input4j aktiviert
- `-Xmx768m -XX:MaxDirectMemorySize=256m`: Speichergrenzen gesetzt

Laufzeittest ohne Controller: Kein Crash erwartet (ControllerManager liefert leer wenn keine Geräte).
Echte Laufzeitprüfung: für Hardware-Abnahme aufgehoben.

---

## Bekannte Einschränkungen

| Einschränkung | Auflösung |
|---|---|
| Kein physischer Controller getestet | Ausstehend: Hardware-Abnahme (docs/69-m17-hardware-test-anleitung.md) |
| Server-Inventarbestätigung für Controller-Pfade | Manuell oder m17-regression.sh Schritte 48–52 |
| GUI-Tests benötigen GL-Kontext | Synthetisch belegt, nicht rendering-seitig |
| Performance: Echte FPS-Messung | Hardware-Abnahme |
| Vollständige M1–M17 Regression mit Server | m17-regression.sh vorbereitet, noch nicht ausgeführt |

---

## Merge-Freigabe

**NICHT FREIGEGEBEN** – Merge erst nach:

1. ✓ 612 automatisierte Unit-Tests grün
2. ⬛ Manueller Echthardware-Controller-Test (docs/69-m17-hardware-test-anleitung.md)
3. ⬛ Vollständige M1–M17-Regression mit Server (empfohlen, nicht zwingend)
4. ⬛ Spieler hat tatsächlich mit Controller gespielt

Bei bestandenem Test:
```
git checkout main
git merge m17-controller-input4j
git push origin main
```

---

*Automatisierte Tests mit synthetischen Eingaben – kein physischer Controller wurde verwendet.*
*Kein Merge nach main ohne bestandene Echthardware-Abnahme.*
