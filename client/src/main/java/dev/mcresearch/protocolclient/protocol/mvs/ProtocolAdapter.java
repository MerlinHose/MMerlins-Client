package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.protocol.PacketRegistry;

/**
 * Protokolladapter für eine bestimmte Protokollgeneration.
 *
 * <p>Jede unterstützte Protokollversion registriert eine Implementierung in {@link AdapterRegistry}.
 * Der Adapter liefert mindestens die versionsabhängige Paket-ID-Tabelle. Zukünftige Erweiterungen
 * können versionsabhängige Paketdekodierung und Registrierungsübersetzungen hinzufügen.
 */
public interface ProtocolAdapter {

    /** Die Protokollversion, für die dieser Adapter zuständig ist. */
    ProtocolVersion version();

    /** Die für diese Version gültige Paket-ID-Tabelle (Clientbound- und Serverbound-IDs). */
    PacketRegistry packetRegistry();
}
