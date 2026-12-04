package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * M17 Phase 3: Inventar-Controller-Belegung und Kontext-Isolierung (docs/68 §8).
 */
class InventoryControllerTest {

	@Test
	void guiQuickMoveHasGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_QUICK_MOVE.context,
			"GUI_QUICK_MOVE muss Context.GUI haben");
	}

	@Test
	void guiSplitHasGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_SPLIT.context,
			"GUI_SPLIT muss Context.GUI haben");
	}

	@Test
	void inventoryHasGameContext() {
		assertEquals(GameAction.Context.GAME, GameAction.INVENTORY.context,
			"INVENTORY muss Context.GAME haben (nicht GLOBAL_GAME)");
	}

	@Test
	void guiQuickMoveDefaultIsBtnX() {
		ControllerBindings cb = new ControllerBindings();
		InputCode code = cb.get(GameAction.GUI_QUICK_MOVE);
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, code.device(), "GUI_QUICK_MOVE: Gamepad-Button erwartet");
		assertEquals(ControllerBindings.BTN_X, code.code(), "GUI_QUICK_MOVE Standard: BTN_X (2)");
	}

	@Test
	void guiSplitDefaultIsBtnY() {
		ControllerBindings cb = new ControllerBindings();
		InputCode code = cb.get(GameAction.GUI_SPLIT);
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, code.device(), "GUI_SPLIT: Gamepad-Button erwartet");
		assertEquals(ControllerBindings.BTN_Y, code.code(), "GUI_SPLIT Standard: BTN_Y (3)");
	}

	/** GUI_QUICK_MOVE (Context.GUI) feuert im WORLD_SCREEN-Bereich. */
	@Test
	void guiQuickMoveFiresInWorldScreenScope() {
		InputManager im = new InputManager();
		ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
		im.register(fake);
		im.setControllerBindings(new ControllerBindings());

		fake.setButton(ControllerBindings.BTN_X, true);
		im.update(InputManager.Scope.WORLD_SCREEN);

		assertTrue(im.presses(GameAction.GUI_QUICK_MOVE) > 0,
			"BTN_X im WORLD_SCREEN-Bereich loest GUI_QUICK_MOVE aus");
	}

	/** INVENTORY (Context.GAME) feuert NICHT im WORLD_SCREEN, aber im WORLD-Bereich. */
	@Test
	void inventoryDoesNotFireInWorldScreenScope() {
		InputManager im = new InputManager();
		ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
		im.register(fake);
		im.setControllerBindings(new ControllerBindings());

		// Frame 1: BTN_Y im WORLD_SCREEN – INVENTORY darf nicht feuern
		fake.setButton(ControllerBindings.BTN_Y, true);
		im.update(InputManager.Scope.WORLD_SCREEN);
		assertEquals(0, im.presses(GameAction.INVENTORY),
			"INVENTORY darf im WORLD_SCREEN-Bereich nicht feuern");

		// Release und erneut druecken fuer WORLD-Test
		fake.setButton(ControllerBindings.BTN_Y, false);
		im.update(InputManager.Scope.WORLD);
		fake.setButton(ControllerBindings.BTN_Y, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.presses(GameAction.INVENTORY) > 0,
			"INVENTORY feuert im WORLD-Bereich");
	}
}
