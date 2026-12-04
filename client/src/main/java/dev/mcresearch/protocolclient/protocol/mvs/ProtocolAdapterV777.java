package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** Protokolladapter für Minecraft 26.3 (Protokoll 777) – die native Basisversion des Merlin Clients. */
public final class ProtocolAdapterV777 implements ProtocolAdapter {

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V777;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return PacketRegistry.get();
    }
}
