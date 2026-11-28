# docs/68 – M17: Eingabebelegung und GUI-Navigation

## 1. Serialisierungsformat

Controller-Belegungen werden in der Einstellungsdatei unter dem Präfix `controller.key.*` gespeichert.
Jeder Schlüssel folgt dem Muster `controller.key.<action_id>`.

Beispielzeilen:
```properties
controller.key.move_forward=pad:100
controller.key.jump=pad:0
controller.key.look_horizontal=padaxis:3
controller.key.attack=pad:111
```

Das `InputCode`-Format (`pad:N`, `padaxis:N`) wurde in M15 (docs/60) eingeführt; M17 nutzt es unverändert.

## 2. Virtuelle Button-Codes

Codes ≥ 100 sind synthethisch und existieren nicht als Hardware-Buttons:

```
pad:100   Linker Stick vorwärts    (Achse 1 < −0,5)
pad:101   Linker Stick rückwärts   (Achse 1 > +0,5)
pad:102   Linker Stick links       (Achse 0 < −0,5)
pad:103   Linker Stick rechts      (Achse 0 > +0,5)
pad:104   Sprint-Magnitude          (√(X²+Y²) ≥ 0,85)
pad:110   LT als digitale Taste    (Achse 2 ≥ 0,25)
pad:111   RT als digitale Taste    (Achse 5 ≥ 0,25)
```

Der `FakeControllerSource`-Test in `ControllerBindingsTest` bedient reale Buttons (0–35)
direkt; virtuelle Buttons werden in `Input4jInputSource.isVirtualButton()` aus den Achswerten
berechnet und sind dort testbar, wenn der echte `ControllerManager` durch eine Testimplementierung
ersetzt wird.

## 3. Menü-Navigation (Auto-Repeat)

`MerlinApp.controllerGuiActions()` übergibt Dpad-Aktionen an `ScreenManager.action(GameAction)`:

- **Einmalige Aktionen** (GUI_CONFIRM, GUI_BACK): direkt aus `presses()`
- **Wiederholbare Aktionen** (GUI_UP/DOWN/LEFT/RIGHT): Zuerst 400 ms Haltezeit, dann 150 ms
  Auto-Repeat-Intervall

Das Intervall wird über `nextNavNanos` in `MerlinApp` verfolgt; bei losgelassenem Dpad wird
es auf 0 zurückgesetzt.

## 4. Gleichzeitige Benutzung von Tastatur und Controller

`InputManager.readCombined(a)` akkumuliert beide Quellen:

```
down  = keyDown  || controllerDown
presses = keyPresses + controllerPresses
value = keyValue + controllerValue
```

Dies erlaubt parallele Eingabe (z. B. Hotbar-Tastenkürzel und Dpad-Hotbar gleichzeitig).

## 5. Einstellungsseite CONTROLLER-Kategorie

Die neue `Setting.Category.CONTROLLER`-Kategorie wird von `SettingsScreen` automatisch
als eigener Tab angezeigt, da die Kategorie im `Settings.ALL`-Array registriert ist.

Die 9 Einstellungen erscheinen als:
- Bool → Toggle-Button
- Num → Schieberegler mit Minimum/Maximum-Skala

## 6. Konsolenbefehle / JVM-Flags

Keine zusätzlichen JVM-Flags gegenüber M16 erforderlich.
`--enable-native-access=ALL-UNNAMED` war bereits in `merlin.cmd` und im `runGraphical`-Task.

## 7. Bekannte Einschränkungen

- **Hotplug auf Linux**: Unter Linux verwendet input4j evdev; Hotplug-Verhalten
  ist auf Windows/XInput getestet.

## 8. Inventar-Controller-Belegung (Phase 3)

Wenn der Inventarbildschirm geöffnet ist (WORLD_SCREEN-Bereich), gelten folgende zusätzliche
Belegungen neben Dpad-Navigation und A=Bestätigen:

