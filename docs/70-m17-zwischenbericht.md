# docs/70 – M17: Technischer Zwischenbericht (Phase 3)

## Datum

2026-11-28

## Zusammenfassung

M17 Phase 3 vervollständigt Inventar-Vollsteuerung, On-Screen-Tastatur und Kontext-Hints.
Phase 1 (Grundintegration), Phase 2 (Bugfixes und Dpad-Navigation) sowie Phase 3 (GUI-Aktionen,
Tastatur, Hints) sind abgeschlossen. 537 automatisierte Tests (synthetisch) sind grün.

Ein Merge nach `main` steht weiterhin unter Vorbehalt der noch ausstehenden manuellen
Echthardware-Abnahme (docs/69 §5).

## Phase 1 – Grundintegration (Phase-1-Commit)

| Funktion | Beschreibung |
|---|---|
| `ControllerManager` | XInput-Gerät über input4j 1.4.0 (FFM, kein JNI) |
| `Input4jInputSource` | Achsen, Buttons, virtuelle Buttons; Deadzones radial/1D |
| `ControllerBindings` | Standardbelegung Xbox-Konvention; serialisierbar |
| Einstellungen | 9 Controller-Settings (enabled, sensitivity, deadzone, invertY, …) |
| `SettingsManager` | Migration 2→3 für Controller-Einstellungen |

## Phase 2 – Bugfixes und Dpad-Navigation (Phase-2-Commit)

| Bug / Funktion | Datei | Beschreibung |
|---|---|---|
| axisCache-Offset-Kollision | `Input4jInputSource` | Rechter Stick bei Index 3, nicht 2 |
| hotbarSteps Halte-Scroll | `InputManager` | Controller-Presses direkt, kein Hold-Scroll |
| Kamera framerate-unabhängig | `Input4jInputSource`, `MerlinApp` | `frameScale = deltaSeconds` |
| GUI-Guard | `MerlinApp` | `controllerGuiActions()` nur wenn `uiOwnsInput` |
| Inventar Controller-Cursor | `InventoryScreen` | Dpad-Navigation, gelber Rahmen, A=Klick |
| `resetControllerCursor()` | `InventoryScreen` | Cursor-Reset beim Schließen |
| `diagnosticDump()` | `ControllerManager` | Diagnose-Rohwerte für Hardware-Abnahme |

## Phase 3 – Inventar-Vollsteuerung, Tastatur, Hints (dieser Commit)

### Neue GameActions

| Aktion | Kontext | Standard | Funktion |
|---|---|---|---|
| `GUI_QUICK_MOVE` | `Context.GUI` | BTN_X | Shift-Klick im Inventar |
| `GUI_SPLIT` | `Context.GUI` | BTN_Y | Rechtsklick / Stack teilen |
| `GUI_KEYBOARD` | `Context.GUI` | BTN_BACK | On-Screen-Tastatur öffnen |

### Inventar-Vollsteuerung

- **X**: Schnellverschieben (Shift-Klick) auf fokussiertem Platz
- **Y**: Stack teilen (Rechtsklick) auf fokussiertem Platz
- **B**: Inventar schließen (GUI_BACK)
- **Q/X**: Gegenstand fallen lassen via `keyAt(slot)` (slot-basiert, nicht mausbasiert)
- **Kontext-Isolation**: INVENTORY (BTN_Y, Context.GAME) feuert nur in WORLD;
  GUI_SPLIT (BTN_Y, Context.GUI) feuert nur in WORLD_SCREEN – kein Doppelfeuern
- **Neue Methode** `InventoryScreen.keyAt(session, slot, key, control)`: sendet
  Throw/Swap direkt mit Platz-ID, ohne Mausposition

### frameScale-Cap

`Input4jInputSource.configureFrame()` kappt delta auf 100 ms:
`frameScale = Math.min(deltaSeconds, 0.1)` – verhindert Kamerasprung nach langer Pause.

### On-Screen-Tastatur (`ControllerKeyboard`)

- QWERTY-Layout (5 Zeilen), Shift-Modus für Großbuchstaben/Symbole
- Öffnen: SELECT + fokussiertes Textfeld; Schließen: B oder ✓/✗
- Sperrt normale GUI-Aktionen während aktiv
- Rendert als GL-Overlay via HudRenderer + TextPanel

### Eingabehinweise (`ControllerHints`)

- 26px Hinweisstreifen am unteren Bildschirmrand
- Kontext WORLD / INVENTORY / MENU / KEYBOARD
- Stickdrift-Guard: Moduswechsel nur bei echter Taste, nicht Achsen-Drift

## Simulierter Controller-Spielablauf (20 Schritte)

