package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 1.21.11 / Protokoll 774. */
public final class ProtocolAdapterV774 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-774.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V774;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
