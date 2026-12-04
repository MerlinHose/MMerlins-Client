package dev.mcresearch.protocolclient.gl;

import dev.mcresearch.protocolclient.input.GameAction;
import dev.mcresearch.protocolclient.input.InputManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.util.function.IntConsumer;

/**
 * On-Screen-QWERTY-Tastatur für Controller-Eingabe (M17 Phase 3, docs/68 §9).
 * Öffnet sich bei SELECT-Taste wenn ein Textfeld fokussiert ist; sperrt alle Spielaktionen während aktiv.
 */
final class ControllerKeyboard implements AutoCloseable {

	private static final String[][] ROWS_LOWER = {
		{"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
		{"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
		{"a", "s", "d", "f", "g", "h", "j", "k", "l", "⌫"},
		{"z", "x", "c", "v", "b", "n", "m", "⇧ Shift", "Leerz."},
		{"✓ OK", "✗ Abbruch"}
	};
	private static final String[][] ROWS_UPPER = {
		{"!", "@", "#", "$", "%", "^", "&", "*", "(", ")"},
		{"Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"},
		{"A", "S", "D", "F", "G", "H", "J", "K", "L", "⌫"},
		{"Z", "X", "C", "V", "B", "N", "M", "⇧ Shift", "Leerz."},
		{"✓ OK", "✗ Abbruch"}
	};

	private static final int KEY_W = 36;
	private static final int KEY_H = 28;
	private static final int GAP = 3;
	private static final int MAX_COLS = 10;
	private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 10);

	private final TextPanel panel = new TextPanel();
	private IntConsumer charAcceptor;
	private boolean visible;
	private boolean shift;
	private int row;
	private int col;

	void open(final IntConsumer acceptor) {
		this.charAcceptor = acceptor;
		this.visible = true;
		this.row = 1;
		this.col = 0;
		this.shift = false;
	}

	boolean isVisible() {
		return this.visible;
	}

	/** Verarbeitet Controller-Eingabe; gibt true zurück wenn Eingabe konsumiert wurde. */
	boolean update(final long now, final InputManager input) {
		if (!this.visible) {
			return false;
		}
		String[][] rows = this.shift ? ROWS_UPPER : ROWS_LOWER;

		if (input.rawPresses(GameAction.GUI_UP) > 0) {
			this.row = Math.max(0, this.row - 1);
			this.col = Math.min(this.col, rows[this.row].length - 1);
		}
		if (input.rawPresses(GameAction.GUI_DOWN) > 0) {
			this.row = Math.min(rows.length - 1, this.row + 1);
			this.col = Math.min(this.col, rows[this.row].length - 1);
		}
		if (input.rawPresses(GameAction.GUI_LEFT) > 0) {
			this.col = Math.max(0, this.col - 1);
		}
		if (input.rawPresses(GameAction.GUI_RIGHT) > 0) {
			this.col = Math.min(rows[this.row].length - 1, this.col + 1);
		}

		if (input.rawPresses(GameAction.GUI_CONFIRM) > 0) {
			String key = rows[this.row][this.col];
			switch (key) {
				case "⌫" -> { // Backspace
					if (this.charAcceptor != null) {
						this.charAcceptor.accept(8);
					}
				}
				case "⇧ Shift" -> this.shift = !this.shift;
				case "Leerz." -> {
					if (this.charAcceptor != null) {
						this.charAcceptor.accept(' ');
					}
				}
				case "✓ OK", "✗ Abbruch" -> this.visible = false;
				default -> {
					if (this.charAcceptor != null && !key.isEmpty()) {
						this.charAcceptor.accept(key.codePointAt(0));
						if (this.shift) {
							this.shift = false;
						}
					}
				}
			}
		}

		if (input.rawPresses(GameAction.GUI_BACK) > 0) {
			this.visible = false;
		}

		return true;
	}

	void draw(final HudRenderer hud, final int sw, final int sh) {
		if (!this.visible) {
			return;
		}
		String[][] rows = this.shift ? ROWS_UPPER : ROWS_LOWER;
		int totalW = MAX_COLS * KEY_W + (MAX_COLS - 1) * GAP + 24;
		int totalH = rows.length * KEY_H + (rows.length - 1) * GAP + 24;
		int bx = (sw - totalW) / 2;
		int by = sh - totalH - 50;

		hud.rect(bx - 6, by - 6, totalW + 12, totalH + 12, 0xE0101018);

		for (int r = 0; r < rows.length; r++) {
			int rowLen = rows[r].length;
			int rowW = rowLen * KEY_W + (rowLen - 1) * GAP;
			int rx = bx + (totalW - rowW) / 2;
			int ry = by + 12 + r * (KEY_H + GAP);
			for (int c = 0; c < rowLen; c++) {
				int kx = rx + c * (KEY_W + GAP);
				boolean sel = this.row == r && this.col == c;
				hud.rect(kx, ry, KEY_W, KEY_H, sel ? 0xFFFFDD00 : 0xFF404050);
				hud.rect(kx + 1, ry + 1, KEY_W - 2, KEY_H - 2, sel ? 0xFF282830 : 0xFF181820);
			}
		}
		hud.flushScreen(sw, sh);

		String cacheKey = "kb_" + (this.shift ? "U" : "L") + "_r" + this.row + "_c" + this.col + "_" + sw;
		this.panel.draw(cacheKey, bx, by, totalW, totalH, g -> {
			g.setFont(FONT);
			FontMetrics fm = g.getFontMetrics();
			for (int r = 0; r < rows.length; r++) {
				int rowLen = rows[r].length;
				int rowW = rowLen * KEY_W + (rowLen - 1) * GAP;
				int rx = (totalW - rowW) / 2;
				int ry = 12 + r * (KEY_H + GAP);
				for (int c = 0; c < rowLen; c++) {
					String label = rows[r][c];
					int kx = rx + c * (KEY_W + GAP);
					boolean sel = this.row == r && this.col == c;
					g.setColor(sel ? new Color(0xFF, 0xDD, 0x00) : Color.WHITE);
					String disp = label.length() > 5 ? label.substring(0, 5) : label;
					int tx = kx + (KEY_W - fm.stringWidth(disp)) / 2;
					int ty = ry + (KEY_H - fm.getHeight()) / 2 + fm.getAscent();
					g.drawString(disp, tx, ty);
				}
			}
		}, sw, sh);
	}

	@Override
	public void close() {
		this.panel.close();
	}
}
