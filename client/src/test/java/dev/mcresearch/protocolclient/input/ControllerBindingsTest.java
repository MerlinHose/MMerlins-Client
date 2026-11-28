package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

/** M17: Controller-Belegung – Standardwerte, Serialisierung, Reset (docs/68 §2). */
class ControllerBindingsTest {

	@Test
	void defaultBindingsArePresent() {
		ControllerBindings cb = new ControllerBindings();
		// Bewegung: Vorwärts via linkem Stick (virtueller Button 100)
		InputCode fwd = cb.get(GameAction.MOVE_FORWARD);
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, fwd.device());
		assertEquals(ControllerBindings.VBTN_STICK_L_FWD, fwd.code());

		// Springen: A-Button (0)
		InputCode jump = cb.get(GameAction.JUMP);
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, jump.device());
		assertEquals(ControllerBindings.BTN_A, jump.code());

		// Kamera-H: rechter Stick X-Achse (3)
		InputCode lookH = cb.get(GameAction.LOOK_HORIZONTAL);
		assertEquals(InputCode.Device.GAMEPAD_AXIS, lookH.device());
		assertEquals(ControllerBindings.AXIS_RIGHT_X, lookH.code());
	}

	@Test
	void serializationRoundTrip() {
		ControllerBindings cb = new ControllerBindings();
		Map<String, String> p = cb.toProperties();
		// Prüfen, dass bekannte Aktionen serialisiert wurden
		assertTrue(p.containsKey("controller.key.move_forward"), "Vorwärts fehlt in Properties");
		assertTrue(p.containsKey("controller.key.jump"), "Springen fehlt in Properties");
		assertTrue(p.containsKey("controller.key.look_horizontal"), "Kamera-H fehlt in Properties");

		// Serialisiertes Format muss den richtigen Wert haben
		String fwdSerialized = p.get("controller.key.move_forward");
		InputCode fwd = cb.get(GameAction.MOVE_FORWARD);
		assertEquals(fwd.serialize(), fwdSerialized, "Serialisiertes Vorwärts-Binding stimmt nicht");
	}

	@Test
	void resetRestoresDefaults() {
		ControllerBindings cb = new ControllerBindings();
		// Belegung ändern
		cb.set(GameAction.JUMP, new InputCode(InputCode.Device.GAMEPAD_BUTTON, ControllerBindings.BTN_B));
		assertEquals(ControllerBindings.BTN_B, cb.get(GameAction.JUMP).code());

		cb.resetAll();
		assertEquals(ControllerBindings.BTN_A, cb.get(GameAction.JUMP).code());
	}

	@Test
	void virtualButtonCodesAreAboveReal() {
		assertTrue(ControllerBindings.VBTN_STICK_L_FWD >= 100, "Virtuelle Buttons müssen >= 100 sein");
		assertTrue(ControllerBindings.VBTN_RT >= 100, "Trigger-Virtuelle-Buttons müssen >= 100 sein");
	}

	@Test
	void attackDefaultIsTrigger() {
		ControllerBindings cb = new ControllerBindings();
		InputCode attack = cb.get(GameAction.ATTACK);
		assertEquals(InputCode.Device.GAMEPAD_BUTTON, attack.device());
		assertEquals(ControllerBindings.VBTN_RT, attack.code(), "Angriff sollte RT (virtueller Button 111) sein");
	}

	@Test
	void simulatedSourceDeliversDownState() {
		// Fake InputSource, die einen Controller simuliert
		InputManager im = new InputManager();
		FakeControllerSource fake = new FakeControllerSource();
		im.register(fake);
		ControllerBindings cb = new ControllerBindings();
		im.setControllerBindings(cb);

		// A-Button gedrückt halten
		fake.setButton(ControllerBindings.BTN_A, true);
		im.update(InputManager.Scope.WORLD);

		// JUMP sollte als gedrückt gelten
		assertTrue(im.down(GameAction.JUMP), "Springen (A-Button) muss als gedrückt gelten");
		assertFalse(im.down(GameAction.SNEAK), "Schleichen darf nicht aktiv sein");
	}

	@Test
	void simulatedSourceCameraDelta() {
		InputManager im = new InputManager();
		FakeControllerSource fake = new FakeControllerSource();
		im.register(fake);
		ControllerBindings cb = new ControllerBindings();
		im.setControllerBindings(cb);

		// Rechter Stick: X-Achse voll rechts
		fake.setAxis(ControllerBindings.AXIS_RIGHT_X, 1.0);
		im.update(InputManager.Scope.WORLD);

		double val = im.state(GameAction.LOOK_HORIZONTAL).value();
		assertNotEquals(0.0, val, "Kamera-H sollte nicht null sein wenn Stick ausgelenkt");
	}

	/** Einfacher Fake-Controller: setzt direkt Buttons und Achsen, gibt sie über InputSource zurück. */
	static final class FakeControllerSource implements InputSource {
		private final boolean[] buttons = new boolean[256];
		private final double[] axes = new double[8];
		private final boolean[] prev = new boolean[256];
		private final int[] presses = new int[256];

		void setButton(int code, boolean down) {
			buttons[code] = down;
		}

		void setAxis(int code, double value) {
			if (code >= 0 && code < axes.length) {
				axes[code] = value;
			}
		}

		@Override
		public String id() {
			return "fake-controller";
		}

		@Override
		public boolean handles(InputCode.Device d) {
			return d == InputCode.Device.GAMEPAD_BUTTON || d == InputCode.Device.GAMEPAD_AXIS;
		}

		@Override
		public void poll() {
			for (int i = 0; i < buttons.length; i++) {
				presses[i] = (!prev[i] && buttons[i]) ? 1 : 0;
				prev[i] = buttons[i];
			}
		}

		@Override
		public boolean down(InputCode c) {
			if (c.device() != InputCode.Device.GAMEPAD_BUTTON) {
				return false;
			}
			int code = c.code();
			return code >= 0 && code < buttons.length && buttons[code];
		}

		@Override
		public int presses(InputCode c) {
			if (c.device() != InputCode.Device.GAMEPAD_BUTTON) {
				return 0;
			}
			int code = c.code();
			return code >= 0 && code < presses.length ? presses[code] : 0;
		}

		@Override
		public double analog(InputCode c) {
			if (c.device() != InputCode.Device.GAMEPAD_AXIS) {
				return 0.0;
			}
			int code = c.code();
			return code >= 0 && code < axes.length ? axes[code] : 0.0;
		}
	}
}
