package dev.mcresearch.protocolclient.protocol.mvs;

import dev.mcresearch.protocolclient.net.PacketChannel;
import dev.mcresearch.protocolclient.session.StatusQuery;
import java.io.IOException;
import java.util.Optional;

/**
 * Erkennt die Protokollversion eines Servers per Status-Ping und wählt den passenden MVS-Adapter.
 *
 * <p>Verbindet sich mit dem Server, liest dessen Statusantwort und liefert ein {@link DetectionResult}
 * mit Protokollnummer, Versionsname, Ping und – falls verfügbar – dem zugehörigen {@link ProtocolAdapter}.
 *
 * <p>Bei unbekannten Versionen wird keine Verbindung aufgebaut. Verbindungsversuche auf unbekannte
 * Versionen gelten als Programmierfehler; die Zustandslogik muss {@link DetectionResult#supported()}
 * prüfen, bevor sie eine Spielverbindung öffnet.
 */
public final class ServerVersionDetector {

    /**
     * Ergebnis einer Versionserkennung.
     *
     * @param protocol           Protokollnummer, wie vom Server gemeldet
     * @param serverVersionName  Versionsname, wie vom Server gemeldet (kann leer sein)
     * @param pingMillis         Roundtrip-Zeit des Status-Pings
     * @param knownVersion       Bekannte MVS-Version zur Protokollnummer, falls definiert
     * @param adapter            Verfügbarer Adapter, falls implementiert
     * @param compatibilityNote  Verständliche Beschreibung des Kompatibilitätsstatus
     */
    public record DetectionResult(
        int protocol,
        String serverVersionName,
        long pingMillis,
        Optional<ProtocolVersion> knownVersion,
        Optional<ProtocolAdapter> adapter,
        String compatibilityNote
    ) {
        /** True, wenn für diese Serverversion ein Adapter verfügbar ist. */
        public boolean supported() {
            return this.adapter.isPresent();
        }

        /** Versionsname: bevorzugt die MVS-interne Bezeichnung, Fallback auf den Servernamen. */
        public String displayVersion() {
            return this.knownVersion
                .map(v -> v.minecraftVersions() + " (Protokoll " + this.protocol + ")")
                .orElseGet(() -> (this.serverVersionName.isBlank() ? "unbekannt" : this.serverVersionName)
                    + " (Protokoll " + this.protocol + ")");
        }
    }

    private ServerVersionDetector() {
    }

    /**
     * Fragt den Server per Status-Ping ab und bestimmt den passenden Adapter.
     *
     * @param channel  bereits geöffneter, noch unbenutzter Kanal; wird nach dem Ping geschlossen
     * @param host     Hostname für das Handshake-Paket (muss Loopback sein)
     * @param port     Port des Servers
     */
    public static DetectionResult detect(
        final PacketChannel channel,
        final String host,
        final int port
    ) throws IOException {
        StatusQuery.Result status = StatusQuery.query(channel, host, port);
        int protocol = status.status().protocol();
        String versionName = status.status().versionName() != null ? status.status().versionName() : "";

        Optional<ProtocolVersion> knownVersion = Optional.ofNullable(ProtocolVersion.fromNumber(protocol));
        Optional<ProtocolAdapter> adapter = AdapterRegistry.forProtocol(protocol);

        String note;
        if (adapter.isPresent()) {
            note = "Unterstützt: " + adapter.get().version();
        } else if (knownVersion.isPresent()) {
            note = "Bekannte Version " + knownVersion.get() + " – Adapter noch nicht implementiert";
        } else if (protocol >= ProtocolVersion.V764.number() && protocol <= ProtocolVersion.V777.number()) {
            note = "Protokoll " + protocol + " liegt im MVS-Bereich, aber ist nicht in der Versionstabelle";
        } else if (protocol > ProtocolVersion.V777.number()) {
            note = "Server ist neuer als der Client (Protokoll " + protocol + " > " + ProtocolVersion.CURRENT.number() + ")";
        } else {
            note = "Protokoll " + protocol + " ist älter als 1.20.2 (764) – nicht unterstützt";
        }

        return new DetectionResult(protocol, versionName, status.pingMillis(), knownVersion, adapter, note);
    }
}
