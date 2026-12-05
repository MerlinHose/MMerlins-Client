package dev.mcresearch.protocolclient.world;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

/**
 * Lädt Blockstate-Übersetzungstabellen für Protokolle &lt; 777.
 * Jede Tabelle mappt den protollspezifischen Block-State-Index auf den V777-Index.
 * Ressourcen: {@code /protocol/blockstate-translation-NNN.bin.gz}
 * Format: big-endian uint16-Array (Index = alter ID, Wert = V777-ID).
 */
public final class BlockStateTranslator {

    private BlockStateTranslator() {}

    /**
     * Lädt die Übersetzungstabelle für das angegebene Protokoll.
     * Gibt {@code null} zurück für Protokoll 777 (keine Übersetzung nötig).
     */
    public static int[] load(final int protocol) {
        if (protocol >= 777) {
            return null;
        }
        // V770 und V772 teilen denselben Dateinamen da IDs identisch
        // für V771: selbe IDs wie V772 → nutze V772-Tabelle
        int fileProtocol = resolveFileProtocol(protocol);
        String resource = "/protocol/blockstate-translation-" + fileProtocol + ".bin.gz";
        try (InputStream is = BlockStateTranslator.class.getResourceAsStream(resource)) {
            if (is == null) {
                throw new IllegalStateException("Missing resource: " + resource);
            }
            try (DataInputStream dis = new DataInputStream(new GZIPInputStream(is))) {
                byte[] raw = dis.readAllBytes();
                int len = raw.length / 2;
                int[] translation = new int[len];
                for (int i = 0; i < len; i++) {
                    translation[i] = ((raw[i * 2] & 0xFF) << 8) | (raw[i * 2 + 1] & 0xFF);
                }
                return translation;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Fehler beim Laden der Blockstate-Übersetzung für Protokoll " + protocol, e);
        }
    }

    /**
     * Übersetzt eine einzelne Block-State-ID von einem alten Protokoll zu V777.
     * Gibt 0 (Luft) zurück, falls die ID außerhalb der Tabelle liegt.
     */
    public static int translate(final int[] translation, final int stateId) {
        if (translation == null) {
            return stateId;
        }
        if (stateId < 0 || stateId >= translation.length) {
            return 0;
        }
        return translation[stateId];
    }

    private static int resolveFileProtocol(final int protocol) {
        return switch (protocol) {
            case 770 -> 770;
            case 771, 772 -> 772; // V771 (1.21.6) nicht separat profiliert; V772 ist nächste Annäherung
            case 773, 774 -> 773; // V773 und V774 haben identische Block-State-IDs
            case 775 -> 775;
            case 776 -> 776;
            default -> 776; // Fallback auf letztes bekanntes Protokoll < 777
        };
    }
}
