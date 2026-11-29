package dev.mcresearch.protocolclient.gl;

import de.gurkenlabs.input4j.InputDevice;
import de.gurkenlabs.input4j.InputDevicePlugin;
import de.gurkenlabs.input4j.InputDevices;
import de.gurkenlabs.input4j.components.Axis;
import de.gurkenlabs.input4j.components.Button;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

/**
 * Zentrale Controller-Verwaltung für M17 (docs/67 §2). Initialisiert input4j (XInput auf Windows),
 * verwaltet mehrere angeschlossene Geräte, meldet Verbindungs- und Trennungsereignisse und stellt
 * das aktive Gerät für {@link Input4jInputSource} bereit.
 *
 * <p>Hotplug: input4j prüft im Hintergrund mit dem konfigurierten Intervall (Vorgabe 3 s) auf neue
 * Geräte. Trennungen werden sofort gemeldet; alle gehaltenen Eingaben des betroffenen Geräts werden
 * zurückgesetzt.
 *
 * <p>Instanz per Schließen freigeben ({@link #close()}); keine Operation wirft nach dem Schließen.
 */
final class ControllerManager implements AutoCloseable {

	private static final Logger LOG = Logger.getLogger(ControllerManager.class.getName());

	/** Listener für Verbindungs-/Trennungsereignisse. */
	interface ConnectionListener {
		void onConnected(InputDevice device);

		void onDisconnected(InputDevice device);
	}

	private final InputDevicePlugin plugin;
	private final List<InputDevice> devices = new CopyOnWriteArrayList<>();
	private final List<ConnectionListener> listeners = new CopyOnWriteArrayList<>();
	/** Aktives Gerät; null wenn keins verbunden oder Controller deaktiviert. */
	private volatile InputDevice active;
	private volatile boolean closed;

	private ControllerManager(final InputDevicePlugin plugin) {
		this.plugin = plugin;
		// Hotplug-Callbacks registrieren
		plugin.onDeviceConnected(dev -> {
			if (this.closed) {
				return;
			}
			this.devices.add(dev);
			if (this.active == null) {
				this.active = dev;
			}
			LOG.info("[Controller] verbunden: " + dev.getDisplayName());
			for (ConnectionListener l : this.listeners) {
				l.onConnected(dev);
			}
		});
		plugin.onDeviceDisconnected(dev -> {
			if (this.closed) {
				return;
			}
			this.devices.remove(dev);
			if (this.active == dev) {
				this.active = this.devices.isEmpty() ? null : this.devices.get(0);
				LOG.info("[Controller] aktives Gerät getrennt – Eingaben zurückgesetzt.");
			}
			LOG.info("[Controller] getrennt: " + dev.getDisplayName());
			for (ConnectionListener l : this.listeners) {
				l.onDisconnected(dev);
			}
		});
		// Bereits verbundene Geräte übernehmen
		for (InputDevice dev : plugin.getAll()) {
			this.devices.add(dev);
			LOG.info("[Controller] gefunden: " + dev.getDisplayName());
		}
		if (!this.devices.isEmpty()) {
			this.active = this.devices.get(0);
			LOG.info("[Controller] aktives Gerät: " + this.active.getDisplayName());
		} else {
			LOG.info("[Controller] kein Gerät verbunden.");
		}
	}

	/**
	 * Initialisiert input4j und gibt einen {@code ControllerManager} zurück. Bei Fehler (kein natives
	 * Framework, Plattform nicht unterstützt) wird {@code null} zurückgegeben und eine Warnung geloggt.
	 */
	static ControllerManager create() {
		try {
			InputDevices.configure().setHotPlugInterval(2000);
			InputDevicePlugin plugin = InputDevices.init(InputDevices.InputLibrary.PLATFORM_DEFAULT);
			return new ControllerManager(plugin);
		} catch (Exception | Error e) {
			LOG.warning("[Controller] Initialisierung fehlgeschlagen (" + e.getClass().getSimpleName() + "): " + e.getMessage()
				+ " – Controller-Unterstützung deaktiviert.");
			return null;
		}
	}

	/** Pollt das aktive Gerät; muss einmal je Bild aufgerufen werden. */
	void poll() {
		InputDevice dev = this.active;
		if (dev == null || this.closed) {
			return;
		}
		try {
			dev.poll();
		} catch (Exception e) {
			LOG.fine("[Controller] poll() Fehler: " + e.getMessage());
		}
	}

	/** Das aktuell aktive Eingabegerät oder {@code null}. */
	InputDevice activeDevice() {
		return this.closed ? null : this.active;
	}

