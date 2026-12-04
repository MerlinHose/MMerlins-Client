package dev.mcresearch.protocolclient.input;

/**
 * Gerätespezifische Button-Beschriftungen für On-Screen-Hints (M17 Phase 5, docs/68 §10).
 * Wird aus dem Gerätenamen automatisch erkannt.
 */
public enum ButtonSymbols {

	XBOX {
		@Override public String symbol(final int btn) {
			return switch (btn) {
				case ControllerBindings.BTN_A        -> "A";
				case ControllerBindings.BTN_B        -> "B";
				case ControllerBindings.BTN_X        -> "X";
				case ControllerBindings.BTN_Y        -> "Y";
				case ControllerBindings.BTN_LB       -> "LB";
				case ControllerBindings.BTN_RB       -> "RB";
				case ControllerBindings.BTN_BACK     -> "⊟";
				case ControllerBindings.BTN_START    -> "☰";
				case ControllerBindings.BTN_L3       -> "LS";
				case ControllerBindings.BTN_R3       -> "RS";
				case ControllerBindings.BTN_DPAD_UP    -> "↑";
				case ControllerBindings.BTN_DPAD_DOWN  -> "↓";
				case ControllerBindings.BTN_DPAD_LEFT  -> "←";
				case ControllerBindings.BTN_DPAD_RIGHT -> "→";
				default -> "[" + btn + "]";
			};
		}
	},

	PLAYSTATION {
		@Override public String symbol(final int btn) {
			return switch (btn) {
				case ControllerBindings.BTN_A        -> "×";
				case ControllerBindings.BTN_B        -> "○";
				case ControllerBindings.BTN_X        -> "□";
				case ControllerBindings.BTN_Y        -> "△";
				case ControllerBindings.BTN_LB       -> "L1";
				case ControllerBindings.BTN_RB       -> "R1";
				case ControllerBindings.BTN_BACK     -> "Create";
				case ControllerBindings.BTN_START    -> "Options";
				case ControllerBindings.BTN_L3       -> "L3";
				case ControllerBindings.BTN_R3       -> "R3";
				case ControllerBindings.BTN_DPAD_UP    -> "↑";
				case ControllerBindings.BTN_DPAD_DOWN  -> "↓";
				case ControllerBindings.BTN_DPAD_LEFT  -> "←";
				case ControllerBindings.BTN_DPAD_RIGHT -> "→";
				default -> "[" + btn + "]";
			};
		}
	},

	GENERIC {
		@Override public String symbol(final int btn) {
			return switch (btn) {
				case ControllerBindings.BTN_A        -> "Btn1";
				case ControllerBindings.BTN_B        -> "Btn2";
				case ControllerBindings.BTN_X        -> "Btn3";
				case ControllerBindings.BTN_Y        -> "Btn4";
				case ControllerBindings.BTN_LB       -> "L";
				case ControllerBindings.BTN_RB       -> "R";
				case ControllerBindings.BTN_BACK     -> "Back";
				case ControllerBindings.BTN_START    -> "Start";
				case ControllerBindings.BTN_L3       -> "LS";
				case ControllerBindings.BTN_R3       -> "RS";
				case ControllerBindings.BTN_DPAD_UP    -> "↑";
				case ControllerBindings.BTN_DPAD_DOWN  -> "↓";
				case ControllerBindings.BTN_DPAD_LEFT  -> "←";
				case ControllerBindings.BTN_DPAD_RIGHT -> "→";
				default -> "[" + btn + "]";
			};
		}
	};

	/** Gibt das Anzeigesymbol für einen Button-Code zurück. */
	public abstract String symbol(int btn);

	/**
	 * Ermittelt den passenden Symbolsatz aus dem Gerätenamen. Groß-/Kleinschreibung wird ignoriert.
	 * Enthält der Name "xbox" oder "xinput" → XBOX; "playstation", "dualshock" oder "dualsense" → PLAYSTATION;
	 * sonst → GENERIC.
	 */
	public static ButtonSymbols fromDeviceName(final String deviceName) {
		if (deviceName == null) {
			return GENERIC;
		}
		String lower = deviceName.toLowerCase(java.util.Locale.ROOT);
		if (lower.contains("xbox") || lower.contains("xinput")) {
			return XBOX;
		}
		if (lower.contains("playstation") || lower.contains("dualshock") || lower.contains("dualsense")) {
			return PLAYSTATION;
		}
		return GENERIC;
	}
}
