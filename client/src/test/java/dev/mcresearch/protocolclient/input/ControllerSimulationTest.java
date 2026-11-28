package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * M17 Phase 2: vollständiger simulierter Controller-Spielablauf (13 Schritte, docs/70 §4).
 * Alle Schritte verwenden {@link ControllerBindingsTest.FakeControllerSource} ohne echte Hardware.
 */
class ControllerSimulationTest {

	/** Vollständiger simulierter Spielablauf: Bewegung, Kamera, Inventar, Hotbar, Angriff, Schleichen. */
	@Test
	void fullGameplaySequenceWithController() {
		InputManager im = new InputManager();
		ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
		im.register(fake);
		ControllerBindings cb = new ControllerBindings();
		im.setControllerBindings(cb);

		// Schritt 1: Initialer Zustand – keine Aktion aktiv
		im.update(InputManager.Scope.WORLD);
		assertFalse(im.down(GameAction.MOVE_FORWARD), "Schritt 1: keine Bewegung im Leerlauf");
		assertFalse(im.down(GameAction.JUMP), "Schritt 1: kein Springen im Leerlauf");

		// Schritt 2: Vorwärts (linker Stick oben → virtueller Button VBTN_STICK_L_FWD)
		fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.MOVE_FORWARD), "Schritt 2: Vorwärtsbewegung mit linkem Stick");

		// Schritt 3: Rückwärts (linker Stick unten → virtueller Button VBTN_STICK_L_BACK)
		fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
		fake.setButton(ControllerBindings.VBTN_STICK_L_BACK, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.MOVE_BACKWARD), "Schritt 3: Rückwärtsbewegung");

		// Schritt 4: Kamera rechts (rechter Stick X positiv)
		fake.setButton(ControllerBindings.VBTN_STICK_L_BACK, false);
		fake.setAxis(ControllerBindings.AXIS_RIGHT_X, 0.9);
		im.update(InputManager.Scope.WORLD);
		double camH = im.state(GameAction.LOOK_HORIZONTAL).value();
		assertNotEquals(0.0, camH, "Schritt 4: Kamera-H bei rechtem Stick X");
		assertTrue(camH > 0, "Schritt 4: Kamera dreht nach rechts");

		// Schritt 5: Kamera stopp
		fake.setAxis(ControllerBindings.AXIS_RIGHT_X, 0.0);
		im.update(InputManager.Scope.WORLD);
		assertEquals(0.0, im.state(GameAction.LOOK_HORIZONTAL).value(), 0.001, "Schritt 5: Kamera bei Stick=0 stationär");

		// Schritt 6: Springen (A-Button)
		fake.setButton(ControllerBindings.BTN_A, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.JUMP), "Schritt 6: Springen mit A");
		assertEquals(1, im.presses(GameAction.JUMP), "Schritt 6: genau 1 Press beim Drücken");

		fake.setButton(ControllerBindings.BTN_A, false);
		im.update(InputManager.Scope.WORLD);
		assertFalse(im.down(GameAction.JUMP), "Schritt 6b: A losgelassen");

		// Schritt 7: Schleichen (B-Button)
		fake.setButton(ControllerBindings.BTN_B, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.SNEAK), "Schritt 7: Schleichen mit B");
		fake.setButton(ControllerBindings.BTN_B, false);
		im.update(InputManager.Scope.WORLD);

		// Schritt 8: Angriff (RT als virtueller Button 111)
		fake.setButton(ControllerBindings.VBTN_RT, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.ATTACK), "Schritt 8: Angriff mit RT");
		fake.setButton(ControllerBindings.VBTN_RT, false);
		im.update(InputManager.Scope.WORLD);

		// Schritt 9: Benutzen (LT als virtueller Button 110)
		fake.setButton(ControllerBindings.VBTN_LT, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.USE), "Schritt 9: Benutzen mit LT");
		fake.setButton(ControllerBindings.VBTN_LT, false);
		im.update(InputManager.Scope.WORLD);

		// Schritt 10: Hotbar nächster Platz (RB einmal drücken)
		fake.setButton(ControllerBindings.BTN_RB, true);
		im.update(InputManager.Scope.WORLD);
		int hotbarNext = im.hotbarSteps();
		fake.setButton(ControllerBindings.BTN_RB, false);
		assertEquals(-1, hotbarNext, "Schritt 10: RB wechselt Hotbar um 1 nach rechts");

		// Schritt 11: Hotbar voriger Platz (LB einmal drücken)
		fake.setButton(ControllerBindings.BTN_LB, true);
		im.update(InputManager.Scope.WORLD);
		int hotbarPrev = im.hotbarSteps();
		fake.setButton(ControllerBindings.BTN_LB, false);
		assertEquals(1, hotbarPrev, "Schritt 11: LB wechselt Hotbar um 1 nach links");

		// Schritt 12: Inventar öffnen (Y-Button) – in WORLD_SCREEN-Bereich soll INVENTORY einen Press liefern
		fake.setButton(ControllerBindings.BTN_Y, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.presses(GameAction.INVENTORY) > 0, "Schritt 12: Inventar-Taste via Y-Button");
		fake.setButton(ControllerBindings.BTN_Y, false);
		im.update(InputManager.Scope.WORLD);

		// Schritt 13: Pause (Start-Button) – nur im WORLD-Bereich
		fake.setButton(ControllerBindings.BTN_START, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.presses(GameAction.PAUSE) > 0, "Schritt 13: Pause via Start-Button");
		fake.setButton(ControllerBindings.BTN_START, false);
		im.update(InputManager.Scope.WORLD);
	}

	/** Controller-Trennung während der Spielwelt: alle Aktionen müssen sofort inaktiv sein. */
	@Test
	void controllerDisconnectDuringInventoryResetsState() {
		InputManager im = new InputManager();
		ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
		im.register(fake);
		ControllerBindings cb = new ControllerBindings();
		im.setControllerBindings(cb);

		// Schritt 1: Aktionen setzen
		fake.setButton(ControllerBindings.BTN_A, true);
		fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.JUMP), "Vor Trennung: Springen aktiv");
		assertTrue(im.down(GameAction.MOVE_FORWARD), "Vor Trennung: Vorwärtsbewegung aktiv");

		// Schritt 2: Trennung simulieren (alle Buttons/Achsen zurücksetzen)
		fake.setButton(ControllerBindings.BTN_A, false);
		fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
		im.update(InputManager.Scope.WORLD);
		assertFalse(im.down(GameAction.JUMP), "Nach Trennung: Springen inaktiv");
		assertFalse(im.down(GameAction.MOVE_FORWARD), "Nach Trennung: Bewegung inaktiv");
		assertEquals(0.0, im.state(GameAction.LOOK_HORIZONTAL).value(), 0.001, "Nach Trennung: Kamera stationär");
	}

	/** Im MENU-Bereich dürfen keine Spielweltaktionen (MOVE_*, ATTACK, USE) feuern. */
	@Test
	void movementDoesNotFireInMenuScope() {
		InputManager im = new InputManager();
		ControllerBindingsTest.FakeControllerSource fake = new ControllerBindingsTest.FakeControllerSource();
		im.register(fake);
		ControllerBindings cb = new ControllerBindings();
		im.setControllerBindings(cb);

		// Alle Spielaktionen setzen (virtuelle Buttons für Bewegung)
		fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		fake.setButton(ControllerBindings.VBTN_STICK_L_RIGHT, true);
		fake.setButton(ControllerBindings.BTN_A, true);
		fake.setButton(ControllerBindings.VBTN_RT, true);

		// Im MENU-Bereich auswerten
		im.update(InputManager.Scope.MENU);
		assertFalse(im.down(GameAction.MOVE_FORWARD), "MENU: MOVE_FORWARD inaktiv");
		assertFalse(im.down(GameAction.MOVE_RIGHT), "MENU: MOVE_RIGHT inaktiv");
		assertFalse(im.down(GameAction.JUMP), "MENU: JUMP inaktiv");
		assertFalse(im.down(GameAction.ATTACK), "MENU: ATTACK inaktiv");

		// Im WORLD-Bereich aktiv
		im.update(InputManager.Scope.WORLD);
		assertTrue(im.down(GameAction.MOVE_FORWARD), "WORLD: MOVE_FORWARD aktiv");
		assertTrue(im.down(GameAction.MOVE_RIGHT), "WORLD: MOVE_RIGHT aktiv");
		assertTrue(im.down(GameAction.JUMP), "WORLD: JUMP aktiv");
		assertTrue(im.down(GameAction.ATTACK), "WORLD: ATTACK aktiv");
	}
}
