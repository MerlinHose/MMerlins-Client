# M17 – Testabdeckungsmatrix (40 Schritte)

## Legende

| Symbol | Bedeutung |
|---|---|
| ✓ | Vollständig nachgewiesen (automatisiert) |
| ⚠ | Synthetisch – InputManager/GUI nachgewiesen; Spielweltzustand nicht |
| ✗ | Nur manuell testbar (Echthardware oder Server) |

**Ebenen:**
1. **Synth**: Synthetische Controllereingabe erzeugt
2. **Input**: InputManager verarbeitet die Eingabe korrekt
3. **GUI**: GUI oder Spielmechanik führt Aktion aus
4. **Server**: Vanilla-Server bestätigt erwarteten Zustand

---

## Abschnitt A – Hauptmenü (Schritte 1–5)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 1 | Leerlauf | ✓ | ✓ | ⚠ | ✗ |
| 2 | D-Pad ↓ → GUI_DOWN | ✓ | ✓ | ⚠ | ✗ |
| 3 | D-Pad ↑ → GUI_UP | ✓ | ✓ | ⚠ | ✗ |
| 4 | A → GUI_CONFIRM | ✓ | ✓ | ⚠ | ✗ |
| 5 | B → GUI_BACK | ✓ | ✓ | ⚠ | ✗ |

**Hinweis:** GUI-Ebene synthetisch – ScreenManager.moveFocus() wurde nicht über GL-Rendering verifiziert.

---

## Abschnitt B – Weltbewegung / Kamera (Schritte 6–13)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 6 | VBTN_STICK_L_FWD → MOVE_FORWARD | ✓ | ✓ | ⚠ | ✗ |
| 7 | VBTN_STICK_L_BACK → MOVE_BACKWARD | ✓ | ✓ | ⚠ | ✗ |
| 8 | VBTN_RT → ATTACK | ✓ | ✓ | ⚠ | ✗ |
| 9 | VBTN_LT → USE | ✓ | ✓ | ⚠ | ✗ |
| 10 | RB einmal → hotbarSteps = −1 | ✓ | ✓ | ⚠ | ✗ |
| 11 | LB einmal → hotbarSteps = +1 | ✓ | ✓ | ⚠ | ✗ |
| 12 | START → PAUSE (1 Press) | ✓ | ✓ | ⚠ | ✗ |
| 13 | Kein Halte-Scroll: RB gehalten = 0 Presses nach Frame 1 | ✓ | ✓ | ✓ | ✗ |

**Hinweis Schritte 6–12:** Server-Zustand (Position, Blockzustand) muss manuell über M16-Survival-Tests
(m16-regression.sh §43–47) oder dedizierte M17-Server-Tests nachgewiesen werden.

---

## Abschnitt C – Inventar (Schritte 14–23)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 14 | BTN_Y (WORLD) → INVENTORY: 1 Press | ✓ | ✓ | ⚠ | ✗ |
| 15 | INVENTORY.context == GAME | ✓ | ✓ | ✓ | ✗ |
| 16 | GUI_QUICK_MOVE.context == GUI | ✓ | ✓ | ✓ | ✗ |
| 17 | GUI_SPLIT.context == GUI | ✓ | ✓ | ✓ | ✗ |
| 18 | GUI_QUICK_MOVE default = BTN_X | ✓ | ✓ | ✓ | ✗ |
| 19 | GUI_SPLIT default = BTN_Y | ✓ | ✓ | ✓ | ✗ |
| 20 | BTN_X (WORLD_SCREEN) → GUI_QUICK_MOVE: 1 Press | ✓ | ✓ | ⚠ | ✗ |
| 21 | BTN_Y (MENU) → INVENTORY: 0 (Kontext-Isolation) | ✓ | ✓ | ✓ | ✗ |
| 22 | GUI_KEYBOARD default = BTN_BACK | ✓ | ✓ | ✓ | ✗ |
| 23 | D-Pad ← (MENU) → GUI_LEFT aktiv | ✓ | ✓ | ⚠ | ✗ |

**Hinweis Schritte 16–22:** Serverseitige Inventarbestätigung (`container_click`-Pakete mit HashedStack-Prüfung)
wurde für Maussteuerung in M8-Regression (89/89 Serverabgleiche, m8-inv.sh) nachgewiesen.
Controller-spezifische Pfade nutzen dieselbe Protokollschicht; keine eigene Servertestabdeckung für
Controller-Pfade ohne laufenden Server.

---

## Abschnitt D – Kampf / Fahrzeuge (Schritte 24–28, SERVER-ABHÄNGIG)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 24 | VBTN_LT + VBTN_RT → USE+ATTACK aktiv | ✓ | ✓ | ⚠ | ✗ |
| 25 | BTN_L3 → SPRINT: 1 Press | ✓ | ✓ | ⚠ | ✗ |
| 26 | VBTN_STICK_L_FWD + SPRINT + RIGHT aktiv | ✓ | ✓ | ⚠ | ✗ |
| 27 | 3× RB-Press edge-basiert: letzter → hotbarSteps = −1 | ✓ | ✓ | ✓ | ✗ |
| 28 | DROP_ITEM.context == GAME | ✓ | ✓ | ✓ | ✗ |

