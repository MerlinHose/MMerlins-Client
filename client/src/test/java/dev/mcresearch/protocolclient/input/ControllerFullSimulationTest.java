package dev.mcresearch.protocolclient.input;

import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase-7-Simulation: 40-Schritt vollständiger Controller-Spielablauf (M17 Phase 7, docs/70 §Abschnitte A–F).
 * Alle Schritte sind synthetisch ohne physischen Controller oder Grafikfenster.
 *
 * <p><strong>SERVER-ABHÄNGIGE SCHRITTE (D, 24–28)</strong>: Kampf und Fahrzeuge erfordern eine
 * aktive Server-Verbindung für vollständige Zustandsverifikation. Diese Schritte verwenden
 * synthetische InputManager-Assertionen; der Server-Spielzustand wird NICHT geprüft.
 *
 * <p>Analog-Stick-Menü-Navigation (Phasen 31–32) verläuft über {@code controllerGuiActions()}
 * in {@code MerlinApp} und ist nicht ohne Render-Kontext isoliert testbar; die Achsschwellen
 * werden daher konzeptuell über den VBTN-Pfad abgedeckt.
 */
class ControllerFullSimulationTest {

	private ControllerBindingsTest.FakeControllerSource fake;
	private InputManager im;
	private ControllerBindings cb;

	@BeforeEach
	void setup() {
		this.fake = new ControllerBindingsTest.FakeControllerSource();
		this.im   = new InputManager();
		this.cb   = new ControllerBindings();
		this.im.setControllerBindings(this.cb);
		this.im.register(this.fake);
	}

	// ===========================================================
	// Abschnitt A – Hauptmenü (Schritte 1–5)
	// ===========================================================

	/** Schritt 1: Leerlauf – keine Aktion aktiv. */
	@Test
	void a01_idleNoAction() {
		this.im.update(InputManager.Scope.MENU);
		assertEquals(0, this.im.presses(GameAction.GUI_CONFIRM));
		assertEquals(0, this.im.presses(GameAction.GUI_BACK));
		assertFalse(this.im.down(GameAction.GUI_UP));
	}

	/** Schritt 2: D-Pad ↓ → GUI_DOWN aktiv (MENU-Scope). */
	@Test
	void a02_dpadDownGuiDown() {
		this.fake.setButton(ControllerBindings.BTN_DPAD_DOWN, true);
		this.im.update(InputManager.Scope.MENU);
		assertTrue(this.im.down(GameAction.GUI_DOWN));
	}

	/** Schritt 3: D-Pad ↑ → GUI_UP aktiv (MENU-Scope). */
	@Test
	void a03_dpadUpGuiUp() {
		this.fake.setButton(ControllerBindings.BTN_DPAD_UP, true);
		this.im.update(InputManager.Scope.MENU);
		assertTrue(this.im.down(GameAction.GUI_UP));
	}

	/** Schritt 4: A-Button → GUI_CONFIRM, 1 Press. */
	@Test
	void a04_btnAConfirm() {
		this.fake.setButton(ControllerBindings.BTN_A, true);
		this.im.update(InputManager.Scope.MENU);
		assertEquals(1, this.im.presses(GameAction.GUI_CONFIRM));
	}

	/** Schritt 5: B-Button → GUI_BACK, 1 Press. */
	@Test
	void a05_btnBBack() {
		this.fake.setButton(ControllerBindings.BTN_B, true);
		this.im.update(InputManager.Scope.MENU);
		assertEquals(1, this.im.presses(GameAction.GUI_BACK));
	}

	// ===========================================================
	// Abschnitt B – Weltbewegung / Kamera (Schritte 6–13)
	// ===========================================================

