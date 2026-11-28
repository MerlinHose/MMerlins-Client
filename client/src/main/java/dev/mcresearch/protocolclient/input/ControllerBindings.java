package dev.mcresearch.protocolclient.input;

import java.util.EnumMap;
import java.util.Map;

/**
 * Controllerbelegung für Xbox-kompatible Gamepads (docs/67 §4). Jede {@link GameAction} ist einem
 * {@link InputCode} mit Gerät {@code GAMEPAD_BUTTON} oder {@code GAMEPAD_AXIS} zugeordnet.
 *
 * <p>Reale XInput-Buttonnummern (via input4j {@code InputComponent.ID.getButton(n)}):
 * <pre>
 *   0 A   1 B   2 X   3 Y   4 LB   5 RB   6 Back   7 Start   8 L3   9 R3
 *   32 Dpad↑   33 Dpad→   34 Dpad↓   35 Dpad←
 * </pre>
 *
 * <p>XInput-Achsennummern (via input4j {@code InputComponent.ID.getAxis(n)}):
 * <pre>
 *   0 LeftX   1 LeftY   2 LT(0..1)   3 RightX   4 RightY   5 RT(0..1)
 * </pre>
 *
 * <p>Virtuelle Buttons (synthetisch aus Achsen, {@link InputCode.Device#GAMEPAD_BUTTON}, code ≥ 100):
 * <pre>
 *   100 LinkerStick↑(forward)   101 ↓(back)   102 ←(left)   103 →(right)
 *   104 Stick-Magnitude>Schwelle(sprint)   110 LT-Schwelle   111 RT-Schwelle
 * </pre>
 */
public final class ControllerBindings {

	/** Reale XInput-Buttoncodes (input4j InputComponent.ID.getButton). */
	public static final int BTN_A = 0;
	public static final int BTN_B = 1;
	public static final int BTN_X = 2;
	public static final int BTN_Y = 3;
	public static final int BTN_LB = 4;
	public static final int BTN_RB = 5;
	public static final int BTN_BACK = 6;
	public static final int BTN_START = 7;
	public static final int BTN_L3 = 8;
	public static final int BTN_R3 = 9;
	public static final int BTN_DPAD_UP = 32;
	public static final int BTN_DPAD_RIGHT = 33;
	public static final int BTN_DPAD_DOWN = 34;
	public static final int BTN_DPAD_LEFT = 35;

	/** XInput-Achsencodes (input4j InputComponent.ID.getAxis). */
	public static final int AXIS_LEFT_X = 0;
	public static final int AXIS_LEFT_Y = 1;
	public static final int AXIS_LT = 2;
	public static final int AXIS_RIGHT_X = 3;
	public static final int AXIS_RIGHT_Y = 4;
	public static final int AXIS_RT = 5;

	/** Virtuelle Buttons: aus Stickachsen synthetisch gebildet. */
	public static final int VBTN_STICK_L_FWD = 100;
	public static final int VBTN_STICK_L_BACK = 101;
	public static final int VBTN_STICK_L_LEFT = 102;
	public static final int VBTN_STICK_L_RIGHT = 103;
	public static final int VBTN_STICK_L_SPRINT = 104;
	public static final int VBTN_LT = 110;
	public static final int VBTN_RT = 111;

	private final EnumMap<GameAction, InputCode> codes = new EnumMap<>(GameAction.class);

	public ControllerBindings() {
		resetAll();
	}