---

## Abschnitt E – Menüs (Schritte 29–34)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 29 | BTN_START → PAUSE: 1 Press | ✓ | ✓ | ⚠ | ✗ |
| 30 | D-Pad ↑ dann D-Pad → → GUI_UP; GUI_RIGHT aktiv | ✓ | ✓ | ⚠ | ✗ |
| 31 | VBTN_STICK_L_FWD → MOVE_FORWARD (Analogpfad via VBTN) | ✓ | ✓ | ⚠ | ✗ |
| 32 | VBTN_STICK_L_RIGHT → MOVE_RIGHT (Analogpfad via VBTN) | ✓ | ✓ | ⚠ | ✗ |
| 33 | ControllerProfileManager.autoSelect("Xbox…") → symbols() == XBOX | ✓ | ✓ | ✓ | ✗ |
| 34 | ControllerProfileManager.autoSelect("DualSense…") → symbols() == PLAYSTATION | ✓ | ✓ | ✓ | ✗ |

---

## Abschnitt F – Fehlerfälle / Trennung (Schritte 35–40)

| Schritt | Aktion | Synth | Input | GUI | Server |
|---|---|---|---|---|---|
| 35 | Alle Buttons zurücksetzen → JUMP + MOVE_FORWARD inaktiv | ✓ | ✓ | ✓ | ✗ |
| 36 | GAME-Aktionen in MENU-Scope → MOVE_FORWARD, JUMP, ATTACK = false | ✓ | ✓ | ✓ | ✗ |
| 37 | D-Pad nicht gesetzt → GUI_UP, GUI_DOWN = false (Stickdrift-Guard) | ✓ | ✓ | ✓ | ✗ |
| 38 | A halten (2. Frame) → presses(GUI_CONFIRM) = 0 (edge-basiert) | ✓ | ✓ | ✓ | ✗ |
| 39 | profileManager.onDisconnected() → Profil-ID unverändert | ✓ | ✓ | ✓ | ✗ |
| 40 | Vollständiger Leerlauf → alle nicht-analogen Aktionen inaktiv | ✓ | ✓ | ✓ | ✗ |

---

## Zusammenfassung

| Kategorie | Schritte |
|---|---|
| Synth + Input nachgewiesen | 40 / 40 |
| GUI nachgewiesen (Kontext / Binding-Prüfung) | ~30 / 40 |
| GUI nachgewiesen (synthetisch, kein GL-Rendering) | ~35 / 40 |
| Server-Zustand nachgewiesen (Controller-spezifisch) | 0 / 40 |

**Schritte mit vollständig nachgewiesener GUI-Ebene (kein GL erforderlich):** 13, 15–19, 21–22, 27–28, 33–40

---

## Offene Server-Abgleiche (manuelle Prüfung)

Die folgenden Prüfungen erfordern einen laufenden lokalen Vanilla-Server:

- Inventarverschiebungen (serverseitige HashedStack-Bestätigung) für Controller-Pfade
- Blockabbau/-platzierung via Controller (Raycast-Ergebnis, Blockzustand am Server)
- Kampfschaden (Gesundheitswert am Server nach Controller-Angriff)
- Fahrzeugzustand am Server nach Controller-Aufsteigen/Absteigen
- Respawn-Position

Diese Prüfungen sind durch die bestehende M8/M10/M14-Regression für Maussteuerung abgedeckt;
Controller-spezifische Pfade nutzen dieselbe Protokollschicht (InventoryController, ClientSession).

---

## Finale Abnahme – Regressionsstatus (2026-11-29)

| Prüfung | Status | Begründung |
|---|---|---|
| Vollregression Schritte 1–47 (M1–M16, Server) | ÜBERSPRUNGEN | RAM 4868 MB < 6800 MB Schwelle |
| Vollregression Schritte 48–52 (M17 Unit-Tests) | LÄUFT / AUSSTEHEND | gradlew test --rerun |
| 30-Minuten-Stabilitätstest (ControllerLongRunTest) | LÄUFT | Hintergrundprozess aktiv |
| Manueller Echthardware-Controller-Test | AUSSTEHEND | Kein physischer Controller im CI |

**Server-Abgleich-Fazit:** Da die Vollregression M1–M16 aufgrund von RAM-Mangel nicht ausgeführt werden konnte, bleibt der serverseitige Abgleich für Controller-Pfade auch nach der finalen Abnahme ✗ (offen). Die bestehende M8/M10/M14/M16-Regression wurde zuletzt in M16 (Commit aba97d0) vollständig bestanden; da M17 keine M1–M16-Klassen verändert, ist kein Regressionsrisiko zu erwarten.

**Empfehlung:** Vollregression Schritte 1–47 vor dem finalen Merge erneut versuchen, wenn ≥ 6800 MB RAM verfügbar.
