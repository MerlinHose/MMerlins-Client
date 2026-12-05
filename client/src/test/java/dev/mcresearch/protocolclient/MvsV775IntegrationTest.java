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
 * MVS-Integrationstest: Verbindung zum lokalen Vanilla-26.1.2-Server auf Port 25567.
 * Aktivierung: {@code ./gradlew test -PintegrationTest}. Dauer ca. 35 s.
 */
@Tag("integration")
class MvsV775IntegrationTest {

    private static final int PORT = 25567;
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
        assumeTrue(reachable, "26.1.2-Server auf 127.0.0.1:" + PORT + " nicht erreichbar");
    }

    /** Test A1 – Status: Server meldet Protokoll 775, Adapter V775 wird ausgewählt. */
    @Test
    void statusQueryDetectsProtocol775() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            StatusQuery.Result r = StatusQuery.query(
                Connection.open(address, PORT, 2000, 10000, log), "127.0.0.1", PORT);
            assertEquals(775, r.status().protocol(), "Protokollnummer laut Server");
            assertEquals("26.1.2", r.status().versionName(), "Versionsname laut Server");
            assertTrue(AdapterRegistry.isSupported(775), "Adapter V775 muss registriert sein");
        }
    }

    /** Test A2 – ServerVersionDetector wählt V775-Adapter. */
    @Test
    void serverVersionDetectorReturnsV775Adapter() throws Exception {
        try (PacketLog log = PacketLog.disabled()) {
            var conn = Connection.open(address, PORT, 2000, 10000, log);
            ServerVersionDetector.DetectionResult det = ServerVersionDetector.detect(conn, "127.0.0.1", PORT);
            assertTrue(det.supported(), "V775 muss als unterstützt erkannt werden: " + det.compatibilityNote());
            assertTrue(det.adapter().isPresent());
            assertEquals(ProtocolVersion.V775, det.adapter().get().version());
            assertEquals(775, det.protocol());
        }
    }

    /** Test B – Login: Handshake mit targetProtocol 775, Login und PLAY-Zustand. */
    @Test
    void loginWithProtocol775Succeeds() throws Exception {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(775);
        SessionConfig c = new SessionConfig(
            "127.0.0.1", PORT, "MvsBotV775", 2,
            Duration.ofSeconds(10), false, "mcresearch-mvs-test",
            9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
            Path.of("build", "mvs-775-login.log"));
        try (PacketLog log = PacketLog.open(c.packetLog())) {
            Connection conn = Connection.open(address, PORT, 5000, 60000, log, adapter.packetRegistry());
            ClientSession session = new ClientSession(conn, c);
            CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(775));
            ClientSession.Result result = future.get(60, TimeUnit.SECONDS);
            assertNull(result.error(), "Kein Fehler: " + result.error());
            assertTrue(result.reachedPlay(), "PLAY erreicht: " + result.outcome());
        }
    }

    /** Test C – Stabiler PLAY-Zustand 20 s, kontrollierter Disconnect. */
    @Test
    void stableSessionAndControlledDisconnect775() throws Exception {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(775);
        SessionConfig c = new SessionConfig(
            "127.0.0.1", PORT, "MvsBotV775c", 2,
            Duration.ofSeconds(20), false, "mcresearch-mvs-test",
            9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
            Path.of("build", "mvs-775-stable.log"));
        try (PacketLog log = PacketLog.open(c.packetLog())) {
            Connection conn = Connection.open(address, PORT, 5000, 60000, log, adapter.packetRegistry());
            ClientSession session = new ClientSession(conn, c);
            CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(775));
            ClientSession.Result result = future.get(90, TimeUnit.SECONDS);
            assertNull(result.error(), "Kein Fehler: " + result.error());
            assertNull(result.serverDisconnectReason(), "Kein Server-Kick: " + result.serverDisconnectReason());
            assertTrue(result.reachedPlay(), "PLAY erreicht: " + result.outcome());
            assertTrue(result.timeInPlay().toSeconds() >= 18, "Zeit in PLAY: " + result.timeInPlay());
            assertTrue(result.stats().teleportsAccepted() >= 1, "Teleport: " + result.stats().teleportsAccepted());
            assertTrue(result.stats().ticksSent() >= 300, "Ticks: " + result.stats().ticksSent());
        }
    }

    /** Test D – Bewegungsannahme durch 26.1.2-Server. */
    @Test
    void movementAcceptedByServer775() throws Exception {
        ProtocolAdapter adapter = AdapterRegistry.forProtocolOrThrow(775);
        SessionConfig c = new SessionConfig(
            "127.0.0.1", PORT, "MvsBotV775m", 2,
            Duration.ZERO, false, "mcresearch-mvs-test",
            9f, Duration.ofSeconds(5), SessionConfig.DEFAULT_READ_TIMEOUT,
            Path.of("build", "mvs-775-move.log"));
        try (PacketLog log = PacketLog.open(c.packetLog())) {
            Connection conn = Connection.open(address, PORT, 5000, 30000, log, adapter.packetRegistry());
            ClientSession session = new ClientSession(conn, c);
            CompletableFuture<ClientSession.Result> future = CompletableFuture.supplyAsync(() -> session.run(775));
            for (int i = 0; i < 200 && !session.movement().ready(); i++) {
                Thread.sleep(50);
            }
            assertTrue(session.movement().ready(), "Bewegungssteuerung nicht bereit");
            var move1 = session.movement().move(-2, 0, 0).get(30, TimeUnit.SECONDS);
            var move2 = session.movement().move(0, 0, 1.5).get(30, TimeUnit.SECONDS);
            assertFalse(move1.correctedByServer(), "Move 1 vom Server korrigiert: " + move1);
            assertFalse(move2.correctedByServer(), "Move 2 vom Server korrigiert: " + move2);
            assertEquals(0, session.movement().corrections(), "Keine Korrekturen erwartet");
            session.requestStop("mvs-775-move test done");
            ClientSession.Result result = future.get(30, TimeUnit.SECONDS);
            assertNull(result.error(), "Kein Fehler: " + result.error());
        }
    }
}
