# docs/70 – M17: Technischer Zwischenbericht (Phase 2)

## Datum

2026-11-28

## Zusammenfassung

M17 Phase 2 vervollständigt die Controller-Integration: 5 kritische Bugs aus Phase 1 sind behoben,
der Inventarbildschirm ist mit Controller navigierbar (Dpad + Bestätigen), die Kamerabewegung ist
framerate-unabhängig, und alle automatisierten Tests (523) sind grün.

Ein Merge nach `main` steht weiterhin unter Vorbehalt der noch ausstehenden manuellen
Echthardware-Abnahme (docs/69 §5).

## Behobene Bugs aus Phase 1

| Bug | Datei | Beschreibung |
|---|---|---|
| axisCache-Offset-Kollision | `Input4jInputSource.java` | Rechter Stick wurde bei Index 2 gespeichert, dann von LT (AXIS_LT=2) überschrieben. Fix: Offset auf `AXIS_RIGHT_X` (3) geändert. |
| hotbarSteps Halte-Scroll | `InputManager.java` | RB gehalten scrollte jeden Frame 1 Schritt. Fix: `stepsForAction()` trennt Mausrad (presses=ceil(value)) von Controller (presses direkt). |
| `applyDeadzone1D` Umbenennung | `Input4jInputSource.java` | Irreführender Name (war No-Op). Umbenannt zu `toDouble()`. |
| Kamera nicht framerate-unabhängig | `Input4jInputSource.java`, `MerlinApp.java` | Kamerageschwindigkeit war fest pro Frame. Fix: `frameScale = deltaSeconds`, Delta-Zeit in `MerlinApp.loop()` berechnet und per `configureFrame()` übergeben. |
| GUI-Aktionen bei Inventar offen | `MerlinApp.java` | `controllerGuiActions()` feuerte auch wenn `uiOwnsInput=false`. Fix: Guard-Parameter `uiOwnsInput` hinzugefügt. |

## Neue Funktionen

| Funktion | Datei | Beschreibung |
|---|---|---|
| Inventar Controller-Cursor | `InventoryScreen.java` | Gelber Rahmen zeigt aktiven Platz; Dpad navigiert mit Dot-Produkt; A bestätigt Klick. |
| `resetControllerCursor()` | `InventoryScreen.java` | Cursor zurücksetzen beim Schließen; aufgerufen in `GameScene` (Taste + Server). |
| `ControllerManager.diagnosticDump()` | `ControllerManager.java` | Liefert Rohwerte aller Achsen und aktiven Buttons für Diagnose. |
| Delta-Zeit für Kamera | `MerlinApp.java` | `prevFrameNanos` Feld; `configureFrame(deltaSeconds)` je Frame; Kamera skaliert mit `frameScale * 60`. |

## Testergebnis (automatisiert)

```
BUILD SUCCESSFUL
516 (Phase 1) + 4 (ControllerBindingsTest neu) + 3 (ControllerSimulationTest) = 523 Tests (alle PASSED)
compileJava: OK
compileRenderJava: OK
compileTestJava: OK
```

### Neue Tests

| Test | Klasse | Prüft |
|---|---|---|
| `axisCacheRightStickNotOverwrittenByTrigger` | ControllerBindingsTest | LOOK_HORIZONTAL kommt von AXIS_RIGHT_X (3), nicht LT (2) |
| `hotbarStepsControllerButtonHeldDoesNotScrollEveryFrame` | ControllerBindingsTest | RB gehalten → nur 1 Schritt, Folgeframes 0 |
| `deadzoneDoesNotLeakBelowThreshold` | ControllerBindingsTest | Virtueller Button inaktiv → Aktion inaktiv |
| `simultaneousKeyboardAndControllerDoNotMultiplyPresses` | ControllerBindingsTest | A einmal drücken → presses=1, nicht 2 |
| `fullGameplaySequenceWithController` | ControllerSimulationTest | 13-Schritt-Spielablauf (Bewegung, Kamera, Springen, Hotbar, Inventar, Pause) |
| `controllerDisconnectDuringInventoryResetsState` | ControllerSimulationTest | Trennung setzt alle Aktionen zurück |
| `movementDoesNotFireInMenuScope` | ControllerSimulationTest | Spielweltaktionen im MENU-Bereich inaktiv |

## Simulierter Controller-Spielablauf (ControllerSimulationTest)

| Schritt | Aktion | Ergebnis |
|---|---|---|
| 1 | Leerlauf | Keine Aktion aktiv |
| 2 | VBTN_STICK_L_FWD | MOVE_FORWARD aktiv |
| 3 | VBTN_STICK_L_BACK | MOVE_BACKWARD aktiv |
| 4 | AXIS_RIGHT_X = 0,9 | LOOK_HORIZONTAL > 0 |
| 5 | AXIS_RIGHT_X = 0 | LOOK_HORIZONTAL = 0 |
| 6 | BTN_A drücken | JUMP: 1 Press; loslassen: down=false |
| 7 | BTN_B drücken | SNEAK aktiv |
| 8 | VBTN_RT | ATTACK aktiv |
| 9 | VBTN_LT | USE aktiv |
| 10 | BTN_RB einmal | hotbarSteps = −1 |
| 11 | BTN_LB einmal | hotbarSteps = +1 |
| 12 | BTN_Y | INVENTORY: 1 Press |
| 13 | BTN_START | PAUSE: 1 Press |

## Einschränkungen / Nächste Phasen

| Einschränkung | Geplante Phase |
|---|---|
| On-Screen-Tastatur | M17-Phase C |
| Controller-Vibrationsauslöser | M17-Phase D |
| Manueller Hardwaretest | Ausstehend (muss vor Merge erfolgen) |

## Merge-Freigabe

**NICHT FREIGEGEBEN** – warte auf manuellen Echthardware-Controller-Test (docs/69 §5).

Beim Bestehen: `git merge m17-controller-input4j` nach `main` mit normalem Commit-Prozess.

---

*Technischer Zwischenbericht gemäß M17-Spezifikation Phase 2 (nach vollständigem simuliertem Controller-Spielablauf).*
*Automatisierte Tests mit synthetischen Eingaben – kein physischer Controller wurde verwendet.*
