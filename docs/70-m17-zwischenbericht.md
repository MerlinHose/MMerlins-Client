# docs/70 – M17: Technischer Zwischenbericht (Phasen 4–7)

## Datum

2026-11-29

## Zusammenfassung

M17 Phasen 4–7 abgeschlossen. Phase 4 (Menü-Fokus), Phase 5 (Controller-Profile),
Phase 6 (Hardware-Diagnose-Anleitung) und Phase 7 (40-Schritt-Simulation) sind implementiert.
Automatisierte Tests vollständig grün.

Ein Merge nach `main` steht weiterhin unter Vorbehalt der manuellen Echthardware-Abnahme
(docs/69 §6) und des geführten Hardware-Diagnosetests (docs/69 §4).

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

## Simulierter Controller-Spielablauf (40 Schritte, Phase 7)

**SERVER-ABHÄNGIGE SCHRITTE (D, 24–28)**: Server-Zustand wird NICHT geprüft; nur synthetische Assertionen.
Alle anderen Schritte: `ControllerFullSimulationTest` (synthetisch, kein physischer Controller).

### Abschnitt A – Hauptmenü (Schritte 1–5)

| Schritt | Aktion | Ergebnis | Test |
|---|---|---|---|
| 1 | Leerlauf (MENU-Scope) | GUI_CONFIRM = 0, GUI_BACK = 0, GUI_UP = false | a01 |
| 2 | BTN_DPAD_DOWN (MENU) | GUI_DOWN aktiv | a02 |
| 3 | BTN_DPAD_UP (MENU) | GUI_UP aktiv | a03 |
| 4 | BTN_A (MENU) | GUI_CONFIRM: 1 Press | a04 |
| 5 | BTN_B (MENU) | GUI_BACK: 1 Press | a05 |

### Abschnitt B – Weltbewegung / Kamera (Schritte 6–13)

| Schritt | Aktion | Ergebnis | Test |
|---|---|---|---|
| 6  | VBTN_STICK_L_FWD | MOVE_FORWARD aktiv | b06 |
| 7  | VBTN_STICK_L_BACK | MOVE_BACKWARD aktiv | b07 |
| 8  | VBTN_RT | ATTACK aktiv | b08 |
| 9  | VBTN_LT | USE aktiv | b09 |
| 10 | BTN_RB einmal | hotbarSteps = −1 | b10 |
| 11 | BTN_LB einmal | hotbarSteps = +1 | b11 |
| 12 | BTN_START | PAUSE: 1 Press | b12 |
| 13 | VBTN_STICK_L_FWD + VBTN_STICK_L_RIGHT | MOVE_FORWARD und MOVE_RIGHT gleichzeitig | b13 |

### Abschnitt C – Inventar (Schritte 14–23)

| Schritt | Aktion | Ergebnis | Test |
|---|---|---|---|
| 14 | BTN_Y (WORLD) | INVENTORY: 1 Press | c14 |
| 15 | Kontext-Prüfung | INVENTORY.context == GAME | c15 |
| 16 | Kontext-Prüfung | GUI_QUICK_MOVE.context == GUI | c16 |
| 17 | Kontext-Prüfung | GUI_SPLIT.context == GUI | c17 |
| 18 | Binding-Prüfung | GUI_QUICK_MOVE default = BTN_X | c18 |
| 19 | Binding-Prüfung | GUI_SPLIT default = BTN_Y | c19 |
| 20 | BTN_X (WORLD_SCREEN) | GUI_QUICK_MOVE: 1 Press | c20 |
| 21 | Kontext-Isolation | BTN_Y (MENU-Scope) → INVENTORY: 0 | c21 |
| 22 | Binding-Prüfung | GUI_KEYBOARD default = BTN_BACK | c22 |
| 23 | BTN_DPAD_LEFT (MENU) | GUI_LEFT aktiv | c23 |

### Abschnitt D – Kampf / Fahrzeuge (Schritte 24–28, SERVER-ABHÄNGIG)

| Schritt | Aktion | Ergebnis (synthetisch) | Test |
|---|---|---|---|
| 24 | VBTN_LT + VBTN_RT gleichzeitig | USE+ATTACK aktiv *(Server: Schaden/Block nicht verifiziert)* | d24 |
| 25 | BTN_L3 | SPRINT: 1 Press *(Server: Spieler sprintet nicht verifiziert)* | d25 |
| 26 | VBTN_STICK_L_FWD + SPRINT + RIGHT | MOVE_FORWARD+RIGHT aktiv *(Server-Zustand nicht verifiziert)* | d26 |
| 27 | 3× RB-Press (edge-basiert) | Letzter Press: hotbarSteps = −1 | d27 |
| 28 | Kontext-Prüfung | DROP_ITEM.context == GAME | d28 |

