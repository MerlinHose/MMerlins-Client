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
    void v776IsNotYetSupported() {
        assertFalse(AdapterRegistry.isSupported(776));
    }

    @Test
    void unknownProtocolNotSupported() {
        assertFalse(AdapterRegistry.isSupported(0));
        assertFalse(AdapterRegistry.isSupported(764));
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
        assertTrue(AdapterRegistry.forProtocol(776).isEmpty());
        assertTrue(AdapterRegistry.forProtocol(0).isEmpty());
    }

    @Test
    void forProtocolOrThrowV777Works() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(777);
        assertEquals(777, adapter.version().number());
    }

    @Test
    void forProtocolOrThrowUnknownThrows() {
        assertThrows(UnsupportedOperationException.class, () -> AdapterRegistry.forProtocolOrThrow(776));
    }

    @Test
    void allContainsV777() {
        assertTrue(AdapterRegistry.all().containsKey(777));
    }

    @Test
    void v777PacketRegistryMatchesGet() {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(777);
        assertSame(dev.mcresearch.protocolclient.protocol.PacketRegistry.get(), adapter.packetRegistry());
    }
}