	/** Standardbelegung (Xbox, Minecraft-Konsolen-Konvention). */
	public void resetAll() {
		// Bewegung – über virtuelle Buttons des linken Sticks
		this.codes.put(GameAction.MOVE_FORWARD, pad(VBTN_STICK_L_FWD));
		this.codes.put(GameAction.MOVE_BACKWARD, pad(VBTN_STICK_L_BACK));
		this.codes.put(GameAction.MOVE_LEFT, pad(VBTN_STICK_L_LEFT));
		this.codes.put(GameAction.MOVE_RIGHT, pad(VBTN_STICK_L_RIGHT));
		this.codes.put(GameAction.JUMP, pad(BTN_A));
		this.codes.put(GameAction.SNEAK, pad(BTN_B));
		this.codes.put(GameAction.SPRINT, pad(BTN_L3));

		// Kamera – rechter Stick analog
		this.codes.put(GameAction.LOOK_HORIZONTAL, axis(AXIS_RIGHT_X));
		this.codes.put(GameAction.LOOK_VERTICAL, axis(AXIS_RIGHT_Y));

		// Interaktion
		this.codes.put(GameAction.ATTACK, pad(VBTN_RT));
		this.codes.put(GameAction.USE, pad(VBTN_LT));

		// Inventar
		this.codes.put(GameAction.INVENTORY, pad(BTN_Y));
		this.codes.put(GameAction.DROP_ITEM, pad(BTN_X));
		this.codes.put(GameAction.SWAP_OFFHAND, InputCode.NONE);
		this.codes.put(GameAction.HOTBAR_NEXT, pad(BTN_RB));
		this.codes.put(GameAction.HOTBAR_PREVIOUS, pad(BTN_LB));
		for (int i = 0; i < 9; i++) {
			this.codes.put(GameAction.hotbar(i), InputCode.NONE);
		}

		// Sonstiges
		this.codes.put(GameAction.TOGGLE_HUD, InputCode.NONE);
		this.codes.put(GameAction.SCREENSHOT, InputCode.NONE);
		this.codes.put(GameAction.TOGGLE_DEBUG, InputCode.NONE);
		this.codes.put(GameAction.TOGGLE_PERSPECTIVE, InputCode.NONE);
		this.codes.put(GameAction.TOGGLE_FULLSCREEN, InputCode.NONE);
		this.codes.put(GameAction.PAUSE, pad(BTN_START));

		// Menünavigation
		this.codes.put(GameAction.GUI_CONFIRM, pad(BTN_A));
		this.codes.put(GameAction.GUI_BACK, pad(BTN_B));
		this.codes.put(GameAction.GUI_UP, pad(BTN_DPAD_UP));
		this.codes.put(GameAction.GUI_DOWN, pad(BTN_DPAD_DOWN));
		this.codes.put(GameAction.GUI_LEFT, pad(BTN_DPAD_LEFT));
		this.codes.put(GameAction.GUI_RIGHT, pad(BTN_DPAD_RIGHT));
		this.codes.put(GameAction.GUI_NEXT, InputCode.NONE);

		// Inventar-Controller-Aktionen (Phase 3)
		this.codes.put(GameAction.GUI_QUICK_MOVE, pad(BTN_X));   // X = Schnellverschieben
		this.codes.put(GameAction.GUI_SPLIT, pad(BTN_Y));         // Y = Stack teilen (im Inventar)
		this.codes.put(GameAction.GUI_KEYBOARD, pad(BTN_BACK));   // Select = On-Screen-Tastatur
	}

	public InputCode get(final GameAction a) {
		return this.codes.getOrDefault(a, InputCode.NONE);
	}

	public void set(final GameAction a, final InputCode code) {
		this.codes.put(a, code);
	}

	public void reset(final GameAction a) {
		ControllerBindings defaults = new ControllerBindings();
		this.codes.put(a, defaults.get(a));
	}

	public boolean isDefault(final GameAction a) {
		ControllerBindings defaults = new ControllerBindings();
		return get(a).equals(defaults.get(a));
	}

	/** Serialisierung für die Einstellungsdatei (Präfix {@code controller.key.}). */
	public Map<String, String> toProperties() {
		Map<String, String> out = new java.util.LinkedHashMap<>();
		for (GameAction a : GameAction.values()) {
			out.put("controller.key." + a.id(), this.codes.getOrDefault(a, InputCode.NONE).serialize());
		}
		return out;
	}

	public ControllerBindings copy() {
		ControllerBindings c = new ControllerBindings();
		c.codes.putAll(this.codes);
		return c;
	}

	private static InputCode pad(final int code) {
		return new InputCode(InputCode.Device.GAMEPAD_BUTTON, code);
	}

	private static InputCode axis(final int code) {
		return new InputCode(InputCode.Device.GAMEPAD_AXIS, code);
	}
}
