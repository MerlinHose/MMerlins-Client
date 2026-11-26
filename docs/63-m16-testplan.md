# 63 – Testplan M16: Vollständiger Spielbarkeitstest (Stand 2026-11-26)

**Branch:** `m16-gameplay-qa`  
**Basis:** `main` = `4724f0e` (M15-Abschluss)  
**Nicht begonnen:** Spielbarkeitstests, Fehlerkorrekturen, Merge.

Kennzeichnung: **[A]** automatisierter Test, **[R]** realer GUI-/OS-Eingabetest, **[V]** Vergleich mit Vanilla, **[M]** manueller Spielertest, **[N]** noch nicht implementierte Funktion.

---

## 1. Bestandsaufnahme implementierter Systeme

### 1.1 Implementierte Pakete (M1–M15)

| Paket / Klasse | Beschreibung | Seit |
|---|---|---|
| `physics/PlayerPhysics` | Vollständige Spielerbewegungsphysik | M5 |
| `physics/SpecialMovement` | Sonderbewegung: Schwimmen, Leitern, Ranken, Eis, Schleimblock, Honigblock, Spinnweben, Lava | M11 |
| `physics/BoatPhysics` | Bootphysik | M14 |
| `physics/HorsePhysics` | Pferdesteuerung | M14 |
| `physics/CollisionWorld` | Kollision mit Blöcken und Entities | M5 |
| `world/WorldState` | Weltzustand, Chunk-Verwaltung | M4 |
| `world/BlockInteraction` | Blockabbau, Blockplatzierung | M7 |
| `session/ClientSession` | Vollständige Sitzungsverwaltung | M2+ |
| `session/PlayerInventory` | Inventar, Hotbar | M8 |
| `session/InventoryController` | Shift-Click, Drag-and-Drop, 2×2/3×3-Crafting | M8 |
| `session/ContainerView` | Kisten, Fässer, Öfen | M8 |
| `session/PlayerSurvivalState` | Gesundheit, Hunger, Rüstungswert, Statuseffekte | M10 |
| `session/BlockInteraction` | Raycast, Abbau-Timing | M7 |
| `entity/EntityManager` | Entity-Verwaltung (Spawn/Remove/Update) | M9 |
| `entity/ClientEntity` | Entity-Zustand, Interpolation | M9 |
| `entity/EntityAnimators` | Animationen | M14 |
| `entity/PassengerSeats` | Passagier-/Fahrzeuglogik | M14 |
| `view/SectionMesher` | Chunk-Meshing | M6 |
| `view/BlockModelProvider` | Blockmodelle aus Ressourcenpaket | M6 |
| `view/EntityModels` | Entity-Modelle, Skins | M14 |
| `view/ParticleSystem` | Partikeldarstellung | M12 |
| `view/Lightmap` / `BlockLighter` | Beleuchtung | M12 |
| `view/BiomeColors` | Biom-Farben (Gras, Blätter, Wasser) | M12 |
| `view/FlameGeometry` | Feuer-Rendering | M14 |
| `view/ColorModels` | Transparenz, Wasser | M12 |
| `auth/*` | Microsoft-Auth-Kette (simuliert), Offline-Modus | M13 |
| `ui/screen/MainMenuScreen` | Hauptmenü | M15 |
| `ui/screen/SettingsScreen` | Einstellungen, Tastenbelegung | M15 |
| `ui/screen/MultiplayerScreen` | Serverliste | M15 |
| `ui/screen/PauseScreen` | Pausenmenü | M15 |
| `ui/screen/LoginScreen` | Anmeldebildschirm | M15 |
| `input/InputManager` | Tastatur-/Mausabstraktion | M15 |
| `input/KeyBindings` | Konfigurierbare Tastenbelegungen | M15 |
| `net/Connection` / `PacketChannel` | Netzwerkprotokoll, Kompression, Verschlüsselung | M2–M3 |
| `protocol/codec/*` | Paketcodierung, NBT, JSON | M3 |

### 1.2 Bekannte Einschränkungen M1–M15

