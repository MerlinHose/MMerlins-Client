package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;
import dev.mcresearch.protocolclient.protocol.ProtocolState;
import dev.mcresearch.protocolclient.protocol.codec.PacketWriter;
import dev.mcresearch.protocolclient.protocol.packet.Serverbound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Prüft, dass Serverbound.Intention targetProtocol korrekt schreibt. */
class IntentionTargetProtocolTest {

    @Test
    void threeArgConstructorDefaultsToNativeProtocol() {
        Serverbound.Intention intention = new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN);
        assertEquals(PacketRegistry.PROTOCOL_VERSION, intention.targetProtocol());
    }

    @Test
    void fourArgConstructorSetsTargetProtocol() {
        Serverbound.Intention intention = new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN, 776);
        assertEquals(776, intention.targetProtocol());
    }

    @Test
    void writeEncodesTargetProtocol776() {
        Serverbound.Intention intention = new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN, 776);
        PacketWriter w = new PacketWriter();
        intention.write(w);
        byte[] bytes = w.toByteArray();
        // VarInt(776): 776 = 0x308 → lower 7 bits = 8 (0x08), continuation bit set → 0x88; upper = 6 → 0x06
        assertEquals((byte) 0x88, bytes[0], "VarInt(776) low byte");
        assertEquals((byte) 0x06, bytes[1], "VarInt(776) high byte");
    }

    @Test
    void writeEncodesTargetProtocol777SameAsNative() {
        Serverbound.Intention native777 = new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN);
        Serverbound.Intention explicit777 = new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN, 777);
        PacketWriter w1 = new PacketWriter();
        PacketWriter w2 = new PacketWriter();
        native777.write(w1);
        explicit777.write(w2);
        assertArrayEquals(w1.toByteArray(), w2.toByteArray());
    }

    @Test
    void stateIsHandshake() {
        assertEquals(ProtocolState.HANDSHAKE, new Serverbound.Intention("localhost", 25565, Serverbound.Intention.STATUS).state());
    }

    @Test
    void invalidTargetProtocolRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> new Serverbound.Intention("localhost", 25565, Serverbound.Intention.LOGIN, -1));
    }
}
