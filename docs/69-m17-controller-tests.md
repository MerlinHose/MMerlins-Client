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

## 4. Geführter Hardware-Diagnosetest (Phase 6, 24 Schritte)

**Status: AUSSTEHEND – manuell erforderlich**

Dieser Test erfordert einen physisch angeschlossenen XInput-Controller. Führe die Schritte
sequenziell aus und dokumentiere jedes Ergebnis. Starte den Client mit
`--controller-diag` oder gib in der laufenden Konsole `diag` ein, um `diagnosticDump()`
auszulösen und die Rohwerte zu sehen.

### 4.1 Diagnose-Report-Format

```
[Controller] Diagnose: <Gerätename>
  Achsen: [0]=<LX>  [1]=<LY>  [2]=<LT>  [3]=<RX>  [4]=<RY>  [5]=<RT>
  Buttons: [<n>]=1.0  ...   (nur aktive Buttons werden angezeigt)
```

Achswerte: −1.0…+1.0 für Sticks; 0.0…+1.0 für Trigger.
Buttons: Code-Nummern gemäß XInput-Konvention (A=0, B=1, X=2, Y=3, LB=4, RB=5, Back=6, Start=7, L3=8, R3=9, Dpad↑=32, →=33, ↓=34, ←=35).

### 4.2 24-Schritte-Tabelle

| Schritt | Aktion | Erwartetes Diagnose-Ergebnis | ✓/✗ |
|---|---|---|---|
| 1  | Client starten, Controller verbinden | Log: `[Controller] aktives Gerät: <Name>` | ☐ |
| 2  | `diagnosticDump()` aufrufen (Leerlauf) | Alle Achsen 0.000; keine Buttons | ☐ |
| 3  | Linken Stick maximal vor | Achse [1] ≈ −1.000 | ☐ |
| 4  | Linken Stick maximal zurück | Achse [1] ≈ +1.000 | ☐ |
| 5  | Linken Stick maximal links | Achse [0] ≈ −1.000 | ☐ |
| 6  | Linken Stick maximal rechts | Achse [0] ≈ +1.000 | ☐ |
| 7  | Rechten Stick maximal vor/zurück | Achse [4] ≈ ±1.000 | ☐ |
| 8  | Rechten Stick maximal links/rechts | Achse [3] ≈ ±1.000 | ☐ |
| 9  | LT voll durchdrücken | Achse [2] ≈ +1.000 | ☐ |
| 10 | RT voll durchdrücken | Achse [5] ≈ +1.000 | ☐ |
| 11 | A-Button drücken | Buttons: [0]=1.0 | ☐ |
| 12 | B-Button drücken | Buttons: [1]=1.0 | ☐ |
| 13 | X-Button drücken | Buttons: [2]=1.0 | ☐ |
| 14 | Y-Button drücken | Buttons: [3]=1.0 | ☐ |
| 15 | LB drücken | Buttons: [4]=1.0 | ☐ |
| 16 | RB drücken | Buttons: [5]=1.0 | ☐ |
| 17 | Back/Select drücken | Buttons: [6]=1.0 | ☐ |
| 18 | Start drücken | Buttons: [7]=1.0 | ☐ |
| 19 | L3 (Stick-Druck links) drücken | Buttons: [8]=1.0 | ☐ |
| 20 | R3 (Stick-Druck rechts) drücken | Buttons: [9]=1.0 | ☐ |
| 21 | Dpad ↑ drücken | Buttons: [32]=1.0 | ☐ |
| 22 | Dpad → drücken | Buttons: [33]=1.0 | ☐ |
| 23 | Dpad ↓ drücken | Buttons: [34]=1.0 | ☐ |
| 24 | Dpad ← drücken | Buttons: [35]=1.0 | ☐ |

**Ergebnis**: Alle 24 Schritte ✓ → Hardware bestätigt. Bei ✗: Rohwert im Diagnose-Report
festhalten und als Hardware-Einschränkung dokumentieren.

## 5. Leistungstest (Soak)

Ein 30-minütiger Soak-Test mit Controller-Eingaben (synthetisch, da kein echtes Gerät)
ist nicht separate von der normalen M17-Phase geplant. Der bestehende M16-Soak-Test
(60 Minuten) bleibt das Referenz-Benchmark für Langzeitstabilität.

## 6. Freigabe-Kriterium

Merge nach `main` ist freigegeben wenn:
1. Alle automatisierten Tests grün (✓ bereits erfüllt)
2. Manueller Hardwaretest vollständig abgehakt (⬛ ausstehend)
3. Geführter Hardware-Diagnosetest (§4, 24 Schritte) vollständig ✓ (⬛ ausstehend)
4. Keine kritischen Fehler im manuellen Test
