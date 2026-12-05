package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 1.21.6 / Protokoll 771. */
public final class ProtocolAdapterV771 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-771.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V771;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
