package dev.mcresearch.protocolclient;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import dev.mcresearch.protocolclient.net.Connection;
import dev.mcresearch.protocolclient.net.LoopbackGuard;
import dev.mcresearch.protocolclient.net.PacketLog;
import dev.mcresearch.protocolclient.protocol.mvs.AdapterRegistry;
import dev.mcresearch.protocolclient.protocol.mvs.ProtocolAdapter;
import dev.mcresearch.protocolclient.protocol.mvs.ProtocolVersion;
import dev.mcresearch.protocolclient.protocol.mvs.ServerVersionDetector;
import dev.mcresearch.protocolclient.session.ClientSession;
import dev.mcresearch.protocolclient.session.SessionConfig;
import dev.mcresearch.protocolclient.session.StatusQuery;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * MVS-Kompatibilitätstest: Verbindung zum lokalen Vanilla-1.21.9-Server auf Port 25570.
 * Bestätigt, dass ProtocolAdapterV773 für 1.21.9 identisch zu 1.21.10 gilt.
 */
@Tag("integration")
class MvsV773v1219IntegrationTest {

    private static final int PORT = 25570;
    private static InetAddress address;

    @BeforeAll
    static void requireLocalServer() throws Exception {
        address = LoopbackGuard.resolveLoopback("127.0.0.1");
        boolean reachable;
        try (Socket s = new Socket()) {
            s.connect(new java.net.InetSocketAddress(address, PORT), 1000);
            reachable = true;
        } catch (java.io.IOException e) {
            reachable = false;
        }
        assumeTrue(reachable, "1.21.9-Server auf 127.0.0.1:" + PORT + " nicht erreichbar");
    }

    /** Bestätigt Protokoll 773 für 1.21.9. */
    @Test
    void statusQueryDetectsProtocol773on1219() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            StatusQuery.Result r = StatusQuery.query(
                Connection.open(address, PORT, 2000, 10000, log), "127.0.0.1", PORT);
            assertEquals(773, r.status().protocol(), "1.21.9 muss Protokoll 773 melden");
        }
    }

    /** Bestätigt, dass derselbe V773-Adapter für 1.21.9 ausgewählt wird. */
    @Test
    void serverVersionDetectorReturnsV773AdapterFor1219() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            var conn = Connection.open(address, PORT, 2000, 10000, log);
            ServerVersionDetector.DetectionResult det = ServerVersionDetector.detect(conn, "127.0.0.1", PORT);
            assertTrue(det.supported());
            assertEquals(ProtocolVersion.V773, det.adapter().get().version());
        }
    }

    /** Login und PLAY-Zustand mit 1.21.9. */
    @Test
    void loginAndPlayWith1219Succeeds() throws Exception {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(773);
        SessionConfig c = new SessionConfig(
            "127.0.0.1", PORT, "MvsBotV773b", 2,
            Duration.ofSeconds(10), false, "mcresearch-mvs-test",
            9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
            Path.of("build", "mvs-773-1219-login.log"));
        try (PacketLog log = PacketLog.open(c.packetLog())) {
            Connection conn = Connection.open(address, PORT, 5000, 60000, log, adapter.packetRegistry());
            ClientSession session = new ClientSession(conn, c);
            CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(773));
            ClientSession.Result result = future.get(60, TimeUnit.SECONDS);
            assertNull(result.error(), "Kein Fehler: " + result.error());
            assertTrue(result.reachedPlay(), "PLAY erreicht");
        }
    }
}