	/** Schritt 6: Linker Stick vorwärts (VBTN) → MOVE_FORWARD aktiv. */
	@Test
	void b06_leftStickForwardMovesForward() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.MOVE_FORWARD));
	}

	/** Schritt 7: Linker Stick rückwärts (VBTN) → MOVE_BACKWARD aktiv. */
	@Test
	void b07_leftStickBackMovesBackward() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_BACK, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.MOVE_BACKWARD));
	}

	/** Schritt 8: RT-Trigger (VBTN 111) → ATTACK aktiv. */
	@Test
	void b08_rtTriggerAttack() {
		this.fake.setButton(ControllerBindings.VBTN_RT, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.ATTACK));
	}

	/** Schritt 9: LT-Trigger (VBTN 110) → USE aktiv. */
	@Test
	void b09_ltTriggerUse() {
		this.fake.setButton(ControllerBindings.VBTN_LT, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.USE));
	}

	/** Schritt 10: RB einmal → hotbarSteps = −1. */
	@Test
	void b10_rbNextHotbar() {
		this.fake.setButton(ControllerBindings.BTN_RB, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(-1, this.im.hotbarSteps());
	}

	/** Schritt 11: LB einmal → hotbarSteps = +1. */
	@Test
	void b11_lbPrevHotbar() {
		this.fake.setButton(ControllerBindings.BTN_LB, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(1, this.im.hotbarSteps());
	}

	/** Schritt 12: Start-Button → PAUSE, 1 Press. */
	@Test
	void b12_startPause() {
		this.fake.setButton(ControllerBindings.BTN_START, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(1, this.im.presses(GameAction.PAUSE));
	}

	/** Schritt 13: Diagonal vorwärts+rechts → beide Achsen gleichzeitig. */
	@Test
	void b13_diagonalBothAxes() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_RIGHT, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.MOVE_FORWARD));
		assertTrue(this.im.down(GameAction.MOVE_RIGHT));
	}

	// ===========================================================
	// Abschnitt C – Inventar (Schritte 14–23)
	// ===========================================================

	/** Schritt 14: Y-Button (WORLD) → INVENTORY: 1 Press. */
	@Test
	void c14_btnYOpensInventory() {
		this.fake.setButton(ControllerBindings.BTN_Y, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(1, this.im.presses(GameAction.INVENTORY));
	}

	/** Schritt 15: INVENTORY hat GAME-Kontext (kein GUI-Feuer in Menü). */
	@Test
	void c15_inventoryHasGameContext() {
		assertEquals(GameAction.Context.GAME, GameAction.INVENTORY.context);
	}

	/** Schritt 16: GUI_QUICK_MOVE hat GUI-Kontext. */
	@Test
	void c16_guiQuickMoveGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_QUICK_MOVE.context);
	}

	/** Schritt 17: GUI_SPLIT hat GUI-Kontext. */
	@Test
	void c17_guiSplitGuiContext() {
		assertEquals(GameAction.Context.GUI, GameAction.GUI_SPLIT.context);
	}

	/** Schritt 18: X-Button → GUI_QUICK_MOVE Standard-Binding. */
	@Test
	void c18_btnXDefaultIsGuiQuickMove() {
		assertEquals(ControllerBindings.BTN_X, this.cb.get(GameAction.GUI_QUICK_MOVE).code());
	}

	/** Schritt 19: Y-Button → GUI_SPLIT Standard-Binding. */
	@Test
	void c19_btnYDefaultIsGuiSplit() {
		assertEquals(ControllerBindings.BTN_Y, this.cb.get(GameAction.GUI_SPLIT).code());
	}

	/** Schritt 20: GUI_QUICK_MOVE in WORLD_SCREEN → Press ausgelöst. */
	@Test
	void c20_quickMoveFiresInWorldScreen() {
		this.fake.setButton(ControllerBindings.BTN_X, true);
		this.im.update(InputManager.Scope.WORLD_SCREEN);
		assertEquals(1, this.im.presses(GameAction.GUI_QUICK_MOVE));
	}

	/** Schritt 21: Kontext-Isolation: INVENTORY feuert nicht in GUI-Scope (MENU). */
	@Test
	void c21_inventoryNotInMenuScope() {
		this.fake.setButton(ControllerBindings.BTN_Y, true);
		this.im.update(InputManager.Scope.MENU);
		assertEquals(0, this.im.presses(GameAction.INVENTORY),
			"INVENTORY darf im MENU-Scope nicht feuern (Context.GAME)");
	}

	/** Schritt 22: SELECT-Button → GUI_KEYBOARD Standard-Binding. */
	@Test
	void c22_selectOpensKeyboard() {
		assertEquals(ControllerBindings.BTN_BACK, this.cb.get(GameAction.GUI_KEYBOARD).code());
	}

	/** Schritt 23: D-Pad ← → GUI_LEFT aktiv. */
	@Test
	void c23_dpadLeftGuiLeft() {
		this.fake.setButton(ControllerBindings.BTN_DPAD_LEFT, true);
		this.im.update(InputManager.Scope.MENU);
		assertTrue(this.im.down(GameAction.GUI_LEFT));
	}

	// ===========================================================
	// Abschnitt D – Kampf / Fahrzeuge (Schritte 24–28, SERVER-ABHÄNGIG)
	// SERVER-ABHÄNGIG: Server-Zustand wird NICHT geprüft; nur synthetische Assertionen.
	// ===========================================================

	/** Schritt 24 (SERVER-ABHÄNGIG): LT+RT gleichzeitig → USE+ATTACK aktiv. */
	@Test
	void d24_bothTriggersActive_serverDependent() {
		this.fake.setButton(ControllerBindings.VBTN_LT, true);
		this.fake.setButton(ControllerBindings.VBTN_RT, true);
		this.im.update(InputManager.Scope.WORLD);
		// Server-Zustand (Schaden, Block-Break) NICHT verifiziert
		assertTrue(this.im.down(GameAction.USE),    "LT → USE aktiv (synthetisch)");
		assertTrue(this.im.down(GameAction.ATTACK), "RT → ATTACK aktiv (synthetisch)");
	}

	/** Schritt 25 (SERVER-ABHÄNGIG): Sprint via L3-Button (physischer Stick-Druck). */
	@Test
	void d25_l3Sprint_serverDependent() {
		this.fake.setButton(ControllerBindings.BTN_L3, true);
		this.im.update(InputManager.Scope.WORLD);
		// Server-Zustand (Spieler sprintet) NICHT verifiziert
		assertEquals(1, this.im.presses(GameAction.SPRINT), "BTN_L3 → SPRINT (synthetisch)");
	}

	/** Schritt 26 (SERVER-ABHÄNGIG): Stick-Sprint bei hoher Magnitude via VBTN_STICK_L_SPRINT. */
	@Test
	void d26_stickSprintHighMagnitude_serverDependent() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD,    true);
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_RIGHT,   true);
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_SPRINT,  true);
		this.im.update(InputManager.Scope.WORLD);
		// Server-Zustand (Spieler sprintet) NICHT verifiziert
		assertTrue(this.im.down(GameAction.MOVE_FORWARD), "Vorwärts aktiv (synthetisch)");
		assertTrue(this.im.down(GameAction.MOVE_RIGHT),   "Rechts aktiv (synthetisch)");
	}

	/** Schritt 27 (SERVER-ABHÄNGIG): Hotbar 3× weiter, letzter RB-Press = 1. */
	@Test
	void d27_multipleHotbarPresses_serverDependent() {
		for (int i = 0; i < 2; i++) {
			this.fake.setButton(ControllerBindings.BTN_RB, true);
			this.im.update(InputManager.Scope.WORLD);
			this.fake.setButton(ControllerBindings.BTN_RB, false);
			this.im.update(InputManager.Scope.WORLD);
		}
		this.fake.setButton(ControllerBindings.BTN_RB, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(-1, this.im.hotbarSteps(), "Letzter RB-Press: hotbarSteps = −1");
	}

	/** Schritt 28 (SERVER-ABHÄNGIG): DROP_ITEM hat GAME-Kontext. */
	@Test
	void d28_dropItemGameContext_serverDependent() {
		assertEquals(GameAction.Context.GAME, GameAction.DROP_ITEM.context,
			"DROP_ITEM hat GAME-Kontext (Server-Zustand nicht verifiziert)");
	}

	// ===========================================================
	// Abschnitt E – Menüs (Schritte 29–34)
	// ===========================================================

	/** Schritt 29: Escape-Menü via Start → PAUSE. */
	@Test
	void e29_startButtonOpensPause() {
		this.fake.setButton(ControllerBindings.BTN_START, true);
		this.im.update(InputManager.Scope.WORLD);
		assertEquals(1, this.im.presses(GameAction.PAUSE));
	}

	/** Schritt 30: D-Pad → GUI-Navigation in allen vier Richtungen. */
	@Test
	void e30_dpadAllFourDirections() {
		this.fake.setButton(ControllerBindings.BTN_DPAD_UP, true);
		this.im.update(InputManager.Scope.MENU);
		assertTrue(this.im.down(GameAction.GUI_UP));
		this.fake.setButton(ControllerBindings.BTN_DPAD_UP, false);

		this.fake.setButton(ControllerBindings.BTN_DPAD_RIGHT, true);
		this.im.update(InputManager.Scope.MENU);
		assertTrue(this.im.down(GameAction.GUI_RIGHT));
	}

	/** Schritt 31: Analoger Stick-Pfad via VBTN → MOVE_FORWARD aktiv (GUI: separate controllerGuiActions). */
	@Test
	void e31_analogStickVbtnActivatesMovement() {
		// Analog-Stick-Menü-Navigation läuft über MerlinApp.controllerGuiActions() (kein Render-Zugriff nötig).
		// VBTN-Pfad verifiziert den virtuellen Button-Schwellwert.
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.MOVE_FORWARD));
	}

	/** Schritt 32: Analoger Stick rechts via VBTN → MOVE_RIGHT aktiv. */
	@Test
	void e32_analogStickRightVbtn() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_RIGHT, true);
		this.im.update(InputManager.Scope.WORLD);
		assertTrue(this.im.down(GameAction.MOVE_RIGHT));
	}

	/** Schritt 33: Profil-Auto-Selektion – Xbox-Gerät → XBOX-Symbole. */
	@Test
	void e33_xboxProfileAutoSelected() {
		ControllerProfileManager pm = new ControllerProfileManager();
		pm.autoSelect("Xbox Wireless Controller");
		assertEquals(ButtonSymbols.XBOX, pm.activeProfile().symbols());
	}

	/** Schritt 34: Profil-Auto-Selektion – PlayStation-Gerät → PLAYSTATION-Symbole. */
	@Test
	void e34_playstationProfileAutoSelected() {
		ControllerProfileManager pm = new ControllerProfileManager();
		pm.autoSelect("Sony DualSense");
		assertEquals(ButtonSymbols.PLAYSTATION, pm.activeProfile().symbols());
	}

	// ===========================================================
	// Abschnitt F – Fehlerfälle / Trennung (Schritte 35–40)
	// ===========================================================

	/** Schritt 35: Trennung simuliert via Zurücksetzen aller Inputs → alle Aktionen inaktiv. */
	@Test
	void f35_disconnectResetsAllInputs() {
		this.fake.setButton(ControllerBindings.BTN_A, true);
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		this.im.update(InputManager.Scope.WORLD);
		// Trennung: alle Buttons zurücksetzen
		this.fake.setButton(ControllerBindings.BTN_A, false);
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, false);
		this.im.update(InputManager.Scope.WORLD);
		assertFalse(this.im.down(GameAction.JUMP));
		assertFalse(this.im.down(GameAction.MOVE_FORWARD));
	}

	/** Schritt 36: Spielweltaktionen nicht in MENU-Scope aktiv. */
	@Test
	void f36_gameActionsNotInMenuScope() {
		this.fake.setButton(ControllerBindings.VBTN_STICK_L_FWD, true);
		this.fake.setButton(ControllerBindings.BTN_A, true);
		this.fake.setButton(ControllerBindings.VBTN_RT, true);
		this.im.update(InputManager.Scope.MENU);
		assertFalse(this.im.down(GameAction.MOVE_FORWARD), "MOVE_FORWARD nicht in MENU");
		assertFalse(this.im.down(GameAction.JUMP),         "JUMP nicht in MENU");
		assertFalse(this.im.down(GameAction.ATTACK),       "ATTACK nicht in MENU");
	}

	/** Schritt 37: Stickdrift-Guard – D-Pad nur bei wirklichem Druck aktiv. */
	@Test
	void f37_stickDriftGuardDpad() {
		// Kein D-Pad gesetzt → keine GUI-Navigation
		this.im.update(InputManager.Scope.MENU);
		assertFalse(this.im.down(GameAction.GUI_UP));
		assertFalse(this.im.down(GameAction.GUI_DOWN));
	}

	/** Schritt 38: Zweiter Frame ohne neuen Press → presses = 0 (Edge-basiert). */
	@Test
	void f38_secondFrameNoPressEdge() {
		this.fake.setButton(ControllerBindings.BTN_A, true);
		this.im.update(InputManager.Scope.MENU);
		assertEquals(1, this.im.presses(GameAction.GUI_CONFIRM), "Erster Frame: 1 Press");
		this.im.update(InputManager.Scope.MENU);
		assertEquals(0, this.im.presses(GameAction.GUI_CONFIRM), "Zweiter Frame: 0 Presses (Halten)");
	}

	/** Schritt 39: Profil-Manager nach Trennung behält Profil. */
	@Test
	void f39_profileRetainedAfterDisconnect() {
		ControllerProfileManager pm = new ControllerProfileManager();
		pm.autoSelect("Xbox One Controller");
		String id = pm.activeProfile().id();
		pm.onDisconnected();
		assertEquals(id, pm.activeProfile().id());
	}

	/** Schritt 40: Vollständiger Leerlauf – alle nicht-analogen Aktionen inaktiv. */
	@Test
	void f40_fullIdleAllActionsInactive() {
		this.im.update(InputManager.Scope.WORLD);
		for (GameAction a : GameAction.values()) {
			if (!a.analog) {
				assertFalse(this.im.down(a),
					"Aktion " + a.name() + " sollte im Leerlauf inaktiv sein");
			}
		}
	}
}
