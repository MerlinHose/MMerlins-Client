package dev.mcresearch.protocolclient.protocol.mvs;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdapterRegistryTest {

    @Test
    void v777IsSupported() {
        assertTrue(AdapterRegistry.isSupported(777));
    }

    @Test
    void v776IsSupported() {
        assertTrue(AdapterRegistry.isSupported(776));
    }

    @Test
    void v773IsSupported() {
        assertTrue(AdapterRegistry.isSupported(773));
    }

    @Test
    void v774IsSupported() {
        assertTrue(AdapterRegistry.isSupported(774));
    }

    @Test
    void v775IsSupported() {
        assertTrue(AdapterRegistry.isSupported(775));
    }

    @Test
    void v772IsSupported() {
        assertTrue(AdapterRegistry.isSupported(772));
    }

    @Test
    void v771IsSupported() {
        assertTrue(AdapterRegistry.isSupported(771));
    }

    @Test
    void v770IsSupported() {
        assertTrue(AdapterRegistry.isSupported(770));
    }

    @Test
    void unknownProtocolNotSupported() {
        assertFalse(AdapterRegistry.isSupported(0));
        assertFalse(AdapterRegistry.isSupported(764));
        assertFalse(AdapterRegistry.isSupported(769));
        assertFalse(AdapterRegistry.isSupported(778));
    }

    @Test
    void forProtocolV777ReturnsAdapter() {
        Optional<ProtocolAdapter> adapter = AdapterRegistry.forProtocol(777);
        assertTrue(adapter.isPresent());
        assertEquals(ProtocolVersion.V777, adapter.get().version());
        assertNotNull(adapter.get().packetRegistry());
    }

    @Test
    void forProtocolUnknownReturnsEmpty() {
        assertTrue(AdapterRegistry.forProtocol(0).isEmpty());
        assertTrue(AdapterRegistry.forProtocol(764).isEmpty());
    }

    @Test
    void forProtocolOrThrowV777Works() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(777);
        assertEquals(777, adapter.version().number());
    }

    @Test
    void forProtocolOrThrowUnknownThrows() {
        assertThrows(UnsupportedOperationException.class, () -> AdapterRegistry.forProtocolOrThrow(764));
    }

    @Test
    void v776AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(776);
        assertEquals(ProtocolVersion.V776, adapter.version());
        assertEquals(776, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v776PacketRegistryHas256Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(776);
        assertEquals(256, adapter.packetRegistry().size());
    }

    @Test
    void v776AndV777RegistriesAreDifferent() {
        assertNotSame(
            AdapterRegistry.forProtocolOrThrow(776).packetRegistry(),
            AdapterRegistry.forProtocolOrThrow(777).packetRegistry()
        );
    }

    @Test
    void v773AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(773);
        assertEquals(ProtocolVersion.V773, adapter.version());
        assertEquals(773, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v773PacketRegistryHas251Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(773);
        assertEquals(251, adapter.packetRegistry().size());
    }

    @Test
    void v774AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(774);
        assertEquals(ProtocolVersion.V774, adapter.version());
        assertEquals(774, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v774PacketRegistryHas251Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(774);
        assertEquals(251, adapter.packetRegistry().size());
    }

    @Test
    void v775AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(775);
        assertEquals(ProtocolVersion.V775, adapter.version());
        assertEquals(775, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v775PacketRegistryHas256Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(775);
        assertEquals(256, adapter.packetRegistry().size());
    }

    @Test
    void v770AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(770);
        assertEquals(ProtocolVersion.V770, adapter.version());
        assertEquals(770, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v770PacketRegistryHas236Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(770);
        assertEquals(236, adapter.packetRegistry().size());
    }

    @Test
    void v771AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(771);
        assertEquals(ProtocolVersion.V771, adapter.version());
        assertEquals(771, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v771PacketRegistryHas244Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(771);
        assertEquals(244, adapter.packetRegistry().size());
    }

    @Test
    void v772AdapterHasCorrectVersion() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(772);
        assertEquals(ProtocolVersion.V772, adapter.version());
        assertEquals(772, adapter.version().number());
        assertNotNull(adapter.packetRegistry());
    }

    @Test
    void v772PacketRegistryHas244Packets() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(772);
        assertEquals(244, adapter.packetRegistry().size());
    }

    @Test
    void allContainsV770ToV777() {
        assertTrue(AdapterRegistry.all().containsKey(770));
        assertTrue(AdapterRegistry.all().containsKey(771));
        assertTrue(AdapterRegistry.all().containsKey(772));
        assertTrue(AdapterRegistry.all().containsKey(773));
        assertTrue(AdapterRegistry.all().containsKey(774));
        assertTrue(AdapterRegistry.all().containsKey(775));
        assertTrue(AdapterRegistry.all().containsKey(776));
        assertTrue(AdapterRegistry.all().containsKey(777));
    }

    @Test
    void v777PacketRegistryMatchesGet() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(777);
        assertSame(dev.mcresearch.protocolclient.protocol.PacketRegistry.get(), adapter.packetRegistry());
    }
}