| Schritt | Aktion | Ergebnis |
|---|---|---|
| 1 | Leerlauf | Keine Aktion aktiv |
| 2 | VBTN_STICK_L_FWD | MOVE_FORWARD aktiv |
| 3 | VBTN_STICK_L_BACK | MOVE_BACKWARD aktiv |
| 4 | AXIS_RIGHT_X = 0,9 | LOOK_HORIZONTAL > 0 |
| 5 | AXIS_RIGHT_X = 0 | LOOK_HORIZONTAL = 0 |
| 6 | BTN_A drücken | JUMP: 1 Press |
| 7 | BTN_B drücken | SNEAK aktiv |
| 8 | VBTN_RT | ATTACK aktiv |
| 9 | VBTN_LT | USE aktiv |
| 10 | BTN_RB einmal | hotbarSteps = −1 |
| 11 | BTN_LB einmal | hotbarSteps = +1 |
| 12 | BTN_Y (WORLD) | INVENTORY: 1 Press |
| 13 | BTN_START | PAUSE: 1 Press |
| 14 | BTN_X (WORLD_SCREEN) | GUI_QUICK_MOVE: 1 Press |
| 15 | BTN_Y (WORLD_SCREEN) | GUI_SPLIT: 1 Press; INVENTORY: 0 (Kontext-Isolation) |
| 16 | Diagonal FWD+RIGHT | MOVE_FORWARD und MOVE_RIGHT gleichzeitig |
| 17 | AXIS_RIGHT_X = 1,0 vs 0,5 | Doppelte Auslenkung = doppelter Kamera-Delta |
| 18 | Loslassen in WORLD_SCREEN | DROP_ITEM = 0 (Context.GAME inaktiv) |
| 19 | SELECT-Taste + Textfeld | On-Screen-Tastatur öffnet sich |
| 20 | Trennung (alles zurück) | Alle Aktionen inaktiv |

*Schritte 19 erfordert GL-Kontext und laufenden Screen – in automatisierten Tests nicht
ausführbar (kein Grafikfenster). Synthetisch durch Unit-Tests der Einzelkomponenten belegt.*

## Testergebnis (automatisiert)

```
BUILD SUCCESSFUL
537 Tests (alle PASSED)
compileJava: OK
compileRenderJava: OK
compileTestJava: OK
```

### Neue Tests (Phase 3, +14 gegenüber Phase 2)

| Test | Klasse | Prüft |
|---|---|---|
| `cameraIntegrationIsFrameRateIndependent` | CameraScalingTest | 30/60/120 fps gleiche Gesamtbewegung |
| `cameraIntegrationWithVariableFrameRate` | CameraScalingTest | Variable Frame-Zeiten korrekt summiert |
| `frameScaleCapAt100ms` | CameraScalingTest | >100ms Frame gekappt auf 100ms |
| `sensitivityScalesLinear` | CameraScalingTest | Doppelte Sens = doppelter Delta |
| `guiQuickMoveHasGuiContext` | InventoryControllerTest | GUI_QUICK_MOVE.context == GUI |
| `guiSplitHasGuiContext` | InventoryControllerTest | GUI_SPLIT.context == GUI |
| `inventoryHasGameContext` | InventoryControllerTest | INVENTORY.context == GAME |
| `guiQuickMoveDefaultIsBtnX` | InventoryControllerTest | Standardbelegung BTN_X |
| `guiSplitDefaultIsBtnY` | InventoryControllerTest | Standardbelegung BTN_Y |
| `guiQuickMoveFiresInWorldScreenScope` | InventoryControllerTest | GUI_QUICK_MOVE in WORLD_SCREEN |
| `inventoryDoesNotFireInWorldScreenScope` | InventoryControllerTest | INVENTORY nur in WORLD |
| `inventoryShiftClickViaController` | ControllerSimulationTest | BTN_X→GUI_QUICK_MOVE in WORLD_SCREEN |
| `movementAnalogIntensity` | ControllerSimulationTest | Proportionale Analogwerte |
| `diagonalMovementActivatesBothAxes` | ControllerSimulationTest | Diagonal: beide Achsen aktiv |

## Einschränkungen / Nächste Phasen

| Einschränkung | Geplante Phase |
|---|---|
| Vollständige Menü-Fokus-Verwaltung | M17-Phase 4 |
| Controller-Profile (mehrere Geräte) | M17-Phase 5 |
| Hardware-Diagnose-Anleitung | M17-Phase 6 |
| Erweiterter Simulationstest (20 Schritte mit Server) | M17-Phase 7 |
| Manueller Echthardware-Test | Ausstehend (vor Merge) |

## Manueller Hardwaretest (erforderlich vor Merge)

Zusätzlich zur bisherigen Checkliste (docs/69 §3) sind für Phase 3 zu testen:

- [ ] X-Button im Inventar → Item wird in zweites Inventar verschoben (Shift-Klick)
- [ ] Y-Button im Inventar → Stack wird aufgeteilt (Rechtsklick)
- [ ] B-Button im Inventar → Inventar schließt sich
- [ ] SELECT im Verbindungsbildschirm (Textfeld fokussiert) → On-Screen-Tastatur erscheint
- [ ] Dpad navigiert durch Tastatur-Layout; A tippt Zeichen; ⇧ wechselt Shift-Modus
- [ ] Controller-Hints-Streifen erscheint nach erster Controller-Eingabe
- [ ] Hints verschwinden nicht bei kleiner Stickdrift (unter 0,25)

## Merge-Freigabe

**NICHT FREIGEGEBEN** – warte auf manuellen Echthardware-Controller-Test (docs/69 §5).

Beim Bestehen: `git merge m17-controller-input4j` nach `main` mit normalem Commit-Prozess.

---

*Technischer Zwischenbericht gemäß M17-Spezifikation Phase 3.*
*Automatisierte Tests mit synthetischen Eingaben – kein physischer Controller wurde verwendet.*