| Einschränkung | Art | Seit |
|---|---|---|
| Kein Sound / Audio | Funktion nicht implementiert [N] | – |
| Keine echte Microsoft-Authentifizierung | Zurückgestellt bis M19 [N] | M13 |
| Kein Controller (input4j) | Zurückgestellt bis M17 [N] | M15 |
| Kein Multi-Version-System | Zurückgestellt bis M18 [N] | – |
| Rüstung: Schadensreduktion implementiert, optische Rüstungsleiste noch nicht im HUD | Teilweise implementiert | M10 |
| Wetter: Precipitation-Klasse vorhanden, Partikeldarstellung begrenzt | Teilweise [N] | M12 |
| Experience-/Levelanzeige im HUD offen | Noch nicht geprüft | M12 |
| Einzelne Ausreißer-Frames (> 33 ms, ~6/6 min) | Bekannte Anomalie (GC/OS), unkritisch [E] | M12 |
| Vanilla-Messumgebung streut stark (46–60 FPS, 1 %-Low) | Messartefakt, nicht Clientfehler [E] | M14 |

### 1.3 Fahrzeugabweichung M14/M15 – Bestätigung

**M14 (Lauf `m14-vehicle9`, Schritt 39 der M14-Regression):** 16/16 Szenarien, 1125/1125 Ticks streng bitgenau.

**M15 (Schritt 39 der M15-Regression):** 16/16 Szenarien, 1125/1125 Ticks verglichen; **15 bitgenau**, **1 Szenario `boat_into_boat` → coupled-criterion OK**.

**Erklärung:** Das `boat_into_boat`-Szenario hängt vom Server-Timing des Kontakt- und Freigabeticks ab. Das „coupled criterion" wurde in M14 §3.2 als einzig möglicher Vergleich für nicht deterministisch beeinflusste Szenarien eingeführt: Bis einschließlich Kontakt bitgenau, Freigabe im gemessenen Vanilla-Bereich [34, 37], Abweichung ≤ 0,6104 (gemessen). Vanilla selbst zeigt in 8 Wiederholungen dieselbe Streuung.

**Bewertung:** Unkritisch. Die Abweichung ist serverzeitabhängig und tritt in denselben Grenzen auch beim unveränderten Vanilla-Client auf. Der Clientcode ist korrekt.

---

## 2. Testmatrix M16

### 2.1 Survival-Spielablauf (Phase 2)

| # | Prüfung | Kategorie | Automatisierbar |
|---|---|---|---|
| S1 | Client starten, Hauptmenü erscheint | [A][R] | Ja |
| S2 | Über Hauptmenü mit lokalem Server verbinden | [A][R] | Ja |
| S3 | Weltorientierung (Blick, Position, Chunks geladen) | [R] | Teilweise |
| S4 | Laufen, Springen, Sprinten, Schleichen | [A][R][V] | Ja (Physik-Tick-Vergleich vorhanden) |
| S5 | Holz abbauen (Timing, Inventarerhalt) | [A][R] | Ja |
| S6 | 2×2-Crafting-Rezept ausführen (Bretter → Stöcke) | [A][R] | Ja |
| S7 | Werkzeuge herstellen (3×3, Steinartefakte) | [A][R] | Ja |
| S8 | Stein und weitere Blöcke abbauen | [A][R] | Ja |
| S9 | Blöcke platzieren | [A][R] | Ja |
| S10 | Kiste herstellen und verwenden | [A][R] | Ja |
| S11 | Gegenstände aufnehmen (Drop) und ablegen | [A][R] | Ja |
| S12 | Nahrung sammeln und essen (Hunger) | [A] | Ja |
| S13 | Gegen Kreatur kämpfen (Angriff, Knockback) | [A] | Ja |
| S14 | Schaden erhalten, Rüstung wählen, Heilen | [A] | Teilweise |
| S15 | Sterben und Respawnen | [A] | Ja |
| S16 | Server trennen | [A][R] | Ja |
| S17 | Erneut verbinden, Weltzustand prüfen | [A][R] | Ja |
| S18 | Sichtbare Darstellung der Welt (Texturen, Beleuchtung, HUD) | [M] | Nein – menschliches Urteil nötig |
| S19 | Flüssige Spielerfahrung, Bildrate subjektiv | [M] | Nein – menschliches Urteil nötig |

