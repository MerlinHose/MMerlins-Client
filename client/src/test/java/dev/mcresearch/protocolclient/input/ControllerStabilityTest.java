package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * M17 Phase 8 (Stabilität): Stress-Test mit vielen InputManager-Iterationen.
 * Simuliert eine lange Spielsession mit wechselnden Aktionen.
 * Kein GL-Kontext erforderlich.
 */
class ControllerStabilityTest {

    private static final int ITERATIONS = 50_000;

    @Test
    void longRunNoStateCorruption() {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        int jumpCount = 0, attackCount = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            boolean aDown   = (i % 60) == 0;
            boolean rtDown  = (i % 30) < 5;
            boolean fwd     = (i % 7) < 5;

            fake.setButton(ControllerBindings.BTN_A,             aDown);
            fake.setButton(ControllerBindings.VBTN_RT,           rtDown);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD,  fwd);
            fake.setAxis(ControllerBindings.AXIS_RIGHT_X, Math.sin(i * 0.01) * 0.8);

            InputManager.Scope scope;
            if ((i / 300) % 3 == 0)      scope = InputManager.Scope.WORLD;
            else if ((i / 300) % 3 == 1) scope = InputManager.Scope.WORLD_SCREEN;
            else                          scope = InputManager.Scope.MENU;

            im.update(scope);

            if (scope == InputManager.Scope.WORLD) {
                if (im.presses(GameAction.JUMP)   > 0) jumpCount++;
                if (im.presses(GameAction.ATTACK) > 0) attackCount++;
            }
        }

        // Nach 50.000 Iterationen muss der Zustand konsistent sein (alle Buttons losgelassen)
        fake.setButton(ControllerBindings.BTN_A,            false);
        fake.setButton(ControllerBindings.VBTN_RT,          false);
        fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
        im.update(InputManager.Scope.WORLD);

        assertFalse(im.down(GameAction.ATTACK),       "Nach Langtest: ATTACK muss false sein");
        assertFalse(im.down(GameAction.MOVE_FORWARD), "Nach Langtest: MOVE_FORWARD muss false sein");
        assertEquals(0, im.hotbarSteps(),             "Nach Langtest: hotbarSteps = 0");

        assertTrue(jumpCount   > 0, "Langtest: mindestens ein Sprung registriert");
        assertTrue(attackCount > 0, "Langtest: mindestens ein Angriff registriert");
    }

    @Test
    void disconnectReconnectCycle100Times() {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        for (int cycle = 0; cycle < 100; cycle++) {
            // Verbunden: Eingaben aktiv
            fake.setButton(ControllerBindings.VBTN_RT,          true);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
            im.update(InputManager.Scope.WORLD);
            assertTrue(im.down(GameAction.ATTACK),       "Zyklus " + cycle + ": ATTACK muss aktiv sein");
            assertTrue(im.down(GameAction.MOVE_FORWARD), "Zyklus " + cycle + ": MOVE_FORWARD muss aktiv sein");

            // Disconnect: alles zurücksetzen
            fake.setButton(ControllerBindings.VBTN_RT,          false);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
            im.update(InputManager.Scope.WORLD);
            assertFalse(im.down(GameAction.ATTACK),       "Zyklus " + cycle + ": ATTACK nach Disconnect = false");
            assertFalse(im.down(GameAction.MOVE_FORWARD), "Zyklus " + cycle + ": MOVE_FORWARD nach Disconnect = false");
        }
    }

    @Test
    void noStateLeakBetweenScopes() {
        InputManager im = new InputManager();
        ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
        im.register(fake);
        im.setControllerBindings(new ControllerBindings());

        for (int i = 0; i < 1000; i++) {
            fake.setButton(ControllerBindings.VBTN_RT,          true);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
            im.update(InputManager.Scope.WORLD);

            // GAME-Kontext-Aktionen dürfen in MENU nicht aktiv sein
            im.update(InputManager.Scope.MENU);
            assertFalse(im.down(GameAction.ATTACK),
                "Iteration " + i + ": ATTACK darf im MENU nicht aktiv sein");
            assertFalse(im.down(GameAction.MOVE_FORWARD),
                "Iteration " + i + ": MOVE_FORWARD darf im MENU nicht aktiv sein");
            fake.setButton(ControllerBindings.VBTN_RT,          false);
            fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
        }
    }
}
