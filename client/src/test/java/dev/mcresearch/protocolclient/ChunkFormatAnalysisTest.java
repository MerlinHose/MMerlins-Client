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

        // Ersetze den Standard-Analyse-Sink durch einen, der Ergebnisse sammelt
        ClientboundDecoder.ChunkAnalysisSink previousSink = ClientboundDecoder.CHUNK_ANALYSIS;
        ClientboundDecoder.CHUNK_ANALYSIS = (prot, body, r2, ok, detail) -> {
            chunkCount.incrementAndGet();
            if (ok) {
                if (detail.startsWith("light_update")) {
                    lightUpdateOkCount.incrementAndGet();
                } else {
                    chunkOkCount.incrementAndGet();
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
