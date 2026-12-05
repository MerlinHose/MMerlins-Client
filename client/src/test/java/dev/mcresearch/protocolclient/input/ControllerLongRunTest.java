package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * M17 finale Abnahme: 30-Minuten-Echtzeitstabilitätstest.
 * Simuliert eine realistische Spielsitzung mit wechselnden Controller-Aktionen.
 * Prüft Speicherwachstum, State-Konsistenz und Scope-Isolation über 30 echte Minuten.
 */
@Tag("longrun")
@Timeout(value = 35, unit = TimeUnit.MINUTES)
class ControllerLongRunTest {

    private static final long DURATION_MS = 30L * 60L * 1000L;

    @Test
    void thirtyMinuteSessionSimulation() throws InterruptedException {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        // GC vor der ersten Messung – vermeidet falsch-positive durch JVM-Warmup-Allokationen.
        System.gc();
        Thread.sleep(200);
        Runtime rt = Runtime.getRuntime();
        long initialHeap = rt.totalMemory() - rt.freeMemory();

        long startMs = System.currentTimeMillis();
        long endMs   = startMs + DURATION_MS;
        long frame   = 0L;
        long jumpCount = 0L, attackCount = 0L;
        long lastReportMs = startMs;

        while (System.currentTimeMillis() < endMs) {
            int  phase = (int)((frame / 300) % 4);
            long fn    = frame % 300;

            switch (phase) {
                case 0 -> {
                    fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, fn < 250);
                    fake.setAxis(ControllerBindings.AXIS_RIGHT_X, Math.sin(fn * 0.05) * 0.7);
                    fake.setButton(ControllerBindings.BTN_A,     fn == 60 || fn == 180);
                    fake.setButton(ControllerBindings.VBTN_RT,   fn >= 90 && fn < 100);
                    im.update(InputManager.Scope.WORLD);
                    if (im.presses(GameAction.JUMP)   > 0) jumpCount++;
                    if (im.presses(GameAction.ATTACK) > 0) attackCount++;
                }
                case 1 -> {
                    fake.setButton(ControllerBindings.BTN_A, fn == 10);
                    fake.setButton(ControllerBindings.BTN_X, fn == 50);
                    fake.setButton(ControllerBindings.BTN_Y, fn == 100);
                    fake.setButton(ControllerBindings.BTN_B, fn == 290);
                    im.update(InputManager.Scope.WORLD_SCREEN);
                    assertFalse(im.down(GameAction.ATTACK),       "Inventar: ATTACK = false");
                    assertFalse(im.down(GameAction.MOVE_FORWARD), "Inventar: MOVE_FORWARD = false");
                }
                case 2 -> {
                    fake.setButton(ControllerBindings.BTN_DPAD_DOWN, fn % 30 == 0);
                    fake.setButton(ControllerBindings.BTN_A,         fn == 150);
                    im.update(InputManager.Scope.MENU);
                    assertFalse(im.down(GameAction.ATTACK),       "Menü: ATTACK = false");
                    assertFalse(im.down(GameAction.MOVE_FORWARD), "Menü: MOVE_FORWARD = false");
                }
                case 3 -> {
                    fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
                    fake.setButton(ControllerBindings.VBTN_RT,           false);
                    fake.setButton(ControllerBindings.BTN_A,             false);
                    fake.setButton(ControllerBindings.BTN_X,             false);
                    fake.setButton(ControllerBindings.BTN_Y,             false);
                    fake.setAxis(ControllerBindings.AXIS_RIGHT_X, 0.0);
                    im.update(InputManager.Scope.WORLD);
                    if (fn >= 60) {
                        fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
                        im.update(InputManager.Scope.WORLD);
                    }
                    assertFalse(im.down(GameAction.ATTACK), "Disconnect-Phase: ATTACK = false");
                }
            }

            frame++;

            long nowMs = System.currentTimeMillis();
            if (nowMs - lastReportMs >= 5L * 60L * 1000L) {
                // GC vor Messung – filtert kurzlebige Objekte, prüft echte Leaks.
                System.gc();
                Thread.sleep(100);
                long currentHeap = rt.totalMemory() - rt.freeMemory();
                long growthMB    = (currentHeap - initialHeap) / (1024L * 1024L);
                // 64 MB Toleranz: Puffer für JIT-Metadaten, interne Strings, Test-Framework-Overhead.
                assertTrue(growthMB < 64,
                    "Speicherwachstum nach " + ((nowMs - startMs) / 60000) + " min: " +
                    growthMB + " MB (Grenze: 64 MB). Mögliches Memory-Leak.");
                lastReportMs = nowMs;
            }

            Thread.sleep(0, 100_000);
        }

        long elapsed = System.currentTimeMillis() - startMs;

        fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
        fake.setButton(ControllerBindings.VBTN_RT,           false);
        fake.setAxis(ControllerBindings.AXIS_RIGHT_X, 0.0);
        im.update(InputManager.Scope.WORLD);

        assertFalse(im.down(GameAction.ATTACK),       "Ende: ATTACK inaktiv");
        assertFalse(im.down(GameAction.MOVE_FORWARD), "Ende: MOVE_FORWARD inaktiv");
        assertEquals(0, im.hotbarSteps(),              "Ende: hotbarSteps = 0");
        assertTrue(jumpCount  > 0, "Langtest: Sprünge registriert: "  + jumpCount);
        assertTrue(attackCount > 0, "Langtest: Angriffe registriert: " + attackCount);
        assertTrue(elapsed >= DURATION_MS - 5000, "Test muss mindestens 30 min laufen");
    }
}
