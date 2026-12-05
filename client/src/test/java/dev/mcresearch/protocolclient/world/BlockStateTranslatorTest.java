package dev.mcresearch.protocolclient.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Verifiziert die Blockstate-Übersetzungstabellen für V770–V776 → V777.
 * Konkrete Block-IDs gemäß Datengenerator-Auswertung (2026-12-05).
 */
class BlockStateTranslatorTest {

    @Test
    void v777ReturnsNull() {
        assertNull(BlockStateTranslator.load(777), "Protokoll 777 braucht keine Übersetzung");
        assertNull(BlockStateTranslator.load(778), "Zukünftige Protokolle brauchen keine Übersetzung");
    }

    @Test
    void v770TableHasCorrectLength() {
        int[] t = BlockStateTranslator.load(770);
        assertNotNull(t);
        assertEquals(27914, t.length, "V770 hat 27914 Block-States");
    }

    @Test
    void v772TableHasCorrectLength() {
        int[] t = BlockStateTranslator.load(772);
        assertNotNull(t);
        assertEquals(27946, t.length, "V772 hat 27946 Block-States");
    }

    @Test
    void v773TableHasCorrectLength() {
        int[] t = BlockStateTranslator.load(773);
        assertNotNull(t);
        assertEquals(29671, t.length, "V773 hat 29671 Block-States");
    }

    @Test
    void v774UsesV773Table() {
        int[] t773 = BlockStateTranslator.load(773);
        int[] t774 = BlockStateTranslator.load(774);
        assertNotNull(t773);
        assertNotNull(t774);
        assertEquals(29671, t773.length, "V773 hat 29671 Block-States");
        assertEquals(29671, t774.length, "V774 hat 29671 Block-States (identisch mit V773)");
    }

    @Test
    void v770StoneTranslatesTo1() {
        int[] t = BlockStateTranslator.load(770);
        // minecraft:stone: ID 1 in V770 und V777 (stabile ID)
        assertEquals(1, t[1], "Stone ID 1 bleibt in V777 ID 1");
    }

    @Test
    void v770BedrockTranslatesTo88() {
        int[] t = BlockStateTranslator.load(770);
        // V770 bedrock=85, V777 bedrock=88 (3 neue States dazwischen eingefügt)
        assertEquals(88, t[85], "V770 bedrock (ID 85) → V777 bedrock (ID 88)");
    }

    @Test
    void v770GrassAndDirtStable() {
        int[] t = BlockStateTranslator.load(770);
        // grass_block und dirt haben zufällig stabile IDs (8, 9, 10)
        assertEquals(8, t[8], "grass_block snowy=true: ID 8 bleibt");
        assertEquals(9, t[9], "grass_block snowy=false: ID 9 bleibt");
        assertEquals(10, t[10], "dirt: ID 10 bleibt");
    }

    @Test
    void translateWithNullReturnsOriginal() {
        // null = kein Übersetzungsbedarf (Protokoll 777)
        assertEquals(42, BlockStateTranslator.translate(null, 42));
        assertEquals(0, BlockStateTranslator.translate(null, 0));
    }

    @Test
    void translateOutOfBoundsReturnsAir() {
        int[] t = BlockStateTranslator.load(770);
        // ID größer als Tabellengröße → 0 (Luft)
        assertEquals(0, BlockStateTranslator.translate(t, 99999));
    }

    @Test
    void v771UsesV772Table() {
        // V771 (1.21.6) wird auf V772-Tabelle gemappt (keine separat profilierten V771-Daten)
        int[] t771 = BlockStateTranslator.load(771);
        int[] t772 = BlockStateTranslator.load(772);
        assertNotNull(t771);
        assertNotNull(t772);
        // V771 nutzt V772-Tabelle: selbe Länge und selbe Einträge
        assertEquals(t772.length, t771.length, "V771 und V772 haben gleiche Tabellengröße");
        assertEquals(t772[85], t771[85], "Bedrock-Übersetzung identisch in V771/V772-Tabellen");
    }
}
