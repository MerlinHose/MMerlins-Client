# docs/70 – M17: Technischer Zwischenbericht

## Datum

2026-11-28

## Zusammenfassung

M17 (Controller-Unterstützung via input4j) ist technisch implementiert und alle automatisierten
Tests sind grün. Ein Merge nach `main` steht unter Vorbehalt der noch ausstehenden manuellen
Echthardware-Abnahme (docs/69 §5).

## Fertige Komponenten

| Komponente | Datei | Status |
|---|---|---|
| Abhängigkeit input4j 1.4.0 | `build.gradle.kts` | ✓ |
| Setting.Category.CONTROLLER | `Setting.java` | ✓ |
| 9 Controller-Einstellungen | `Settings.java` (FORMAT_VERSION=3) | ✓ |
| Migration Format 2→3 | `SettingsMigration.java` | ✓ |
| ControllerBindings | `input/ControllerBindings.java` | ✓ |
| ControllerBindings in SettingsManager | `SettingsManager.java` | ✓ |
| ControllerBindings in InputManager | `InputManager.java` | ✓ |
| ControllerManager | `gl/ControllerManager.java` | ✓ |
| Input4jInputSource | `gl/Input4jInputSource.java` | ✓ |
| MerlinApp-Integration | `gl/MerlinApp.java` | ✓ |
| ControllerBindingsTest | `test/input/ControllerBindingsTest.java` | ✓ |
| Dokumentation 67–70 | `docs/` | ✓ |

## Testergebnis (automatisiert)

```
BUILD SUCCESSFUL
509 + 7 = 516 Tests (alle PASSED)
compileJava: OK
compileRenderJava: OK
```

## Technische Entscheidungen

### Warum keine JNI-Bibliothek?
input4j 1.4.0 verwendet FFM (Java 22+). Kein natives `.dll`/`.so` im Distribution-Paket nötig.
`--enable-native-access=ALL-UNNAMED` war bereits gesetzt.

### Warum virtuelle Buttons statt `analog()`-Schwellwert im InputManager?
Die bestehende `InputManager`-Architektur unterscheidet zwischen digitalen (down/presses) und
analogen (value) Aktionen. Bewegungsaktionen sind digital. Statt die InputManager-Logik zu
ändern, werden Stickachsen in `Input4jInputSource.isVirtualButton()` in boolesche Zustände
überführt – ohne Änderung an der etablierten M15-Architektur.

### Warum `ControllerBindings` statt `KeyBindings` erweitern?
Controller-Belegungen haben andere Standard-Codes (GAMEPAD_*), eigene
Serialisierungspräfixe (`controller.key.*`) und werden separat zurückgesetzt.
Eine Erweiterung von `KeyBindings` hätte alle Tastatur-Klassen betroffen.

### Radiale Deadzone
Statt zwei 1D-Deadzone-Tests eine radiale Deadzone: der Stick bewegt sich erst, wenn die
Magnitude den Schwellwert überschreitet. Ergebnis: gerade Laufrichtungen bleiben möglich,
kein diagonales Drift bei leicht unzentriertem Stick.

## Einschränkungen / Nächste Phasen

| Einschränkung | Geplante Phase |
|---|---|
| Inventar-Cursor (analoger Mauszeiger) | M17-Phase B |
| On-Screen-Tastatur | M17-Phase C |
| Controller-Vibrationsauslöser | M17-Phase D |
| Manueller Hardwaretest | Ausstehend (muss vor Merge erfolgen) |

## Merge-Freigabe

**NICHT FREIGEGEBEN** – warte auf manuellen Echthardware-Controller-Test (docs/69 §5).

Beim Bestehen: `git merge m17-controller-input4j` nach `main` mit normalem Commit-Prozess.

---

*Technischer Zwischenbericht gemäß M17-Spezifikation §18 (nach ersten Controller-Tests).*
*Automatisierte Tests mit synthetischen Eingaben – kein physischer Controller wurde verwendet.*
