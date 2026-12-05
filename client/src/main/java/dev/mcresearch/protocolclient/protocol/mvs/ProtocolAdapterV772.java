package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/** MVS-Adapter für Minecraft 1.21.7–1.21.8 / Protokoll 772. */
public final class ProtocolAdapterV772 implements ProtocolAdapter {

    private static final PacketRegistry REGISTRY =
        PacketRegistry.loadFrom("/protocol/packets-772.txt");

    @Override
    public ProtocolVersion version() {
        return ProtocolVersion.V772;
    }

    @Override
    public PacketRegistry packetRegistry() {
        return REGISTRY;
    }
}
