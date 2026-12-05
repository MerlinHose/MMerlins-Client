package dev.mcresearch.protocolclient.protocol.mvs;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Statische Registry der verfügbaren Protokolladapter.
 *
 * <p>Beim Laden der Klasse werden alle implementierten Adapter eingetragen.
 * Weitere Adapter (z.B. V776) werden hier ergänzt, sobald die zugehörigen
 * Paket-ID-Tabellen und Übersetzungsschichten verfügbar sind.
 */
public final class AdapterRegistry {

    private static final Map<Integer, ProtocolAdapter> ADAPTERS;

    static {
        Map<Integer, ProtocolAdapter> m = new LinkedHashMap<>();
        register(m, new ProtocolAdapterV770());
        register(m, new ProtocolAdapterV771());
        register(m, new ProtocolAdapterV772());
        register(m, new ProtocolAdapterV773());
        register(m, new ProtocolAdapterV774());
        register(m, new ProtocolAdapterV775());
        register(m, new ProtocolAdapterV776());
        register(m, new ProtocolAdapterV777());
        ADAPTERS = Collections.unmodifiableMap(m);
    }

    private AdapterRegistry() {
    }

    private static void register(final Map<Integer, ProtocolAdapter> map, final ProtocolAdapter adapter) {
        int n = adapter.version().number();
        if (map.putIfAbsent(n, adapter) != null) {
            throw new IllegalStateException("Duplicate adapter for protocol " + n);
        }
    }

    /** Liefert den Adapter zur gegebenen Protokollnummer, falls unterstützt. */
    public static Optional<ProtocolAdapter> forProtocol(final int protocolNumber) {
        return Optional.ofNullable(ADAPTERS.get(protocolNumber));
    }

    /** True, wenn für diese Protokollnummer ein Adapter registriert ist. */
    public static boolean isSupported(final int protocolNumber) {
        return ADAPTERS.containsKey(protocolNumber);
    }

    /**
     * Liefert den Adapter oder wirft, wenn keiner vorhanden ist.
     * Für unbekannte Versionen sollte vorher {@link #isSupported} geprüft werden.
     */
    public static ProtocolAdapter forProtocolOrThrow(final int protocolNumber) {
        return forProtocol(protocolNumber)
            .orElseThrow(() -> new UnsupportedOperationException(
                "Kein MVS-Adapter für Protokoll " + protocolNumber
                    + ". Unterstützte Versionen: " + ADAPTERS.keySet()));
    }

    /** Alle registrierten Adapter, geordnet nach Protokollnummer (aufsteigend). */
    public static Map<Integer, ProtocolAdapter> all() {
        return ADAPTERS;
    }
}
