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
 * MVS-Integrationstest: Verbindung zum lokalen Vanilla-26.2-Server auf Port 25566.
 * Aktivierung: {@code ./gradlew test -PintegrationTest}. Dauer ca. 30 s.
 */
@Tag("integration")
class MvsV776IntegrationTest {

    private static final int PORT = 25566;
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
        assumeTrue(reachable, "26.2-Server auf 127.0.0.1:" + PORT + " nicht erreichbar");
    }

    /** Test A – Status: Server meldet Protokoll 776, Adapter V776 wird ausgewählt. */
    @Test
    void statusQueryDetectsProtocol776() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            StatusQuery.Result r = StatusQuery.query(
                Connection.open(address, PORT, 2000, 10000, log), "127.0.0.1", PORT);
            assertEquals(776, r.status().protocol(), "Protokollnummer laut Server");
            assertEquals("26.2", r.status().versionName(), "Versionsname laut Server");
            assertTrue(AdapterRegistry.isSupported(776), "Adapter V776 muss registriert sein");
        }
    }

    /** Test A – ServerVersionDetector wählt V776-Adapter. */
    @Test
    void serverVersionDetectorReturnsV776Adapter() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            var conn = Connection.open(address, PORT, 2000, 10000, log);
            ServerVersionDetector.DetectionResult det = ServerVersionDetector.detect(conn, "127.0.0.1", PORT);
            assertTrue(det.supported(), "V776 muss als unterstützt erkannt werden: " + det.compatibilityNote());
            assertTrue(det.adapter().isPresent());
            assertEquals(ProtocolVersion.V776, det.adapter().get().version());
            assertEquals(776, det.protocol());
        }
    }

    /** Test B – Login: Handshake mit targetProtocol 776, Login abgeschlossen. */
    @Test
    void loginWithProtocol776Succeeds() throws Exception {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(776);
        SessionConfig c = new SessionConfig(
            "127.0.0.1", PORT, "MvsBotV776", 2,
            Duration.ofSeconds(10), false, "mcresearch-mvs-test",
            9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
            Path.of("build", "mvs-776-login.log"));
        try (PacketLog log = PacketLog.open(c.packetLog())) {
            Connection conn = Connection.open(address, PORT, 5000, 30000, log, adapter.packetRegistry());
            ClientSession session = new ClientSession(conn, c);
            CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(776));
            ClientSession.Result result = future.get(60, TimeUnit.SECONDS);
            assertNull(result.error(), "Kein Fehler erwartet: " + result.error());
            assertTrue(result.reachedPlay(), "Play-Zustand muss erreicht werden (tatsächlich: " + result.outcome() + ")");
        }
    }
}
