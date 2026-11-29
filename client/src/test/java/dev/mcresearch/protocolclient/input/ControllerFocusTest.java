package dev.mcresearch.protocolclient.input;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase-4-Tests: Menü-Fokus-Verwaltung über Controller (docs/68 §7, M17 Phase 4).
 * Prüft Kontext-Isolation, D-Pad-Belegung und GUI-Aktionen.
 */
class ControllerFocusTest {

	@Test
	void guiUpHasGuiContext() {
		// GameAction.context ist ein PUBLIC FIELD (kein Methodenaufruf)
		assertEquals(GameAction.Context.GUI, GameAction.GUI_UP.context);
	}

	@Test
	void guiDownHasGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_DOWN.context);
	}

	@Test
	void guiLeftHasGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_LEFT.context);
	}

	@Test
	void guiRightHasGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_RIGHT.context);
	}

	@Test
	void guiNavBoundToDpad() {
		ControllerBindings cb = new ControllerBindings();
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, cb.get(GameAction.GUI_UP).device());
		assertEquals(ControllerBindings.BTN_DPAD_UP,    cb.get(GameAction.GUI_UP).code());
		assertEquals(ControllerBindings.BTN_DPAD_DOWN,  cb.get(GameAction.GUI_DOWN).code());
		assertEquals(ControllerBindings.BTN_DPAD_LEFT,  cb.get(GameAction.GUI_LEFT).code());
		assertEquals(ControllerBindings.BTN_DPAD_RIGHT, cb.get(GameAction.GUI_RIGHT).code());
	}

	@Test
	void guiActionsAreNotGameContext() {
		// GUI-Aktionen dürfen nicht im GAME-Kontext aktiv sein (Kontext-Isolation)
		assertNotEquals(GameAction.Context.GAME, GameAction.GUI_UP.context);
		assertNotEquals(GameAction.Context.GAME, GameAction.GUI_DOWN.context);
		assertNotEquals(GameAction.Context.GAME, GameAction.GUI_CONFIRM.context);
		assertNotEquals(GameAction.Context.GAME, GameAction.GUI_BACK.context);
	}

	@Test
	void guiConfirmBoundToBtnA() {
		ControllerBindings cb = new ControllerBindings();
		assertEquals(ControllerBindings.BTN_A, cb.get(GameAction.GUI_CONFIRM).code());
	}

	@Test
	void guiBackBoundToBtnB() {
		ControllerBindings cb = new ControllerBindings();
		assertEquals(ControllerBindings.BTN_B, cb.get(GameAction.GUI_BACK).code());
	}

	@Test
	void gameActionsAreNotGuiContext() {
		// Spielwelt-Aktionen dürfen nicht im GUI-Kontext aktiv sein
		assertNotEquals(GameAction.Context.GUI, GameAction.MOVE_FORWARD.context);
		assertNotEquals(GameAction.Context.GUI, GameAction.JUMP.context);
		assertNotEquals(GameAction.Context.GUI, GameAction.ATTACK.context);
	}

	@Test
	void dpadConstantsAreCorrect() {
		// XInput Dpad-Codes gemäß input4j-Konvention
		assertEquals(32, ControllerBindings.BTN_DPAD_UP);
		assertEquals(33, ControllerBindings.BTN_DPAD_RIGHT);
		assertEquals(34, ControllerBindings.BTN_DPAD_DOWN);
		assertEquals(35, ControllerBindings.BTN_DPAD_LEFT);
	}

	@Test
	void profileSwitchPreservesGuiBindings() {
		// Profil-Wechsel darf GUI-Bindings nicht verändern (Kontext-Isolation, Phase 5)
		ControllerBindings before = new ControllerBindings();
		ControllerProfile xbox = new ControllerProfile("xbox", "Xbox", "xbox",
			ButtonSymbols.XBOX, new ControllerBindings());
		ControllerProfile ps = new ControllerProfile("playstation", "PlayStation", "playstation",
			ButtonSymbols.PLAYSTATION, new ControllerBindings());
		// Beide Profile haben identische Standard-GUI-Bindings
		assertEquals(before.get(GameAction.GUI_UP).code(),   xbox.bindings().get(GameAction.GUI_UP).code());
		assertEquals(xbox.bindings().get(GameAction.GUI_UP).code(), ps.bindings().get(GameAction.GUI_UP).code());
	}
}
