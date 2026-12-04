package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * M17 Phase 8: Inventar-Sicherheitstests – kein Doppelklick, kein Datenverlust, Disconnect-Neutralisierung.
 */
class ControllerInventorySafetyTest {

    private InputManager im;
    private ControllerBindingsTest.FakeControllerSource fake;

    @BeforeEach
    void setup() {
        this.im = new InputManager();
        this.fake = new ControllerBindingsTest.FakeControllerSource();
        this.im.register(this.fake);
        this.im.setControllerBindings(new ControllerBindings());
    }

    /** Ein einzelner A-Druck erzeugt genau 1 GUI_CONFIRM – kein Doppelklick. */
    @Test
    void singleButtonPressProducesExactlyOnePress() {
        this.fake.setButton(ControllerBindings.BTN_A, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int first = this.im.presses(GameAction.GUI_CONFIRM);

        // Button gehalten (kein neuer Press)
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int second = this.im.presses(GameAction.GUI_CONFIRM);

        this.fake.setButton(ControllerBindings.BTN_A, false);
        assertEquals(1, first, "Einzelner Druck: genau 1 Press (kein Doppelklick)");
        assertEquals(0, second, "Gehalten: 0 weitere Presses");
    }

    /** X-Button (GUI_QUICK_MOVE) einmal gedrückt = genau 1 Press – kein Mehrfach-Shift-Klick. */
    @Test
    void quickMoveNoDoubleAction() {
        this.fake.setButton(ControllerBindings.BTN_X, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int first = this.im.presses(GameAction.GUI_QUICK_MOVE);

        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int second = this.im.presses(GameAction.GUI_QUICK_MOVE);

        this.fake.setButton(ControllerBindings.BTN_X, false);
        assertEquals(1, first, "GUI_QUICK_MOVE: genau 1 Press");
        assertEquals(0, second, "GUI_QUICK_MOVE: kein Press beim Halten");
    }

    /** Y-Button (GUI_SPLIT) einmal gedrückt = genau 1 Press – kein Stack-Duplizieren. */
    @Test
    void splitNoDoubleAction() {
        this.fake.setButton(ControllerBindings.BTN_Y, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int first = this.im.presses(GameAction.GUI_SPLIT);

        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int second = this.im.presses(GameAction.GUI_SPLIT);

        this.fake.setButton(ControllerBindings.BTN_Y, false);
        assertEquals(1, first, "GUI_SPLIT: genau 1 Press");
        assertEquals(0, second, "GUI_SPLIT: kein Press beim Halten");
    }

    /** Disconnect während Inventarvorgang: alle GUI-Aktionen werden neutralisiert. */
    @Test
    void disconnectDuringInventoryNeutralizesAllActions() {
        // Inventarvorgang aktiv
        this.fake.setButton(ControllerBindings.BTN_A, true);
        this.fake.setButton(ControllerBindings.BTN_X, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);

        // Disconnect: alle Buttons zurücksetzen
        this.fake.setButton(ControllerBindings.BTN_A, false);
        this.fake.setButton(ControllerBindings.BTN_X, false);
        this.im.update(InputManager.Scope.WORLD_SCREEN);

        assertEquals(0, this.im.presses(GameAction.GUI_CONFIRM),    "Nach Disconnect: GUI_CONFIRM = 0");
        assertEquals(0, this.im.presses(GameAction.GUI_QUICK_MOVE), "Nach Disconnect: GUI_QUICK_MOVE = 0");
        assertFalse(this.im.down(GameAction.GUI_CONFIRM),    "Nach Disconnect: GUI_CONFIRM inaktiv");
        assertFalse(this.im.down(GameAction.GUI_QUICK_MOVE), "Nach Disconnect: GUI_QUICK_MOVE inaktiv");
    }

    /** GUI_SPLIT und INVENTORY feuern nie gleichzeitig auf demselben Button in WORLD_SCREEN. */
    @Test
    void splitAndInventoryMutuallyExclusiveInWorldScreen() {
        this.fake.setButton(ControllerBindings.BTN_Y, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);

        int split = this.im.presses(GameAction.GUI_SPLIT);
        int inv   = this.im.presses(GameAction.INVENTORY);
        this.fake.setButton(ControllerBindings.BTN_Y, false);

        assertTrue(split > 0, "GUI_SPLIT feuert in WORLD_SCREEN");
        assertEquals(0, inv,  "INVENTORY darf in WORLD_SCREEN nicht feuern");
    }

    /** Hotbar-Scroll: RB gehalten erzeugt kein Inventar-Chaos durch wiederholt ausgelöste Presses. */
    @Test
    void hotbarScrollDoesNotMultipleFireGuiActions() {
        // RB gehalten während Inventar offen: kein GUI_CONFIRM durch Hotbar
        this.fake.setButton(ControllerBindings.BTN_RB, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int conf1 = this.im.presses(GameAction.GUI_CONFIRM);

        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int conf2 = this.im.presses(GameAction.GUI_CONFIRM);

        this.fake.setButton(ControllerBindings.BTN_RB, false);
        assertEquals(0, conf1, "RB im Inventar: kein GUI_CONFIRM");
        assertEquals(0, conf2, "RB gehalten: weiterhin kein GUI_CONFIRM");
    }

    /** Controller-Trennung während gehaltenem Button: alle Aktionen neutralisiert. */
    @Test
    void heldButtonNeutralizedAfterDisconnect() {
        this.fake.setButton(ControllerBindings.VBTN_RT, true);
        this.im.update(InputManager.Scope.WORLD);
        assertTrue(this.im.down(GameAction.ATTACK), "Vor Disconnect: ATTACK gehalten");

        // Disconnect
        this.fake.setButton(ControllerBindings.VBTN_RT, false);
        this.im.update(InputManager.Scope.WORLD);
        assertFalse(this.im.down(GameAction.ATTACK), "Nach Disconnect: ATTACK nicht mehr gehalten");
        assertEquals(0.0, this.im.state(GameAction.LOOK_HORIZONTAL).value(), 0.001,
            "Nach Disconnect: Kamera-Drift = 0");
    }

    /** Mehrfache Press-Erkennung: Druck, Loslassen, erneuter Druck zählt je 1 Press. */
    @Test
    void multiplePressesCountedCorrectly() {
        // Zuerst A drücken
        this.fake.setButton(ControllerBindings.BTN_A, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int pressA = this.im.presses(GameAction.GUI_CONFIRM);
        this.fake.setButton(ControllerBindings.BTN_A, false);

        // Loslassen + erneut drücken
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        this.fake.setButton(ControllerBindings.BTN_A, true);
        this.im.update(InputManager.Scope.WORLD_SCREEN);
        int pressA2 = this.im.presses(GameAction.GUI_CONFIRM);
        this.fake.setButton(ControllerBindings.BTN_A, false);

        assertEquals(1, pressA,  "Erster Druck: 1 Press");
        assertEquals(1, pressA2, "Zweiter Druck nach Loslassen: 1 Press");
    }
}
