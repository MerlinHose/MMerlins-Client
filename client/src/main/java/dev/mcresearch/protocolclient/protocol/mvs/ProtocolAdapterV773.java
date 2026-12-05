package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 1.21.9 und 1.21.10 / Protokoll 773. */
public final class ProtocolAdapterV773 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-773.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V773;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
