package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 26.1.2 / Protokoll 775. */
public final class ProtocolAdapterV775 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-775.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V775;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