| Taste | Aktion | GameAction | Kontext |
|---|---|---|---|
| X | Schnellverschieben (Shift-Klick) | `GUI_QUICK_MOVE` | `Context.GUI` |
| Y | Stack teilen (Rechtsklick) | `GUI_SPLIT` | `Context.GUI` |
| B | Inventar schließen | `GUI_BACK` | `Context.GUI` |
| X (Spielwelt) | Gegenstand fallen lassen | `DROP_ITEM` | `Context.GAME` |
| Y (Spielwelt) | Inventar öffnen | `INVENTORY` | `Context.GAME` |

**Kontext-Isolierung**: `GUI_QUICK_MOVE` und `GUI_SPLIT` haben `Context.GUI` und feuern
nur bei geöffnetem Bildschirm (WORLD_SCREEN). `INVENTORY` und `DROP_ITEM` haben `Context.GAME`
und feuern nur in der Spielwelt ohne Bildschirm (WORLD). Gleiche Hardwaretaste – verschiedene
GameActions – kein Doppelfeuern durch Kontext-Trennung.

Die Schaltfläche für DROP_ITEM (Q-Taste) nutzt bei aktivem Controller-Cursor `keyAt(slot)` statt
mauspositionsbasiertem `key()`: der Wurf wird auf dem selektierten Platz ausgeführt.

## 9. On-Screen-Tastatur (Phase 3)

Die Klasse `ControllerKeyboard` stellt eine QWERTY-Bildschirmtastatur bereit:

- **Öffnen**: SELECT-Taste (BTN_BACK = 6) wenn `ScreenManager.hasTextFocus()` = true
- **Layout**: 5 Zeilen – Zahlen, QWERTY oben, QWERTY unten, Sonderzeichen, Aktionstasten
- **Navigation**: Dpad; A=Eingabe; B=Schließen; ⇧ Shift-Taste für Großbuchstaben/Symbole
- **Sonderzeichen**: `⌫` Backspace, `Leerz.` Leerzeichen, `✓ OK` Bestätigen, `✗ Abbruch` Schließen
- **Sperrung**: Solange die Tastatur sichtbar ist, sind alle normalen GUI-Aktionen gesperrt
  (controllerGuiActions() wird nicht aufgerufen)
- **Zeichenübergabe**: Einzelzeichen als Unicode-Codepoint an `ScreenManager.charTyped()`

Die On-Screen-Tastatur rendert sich als GL-Overlay nach `res.ui.draw()` und vor `w.endFrame()`.
TextPanel-Caching verhindert unnötiges Neuzeichnen wenn Auswahl und Modus unverändert sind.

## 10. Controller-Eingabehinweise (Phase 3)

Die Klasse `ControllerHints` zeigt einen 26px hohen Hinweisstreifen am unteren Bildschirmrand
an, sobald zuletzt eine Controller-Eingabe erkannt wurde (`lastInputWasController = true`).

| Kontext | Angezeigte Belegung |
|---|---|
| `WORLD` | RT: Angriff │ LT: Benutzen │ A: Springen │ Y: Inventar │ Start: Pause |
| `INVENTORY` | A: Aufnehmen/Ablegen │ X: Schnellverschieben │ Y: Teilen │ B: Zurück |
| `MENU` | A: Bestätigen │ B: Zurück │ Dpad: Navigation │ Select: Tastatur |
| `KEYBOARD` | A: Eingabe │ B: Schließen │ Dpad: Navigation │ ⇧: Shift |

**Stickdrift-Guard** (`INPUT_SWITCH_THRESHOLD = 0.25`): Der Wechsel von Tastatur/Maus
auf Controller-Modus erfolgt nur wenn eine tatsächliche digitale Eingabe (Dpad, Buttons)
erkannt wird – nicht bei leichtem Analogachsen-Drift. Einmal auf Controller umgeschaltet,
bleibt der Modus für den Rest des Frames aktiv.
