package dev.mcresearch.protocolclient.input;

import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase-5-Tests: Controller-Profile, Symbole und Geräteerkennung (docs/68 §11, M17 Phase 5).
 */
class ControllerProfileTest {

	@Test
	void xboxDetectedFromDeviceName() {
		ButtonSymbols sym = ButtonSymbols.fromDeviceName("Xbox 360 Wireless Controller");
		assertEquals(ButtonSymbols.XBOX, sym);
	}

	@Test
	void playstationDetectedFromDeviceName() {
		ButtonSymbols sym = ButtonSymbols.fromDeviceName("DualShock 4 Wireless Controller");
		assertEquals(ButtonSymbols.PLAYSTATION, sym);
	}

	@Test
	void dualsenseDetectedFromDeviceName() {
		ButtonSymbols sym = ButtonSymbols.fromDeviceName("DualSense Wireless Controller");
		assertEquals(ButtonSymbols.PLAYSTATION, sym);
	}

	@Test
	void genericDetectedFromUnknownDevice() {
		ButtonSymbols sym = ButtonSymbols.fromDeviceName("Logitech F310 Gamepad");
		assertEquals(ButtonSymbols.GENERIC, sym);
	}

	@Test
	void xboxSymbolsCorrect() {
		assertEquals("A",  ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_A));
		assertEquals("B",  ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_B));
		assertEquals("X",  ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_X));
		assertEquals("Y",  ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_Y));
		assertEquals("LB", ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_LB));
		assertEquals("RB", ButtonSymbols.XBOX.symbol(ControllerBindings.BTN_RB));
	}

	@Test
	void playstationSymbolsCorrect() {
		assertEquals("×",  ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_A));
		assertEquals("○",  ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_B));
		assertEquals("□",  ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_X));
		assertEquals("△",  ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_Y));
		assertEquals("L1", ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_LB));
		assertEquals("R1", ButtonSymbols.PLAYSTATION.symbol(ControllerBindings.BTN_RB));
	}

	@Test
	void profileManagerDefaultIsGeneric() {
		ControllerProfileManager mgr = new ControllerProfileManager();
		assertEquals("generic", mgr.activeProfile().id());
	}

	@Test
	void profileManagerAutoSelectsXbox() {
		ControllerProfileManager mgr = new ControllerProfileManager();
		mgr.autoSelect("Xbox One Controller");
		assertEquals("xbox", mgr.activeProfile().id());
	}

	@Test
	void profileSwitchDoesNotChangeKeyboardBindings() {
		// Tastatur-Bindings (KeyBindings) sind von Controller-Profil vollständig getrennt
		ControllerProfileManager mgr = new ControllerProfileManager();
		mgr.autoSelect("Xbox One Controller");
		ControllerProfile xboxProfile = mgr.activeProfile();
		mgr.autoSelect("DualSense Wireless Controller");
		ControllerProfile psProfile = mgr.activeProfile();
		// Beide Profile nutzen identische Standard-Controller-Bindings (Keyboard unberührt)
		Map<String, String> xboxProps = xboxProfile.bindings().toProperties();
		Map<String, String> psProps   = psProfile.bindings().toProperties();
		assertEquals(xboxProps, psProps, "Controller-Profil-Wechsel darf Bindings nicht verändern");
	}

	@Test
	void disconnectKeepsProfile() {
		ControllerProfileManager mgr = new ControllerProfileManager();
		mgr.autoSelect("Xbox One Controller");
		String idBefore = mgr.activeProfile().id();
		mgr.onDisconnected();
		assertEquals(idBefore, mgr.activeProfile().id(), "Profil muss nach Trennung erhalten bleiben");
	}
}
