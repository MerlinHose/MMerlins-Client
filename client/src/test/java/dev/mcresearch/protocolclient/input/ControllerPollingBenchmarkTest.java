package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * M17 Phase 8 (Performance): InputManager.update()-Durchsatz-Benchmark.
 * Prüft dass Controller-Polling keine messbare Frame-Zeit-Rücklage verursacht.
 * Kein GL-Kontext erforderlich. Verwendet FakeControllerSource.
 */
class ControllerPollingBenchmarkTest {

    /** max. akzeptable Durchschnittsdauer eines InputManager.update()-Aufrufs in Microsekunden. */
    private static final long MAX_AVG_MICROS = 500;

    @Test
    void inputManagerUpdateIsWithinFrameBudget() {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        // Aufwärmen (100 Iterationen)
        for (int i = 0; i < 100; i++) {
            fake.setButton(ControllerBindings.BTN_A, (i & 1) == 0);
            fake.setAxis(ControllerBindings.AXIS_RIGHT_X, Math.sin(i * 0.1));
            im.update(InputManager.Scope.WORLD);
        }

        // Messung: 10.000 Iterationen
        int iterations = 10_000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            fake.setButton(ControllerBindings.BTN_A, (i & 1) == 0);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, (i % 3) == 0);
            fake.setAxis(ControllerBindings.AXIS_RIGHT_X, Math.sin(i * 0.01));
            fake.setAxis(ControllerBindings.AXIS_RIGHT_Y, Math.cos(i * 0.01));
            im.update(InputManager.Scope.WORLD);
        }
        long elapsed = System.nanoTime() - start;
        long avgMicros = elapsed / (iterations * 1000L);

        assertTrue(avgMicros < MAX_AVG_MICROS,
            "InputManager.update() Ø " + avgMicros + " µs/Aufruf (Grenze: " + MAX_AVG_MICROS + " µs). "
            + "Controller-Polling muss innerhalb des Frame-Budgets bleiben.");
    }

    @Test
    void inputManagerUpdateWithAllActionsIsWithinBudget() {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        // Alle Buttons + Achsen simulieren
        for (int i = 0; i < 20; i++) {
            fake.setButton(i, true);
        }
        for (int i = 0; i < 6; i++) {
            fake.setAxis(i, 0.9);
        }

        int iterations = 5_000;
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            im.update(InputManager.Scope.WORLD_SCREEN);
        }
        long elapsed = System.nanoTime() - start;
        long avgMicros = elapsed / (iterations * 1000L);

        assertTrue(avgMicros < MAX_AVG_MICROS,
            "Full-load InputManager.update() Ø " + avgMicros + " µs/Aufruf (Grenze: " + MAX_AVG_MICROS + " µs)");
    }

    @Test
    void controllerBindingsLookupIsConstantTime() {
        ControllerBindings cb = new ControllerBindings();
        int lookups = 100_000;
        long start = System.nanoTime();
        for (int i = 0; i < lookups; i++) {
            cb.get(GameAction.JUMP);
            cb.get(GameAction.ATTACK);
            cb.get(GameAction.MOVE_FORWARD);
            cb.get(GameAction.GUI_CONFIRM);
        }
        long elapsed = System.nanoTime() - start;
        long avgNanos = elapsed / lookups;
        assertTrue(avgNanos < 10_000,
            "ControllerBindings.get() Ø " + avgNanos + " ns/Lookup (Grenze: 10 µs)");
    }
}