	/** Wechselt das aktive Gerät. */
	void setActive(final InputDevice dev) {
		if (!this.closed && (dev == null || this.devices.contains(dev))) {
			this.active = dev;
		}
	}

	/** Alle derzeit verbundenen Geräte (unveränderliche Kopie). */
	List<InputDevice> allDevices() {
		return List.copyOf(this.devices);
	}

	boolean hasDevice() {
		return this.active != null;
	}

	void addListener(final ConnectionListener l) {
		this.listeners.add(l);
	}

	void removeListener(final ConnectionListener l) {
		this.listeners.remove(l);
	}

	/** Name des aktiven Geräts, oder leerer String wenn keins verbunden. */
	String activeDeviceName() {
		InputDevice a = this.active;
		return a != null ? a.getDisplayName() : "";
	}

	/** Liest den rohen Wert einer Achse (−1…1 oder 0…1 für Trigger) ohne Deadzone-Verarbeitung. */
	float rawAxis(final int axisId) {
		InputDevice dev = this.active;
		if (dev == null) {
			return 0f;
		}
		return dev.getComponent(axisComponentId(axisId)).map(c -> c.getData()).orElse(0f);
	}

	/** Liest den rohen Wert eines realen Buttons (0 losgelassen, 1 gedrückt). */
	float rawButton(final int buttonId) {
		InputDevice dev = this.active;
		if (dev == null) {
			return 0f;
		}
		return dev.getComponent(buttonComponentId(buttonId)).map(c -> c.getData()).orElse(0f);
	}

	/** Gibt Vibrationssignal (0…1 pro Kanal: links, rechts). Keine Ausnahme bei nicht unterstützter Hardware. */
	void rumble(final float left, final float right) {
		InputDevice dev = this.active;
		if (dev == null || this.closed) {
			return;
		}
		try {
			dev.rumble(Math.max(0f, Math.min(1f, left)), Math.max(0f, Math.min(1f, right)));
		} catch (Exception e) {
			// Vibration nicht unterstützt – stumm ignorieren
		}
	}

	/** Rohzustand aller Achsen und Buttons für die Diagnose (docs/67 §6). */
	String diagnosticDump() {
		if (!hasDevice()) {
			return "[Controller] kein Gerät verbunden";
		}
		StringBuilder sb = new StringBuilder("[Controller] Diagnose: ").append(this.active.getDisplayName()).append('\n');
		sb.append("  Achsen:");
		for (int i = 0; i < 6; i++) {
			sb.append(" [").append(i).append("]=").append(String.format(java.util.Locale.ROOT, "%.3f", rawAxis(i)));
		}
		sb.append('\n').append("  Buttons:");
		for (int i = 0; i < 16; i++) {
			float v = rawButton(i);
			if (v > 0.01f) {
				sb.append(" [").append(i).append("]=").append(String.format(java.util.Locale.ROOT, "%.1f", v));
			}
		}
		return sb.toString();
	}

	/** Liefert eine lesbare Zusammenfassung für die Einstellungsseite. */
	String statusLine() {
		if (!hasDevice()) {
			return "Kein Controller verbunden";
		}
		InputDevice d = this.active;
		return d.getDisplayName() + " (" + d.getControllerType() + ", " + this.devices.size() + " verbunden)";
	}

	@Override
	public void close() {
		if (this.closed) {
			return;
		}
		this.closed = true;
		this.active = null;
		try {
			this.plugin.close();
		} catch (Exception e) {
			LOG.fine("[Controller] close(): " + e.getMessage());
		}
		LOG.info("[Controller] Manager geschlossen.");
	}

	// Interne Hilfsmethoden für InputComponent.ID

	static de.gurkenlabs.input4j.InputComponent.ID axisComponentId(final int axisId) {
		de.gurkenlabs.input4j.InputComponent.ID id = de.gurkenlabs.input4j.InputComponent.ID.getAxis(axisId);
		return id != null ? id : new de.gurkenlabs.input4j.InputComponent.ID(de.gurkenlabs.input4j.ComponentType.AXIS, axisId, "axis_" + axisId);
	}

	static de.gurkenlabs.input4j.InputComponent.ID buttonComponentId(final int buttonId) {
		de.gurkenlabs.input4j.InputComponent.ID id = de.gurkenlabs.input4j.InputComponent.ID.getButton(buttonId);
		return id != null ? id : new de.gurkenlabs.input4j.InputComponent.ID(de.gurkenlabs.input4j.ComponentType.BUTTON, buttonId, "button_" + buttonId);
	}
}
