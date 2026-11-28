# 66 – Abschlussbericht M16 (Stand 2026-11-28): teilweise abgeschlossen

**Branch:** `m16-gameplay-qa`  
**Letzter Commit:** `64f43c0`  
**Status: S1–S5 bestanden. Soak, Regression und manuelle Spielabnahme ausstehend.**

Merge nach `main` noch nicht freigegeben.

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
| Survival-Test s4 (Kampf, Respawn) | ✅ 13/13 bestanden |
| Survival-Test s5 (Reconnect) | ✅ 9/9 bestanden |
| s4.2 Essen-Test (verbessert) | [O] – Fix erstellt, Verifikation ausstehend |
| 60-Minuten-Stabilitätstest | [O] – ausstehend |
| Manuelle Spielabnahme | [O] – Anleitung erstellt, Durchführung ausstehend |
| Vollständige Regression M1–M16 | [O] – ausstehend |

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
1. s4.2 Essen-Test-Fix verifizieren (RAM ≥ 6800 MB).
2. 60-Minuten-Stabilitätstest (`bash analysis/tools/m16-soak.sh m16-soak1`).
3. Vollständige Regression M1–M16 (`bash analysis/tools/m16-regression.sh`).
4. Eventuelle Fehlerkorrekturen aus Soak/Regression.
5. Manuelle Spielabnahme durch Benutzer.
6. Merge nach `main`.

## 4. Speicherverwaltung (gemessene Daten)

| Messung | Wert |
|---|---|
| RAM-Schwelle für Teststart | 6800 MB freier RAM |
| Gemessener Peak-Verbrauch | ~1430 MB (Projekt) |
| Gemessener Gesamt-Overhead | ~1977 MB (inkl. Server, Gradle) |
| Minimaler freier RAM während Tests | 5203 MB (s2) |
| Freier RAM vor Teststart | 7156–7295 MB (vorherige Sitzung) |

Puffer zwischen Schwelle und tatsächlichem Minimum: ~5385 MB – komfortabel.
