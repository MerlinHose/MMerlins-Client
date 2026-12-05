package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 1.21.5 / Protokoll 770. */
public final class ProtocolAdapterV770 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-770.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V770;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
