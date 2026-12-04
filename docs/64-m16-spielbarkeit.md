# 64 – M16 Spielbarkeit (Stand 2026-11-28): teilweise abgeschlossen

**Branch:** `m16-gameplay-qa`  
**Letzter Commit:** `1fe5354`  
**Status: S1–S5 (60/60), Soak (30/30 Zyklen) und Regression (47/47) bestanden. Manuelle Spielabnahme ausstehend.**

Kennzeichnung: **[G]** gemessen/automatisch geprüft, **[E]** begründete Abweichung, **[O]** offen, **[M]** manueller Test.

## 1. Phase 2 – Survival-Spielablauf

Skript: `analysis/tools/m16-survival.sh`, Szenarien `m16/s1`–`s5`.

| Schritt | Prüfung | Ergebnis | RAM-Peak | RAM-Min |
|---|---|---|---|---|
| S1 | Verbinden, Bewegung, Holz abbauen | ✅ 12/12 [G] | 1415 MB | 5203 MB |
| S2 | Crafting-Workflow | ✅ 10/10 [G] | 1415 MB | 5203 MB |
| S3 | Blockabbau, Platzieren, Kiste | ✅ 15/15 [G] | 1395 MB | 5625 MB |
| S4 | Kampf, Schaden, Respawn | ✅ 14/14 [G] | 1400 MB | 5017 MB |
| S5 | Trennen und erneut verbinden | ✅ 9/9 [G] | 1429 MB | 5619 MB |
| Soak | 60-Minuten-Stabilitätstest | ✅ OK [G] – 30 Zyklen, kein Absturz | 1455 MB | 5923 MB |
| S18 | Sichtbare Darstellung | [O] – manueller Test ausstehend [M] | — | — |
| S19 | Flüssige Spielerfahrung | [O] – manueller Test ausstehend [M] | — | — |

**Einschränkung S4 Essen-Test:** `data modify entity <player> FoodLevel` ist in MC 26.3 für Spieler-NBT nicht schreibbar. Workaround: `effect give hunger 30 50` (15s) → FoodLevel sank von 20 auf 8; Brot verzehrt (food 8→20) [G]. Vollständig bestanden.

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
| Stabilitätstest (soak-survival) | 60 min | ✅ OK – 30 Zyklen, health=20 durchgängig, kein Absturz |

**Soak-Messungen:**
- Heap-Spitze: 1455 MB; startet bei 1371 MB, stabilisiert bei ~1437–1447 MB (kein Trend nach oben)
- Freier RAM (min): 5923 MB; Schwankungsbereich 5909–6147 MB (stabil)
- `moved-too-quickly`: 0 — kein Positions-Korrektur durch Server
- Externe Verbindungen: 0
- Server-„Fehler": 16 Zeilen – ausschließlich `MinecraftClientException: Services unavailable` (Mojang-Auth-Mock nicht aktiv, erwartet, in allen Tests identisch)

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
