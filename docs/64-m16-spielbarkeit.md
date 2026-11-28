# 64 – M16 Spielbarkeit (Stand 2026-11-28): teilweise abgeschlossen

**Branch:** `m16-gameplay-qa`  
**Letzter Commit:** `64f43c0`  
**Status: S1–S5 bestanden (59/59). Soak, Regression und manuelle Spielabnahme ausstehend.**

Kennzeichnung: **[G]** gemessen/automatisch geprüft, **[E]** begründete Abweichung, **[O]** offen, **[M]** manueller Test.

## 1. Phase 2 – Survival-Spielablauf

Skript: `analysis/tools/m16-survival.sh`, Szenarien `m16/s1`–`s5`.

| Schritt | Prüfung | Ergebnis | RAM-Peak | RAM-Min |
|---|---|---|---|---|
| S1 | Verbinden, Bewegung, Holz abbauen | ✅ 12/12 [G] | 1415 MB | 5203 MB |
| S2 | Crafting-Workflow | ✅ 10/10 [G] | 1415 MB | 5203 MB |
| S3 | Blockabbau, Platzieren, Kiste | ✅ 15/15 [G] | 1395 MB | 5625 MB |
| S4 | Kampf, Schaden, Respawn | ✅ 13/13 [G] | 1417 MB | 5592 MB |
| S5 | Trennen und erneut verbinden | ✅ 9/9 [G] | 1429 MB | 5619 MB |
| Soak | 60-Minuten-Stabilitätstest | [O] – ausstehend | — | — |
| S18 | Sichtbare Darstellung | [O] – manueller Test ausstehend [M] | — | — |
| S19 | Flüssige Spielerfahrung | [O] – manueller Test ausstehend [M] | — | — |

**Einschränkung S4 Essen-Test:** `data modify entity <player> FoodLevel` ist in MC 26.3 für Spieler-NBT nicht schreibbar. Workaround via Hunger-Effekt (amplifier 50, 15s) erarbeitet; Verifikation des Fixes ausstehend (RAM-Limit).  
Frühere Testdurchläufe prüften nur EAT-Befehlsausführung (nicht FoodLevel-Änderung) [E].

## 2. Phase 3 – Spielmechaniken

Bestehende Abdeckung durch M1–M15-Regression (42 Schritte):
- Bewegung: M11-Kurse (22+21+22 Szenarien, bitgenau).
- Inventar/Crafting: M8-Regression (s1–s6).
- Kampf/Survival: M10-Regression (k1–k4, Vanilla-Vergleich).
- Entities/Fahrzeuge: M14-Regression (Grafik, Fahrzeuge, Leistung, Bilder).

Neue M16-Prüfungen: s1–s5 (automatisiert, **bestanden**).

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
