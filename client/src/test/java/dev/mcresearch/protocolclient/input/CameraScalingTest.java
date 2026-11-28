package dev.mcresearch.protocolclient.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * M17 Phase 3: Kamera-Skalierungsinvarianten (docs/68 §8). Prüft die Formel
 * {@code axisValue * BASE_CAM_PIXELS * sensitivity * Math.min(deltaSeconds, 0.1) * 60}.
 */
class CameraScalingTest {

	private static final double BASE_CAM_PIXELS = 40.0;

	private static double camDelta(final double axis, final double sensitivity, final double deltaSeconds) {
		return axis * BASE_CAM_PIXELS * sensitivity * Math.min(deltaSeconds, 0.1) * 60.0;
	}

	/** Gleiche Gesamtbewegung bei 30, 60 und 120 FPS über 1 Sekunde. */
	@Test
	void cameraIntegrationIsFrameRateIndependent() {
		double axis = 0.5;
		double sens = 1.0;

		double total30 = 0;
		for (int i = 0; i < 30; i++) {
			total30 += camDelta(axis, sens, 1.0 / 30);
		}
		double total60 = 0;
		for (int i = 0; i < 60; i++) {
			total60 += camDelta(axis, sens, 1.0 / 60);
		}
		double total120 = 0;
		for (int i = 0; i < 120; i++) {
			total120 += camDelta(axis, sens, 1.0 / 120);
		}

		assertEquals(total30, total60, 0.001, "30 fps und 60 fps gleich");
		assertEquals(total60, total120, 0.001, "60 fps und 120 fps gleich");
	}

	/** Variable Frame-Zeiten: Summe entspricht der akkumulierten Kamerabewegung. */
	@Test
	void cameraIntegrationWithVariableFrameRate() {
		double axis = 0.5;
		double sens = 1.0;
		double[] frames = {1.0 / 60, 1.0 / 30, 1.0 / 120, 1.0 / 60, 1.0 / 60};

		double measured = 0;
		for (double dt : frames) {
			measured += camDelta(axis, sens, dt);
		}
		double expected = axis * BASE_CAM_PIXELS * sens * 60.0
			* (1.0 / 60 + 1.0 / 30 + 1.0 / 120 + 1.0 / 60 + 1.0 / 60);

		assertEquals(expected, measured, 0.001, "Variable Frame-Zeiten ergeben korrekte Summe");
	}

	/** Frame-Zeit über 100 ms wird auf 100 ms gekappt um Kamerasprung zu verhindern. */
	@Test
	void frameScaleCapAt100ms() {
		double axis = 1.0;
		double sens = 1.0;

		double moveLong = camDelta(axis, sens, 0.5);   // 500 ms Frame ohne Cap wäre 1200 px
		double moveCapped = camDelta(axis, sens, 0.1); // Cap bei 100 ms = 240 px

		assertEquals(moveCapped, moveLong, 0.001, "Frame > 100 ms wird auf 100 ms gekappt");
		assertEquals(1.0 * BASE_CAM_PIXELS * 1.0 * 0.1 * 60.0, moveLong, 0.001,
			"Maximale Einzelframe-Bewegung ist 240 px");

		// Ohne Cap wäre der Wert groesser
		double noCap = axis * BASE_CAM_PIXELS * sens * 0.5 * 60.0;
		assertTrue(moveLong < noCap, "Cap verhindert uebermassige Kamerabewegung");
	}

	/** Sensitivitaet skaliert linear. */
	@Test
	void sensitivityScalesLinear() {
		double axis = 0.5;
		double dt = 1.0 / 60;

		double move1x = camDelta(axis, 1.0, dt);
		double move2x = camDelta(axis, 2.0, dt);
		double move05x = camDelta(axis, 0.5, dt);

		assertEquals(move1x * 2.0, move2x, 0.001, "Doppelte Sensitivitaet verdoppelt Kamerabewegung");
		assertEquals(move1x * 0.5, move05x, 0.001, "Halbe Sensitivitaet halbiert Kamerabewegung");
	}
}
