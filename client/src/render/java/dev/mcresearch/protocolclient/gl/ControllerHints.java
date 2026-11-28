package dev.mcresearch.protocolclient.gl;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;

/**
 * Kontext-sensitive Controller-Eingabehinweise am unteren Bildschirmrand (M17 Phase 3, docs/68 §10).
 * Zeigt je nach aktivem Bildschirmbereich die relevanten Belegungen an.
 */
final class ControllerHints implements AutoCloseable {

	enum Context {
		WORLD, INVENTORY, MENU, KEYBOARD
	}

	private static final int BAR_H = 26;
	private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 11);

	private final TextPanel panel = new TextPanel();

	void draw(final HudRenderer hud, final int sw, final int sh, final Context ctx) {
		String text = switch (ctx) {
			case WORLD -> "RT: Angriff │ LT: Benutzen │ A: Springen │ Y: Inventar │ Start: Pause";
			case INVENTORY -> "A: Aufnehmen/Ablegen │ X: Schnellverschieben │ Y: Teilen │ B: Zurück";
			case MENU -> "A: Bestätigen │ B: Zurück │ Dpad: Navigation │ Select: Tastatur";
			case KEYBOARD -> "A: Eingabe │ B: Schließen │ Dpad: Navigation │ ⇧: Shift";
		};
		hud.rect(0, sh - BAR_H, sw, BAR_H, 0xC0101018);
		hud.flushScreen(sw, sh);
		this.panel.draw("hints_" + ctx + "_" + sw, 0, sh - BAR_H, sw, BAR_H, g -> {
			g.setFont(FONT);
			g.setColor(new Color(0xCC, 0xCC, 0xCC));
			FontMetrics fm = g.getFontMetrics();
			int x = (sw - fm.stringWidth(text)) / 2;
			int y = (BAR_H - fm.getHeight()) / 2 + fm.getAscent();
			g.drawString(text, x, y);
		}, sw, sh);
	}

	@Override
	public void close() {
		this.panel.close();
	}
}
