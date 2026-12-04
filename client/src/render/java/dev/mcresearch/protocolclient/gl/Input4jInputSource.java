package dev.mcresearch.protocolclient.gl;

import dev.mcresearch.protocolclient.input.ControllerBindings;
import dev.mcresearch.protocolclient.input.InputCode;
import dev.mcresearch.protocolclient.input.InputSource;

/**
 * Controller-Eingabequelle für das Merlin Input System (docs/67 §3). Implementiert {@link InputSource} auf Basis
 * von {@link ControllerManager}; wird über {@code InputManager.register()} eingehängt wie die GLFW-Quelle.
 *
 * <p>Deadzone (radial): {@code clamp((magnitude - inner) / (1 - inner), 0, 1) * direction}.
 * Kameraachsen werden als Pixel-Äquivalente zurückgegeben, damit {@code InputManager.lookDelta()} unverändert
 * funktioniert: {@code pixels = clamped_axis * maxPixels * sensitivity}.
 *
 * <p>Virtuelle Buttons (codes 100–111) werden aus den Stickachsen synthetisch gebildet, damit die Bewegungsaktion
 * im {@code InputManager} dieselbe Boolsche Auswertung verwenden kann wie für Tastatureingaben.
 */
final class Input4jInputSource implements InputSource {

	/** Pixel-Äquivalente bei vollständig ausgelenktem Stick und Sensitivität 1,0: 360°/s bei 60 FPS. */
	private static final double BASE_CAM_PIXELS = 40.0;
	/** Trigger gelten als gedrückt ab diesem Schwellwert. */
	private static final float TRIGGER_THRESHOLD = 0.25f;
	/** Stick gilt als digitale Richtungseingabe ab diesem Schwellwert. */
	private static final float STICK_DIGITAL_THRESHOLD = 0.5f;
	/** Stick-Magnitude ab der automatisch gesprintet wird (wenn CONTROLLER_SPRINT_ON_STICK aktiv). */
	private static final float STICK_SPRINT_MAGNITUDE = 0.85f;

	private final ControllerManager mgr;
	/** Sensitivitätseinstellungen werden je Frame aus den Settings übernommen. */
	private volatile double sensitivityH = 1.0;
	private volatile double sensitivityV = 1.0;
	private volatile double deadzoneL = 0.15;
	private volatile double deadzoneR = 0.10;
	private volatile double deadzoneT = 0.05;
	private volatile boolean invertY;
	private volatile boolean sprintOnStick = true;
	/** Delta-Zeit des aktuellen Frames in Sekunden (gesetzt per {@link #configureFrame}). */
	private volatile double frameScale = 1.0 / 60.0;

	/** Zustand des letzten Frames (für Presses-Erkennung: nur steigende Flanke). */
	private final boolean[] prevButton = new boolean[256];
	/** Zähler: wie oft wurde dieser Button in diesem Frame neu gedrückt (rising edge). */
	private final int[] pressCount = new int[256];
	/** Gecachte Analogwerte nach poll() und Deadzone. */
	private final double[] axisCache = new double[8];

	Input4jInputSource(final ControllerManager mgr) {
		this.mgr = mgr;
	}

	/** Delta-Zeit dieses Frames setzen (einmal je Frame vor poll; sichert frameratunabhängige Kamerabewegung). */
	void configureFrame(final double deltaSeconds) {
		this.frameScale = Math.min(deltaSeconds, 0.1);
	}

	/** Sensitivitäts- und Deadzone-Parameter aus den Einstellungen aktualisieren (einmal je Frame vor poll). */
	void configure(final double sensitivityH, final double sensitivityV, final double deadzoneL, final double deadzoneR,
		final double deadzoneT, final boolean invertY, final boolean sprintOnStick) {
		this.sensitivityH = sensitivityH;
		this.sensitivityV = sensitivityV;
		this.deadzoneL = deadzoneL;
		this.deadzoneR = deadzoneR;
		this.deadzoneT = deadzoneT;
		this.invertY = invertY;
		this.sprintOnStick = sprintOnStick;
	}

	@Override
	public String id() {
		return "input4j-controller";
	}

	@Override
	public boolean handles(final InputCode.Device d) {
		return d == InputCode.Device.GAMEPAD_BUTTON || d == InputCode.Device.GAMEPAD_AXIS;
	}

	@Override
	public void poll() {
		this.mgr.poll();
		if (!this.mgr.hasDevice()) {
			// Controller getrennt: alle Zustände zurücksetzen
			java.util.Arrays.fill(this.prevButton, false);
			java.util.Arrays.fill(this.pressCount, 0);
			java.util.Arrays.fill(this.axisCache, 0.0);
			return;
		}
		// Achsen lesen und Deadzone anwenden
		double lx = toDouble(this.mgr.rawAxis(ControllerBindings.AXIS_LEFT_X), this.deadzoneL);
		double ly = toDouble(this.mgr.rawAxis(ControllerBindings.AXIS_LEFT_Y), this.deadzoneL);
		applyRadialDeadzone(lx, ly, this.deadzoneL, this.axisCache, 0);

		double rx = toDouble(this.mgr.rawAxis(ControllerBindings.AXIS_RIGHT_X), this.deadzoneR);
		double ry = toDouble(this.mgr.rawAxis(ControllerBindings.AXIS_RIGHT_Y), this.deadzoneR);
		applyRadialDeadzone(rx, ry, this.deadzoneR, this.axisCache, ControllerBindings.AXIS_RIGHT_X);

		this.axisCache[ControllerBindings.AXIS_LT] = applyDeadzoneLinear(this.mgr.rawAxis(ControllerBindings.AXIS_LT), this.deadzoneT);
		this.axisCache[ControllerBindings.AXIS_RT] = applyDeadzoneLinear(this.mgr.rawAxis(ControllerBindings.AXIS_RT), this.deadzoneT);

		// Buttons: Presses (steigende Flanke) zählen
		for (int i = 0; i < this.pressCount.length; i++) {
			boolean cur = isButtonDown(i);
			this.pressCount[i] = (!this.prevButton[i] && cur) ? 1 : 0;
			this.prevButton[i] = cur;
		}
	}