### 2.2 Bewegung (Phase 3)

| # | Prüfung | Kategorie |
|---|---|---|
| B1 | Normales Laufen, Drehung | [A][V] |
| B2 | Sprinten und Schleichen | [A][V] |
| B3 | Springen (Höhe = Vanilla-Sprunghöhe) | [A][V] |
| B4 | Schwimmen (Wasser) | [A][V] |
| B5 | Lava-Physik | [A][V] |
| B6 | Leitern und Ranken | [A][V] |
| B7 | Eis (Gleitreibung) | [A][V] |
| B8 | Schleimblock (Springen) | [A][V] |
| B9 | Honigblock (Gleiten) | [A][V] |
| B10 | Spinnweben (Verlangsamung) | [A][V] |
| B11 | Kollision mit Blöcken (kein Durchdringen) | [A][V] |
| B12 | Entity-Kollision | [A][V] |
| B13 | Schwimmen subjektiv beurteilt | [M] |

Bestehende Abdeckung: M11-Kurs Bewegung (22 Szenarien, 1210 Ticks bitgenau), M11-Kurs Flüssigkeiten (21 Szenarien, 2305 Ticks bitgenau), M11-Kurs Blöcke (22 Szenarien, 1863 Ticks bitgenau).

### 2.3 Inventar und Crafting (Phase 3)

| # | Prüfung | Kategorie |
|---|---|---|
| I1 | 2×2-Crafting | [A] |
| I2 | 3×3-Crafting | [A] |
| I3 | Shift-Click | [A] |
| I4 | Drag-and-Drop | [A] |
| I5 | Doppelklick (Stapel einsammeln) | [A] |
| I6 | Hotbar-Steuerung | [A][R] |
| I7 | Gegenstände fallen lassen (Q) | [A][R] |
| I8 | Kiste und Doppelkiste | [A] |
| I9 | Fässer | [A] |
| I10 | Öfen (Schmelzen) | [A] |
| I11 | Inventar-Darstellung (Slots, Symbole, Zahlen) | [M] |

Bestehende Abdeckung: M8-Regression Schritte 8–13 (Inventar s1–s6), M15-Realinput Schritt 6–8 (Inventar).

### 2.4 Kampf und Survival (Phase 3)

| # | Prüfung | Kategorie |
|---|---|---|
| K1 | Nahkampf-Angriff | [A] |
| K2 | Angriffsabklingzeit | [A][V] |
| K3 | Schaden | [A][V] |
| K4 | Rüstung (Schadensreduktion) | [A] |
| K5 | Rüstungsleiste im HUD | [M] |
| K6 | Lebenspunkte (Herzen im HUD) | [M] |
| K7 | Hunger (Nahrungsleiste im HUD) | [M] |
| K8 | Statuseffekte | [A][V] |
| K9 | Tod und Respawn | [A] |

Bestehende Abdeckung: M10-Regression Schritte 22–26 (k1–k4, Vanilla-Vergleich).

### 2.5 Entities und Fahrzeuge (Phase 3)

| # | Prüfung | Kategorie |
|---|---|---|
| E1 | Passive Tiere (Kuh, Schwein, Schaf) | [A] |
| E2 | Feindliche Kreaturen (Zombie, Skelett) | [A] |
| E3 | Entity-Kollisionen | [A][V] |
| E4 | Boote (einsteigen, steuern, aussteigen) | [A][V] |
| E5 | Pferde (einsteigen, zähmen, steuern) | [A][V] |
| E6 | Loren (Einsteigen, Mitfahren) | [A][V] |
| E7 | Passagierlogik (Sitz, Position) | [A] |
| E8 | Entity-Entfernung und Neuladen | [A] |
| E9 | Entity-Animationen (subjektiv) | [M] |

Bestehende Abdeckung: M14-Regression Schritte 38–42 (Grafik, Fahrzeuge gegen Vanilla, Leistung, Entity-Bilder).

### 2.6 Grafik (Phase 3)

