# docs/69 – M17: Controller-Tests

## 1. Automatisierte Tests (synthetisch)

### ControllerBindingsTest (6 Tests)

| Test | Prüft |
|---|---|
| `defaultBindingsArePresent` | Standardbelegungen für MOVE_FORWARD, JUMP, LOOK_HORIZONTAL |
| `serializationRoundTrip` | `toProperties()` serialisiert korrekt |
| `resetRestoresDefaults` | `resetAll()` stellt Standard wieder her |
| `virtualButtonCodesAreAboveReal` | Virtuelle Buttons ≥ 100 |
| `attackDefaultIsTrigger` | Angriff = RT (111) |
| `simulatedSourceDeliversDownState` | `FakeControllerSource` → A-Button → JUMP `down()` = true |
| `simulatedSourceCameraDelta` | Rechter Stick X → LOOK_HORIZONTAL ≠ 0 |

### SettingsManagerTest (angepasst)

- `invalidValuesFallBackToDefaultsWithNotes`: Jetzt 10 Hinweise (1 neu: Migrations-Notiz Format 2→3)

### Bestehende Regressionstests (M1–M16)

Alle 47 Schritte des Regressionsskripts unverändert grün (M14 abgenommen, docs/58).
Neue Controller-Klassen sind rein additiv; keine M1–M16-Funktionalität wurde geändert.

## 2. Kompilierungstest

Beide Sourcesets kompilieren fehlerfrei:
- `:compileJava` (main) – grün
- `:compileRenderJava` (render, enthält input4j-Klassen) – grün

## 3. Integrationstest (pending: Echthardware)

**Status: AUSSTEHEND – manuell erforderlich**

Dieser Schritt kann nicht automatisch durch Claude ausgeführt werden, da kein physischer
Controller angeschlossen ist. Die technische Implementierung ist abgeschlossen und synthetisch
geprüft; ein Merge nach `main` erfolgt erst nach Bestätigung des manuellen Hardwaretests.

### Checkliste für den manuellen Hardwaretest

**Voraussetzung**: Xbox-kompatibler Controller (XInput) am Windows-PC angeschlossen.

#### Verbindung
- [ ] Spielstart → Log zeigt `[Controller] aktives Gerät: <Name>`
- [ ] Controller trennen → Log zeigt `[Controller] aktives Gerät getrennt – Eingaben zurückgesetzt.`
- [ ] Controller erneut verbinden → Log zeigt `[Controller] verbunden: <Name>`

#### Bewegung
- [ ] Linker Stick vorwärts → Spieler bewegt sich vorwärts
- [ ] Linker Stick rückwärts → Spieler bewegt sich rückwärts
- [ ] Linker Stick links/rechts → Spieler bewegt sich seitlich
- [ ] Linker Stick stark auslenken → Spieler sprintet automatisch (wenn `controller.sprintOnStick=true`)

#### Kamera
- [ ] Rechter Stick horizontal → Kamera dreht sich (Gier)
- [ ] Rechter Stick vertikal → Kamera nickt (Neigung)
- [ ] `controller.sensitivityH/V` ändern → Kamergeschwindigkeit ändert sich entsprechend
- [ ] `controller.invertY=true` → Y-Achse umgekehrt

#### Interaktion
- [ ] RT → Angriff (Schwingen / Block abbauen)
- [ ] LT → Benutzen (Platzieren / Interaktion)
- [ ] A → Springen
- [ ] B → Schleichen
- [ ] Y → Inventar öffnen

#### Menü-Navigation
- [ ] Dpad hoch/runter → Cursornavigation in Einstellungen
- [ ] Dpad gehalten → Auto-Repeat nach ~400 ms, dann ~150 ms
- [ ] A → Bestätigen, B → Zurück

#### Vibration
- [ ] `controller.rumble > 0` → Vibration spürbar beim Angriff
  (Hinweis: Vibration ist `rumble()`-Aufruf in MerlinApp; aktuell noch kein expliziter Aufruf –
  Vibration bei Angriff ist für M17-Phase D geplant)

#### Einstellungen
- [ ] `controller.enabled=false` → Controller ignoriert (kein Bewegen mit Stick)
- [ ] Deadzone-Werte anpassen → Deadzone-Verhalten ändert sich spürbar

## 4. Leistungstest (Soak)

Ein 30-minütiger Soak-Test mit Controller-Eingaben (synthetisch, da kein echtes Gerät)
ist nicht separate von der normalen M17-Phase geplant. Der bestehende M16-Soak-Test
(60 Minuten) bleibt das Referenz-Benchmark für Langzeitstabilität.

## 5. Freigabe-Kriterium

Merge nach `main` ist freigegeben wenn:
1. Alle automatisierten Tests grün (✓ bereits erfüllt)
2. Manueller Hardwaretest vollständig abgehakt (⬛ ausstehend)
3. Keine kritischen Fehler im manuellen Test
