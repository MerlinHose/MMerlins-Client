# 64 – M16 Spielbarkeit (Stand 2026-11-26): in Bearbeitung

**Branch:** `m16-gameplay-qa`  
**Status: Phase 1 abgeschlossen (Testplan docs/63). Tests noch nicht durchgeführt (zu wenig freier RAM).**

Dieser Bericht wird nach den Testläufen vervollständigt.

Kennzeichnung: **[G]** gemessen/automatisch geprüft, **[E]** begründete Abweichung, **[O]** offen, **[M]** manueller Test.

## 1. Phase 2 – Survival-Spielablauf

Skript: `analysis/tools/m16-survival.sh`, Szenarien `m16/s1`–`s5`.

| Schritt | Prüfung | Ergebnis |
|---|---|---|
| S1 | Verbinden, Bewegung, Holz abbauen | [O] – noch nicht durchgeführt |
| S2 | Crafting-Workflow | [O] |
| S3 | Blockabbau, Platzieren, Kiste | [O] |
| S4 | Kampf, Schaden, Respawn | [O] |
| S5 | Trennen und erneut verbinden | [O] |
| S18 | Sichtbare Darstellung | [O] – manueller Test ausstehend [M] |
| S19 | Flüssige Spielerfahrung | [O] – manueller Test ausstehend [M] |

## 2. Phase 3 – Spielmechaniken

Bestehende Abdeckung durch M1–M15-Regression (42 Schritte):
- Bewegung: M11-Kurse (22+21+22 Szenarien, bitgenau).
- Inventar/Crafting: M8-Regression (s1–s6).
- Kampf/Survival: M10-Regression (k1–k4, Vanilla-Vergleich).
- Entities/Fahrzeuge: M14-Regression (Grafik, Fahrzeuge, Leistung, Bilder).

Neue M16-Prüfungen: s1–s5 (automatisiert, offen).

Manuelle Tests noch ausstehend: Entity-Animationen [M], HUD-Darstellung [M], Chunkgrenzen [M].

## 3. Phase 4 – Längere Spielsitzungen

Skript: `analysis/tools/m16-soak.sh`.

| Sitzung | Dauer | Ergebnis |
|---|---|---|
| Survival | 30 min | [O] |
| Creative | 20 min | [O] |
| Stabilitätstest | 60 min | [O] |

## 4. Phase 5 – Bedienbarkeit

| Prüfung | Ergebnis |
|---|---|
| Hauptmenü verständlich | [O] – manueller Test [M] |
| Inventarbedienung | [O] |
| Mausgefühl und Kamera | [O] |
| Angriffsreaktion | [O] |
| Blockabbau-Feedback | [O] |
| HUD und Textlesbarkeit | [O] |
| Fehlermeldungen | [O] |
| Auflösungsanpassung | [O] |

## 5. Bekannte Einschränkungen (aus M1–M15)

Vollständige Liste: docs/63 §1.2.

- Kein Sound/Audio
- Keine echte Microsoft-Authentifizierung (M19)
- Kein Controller (M17)
- Kein Multi-Version-System (M18)
- Rüstungsleiste im HUD noch nicht bestätigt
- Wetter: begrenzte Partikeldarstellung
- Experience-/Levelanzeige im HUD noch nicht geprüft
