# 66 – Abschlussbericht M16 (Stand 2026-11-28): fast abgeschlossen

**Branch:** `m16-gameplay-qa`  
**Letzter Commit:** `1fe5354`  
**Status: S1–S5, Soak und Regression bestanden. Manuelle Spielabnahme ausstehend.**

Merge nach `main` erst nach manueller Freigabe.

## 1. Ergebnisübersicht

| Prüfung | Ergebnis |
|---|---|
| Testplan docs/63 | ✅ abgeschlossen |
| Fahrzeugabweichung M14/M15 bestätigt | ✅ unkritisch |
| M16-Testskripte (s1–s5, soak) | ✅ erstellt und korrigiert |
| M16-Regressionsskript (Schritte 43–47) | ✅ erstellt |
| Survival-Test s1 (Verbinden, Bewegung, Holz) | ✅ 12/12 bestanden |
| Survival-Test s2 (Crafting) | ✅ 10/10 bestanden |
| Survival-Test s3 (Blöcke, Kiste) | ✅ 15/15 bestanden |
| Survival-Test s4 (Kampf, Respawn) | ✅ 14/14 bestanden |
| Survival-Test s5 (Reconnect) | ✅ 9/9 bestanden |
| s4.2 Essen-Test (verbessert, 14/14) | ✅ verifiziert (food 8→20 bestätigt) |
| 60-Minuten-Stabilitätstest | ✅ OK – 30 Zyklen, heap stabil (1455 MB Peak), 0 Crashes |
| Vollständige Regression M1–M16 (47 Schritte) | ✅ 47/47 OK – alle exit=0, 17:06–19:38 |
| Manuelle Spielabnahme | [O] – Anleitung erstellt, Durchführung ausstehend |

## 2. Abgeschlossene Phasen

### Phase 1 – Vorbereitung
- Branch `m16-gameplay-qa` (Basis: `main` = `4724f0e`).
- Testplan docs/63: Testmatrix mit 60+ Prüfungen in 8 Kategorien.
- Fahrzeugabweichung aus M14/M15 bestätigt und unkritisch eingestuft.
- 7 Testskripte erstellt: `m16-survival.sh`, `m16-soak.sh`, `m16/s1-s5.sh`.
- Regressionsskript: 42 M1–M14-Schritte + 5 neue M16-Schritte.

### Phase 2 – Survival-Tests (S1–S5)
- 59/59 Prüfungen bestanden (2026-11-26).
- RAM-Spitzenwert: ~1430 MB, minimaler freier RAM: 5203 MB.
- 8 Testskript-Fehler gefunden und behoben (docs/65 §3).
- Einschränkung: `FoodLevel` via Serverbefehl in MC 26.3 nicht setzbar; Workaround entwickelt.

## 3. Ausstehende Prüfungen

Für den Abschluss erforderlich (in dieser Reihenfolge):
1. ✅ s4.2 Essen-Test-Fix verifiziert (food 8→20).
2. ✅ 60-Minuten-Stabilitätstest bestanden (30 Zyklen, heap stabil).
3. ✅ Vollständige Regression M1–M16 bestanden (47/47 Schritte exit=0).
4. ✅ Keine Fehlerkorrekturen erforderlich (keine Regression, keine neuen Fehler).
5. **[O]** Manuelle Spielabnahme durch Benutzer (Anleitung: https://claude.ai/artifact/RzTT6uVPHCzfpbFpr2ASkR).
6. **[O]** Merge nach `main`.

## 4. Speicherverwaltung (gemessene Daten)

| Messung | Wert |
|---|---|
| RAM-Schwelle für Teststart | 6800 MB freier RAM |
| Gemessener Peak-Verbrauch | ~1430 MB (Projekt) |
| Gemessener Gesamt-Overhead | ~1977 MB (inkl. Server, Gradle) |
| Minimaler freier RAM während Tests | 5203 MB (s2) |
| Freier RAM vor Teststart | 7156–7295 MB (vorherige Sitzung) |

Puffer zwischen Schwelle und tatsächlichem Minimum: ~5385 MB – komfortabel.
