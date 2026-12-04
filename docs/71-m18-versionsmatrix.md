# docs/71 – M18: Protokoll- und Versionsmatrix

## Stand: 2026-12-04

Quelle der Protokollnummern: minecraft.wiki/w/Protocol_version (verifiziert 2026-12-04).

---

## Versionsmatrix

Legende:
- **Nicht untersucht** – Datengenerator-Ausgabe noch nicht ausgewertet
- **Analysiert** – Paket-ID-Tabelle bekannt, kein Adapter implementiert
- **Status-Ping funktioniert** – Status-Abfrage getestet
- **Login funktioniert** – Handshake bis login_finished getestet
- **Welt wird geladen** – Join Game und Chunk-Empfang getestet
- **Grundlegendes Gameplay funktioniert** – Bewegung, Blöcke, Inventar getestet
- **Vollständige MVS-Regression bestanden** – alle 14 Pflichtschritte (Phase 9) getestet

| Protokoll | Minecraft-Version(en) | Adapter | Status |
|---|---|---|---|
| 764 | 1.20.2 | — | Nicht untersucht |
| 765 | 1.20.3–1.20.4 | — | Nicht untersucht |
| 766 | 1.20.5–1.20.6 | — | Nicht untersucht |
| 767 | 1.21–1.21.1 | — | Nicht untersucht |
| 768 | 1.21.2–1.21.3 | — | Nicht untersucht |
| 769 | 1.21.4 | — | Nicht untersucht |
| 770 | 1.21.5 | — | Nicht untersucht |
| 771 | 1.21.6 | — | Nicht untersucht |
| 772 | 1.21.7–1.21.8 | — | Nicht untersucht |
| 773 | 1.21.9–1.21.10 | — | Nicht untersucht |
| 774 | 1.21.11 | — | Nicht untersucht |
| 775 | 26.1.x | — | Nicht untersucht |
| 776 | 26.2 | ProtocolAdapterV776 (geplant) | Nicht untersucht |
| **777** | **26.3** | **ProtocolAdapterV777** | **Vollständige MVS-Regression bestanden** |

---

## Nächster Schritt: Protokoll 776 (Minecraft 26.2)

Die Implementierung des ersten Adapters für eine ältere Version beginnt mit 26.2 (Protokoll 776),
da es dem nativen 26.3 am nächsten liegt.

### Voraussetzung: Paket-ID-Tabelle

Für `packets-776.txt` muss der Datengenerator von Minecraft 26.2 ausgeführt werden:

```bash
# 26.2 Server-JAR herunterladen (Mojang Launcher oder minecraft.wiki/w/Java_Edition_26.2)
# Platzieren unter: server/versions/26.2/server-26.2.jar
java -DbundledReactions=false -cp server/versions/26.2/server-26.2.jar \
  net.minecraft.data.Main --reports --output analysis/runtime-logs/reports-26.2/

# Ergebnis: analysis/runtime-logs/reports-26.2/reports/packets.json
# Daraus: client/src/main/resources/protocol/packets-776.txt erstellen
```

Das Format entspricht dem bestehenden `packets-777.txt`:
```
# Paket-IDs Minecraft 26.2 / Protokoll 776
# Format: state direction id name
handshake serverbound 0 minecraft:intention
...
```

### Bekannte Unterschiede 776 → 777 (noch zu verifizieren)

Zwischenversion zwischen zwei regulären Releases; der Umfang der Paket-ID-Änderungen
ist erst nach dem Datengenerator-Lauf bekannt. Erfahrungsgemäß sind die Unterschiede
zwischen aufeinanderfolgenden Releases gering (neue Pakete am Ende, verschobene IDs).

---

## Versionserkennungs-Infrastruktur (Phase 3, implementiert 2026-12-04)

Die `ServerVersionDetector`-Klasse liefert für jeden lokalen Testserver:

| Protokoll | Versionsname (Server) | Ping | Bekannte Version | Adapter | Kompatibilität |
|---|---|---|---|---|---|
| 777 | 26.3 | < 5 ms | V777 (26.3) | ProtocolAdapterV777 | Unterstützt |
| 776 | 26.2 | < 5 ms | V776 (26.2) | — | Bekannte Version, Adapter fehlt |
| 764 | 1.20.2 | < 5 ms | V764 (1.20.2) | — | Bekannte Version, Adapter fehlt |

---

## Hinweise zur Versionszuordnung

Mehrere Minecraft-Releases können dieselbe Protokollnummer verwenden, wenn Mojang
keine Breaking Changes im Netzwerkprotokoll eingeführt hat:
- 1.20.3 und 1.20.4 → Protokoll 765
- 1.20.5 und 1.20.6 → Protokoll 766
- 1.21 und 1.21.1 → Protokoll 767
- 1.21.2 und 1.21.3 → Protokoll 768
- 1.21.7 und 1.21.8 → Protokoll 772
- 1.21.9 und 1.21.10 → Protokoll 773
- 26.1, 26.1.1 und 26.1.2 → Protokoll 775
