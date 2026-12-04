# 65 – M16 Fehler und Korrekturen (Stand 2026-11-28)

**Branch:** `m16-gameplay-qa`  
**Letzter Commit:** `64f43c0`

## 1. Schweregrade

| Grad | Beschreibung |
|---|---|
| Kritisch | Absturz, Datenverlust, Verbindungsfehler |
| Hoch | Wesentliche Spielmechanik funktioniert nicht |
| Mittel | Sichtbarer oder spürbarer Spielfehler |
| Niedrig | Kosmetische Abweichung |
| Test | Fehler im Testskript (nicht im Client) |

## 2. Gefundene Fehler im Client

Keine — alle S1–S5-Prüfungen bestanden.

## 3. Behobene Testskript-Fehler (Commits ce15644, 64f43c0)

| ID | Schwere | Beschreibung | Ursache | Fix |
|---|---|---|---|---|
| T1 | Test | `server_query` lieferte leere Ergebisse bei `say TEST X` | Pattern `Test (passed\|failed)` matcht nur Groß/Kleinschreibung „Test" | Alle `say TEST X` → `say Test passed` |
| T2 | Test | `\|` in `grep -qE` als Literal statt Alternation | GNU ERE: `\|` = Literal-Pipe; ohne `\` = OR | Backslashes entfernt |
| T3 | Test | Cobblestone nicht im Inventar nach Steinabbau | Spieler zu weit (z=6.5) vom Item; Pickup-AABB nicht erreicht | TP auf z=4.5; sleep 1.5 |
| T4 | Test | Erd-Block bei falschem Koordinaten platziert | Bei flacherem Blickwinkel face=south statt face=up | Query von `4 100 4` → `4 101 3` |
| T5 | Test | Kiste bei falschen Koordinaten platziert | Spieler zu weit (z=13.5); Ray traf Boden bei z≈11 | TP auf z=11.5 → Kiste bei `10 100 10` |
| T6 | Test | `click 36 left` holte nichts in Werkbank | Bretter in Container-Slot 37 (hotbar.0 = inv-Slot 36 = Cont.-Slot 37) | `click 36` → `click 37` |
| T7 | Test | `EAT food 20->20`: Essen ohne Hunger | `data modify entity FoodLevel` nicht schreibbar für Spieler in MC 26.3 | Hunger-Effekt amplifier=50 für 15s; FoodLevel-Änderung prüfen |
| T8 | Test | Inventar-Pattern `bread 5` / `cobblestone 12` schlug fehl | Format: `[slot] 5· minecraft:bread`; Zähler steht vor Namen | `"] 5.*bread"` / `"] 12.*cobblestone"` |

## 4. Bekannte Einschränkungen (nicht als Fehler zu werten)

Vollständige Liste: docs/63 §1.2 und docs/64 §5.

| Einschränkung | Hintergrund |
|---|---|
| `data modify entity <player> FoodLevel` funktionslos | MC 26.3 schützt bestimmte Spieler-NBT-Felder vor direkter Manipulation; betrifft nur Testsetup, nicht den Client |
| Kein Sound/Audio | M19 |
| Keine echte Microsoft-Authentifizierung | M19 |
| Kein Controller | M17 |
| Kein Multi-Version-System | M18 |
