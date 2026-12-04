package dev.mcresearch.protocolclient.input;

/**
 * Unveränderliches Controller-Profil (M17 Phase 5, docs/68 §11). Fasst Geräteerkennung,
 * Symbolsatz und Belegung zusammen; Tastatur-Bindings werden nicht berührt.
 *
 * @param id            Eindeutige interne ID (z. B. "xbox", "playstation", "generic").
 * @param displayName   Anzeigename in der Benutzeroberfläche.
 * @param devicePattern Muster (Teilstring, Groß-/Kleinschreibung ignoriert) für automatische
 *                      Geräteerkennung; {@code ""} passt auf alle Geräte (Fallback).
 * @param symbols       Schaltflächensymbole passend zum Gerät.
 * @param bindings      Controller-Tastenbelegung – Kopie, damit externe Änderungen das Profil
 *                      nicht beeinflussen.
 */
public record ControllerProfile(
	String id,
	String displayName,
	String devicePattern,
	ButtonSymbols symbols,
	ControllerBindings bindings
) {

	/** Gibt zurück, ob der Gerätename mit diesem Profil übereinstimmt. */
	public boolean matches(final String deviceName) {
		if (deviceName == null || this.devicePattern.isEmpty()) {
			return false;
		}
		return deviceName.toLowerCase(java.util.Locale.ROOT)
			.contains(this.devicePattern.toLowerCase(java.util.Locale.ROOT));
	}
}
