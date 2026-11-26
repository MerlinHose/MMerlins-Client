# 66 – Abschlussbericht M16 (Stand 2026-11-26): teilweise abgeschlossen

**Branch:** `m16-gameplay-qa`  
**Status: M16 ist teilweise abgeschlossen. Spielbarkeitstests stehen aus (zu wenig freier RAM beim Start).**

Merge nach `main` noch nicht freigegeben.

## 1. Ergebnisübersicht

| Prüfung | Ergebnis |
|---|---|
| Testplan docs/63 | ✅ abgeschlossen |
| Fahrzeugabweichung M14/M15 bestätigt | ✅ unkritisch (coupled-criterion, docs/63 §1.3) |
| M16-Testskripte (s1–s5, soak) | ✅ erstellt |
| M16-Regressionsskript (Schritte 43–47) | ✅ erstellt |
| Survival-Test s1 (Verbinden, Bewegung, Holz) | [O] – ausstehend |
| Survival-Test s2 (Crafting) | [O] – ausstehend |
| Survival-Test s3 (Blöcke, Kiste) | [O] – ausstehend |
| Survival-Test s4 (Kampf, Respawn) | [O] – ausstehend |
| Survival-Test s5 (Reconnect) | [O] – ausstehend |
| Längere Spielsitzungen (30/20/60 min) | [O] – ausstehend |
| Manuelle Spielertests | [O] – ausstehend |
| Vollständige Regression M1–M16 | [O] – ausstehend |

## 2. Vorbereitung (Phase 1)

- Branch `m16-gameplay-qa` erstellt (Basis: `main` = `4724f0e`).
- Testplan docs/63: Testmatrix mit 60+ Prüfungen in 8 Kategorien.
- Fahrzeugabweichung aus M14/M15 (boat_into_boat, coupled-criterion) bestätigt und unkritisch eingestuft.
- 7 Testskripte neu erstellt: `m16-survival.sh`, `m16-soak.sh`, `m16/s1-s5.sh`.
- Regressionsskript `m16-regression.sh`: 42 M1–M14-Schritte + 5 neue M16-Schritte (43–47).

## 3. Ausstehende Prüfungen

Für den Abschluss erforderlich:
1. Ausreichend freier RAM (≥ 6.800 MB) für Testläufe.
2. Survival-Tests s1–s5 (automatisiert).
3. Längere Spielsitzungen (Stabilitätstest 60 min, Survival 30 min, Creative 20 min).
4. Manueller Spielertest mit dem Benutzer.
5. Eventuelle Fehlerkorrekturen.
6. Vollständige Regression M1–M16 (47 Schritte).
7. Merge nach `main`.

## 4. Speicherstrategie

Wie in M15: MIN_FREE = 6.800 MB, Server 1 GB, Vanilla-Client 1,5 GB, ein Prozess gleichzeitig, Vordergrundüberwachung.
