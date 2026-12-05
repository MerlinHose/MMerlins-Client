package dev.mcresearch.protocolclient;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import dev.mcresearch.protocolclient.net.Connection;
import dev.mcresearch.protocolclient.net.LoopbackGuard;
import dev.mcresearch.protocolclient.net.PacketLog;
import dev.mcresearch.protocolclient.protocol.mvs.AdapterRegistry;
import dev.mcresearch.protocolclient.protocol.mvs.ProtocolAdapter;
import dev.mcresearch.protocolclient.protocol.packet.ClientboundDecoder;
import dev.mcresearch.protocolclient.session.ClientSession;
import dev.mcresearch.protocolclient.session.SessionConfig;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Empirische Analyse der Chunk-Paketformate für V773–V776.
 * Testet, ob der V777-Decoder auf älteren Protokollen funktioniert
 * und misst eventuell verbleibende Trailing-Bytes.
 */
@Tag("integration")
class ChunkFormatAnalysisTest {

    record ServerPort(int protocol, int port, String version) {}

    /** Liest einen VarInt aus t[pos] und gibt {Wert, neue Position} zurück, oder null bei Fehler. */
    private static int[] readVarInt(final byte[] t, final int pos) {
        int value = 0, shift = 0, p = pos;
        while (p < t.length && shift < 35) {
            int b = t[p++] & 0xFF;
            value |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return new int[]{value, p};
            shift += 7;
        }
        return null; // truncated or too long
    }

