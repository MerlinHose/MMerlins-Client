package dev.mcresearch.protocolclient.protocol.mvs;

/**
 * Distinct reguläre Minecraft-Java-Protokollnummern im unterstützten MVS-Bereich (764–777).
 * Versionen, die dieselbe Protokollnummer teilen (z.B. 1.21 und 1.21.1 → 767), sind zu einem Eintrag zusammengefasst.
 * Quelle: minecraft.wiki/w/Protocol_version (verifiziert 2026-12-04).
 */
public enum ProtocolVersion {
    V764(764, "1.20.2"),
    V765(765, "1.20.3–1.20.4"),
    V766(766, "1.20.5–1.20.6"),
    V767(767, "1.21–1.21.1"),
    V768(768, "1.21.2–1.21.3"),
    V769(769, "1.21.4"),
    V770(770, "1.21.5"),
    V771(771, "1.21.6"),
    V772(772, "1.21.7–1.21.8"),
    V773(773, "1.21.9–1.21.10"),
    V774(774, "1.21.11"),
    V775(775, "26.1.x"),
    V776(776, "26.2"),
    V777(777, "26.3");

    /** Aktuelle native Version des Merlin Clients. */
    public static final ProtocolVersion CURRENT = V777;

    private final int number;
    private final String minecraftVersions;

    ProtocolVersion(final int number, final String minecraftVersions) {
        this.number = number;
        this.minecraftVersions = minecraftVersions;
    }

    /** Protokollnummer (z.B. 777). */
    public int number() {
        return this.number;
    }

    /** Zugehörige Minecraft-Release(s), z.B. "1.21.9–1.21.10". */
    public String minecraftVersions() {
        return this.minecraftVersions;
    }

    /** Liefert die Version zur Protokollnummer oder {@code null} wenn unbekannt. */
    public static ProtocolVersion fromNumber(final int number) {
        for (ProtocolVersion v : values()) {
            if (v.number == number) {
                return v;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return this.minecraftVersions + " (Protokoll " + this.number + ")";
    }
}
