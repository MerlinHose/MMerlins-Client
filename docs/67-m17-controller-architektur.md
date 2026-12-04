# docs/67 – M17: Controller-Architektur (input4j)

## 1. Ziel

M17 fügt native Gamepad-Unterstützung über die Bibliothek **input4j 1.4.0** hinzu.
Keine JNI-Bindungen, kein natives Artefakt – input4j verwendet die Java-22-FFM-API
(Foreign Function & Memory), die über `--enable-native-access=ALL-UNNAMED` freigeschaltet ist
(bereits in `merlin.cmd` vorhanden).

## 2. ControllerManager (`render`-Sourceset)

`ControllerManager` (package `gl`) kapselt das input4j-`InputDevicePlugin`:

| Zuständigkeit | Umsetzung |
|---|---|
| Initialisierung | `ControllerManager.create()` → gibt `null` bei Fehler zurück (kein Crash) |
| Hotplug | input4j-Hintergrundthread, Callback-Intervall 2 s |
| Mehrere Geräte | `CopyOnWriteArrayList`, erstes Gerät wird aktiv |
| Aktives Gerät | `active`-Feld, wechselbar über `setActive()` |
| Ressourcenfreigabe | `close()` über `AutoCloseable`, idempotent |
| Vibration | `rumble(left, right)`, stumm bei nicht unterstützter HW |

**Initialisierungsfehler**: `ControllerManager.create()` fängt `Exception | Error`; der Rückgabewert
`null` bedeutet "Controller deaktiviert". `MerlinApp` prüft vor der Registrierung.

## 3. Input4jInputSource (`render`-Sourceset)

Implementiert `InputSource` und wird in `InputManager.register()` eingehängt wie `GlfwInputSource`.

### Deadzone

- **Sticks (radial)**: `clamp((magnitude - inner) / (1 - inner), 0, 1) × direction`
  → kein Zittern in der Mitte, volle Auflösung am Rand
- **Trigger (linear)**: einfache `(raw - inner) / (1 - inner)`-Formel

### Virtuelle Buttons (codes ≥ 100)

Synthetisch aus Stickachsen, damit `InputManager` dieselbe boolesche Auswertung wie für
Tastatureingaben benutzt:

| Code | Bedeutung | Schwellwert |
|---|---|---|
| 100 | Linker Stick vorwärts | 0,5 |
| 101 | Linker Stick rückwärts | 0,5 |
| 102 | Linker Stick links | 0,5 |
| 103 | Linker Stick rechts | 0,5 |
| 104 | Sprint-Magnitude | 0,85 |
| 110 | LT-Schwelle | 0,25 |
| 111 | RT-Schwelle | 0,25 |

### Kamera

Rechter Stick liefert **Pixel-Äquivalente** (`clamped × BASE_CAM_PIXELS × sensitivity`), damit
`InputManager.lookDelta() × degreesPerPixel()` unverändert funktioniert.

## 4. ControllerBindings

Eigenständige Klasse parallel zu `KeyBindings`. Serialisierung als `controller.key.*` in der
Einstellungsdatei. Standard-Belegung (Xbox-Konvention):

| Aktion | Binding |
|---|---|
| Vorwärts/Rückwärts/Links/Rechts | Linker Stick (virtuelle Buttons 100–103) |
| Springen | A (0) |
| Schleichen | B (1) |
| Sprinten | L3 (8) + automatisch bei hoher Stick-Magnitude (Einstellung) |
| Angreifen | RT (virtueller Button 111) |
| Benutzen | LT (virtueller Button 110) |
| Inventar | Y (3) |
| Hotbar ±1 | LB/RB (4/5) |
| Pause | Start (7) |
| Menü-Navigation | Dpad (32–35), Bestätigen: A, Zurück: B |

## 5. InputManager-Integration

`InputManager` hält jetzt zwei Belegungen: `KeyBindings` + `ControllerBindings`.
`readCombined(a)` liest beide und OR-verknüpft `down`, addiert `presses` und `value`.
Tastatur und Controller sind dadurch vollständig additiv – gleichzeitig benutzbar.

## 6. MerlinApp-Integration

```
setup():
  1. GlfwInputSource registrieren
  2. ControllerManager.create() → bei null: kein Controller
  3. Input4jInputSource registrieren
  4. applyControllerConfig() → Deadzone/Sensitivität übertragen

loop():
  ...
  globalActions(scope)
  controllerGuiActions(now)   // Dpad-Navigation mit Auto-Repeat (400 ms / 150 ms)
  ...

shutdown():
  controllers.close()
```

## 7. Einstellungen (Format 3)

9 neue `Setting.Category.CONTROLLER`-Einstellungen:

| Schlüssel | Typ | Standard |
|---|---|---|
| `controller.enabled` | Bool | true |
| `controller.sensitivityH` | Num 0,1–5,0 | 1,0 |
| `controller.sensitivityV` | Num 0,1–5,0 | 1,0 |
| `controller.invertY` | Bool | false |
| `controller.deadzoneL` | Num 0,0–0,5 | 0,15 |
| `controller.deadzoneR` | Num 0,0–0,5 | 0,10 |
| `controller.deadzoneT` | Num 0,0–0,3 | 0,05 |
| `controller.rumble` | Num 0,0–1,0 | 0,5 |
| `controller.sprintOnStick` | Bool | true |

Migration von Format 2 auf 3: Einstellungen werden auf Standardwerte gesetzt; ein Hinweis erscheint.

## 8. Hardware-Einschränkung

Die Implementierung wurde mit **synthetischen Eingaben** (Fake-`InputSource`) getestet.
Ein echter Hardwaretest mit einem angeschlossenen Gamepad muss manuell durchgeführt werden
(siehe docs/69 §5). Erst danach ist M17 für den Merge nach `main` freigegeben.
