# M17 – Hardware-Controller-Testanleitung

## Voraussetzungen

- Java 25 oder neuer installiert
- Windows 11 (x64)
- Xbox-kompatibler Controller (USB oder Bluetooth)
- Lokaler Minecraft-Vanilla-Server läuft auf 127.0.0.1:25565

## Client starten

**Option A – Aus der Distribution:**
```
build\merlin-dist\MerlinClient\bin\merlin.cmd
```

**Option B – Aus IntelliJ:**
Konfiguration `MerlinLauncher` starten mit VM-Option `--enable-native-access=ALL-UNNAMED`

---

## Schritt-für-Schritt-Test

### 1. Clientstart ohne Controller
- [ ] Client startet ohne Fehlermeldung
- [ ] Hauptmenü erscheint
- [ ] Kein Absturz

### 2. Controller verbinden (USB oder Bluetooth)
- [ ] Controller wird erkannt (kein Absturz, kein Fehlerdialog)

### 3. Controller-Erkennung prüfen
In den Einstellungen → Controller:
- [ ] Gerätename lesbar (z.B. „Xbox Controller")
- [ ] Erkanntes Profil angezeigt (Xbox / PlayStation / Generic)

Oder `diagnosticDump()` aufrufen:
- [ ] Alle Achsenwerte nahe 0 im Leerlauf (< 0,05)
- [ ] Buttons zeigen 0 im Leerlauf

### 4. Alle Buttons durchprüfen (diagnosticDump)

| Taste | Erwarteter Wert | Ergebnis |
|---|---|---|
| Linker Stick ↑ | LY < −0,5 | |
| Linker Stick ↓ | LY > +0,5 | |
| Rechter Stick → | RX > +0,5 | |
| Rechter Stick ↓ | RY > +0,5 | |
| LT langsam | LT 0→1,0 | |
| RT langsam | RT 0→1,0 | |
| A | BTN_A=1 | |
| B | BTN_B=1 | |
| X | BTN_X=1 | |
| Y | BTN_Y=1 | |
| LB | BTN_LB=1 | |
| RB | BTN_RB=1 | |
| D-Pad ↑ | DPAD_UP=1 | |
| D-Pad ↓ | DPAD_DOWN=1 | |
| D-Pad ← | DPAD_LEFT=1 | |
| D-Pad → | DPAD_RIGHT=1 | |
| Start | BTN_START=1 | |
| Select/Back | BTN_BACK=1 | |
| L3 | BTN_L3=1 | |
| R3 | BTN_R3=1 | |

### 5. Deadzone prüfen
- [ ] Sticks in Ruheposition: Werte unter 0,15
- [ ] Keine ungewollte Bewegung oder Kameradrehung im Leerlauf

### 6. Hauptmenü vollständig bedienen
- [ ] D-Pad navigiert zwischen Buttons
- [ ] A bestätigt
- [ ] B geht zurück (wenn verfügbar)
- [ ] Controller-Hints erscheinen (Hinweisstreifen unten)

### 7. Lokalen Server betreten
- [ ] Lokalen Server in Serverliste auswählen
- [ ] A → Verbindung herstellen

### 8. Bewegung und Kamera
- [ ] Linker Stick → Spieler bewegt sich
- [ ] Rechter Stick → Kamera dreht sich
- [ ] Linker Stick Vollausschlag (L3) → Sprint aktiv
- [ ] A → Sprung
- [ ] B → Schleichen
- [ ] Kamera dreht sich gleichmäßig (keine Ruckler, bildratenunabhängig)

### 9. Hotbar und Block
- [ ] RB → nächster Hotbar-Slot (einmaliger Schritt, kein Dauerschritt)
- [ ] LB → vorheriger Hotbar-Slot
- [ ] RT → Block abbauen / Angreifen
- [ ] LT → Block platzieren / Benutzen

### 10. Inventar und Crafting
- [ ] Y (in der Spielwelt) → Inventar öffnet
- [ ] D-Pad navigiert zwischen Slots (gelber Rahmen sichtbar)
- [ ] A → Gegenstand aufnehmen / ablegen
- [ ] X → Schnellverschieben (Shift-Klick)
- [ ] Y (im Inventar) → Stack teilen (Rechtsklick)
- [ ] B → Inventar schließen
- [ ] 2×2-Crafting: D-Pad + A für Zutaten und Ergebnis
- [ ] 3×3-Crafting-Bench: selbe Steuerung

### 11. Kisten und Öfen
- [ ] Kiste per LT öffnen
- [ ] D-Pad navigiert zwischen Kisten-Slots und Inventar
- [ ] X verschiebt schnell zwischen Kiste und Inventar
- [ ] B schließt

### 12. Kampf
- [ ] RT trifft Gegner
- [ ] Schaden-Animation sichtbar
- [ ] Tod und Respawn: GUI_CONFIRM zum Respawnen

### 13. Boot und Pferd
- [ ] LT aufsteigen
- [ ] Linker Stick steuern
- [ ] B absteigen

### 14. On-Screen-Tastatur
- [ ] In einem Textfeld: SELECT-Taste öffnet Tastatur
- [ ] D-Pad navigiert zwischen Tasten
- [ ] A tippt Zeichen
- [ ] ⇧ Shift wechselt Groß-/Kleinschreibung
- [ ] ⌫ löscht letztes Zeichen
- [ ] ✓ OK bestätigt
- [ ] B schließt Tastatur
- [ ] Während Tastatur offen: keine ungewollten Spielaktionen

### 15. Controller im Spiel trennen
- [ ] Kein Absturz
- [ ] Bewegung stoppt sofort
- [ ] Kamera dreht sich nicht mehr
- [ ] Keine gehaltenen Aktionen

### 16. Controller erneut verbinden
- [ ] Automatisch erkannt
- [ ] Steuerung funktioniert wieder

### 17. Client beenden
- [ ] Sauberer Abschluss
- [ ] Kein Absturz

---

## Fehlerprotokoll

Wenn ein Schritt fehlschlägt, bitte eintragen:

| Schritt | Erwartetes Verhalten | Tatsächliches Verhalten | Controller-Modell |
|---|---|---|---|
| | | | |

---

## Diagnosebericht-Format

```
Datum:
Controller-Modell:
Verbindungsart: USB / Bluetooth
Erkanntes Profil: Xbox / PlayStation / Generic
Stickdrift im Leerlauf: LX=  LY=  RX=  RY=
Fehlende Buttons: (keine / Liste)
Abweichende Zuordnungen: (keine / Liste)
Besondere Beobachtungen:
input4j-Version: 1.4.0
Java-Version:
```

**Hinweis:** Keine personenbezogenen Daten, keine Authentifizierungstokens einzutragen.