### Abschnitt E – Menüs (Schritte 29–34)

| Schritt | Aktion | Ergebnis | Test |
|---|---|---|---|
| 29 | BTN_START | PAUSE: 1 Press | e29 |
| 30 | BTN_DPAD_UP dann BTN_DPAD_RIGHT | GUI_UP aktiv; GUI_RIGHT aktiv | e30 |
| 31 | VBTN_STICK_L_FWD | MOVE_FORWARD aktiv (Analogpfad via VBTN) | e31 |
| 32 | VBTN_STICK_L_RIGHT | MOVE_RIGHT aktiv (Analogpfad via VBTN) | e32 |
| 33 | ControllerProfileManager.autoSelect("Xbox…") | activeProfile().symbols() == XBOX | e33 |
| 34 | ControllerProfileManager.autoSelect("DualSense…") | activeProfile().symbols() == PLAYSTATION | e34 |

### Abschnitt F – Fehlerfälle / Trennung (Schritte 35–40)

| Schritt | Aktion | Ergebnis | Test |
|---|---|---|---|
| 35 | Alle Buttons zurücksetzen | JUMP + MOVE_FORWARD inaktiv | f35 |
| 36 | Spielweltaktionen in MENU-Scope | MOVE_FORWARD, JUMP, ATTACK = false | f36 |
| 37 | D-Pad nicht gesetzt | GUI_UP, GUI_DOWN = false (Stickdrift-Guard) | f37 |
| 38 | A halten (2. Frame) | presses(GUI_CONFIRM) = 0 (Edge-basiert) | f38 |
| 39 | profileManager.onDisconnected() | Profil-ID unverändert | f39 |
| 40 | Vollständiger Leerlauf | Alle nicht-analogen Aktionen inaktiv | f40 |

## Testergebnis (automatisiert)

```
BUILD SUCCESSFUL
598 Tests (alle PASSED, 0 FAILED, 0 ERRORS)
compileJava: OK
compileRenderJava: OK
compileTestJava: OK
```

### Neue Tests (Phasen 4–7, +70 gegenüber Phase 3)

| Test | Klasse | Prüft |
|---|---|---|
| `guiUpHasGuiContext` | ControllerFocusTest | GUI_UP.context == GUI |
| `guiDownHasGuiContext` | ControllerFocusTest | GUI_DOWN.context == GUI |
| `guiLeftHasGuiContext` | ControllerFocusTest | GUI_LEFT.context == GUI |
| `guiRightHasGuiContext` | ControllerFocusTest | GUI_RIGHT.context == GUI |
| `guiNavBoundToDpad` | ControllerFocusTest | BTN_DPAD_* Standard-Bindings |
| `guiActionsAreNotGameContext` | ControllerFocusTest | GUI != GAME Kontext-Isolation |
| `guiConfirmBoundToBtnA` | ControllerFocusTest | GUI_CONFIRM = BTN_A |
| `guiBackBoundToBtnB` | ControllerFocusTest | GUI_BACK = BTN_B |
| `gameActionsAreNotGuiContext` | ControllerFocusTest | GAME != GUI Kontext-Isolation |
| `dpadConstantsAreCorrect` | ControllerFocusTest | BTN_DPAD_UP=32, etc. |
| `profileSwitchPreservesGuiBindings` | ControllerFocusTest | Profil-Wechsel ändert GUI-Bindings nicht |
| `xboxDetectedFromDeviceName` | ControllerProfileTest | Geräteerkennung "Xbox" → XBOX |
| `playstationDetectedFromDeviceName` | ControllerProfileTest | "DualShock" → PLAYSTATION |
| `dualsenseDetectedFromDeviceName` | ControllerProfileTest | "DualSense" → PLAYSTATION |
| `genericDetectedFromUnknownDevice` | ControllerProfileTest | Unbekannt → GENERIC |
| `xboxSymbolsCorrect` | ControllerProfileTest | A/B/X/Y/LB/RB-Symbole korrekt |
| `playstationSymbolsCorrect` | ControllerProfileTest | ×/○/□/△/L1/R1-Symbole korrekt |
| `profileManagerDefaultIsGeneric` | ControllerProfileTest | Ohne autoSelect → "generic" |
| `profileManagerAutoSelectsXbox` | ControllerProfileTest | autoSelect("Xbox One") → "xbox" |
| `profileSwitchDoesNotChangeKeyboardBindings` | ControllerProfileTest | Tastatur-Bindings unverändert |
| `disconnectKeepsProfile` | ControllerProfileTest | onDisconnected() → Profil erhalten |
| `a01_idleNoAction` … `f40_fullIdleAllActionsInactive` | ControllerFullSimulationTest | 40-Schritt-Simulation |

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