| # | Prüfung | Kategorie |
|---|---|---|
| G1 | Tag/Nacht-Zyklus (Lichtübergang) | [A][V] |
| G2 | Wetter (Regen, Schnee) | [A][N] |
| G3 | Wasser und Lava (Rendering) | [A][V] |
| G4 | Biom-Farben (Gras, Blätter) | [A][V] |
| G5 | Beleuchtung (Block- und Himmelslicht) | [A][V] |
| G6 | Entity-Animationen | [A][V] |
| G7 | HUD (Herzen, Hunger, Hotbar, Fadenkreuz) | [M] |
| G8 | Inventaroberflächen | [M] |
| G9 | Renderdistanz (RD 2, RD 8) | [A] |
| G10 | Chunkgrenzen (keine sichtbaren Brüche) | [M] |

Bestehende Abdeckung: M12-Regression Schritte 34–36 (Funktion, HUD, Bildvergleich), M11-Grafik, M7-Grafik.

### 2.7 Längere Spielsitzungen (Phase 4)

| # | Sitzung | Kategorie |
|---|---|---|
| L1 | 30 min Survival mit regelmäßigen Aktionen | [A][M] |
| L2 | 20 min Creative (Fliegen, Platzieren, Zerstören) | [A][M] |
| L3 | 60 min Stabilitätstest mit Aktionsfolge | [A] |

Metriken je Sitzung: FPS/Framezeiten, Heap/GC, Netzwerk, Chunklade, Entity-Zahl, GUI-Reaktion.

### 2.8 Bedienbarkeit (Phase 5)

| # | Prüfung | Kategorie |
|---|---|---|
| U1 | Hauptmenü verständlich, navigierbar | [R][M] |
| U2 | Inventarbedienung (Maus + Tastatur) | [R][M] |
| U3 | Mausgefühl und Kamera | [R][M] |
| U4 | Angriffsreaktion, Interaktions-Feedback | [R][M] |
| U5 | Blockabbau-Feedback (Abbaufortschritt) | [M] |
| U6 | HUD- und Textlesbarkeit | [M] |
| U7 | Fehlermeldungen verständlich | [R] |
| U8 | Auflösungsanpassung (480p, 720p, 1080p) | [R] |

---

## 3. Testplan-Phasen und Reihenfolge

| Phase | Inhalt | Voraussetzung |
|---|---|---|
| Phase 1 | Testplanung, Testmatrix, bekannte Einschränkungen | ✅ (dieses Dokument) |
| Phase 2 | Survival-Spielablauf automatisiert + GUI | Phase 1 |
| Phase 3 | Spielmechaniken (Bewegung, Inventar, Kampf, Entities, Grafik) | Phase 2 |
| Phase 4 | Längere Spielsitzungen mit Performance-Messung | Phase 3 |
| Phase 5 | Bedienbarkeitstest (manuell) | Phase 3 |
| Phase 6 | Fehlerkorrekturen (falls gefunden) | Phase 2–5 |
| Phase 7 | Performance-Regression, vollständige M1–M15-Regression | Phase 6 |
| Phase 8 | Dokumentation (docs/64–66) | Phase 7 |
| Phase 9 | Merge nach main | Phase 8 |

---

## 4. Speicherstrategie (unverändert)

- Mindestens **6.800 MB** freier RAM vor ressourcenintensiven Testgruppen.
- Server: 1 GB, Vanilla-Client: 1.536 MB.
- Einen Testprozess gleichzeitig, im Vordergrund überwachen.
- Logs und Ergebnisse dauerhaft speichern.
- Keine fremden Prozesse beenden, keine Speicherschutzmechanismen deaktivieren.
- Gradle-Daemons nach jedem schweren Schritt beenden.

---

## 5. Abgrenzung zu M17–M19

- **M16:** Spielbarkeit, Stabilität, Fehlerkorrekturen für M1–M15-Systeme.
- **M17:** input4j (Controller-Integration).
- **M18:** Multi-Version-System.
- **M19:** Echte Microsoft-Authentifizierung.

Kein dieser Bereiche wird in M16 implementiert.