	@Override
	public boolean down(final InputCode c) {
		if (!this.mgr.hasDevice()) {
			return false;
		}
		if (c.device() != InputCode.Device.GAMEPAD_BUTTON) {
			return false;
		}
		return isButtonDown(c.code());
	}

	@Override
	public int presses(final InputCode c) {
		if (!this.mgr.hasDevice()) {
			return 0;
		}
		if (c.device() != InputCode.Device.GAMEPAD_BUTTON) {
			return 0;
		}
		int code = c.code();
		return code >= 0 && code < this.pressCount.length ? this.pressCount[code] : 0;
	}

	@Override
	public double analog(final InputCode c) {
		if (!this.mgr.hasDevice()) {
			return 0.0;
		}
		if (c.device() != InputCode.Device.GAMEPAD_AXIS) {
			return 0.0;
		}
		int code = c.code();
		switch (code) {
			case ControllerBindings.AXIS_LEFT_X -> { return this.axisCache[0]; }
			case ControllerBindings.AXIS_LEFT_Y -> { return this.axisCache[1]; }
			case ControllerBindings.AXIS_RIGHT_X -> { return this.axisCache[ControllerBindings.AXIS_RIGHT_X] * BASE_CAM_PIXELS * this.sensitivityH * this.frameScale * 60.0; }
			case ControllerBindings.AXIS_RIGHT_Y -> { return this.axisCache[ControllerBindings.AXIS_RIGHT_Y] * BASE_CAM_PIXELS * this.sensitivityV * (this.invertY ? -1 : 1) * this.frameScale * 60.0; }
			case ControllerBindings.AXIS_LT -> { return this.axisCache[ControllerBindings.AXIS_LT]; }
			case ControllerBindings.AXIS_RT -> { return this.axisCache[ControllerBindings.AXIS_RT]; }
			default -> { return 0.0; }
		}
	}

	// ---- interne Hilfsmethoden ----

	private boolean isButtonDown(final int code) {
		if (code >= 100) {
			return isVirtualButton(code);
		}
		return this.mgr.rawButton(code) >= 0.5f;
	}

	private boolean isVirtualButton(final int code) {
		switch (code) {
			case ControllerBindings.VBTN_STICK_L_FWD: return this.axisCache[1] < -STICK_DIGITAL_THRESHOLD;
			case ControllerBindings.VBTN_STICK_L_BACK: return this.axisCache[1] > STICK_DIGITAL_THRESHOLD;
			case ControllerBindings.VBTN_STICK_L_LEFT: return this.axisCache[0] < -STICK_DIGITAL_THRESHOLD;
			case ControllerBindings.VBTN_STICK_L_RIGHT: return this.axisCache[0] > STICK_DIGITAL_THRESHOLD;
			case ControllerBindings.VBTN_STICK_L_SPRINT: {
				if (!this.sprintOnStick) {
					return false;
				}
				double mag = Math.hypot(this.axisCache[0], this.axisCache[1]);
				return mag >= STICK_SPRINT_MAGNITUDE;
			}
			case ControllerBindings.VBTN_LT: return this.axisCache[ControllerBindings.AXIS_LT] >= TRIGGER_THRESHOLD;
			case ControllerBindings.VBTN_RT: return this.axisCache[ControllerBindings.AXIS_RT] >= TRIGGER_THRESHOLD;
			default: return false;
		}
	}

	/** Radiale Deadzone für einen 2D-Stick (Ergebnis in out[offset], out[offset+1]). */
	private static void applyRadialDeadzone(final double rawX, final double rawY, final double inner, final double[] out, final int offset) {
		double mag = Math.hypot(rawX, rawY);
		if (mag < inner || mag == 0) {
			out[offset] = 0;
			out[offset + 1] = 0;
			return;
		}
		double scaled = Math.min(1.0, (mag - inner) / (1.0 - inner));
		double norm = scaled / mag;
		out[offset] = rawX * norm;
		out[offset + 1] = rawY * norm;
	}

	/** Einfache Deadzone für eine einzelne Achse (Trigger). */
	private static double applyDeadzoneLinear(final float raw, final double inner) {
		double v = Math.max(0.0, raw);
		if (v < inner) {
			return 0.0;
		}
		return Math.min(1.0, (v - inner) / (1.0 - inner));
	}

	/** Konvertiert rohen Achswert zu double (Vorverarbeitung vor radialer Deadzone). */
	private static double toDouble(final float raw, final double inner) {
		return raw;
	}

	/** Liefert den gecachten Analogwert einer XInput-Achse (nach Deadzone). Für externe Nutzung durch Tests. */
	double getCachedAxis(final int axisId) {
		return axisId >= 0 && axisId < this.axisCache.length ? this.axisCache[axisId] : 0.0;
	}

	/** Linker Stick X-Achse (nach Deadzone), für Menü-Navigation. Bereich: −1.0 bis 1.0. */
	double leftStickX() { return this.axisCache[ControllerBindings.AXIS_LEFT_X]; }

	/** Linker Stick Y-Achse (nach Deadzone), für Menü-Navigation. Positiv = unten. */
	double leftStickY() { return this.axisCache[ControllerBindings.AXIS_LEFT_Y]; }

	/** Gibt zurück, ob ein Controller verbunden ist. */
	boolean hasController() {
		return this.mgr.hasDevice();
	}
}
