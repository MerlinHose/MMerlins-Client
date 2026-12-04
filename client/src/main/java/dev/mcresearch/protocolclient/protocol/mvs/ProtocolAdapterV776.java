package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 26.2 / Protokoll 776. */
public final class ProtocolAdapterV776 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-776.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V776;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