    private static String hexAt(final byte[] t, final int pos, final int len) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len && pos + i < t.length; i++) {
            sb.append(String.format("%02x ", t[pos + i] & 0xFF));
        }
        return sb.toString().trim();
    }

    /**
     * Strukturelle Probe der Trailing-Bytes.
     * Testet beide Hypothesen:
     *   H1: skyInitMask(VarInt+bytes) + blockInitMask(VarInt+bytes) + arrays(implicit count from masks)
     *   H2: skyInitCount(VarInt) direkt + arrays + blockInitCount + arrays
     * und meldet welche(r) mit der Gesamtlänge konsistent ist.
     */
    static void probeTrailingStructure(final byte[] t) {
        int len = t.length;
        System.out.println("TRAIL_PROBE[" + len + "]:");
        // Header-Dump (erste 40 Bytes)
        System.out.println("  header[0:40]: " + hexAt(t, 0, Math.min(40, len)));
        // Ende-Dump (letzte 10 Bytes)
        int endStart = Math.max(0, len - 10);
        System.out.println("  end[" + endStart + ":" + len + "]: " + hexAt(t, endStart, 10));

        // Positionen wo VarInt(2048)=0x80 0x10 auftaucht
        System.out.print("  VarInt(2048) positions: ");
        List<Integer> varint2048Positions = new ArrayList<>();
        for (int i = 0; i < len - 1; i++) {
            if ((t[i] & 0xFF) == 0x80 && (t[i + 1] & 0xFF) == 0x10) {
                varint2048Positions.add(i);
            }
        }
        System.out.println(varint2048Positions.stream().limit(15)
            .map(p -> "0x" + Integer.toHexString(p)).toList());

        // H1: skyInitMask + blockInitMask + arrays (count = cardinality of masks)
        System.out.println("  --- H1 (masks + arrays by cardinality) ---");
        int[] skyMaskLen = readVarInt(t, 0);
        if (skyMaskLen != null && skyMaskLen[1] + skyMaskLen[0] <= len) {
            int skyNumBytes = skyMaskLen[0];
            int afterSky = skyMaskLen[1] + skyNumBytes;
            java.util.BitSet skyMask = java.util.BitSet.valueOf(Arrays.copyOfRange(t, skyMaskLen[1], afterSky));
            int skyCard = skyMask.cardinality();
            int[] blockMaskLen = readVarInt(t, afterSky);
            if (blockMaskLen != null && blockMaskLen[1] + blockMaskLen[0] <= len) {
                int blockNumBytes = blockMaskLen[0];
                int afterBlock = blockMaskLen[1] + blockNumBytes;
                java.util.BitSet blockMask = java.util.BitSet.valueOf(Arrays.copyOfRange(t, blockMaskLen[1], afterBlock));
                int blockCard = blockMask.cardinality();
                int totalArrays = skyCard + blockCard;
                int expectedBytes = afterBlock + totalArrays * 2050;
                System.out.printf("  skyMask=%d bytes (%d bits), blockMask=%d bytes (%d bits), arrays=%d expected=%d actual=%d match=%b%n",
                    skyNumBytes, skyCard, blockNumBytes, blockCard, totalArrays, expectedBytes, len, expectedBytes == len);
                // Try with 1 extra byte at end
                System.out.printf("  (with 1 trailing byte: expected=%d match=%b)%n",
                    expectedBytes + 1, expectedBytes + 1 == len);
            }
        }

        // H2: skyCount(VarInt) + sky arrays + blockCount(VarInt) + block arrays
        // Scan for consistent (skyCount, blockCount) where offsets line up with VarInt(2048)
        System.out.println("  --- H2 (explicit counts + arrays) ---");
        for (int pre = 0; pre < Math.min(50, len); pre++) {
            int[] skyCount = readVarInt(t, pre);
            if (skyCount == null || skyCount[0] < 0 || skyCount[0] > 50) continue;
            int sk = skyCount[0];
            int afterSkyCounts = skyCount[1];
            // Check first array starts with VarInt(2048)
            if (afterSkyCounts < len - 1 && (t[afterSkyCounts] & 0xFF) == 0x80 && (t[afterSkyCounts + 1] & 0xFF) == 0x10) {
                int afterSkyArrays = afterSkyCounts + sk * 2050;
                if (afterSkyArrays < len) {
                    int[] blockCount = readVarInt(t, afterSkyArrays);
                    if (blockCount != null) {
                        int bk = blockCount[0];
                        int total = afterSkyArrays + 1 + bk * 2050;
                        // Check block arrays end exactly at len, or len with 1 trailing byte
                        boolean exact = (total == len);
                        boolean plus1 = (total + 1 == len);
                        if (exact || plus1) {
                            System.out.printf("  pre=%d sk=%d bk=%d total=%d actual=%d match=%b(+1=%b)%n",
                                pre, sk, bk, total, len, exact, plus1);
                        }
                    }
                }
            }
        }

        // Check specific hypothesis: 2 extra bytes at end (VarInt(0) for blockCount, possible)
        if (len >= 2) {
            System.out.printf("  last 2 bytes: %02x %02x%n", t[len-2] & 0xFF, t[len-1] & 0xFF);
        }
    }

    private static final List<ServerPort> SERVERS = List.of(
        new ServerPort(773, 25569, "1.21.10"),
        new ServerPort(774, 25568, "1.21.11"),
        new ServerPort(775, 25567, "26.1.2"),
        new ServerPort(776, 25566, "26.2")
    );

    @ParameterizedTest(name = "V{0} ({2}) Port {1}")
    @CsvSource({
        "773, 25569, 1.21.10",
        "774, 25568, 1.21.11",
        "775, 25567, 26.1.2",
        "776, 25566, 26.2"
    })
    void analyzeChunkFormat(final int protocolVersion, final int port, final String versionName) throws Exception {
        InetAddress address = LoopbackGuard.resolveLoopback("127.0.0.1");
        boolean reachable;
        try (Socket s = new Socket()) {
            s.connect(new java.net.InetSocketAddress(address, port), 1000);
            reachable = true;
        } catch (java.io.IOException e) {
            reachable = false;
        }
        assumeTrue(reachable, versionName + " Server auf 127.0.0.1:" + port + " nicht erreichbar");

        List<String> results = new ArrayList<>();
        AtomicInteger chunkCount = new AtomicInteger();
        AtomicInteger chunkOkCount = new AtomicInteger();
        AtomicInteger lightUpdateOkCount = new AtomicInteger();
        // Erstes Hex-Dump der Trailing-Bytes (einmal pro Version) für Formatanalyse
        java.util.concurrent.atomic.AtomicBoolean trailingDumped = new java.util.concurrent.atomic.AtomicBoolean(false);

        // Ersetze den Standard-Analyse-Sink durch einen, der Ergebnisse sammelt
        ClientboundDecoder.ChunkAnalysisSink previousSink = ClientboundDecoder.CHUNK_ANALYSIS;
        ClientboundDecoder.CHUNK_ANALYSIS = (prot, body, r2, ok, detail) -> {
            chunkCount.incrementAndGet();
            if (ok) {
                if (detail.startsWith("light_update")) {
                    lightUpdateOkCount.incrementAndGet();
                } else {
                    chunkOkCount.incrementAndGet();
                    // Strukturelle Analyse der Trailing-Bytes
                    int trailing = r2.remaining();
                    if (trailing > 0 && trailingDumped.compareAndSet(false, true)) {
                        int trailStart = body.length - trailing;
                        byte[] t = java.util.Arrays.copyOfRange(body, trailStart, body.length);
                        probeTrailingStructure(t);
                    }
                }
            }
            results.add("V" + prot + " total=" + body.length + " ok=" + ok + " " + detail);
        };

        try {
            ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(protocolVersion);
            SessionConfig c = new SessionConfig(
                "127.0.0.1", port, "MvsChunkBot" + protocolVersion, 2,
                Duration.ofSeconds(10), false, "mcresearch-chunk-analysis",
                9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
                Path.of("build", "chunk-analysis-" + protocolVersion + ".log"));
            try (PacketLog log = PacketLog.open(c.packetLog())) {
                Connection conn = Connection.open(address, port, 5000, 60000, log, adapter.packetRegistry());
                ClientSession session = new ClientSession(conn, c);
                CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(protocolVersion));
                ClientSession.Result result = future.get(60, TimeUnit.SECONDS);

                // Ausgabe der Analyse-Ergebnisse
                System.out.println("=== Chunk-Format-Analyse V" + protocolVersion + " (" + versionName + ") ===");
                System.out.println("  Pakete gesamt: " + chunkCount.get());
                System.out.println("  Chunks OK: " + chunkOkCount.get());
                System.out.println("  LightUpdates OK: " + lightUpdateOkCount.get());
                // Erste 5 Ergebnisse ausgeben
                results.stream().limit(5).forEach(s -> System.out.println("  " + s));
                if (results.size() > 5) {
                    System.out.println("  ... und " + (results.size() - 5) + " weitere");
                }

                // Mindestens einige Chunks müssen dekodiert werden
                assertTrue(chunkCount.get() > 0, "Keine Chunk-Pakete empfangen für V" + protocolVersion);

                // Wenn Chunks decoded: Trailing-Bytes prüfen
                if (chunkOkCount.get() > 0) {
                    // Alle OK-Ergebnisse auf Trailing-Bytes prüfen
                    boolean anyTrailing = results.stream()
                        .filter(s -> s.contains("ok=true") && !s.contains("light_update"))
                        .anyMatch(s -> !s.contains("trailing=0") && s.contains("trailing="));
                    System.out.println("  Hat Trailing-Bytes: " + anyTrailing);
                }
            }
        } finally {
            ClientboundDecoder.CHUNK_ANALYSIS = previousSink;
        }
    }
}
