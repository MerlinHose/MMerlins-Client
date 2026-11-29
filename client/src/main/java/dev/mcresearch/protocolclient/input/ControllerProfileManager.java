package dev.mcresearch.protocolclient.input;

import java.util.List;

/**
 * Verwaltet Controller-Profile und wählt bei Verbindung automatisch das passende aus
 * (M17 Phase 5, docs/68 §11). Tastatur-Bindings werden nicht verändert.
 *
 * <p>Drei eingebaute Profile: Xbox, PlayStation, Generic. Auto-Selektion via Gerätename;
 * Fallback auf Generic wenn kein Muster passt.
 */
public final class ControllerProfileManager {

	private static final List<ControllerProfile> BUILT_IN = List.of(
		new ControllerProfile("xbox",        "Xbox",        "xbox",        ButtonSymbols.XBOX,        new ControllerBindings()),
		new ControllerProfile("xinput",      "XInput",      "xinput",      ButtonSymbols.XBOX,        new ControllerBindings()),
		new ControllerProfile("playstation", "PlayStation", "playstation", ButtonSymbols.PLAYSTATION, new ControllerBindings()),
		new ControllerProfile("dualshock",   "DualShock",   "dualshock",   ButtonSymbols.PLAYSTATION, new ControllerBindings()),
		new ControllerProfile("dualsense",   "DualSense",   "dualsense",   ButtonSymbols.PLAYSTATION, new ControllerBindings()),
		new ControllerProfile("generic",     "Generic",     "",            ButtonSymbols.GENERIC,     new ControllerBindings())
	);

	private volatile ControllerProfile active;

	public ControllerProfileManager() {
		this.active = genericProfile();
	}

	/** Wählt automatisch das passende Profil für den gegebenen Gerätenamen aus. */
	public void autoSelect(final String deviceName) {
		if (deviceName == null || deviceName.isEmpty()) {
			return;
		}
		for (ControllerProfile p : BUILT_IN) {
			if (p.matches(deviceName)) {
				this.active = p;
				return;
			}
		}
		// Fallback: Generic
		this.active = genericProfile();
	}

	/** Aktuell aktives Profil. Niemals {@code null}. */
	public ControllerProfile activeProfile() {
		return this.active;
	}

	/** Alle eingebauten Profile (unveränderlich). */
	public List<ControllerProfile> allProfiles() {
		return BUILT_IN;
	}

	/** Setzt manuell ein Profil (z. B. aus Einstellungen). Tastatur-Bindings unberührt. */
	public void setActive(final ControllerProfile profile) {
		if (profile != null) {
			this.active = profile;
		}
	}

	/** Trennung: Profil bleibt erhalten (Bindings bleiben gültig). */
	public void onDisconnected() {
		// Profil absichtlich beibehalten – Bindings sollen nach Wiederverbindung sofort funktionieren.
	}

	private static ControllerProfile genericProfile() {
		return BUILT_IN.get(BUILT_IN.size() - 1);
	}
}
