package dev.mcresearch.protocolclient.protocol.mvs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProtocolVersionTest {

    @Test
    void currentIsV777() {
        assertEquals(ProtocolVersion.V777, ProtocolVersion.CURRENT);
        assertEquals(777, ProtocolVersion.CURRENT.number());
    }

    @Test
    void fromNumberReturnsCorrectVersion() {
        assertEquals(ProtocolVersion.V764, ProtocolVersion.fromNumber(764));
        assertEquals(ProtocolVersion.V776, ProtocolVersion.fromNumber(776));
        assertEquals(ProtocolVersion.V777, ProtocolVersion.fromNumber(777));
    }

    @Test
    void fromNumberReturnsNullForUnknown() {
        assertNull(ProtocolVersion.fromNumber(0));
        assertNull(ProtocolVersion.fromNumber(778));
        assertNull(ProtocolVersion.fromNumber(763));
    }

    @Test
    void allVersionsHaveUniqueNumbers() {
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (ProtocolVersion v : ProtocolVersion.values()) {
            assertTrue(seen.add(v.number()), "Duplicate protocol number: " + v.number());
        }
    }

    @Test
    void versionsAreSorted() {
        ProtocolVersion[] versions = ProtocolVersion.values();
        for (int i = 1; i < versions.length; i++) {
            assertTrue(versions[i].number() > versions[i - 1].number(),
                "Version ordering broken at index " + i);
        }
    }

    @Test
    void rangeCoversExpectedMinAndMax() {
        assertEquals(764, ProtocolVersion.values()[0].number());
        assertEquals(777, ProtocolVersion.values()[ProtocolVersion.values().length - 1].number());
    }

    @Test
    void knownMinecraftVersionStrings() {
        assertEquals("1.20.2", ProtocolVersion.V764.minecraftVersions());
        assertEquals("26.3", ProtocolVersion.V777.minecraftVersions());
        assertEquals("26.2", ProtocolVersion.V776.minecraftVersions());
        assertEquals("1.21.11", ProtocolVersion.V774.minecraftVersions());
    }

    @Test
    void toStringContainsNumberAndVersion() {
        String s = ProtocolVersion.V777.toString();
        assertTrue(s.contains("777"), "toString missing protocol number");
        assertTrue(s.contains("26.3"), "toString missing version name");
    }
}
