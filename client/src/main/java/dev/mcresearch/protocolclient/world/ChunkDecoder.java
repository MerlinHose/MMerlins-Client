package dev.mcresearch.protocolclient.world;

import dev.mcresearch.protocolclient.protocol.ProtocolException;
import dev.mcresearch.protocolclient.protocol.codec.PacketReader;
import dev.mcresearch.protocolclient.protocol.packet.Clientbound;
import java.util.BitSet;
import java.util.List;
import java.util.Map;

/**
 * Interpretiert den Sektionspuffer, Heightmaps, Block-Entities und Licht eines {@code level_chunk_with_light}
 * (docs/18 §2–§6). Jede Abweichung von der erwarteten Struktur ist ein {@link ProtocolException}; der Puffer muss
 * exakt aufgebraucht werden.
 */
public final class ChunkDecoder {
	private final DimensionInfo dimension;
	private final BlockRegistry registry;
	private final int biomeCount;
	/** Protokoll 775+ sendet pro Sektion ein zusätzliches {@code short fluids}-Feld; 773/774 nur {@code short nonEmpty}. */
	private final boolean hasFluidCount;
	/**
	 * Effektive globale Blockzustandsgröße für globalBits-Berechnung.
	 * V773/V774 packen mit 15 Bit (ceilLog2(32768)=15, deckt alle 15-Bit-IDs ab);
	 * V775+ verwenden die V777-Registry (ceilLog2=16).
	 */
	private final int blockStateGlobalSize;
	/** Übersetzungstabelle V77x→V777 (null für Protokoll 777). */
	private final int[] blockTranslation;
	/**
	 * V770 (1.21.5) hängt nach den Sektionen kompakte Metadaten an (24×short + variabler BitSet, alles null).
	 * Diese wurden in V771 (1.21.6) entfernt. Bytes werden übersprungen; Inhalt ist immer 0x00.
	 */
	private final boolean hasCompactSectionTrailer;

	/**
	 * @param biomeCount Anzahl Einträge der synchronisierten Registry {@code minecraft:worldgen/biome} (globale Biom-Palette)
	 * @param protocol   Protokollnummer der Verbindung (bestimmt das Sektionsformat)
	 */
	public ChunkDecoder(final DimensionInfo dimension, final BlockRegistry registry, final int biomeCount, final int protocol) {
		if (biomeCount <= 0) {
			throw new IllegalArgumentException("biome registry is empty");
		}
		this.dimension = dimension;
		this.registry = registry;
		this.biomeCount = biomeCount;
		this.hasFluidCount = protocol >= 775;
		// V773/V774: 15-Bit-Packung → 32768 deckt den gesamten 15-Bit-Wertebereich (0-32767) ab
		this.blockStateGlobalSize = protocol < 775 ? 32768 : registry.size();
		this.hasCompactSectionTrailer = protocol == 770;
		this.blockTranslation = BlockStateTranslator.load(protocol);
	}

	/** Sektionsanzahl aus der Dimension: {@code height / 16} (Overworld 384 → 24, Nether/End 256 → 16). */
	public int sectionCount() {
		return this.dimension.height() >> 4;
	}

	public Chunk decode(final Clientbound.LevelChunkWithLight packet) throws ProtocolException {
		validateHeightmaps(packet.heightmaps());
		ChunkSection[] sections = readSections(packet.sectionData(), packet.chunkX(), packet.chunkZ());
		Chunk chunk = new Chunk(packet.chunkX(), packet.chunkZ(), this.dimension, sections, packet.heightmaps(), packet.sectionData().length);
		int maxY = this.dimension.minY() + this.dimension.height();
		for (Clientbound.BlockEntityInfo info : packet.blockEntities()) {
			if (info.y() < this.dimension.minY() || info.y() >= maxY) {
				throw new ProtocolException("Block entity at y=" + info.y() + " outside world height");
			}
			String type = this.registry.blockEntityType(info.typeId());
			if (type == null) {
				throw new ProtocolException("Unknown block entity type " + info.typeId() + " (" + this.registry.blockEntityTypeCount() + " known)");
			}
			chunk.putBlockEntity(new BlockEntity(packet.chunkX() * 16 + info.localX(), info.y(), packet.chunkZ() * 16 + info.localZ(), info.typeId(),
				type, info.nbt()));
		}
		applyLight(chunk, packet.light());
		return chunk;
	}

	private ChunkSection[] readSections(final byte[] buffer, final int chunkX, final int chunkZ) throws ProtocolException {
		PacketReader r = new PacketReader(buffer);
		ChunkSection[] sections = new ChunkSection[sectionCount()];
		for (int i = 0; i < sections.length; i++) {
			try {
				// Alle Protokolle ≥773 senden short nonEmpty; ≥775 zusätzlich short fluids
				int nonEmpty = r.readShort() & 0xFFFF;
				int fluids = this.hasFluidCount ? (r.readShort() & 0xFFFF) : 0;
				PalettedContainer states = PalettedContainer.read(r, PalettedContainer.Kind.BLOCK_STATES, this.blockStateGlobalSize);
				if (this.blockTranslation != null) {
					states.translateBlockStates(this.blockTranslation);
				}
				PalettedContainer biomes = PalettedContainer.read(r, PalettedContainer.Kind.BIOMES, this.biomeCount);
				sections[i] = new ChunkSection(nonEmpty, fluids, states, biomes);
			} catch (ProtocolException e) {
				throw new ProtocolException("Chunk " + chunkX + "," + chunkZ + " section " + i + " (y=" + ((this.dimension.minY() >> 4) + i) + "): "
					+ e.getMessage(), e);
			}
		}
		if (r.remaining() != 0) {
			if (this.hasCompactSectionTrailer) {
				// V770 (1.21.5): kompakte Sektionsmetadaten überspringen (24×short + variabler BitSet, empirisch alle 0x00)
				r.skip(r.remaining());
			} else {
				throw new ProtocolException("Chunk " + chunkX + "," + chunkZ + ": " + r.remaining() + " trailing bytes after " + sections.length + " sections");
			}
		}
		return sections;
	}

	/** Biom-Puffer aus {@code chunks_biomes}: je Sektion nur ein Biom-Container, ohne Restbytes. */
	public PalettedContainer[] decodeBiomes(final byte[] buffer) throws ProtocolException {
		PacketReader r = new PacketReader(buffer);
		PalettedContainer[] biomes = new PalettedContainer[sectionCount()];
		for (int i = 0; i < biomes.length; i++) {
			biomes[i] = PalettedContainer.read(r, PalettedContainer.Kind.BIOMES, this.biomeCount);
		}
		if (r.remaining() != 0) {
			throw new ProtocolException("chunks_biomes: " + r.remaining() + " trailing bytes after " + biomes.length + " sections");
		}
		return biomes;
	}

	private void validateHeightmaps(final Map<Integer, long[]> heightmaps) throws ProtocolException {
		int bits = this.dimension.heightmapBits();
		int expected = BitStorage.longsFor(bits, 256);
		for (Map.Entry<Integer, long[]> e : heightmaps.entrySet()) {
			if (e.getValue().length != expected) {
				throw new ProtocolException("Heightmap " + e.getKey() + " has " + e.getValue().length + " longs, expected " + expected);
			}
			for (int v : BitStorage.unpack(e.getValue(), bits, 256)) {
				if (v > this.dimension.height()) {
					throw new ProtocolException("Heightmap " + e.getKey() + " value " + v + " exceeds height " + this.dimension.height());
				}
			}
		}
	}

	/**
	 * Überträgt Lichtdaten wie {@code ClientPacketListener#readSectionList}: Bit in der Maske → Array, Bit in der
	 * Leer-Maske → leere Sektion, sonst unverändert. Bits außerhalb {@code sections + 2} sind ungültig.
	 */
	public void applyLight(final Chunk chunk, final Clientbound.LightData light) throws ProtocolException {
		applyLayer(chunk, true, light.skyMask(), light.emptySkyMask(), light.skyArrays());
		applyLayer(chunk, false, light.blockMask(), light.emptyBlockMask(), light.blockArrays());
	}

	private static void applyLayer(final Chunk chunk, final boolean sky, final BitSet mask, final BitSet empty, final List<byte[]> arrays)
		throws ProtocolException {
		int count = chunk.lightSectionCount();
		String layer = sky ? "sky" : "block";
		if (mask.length() > count || empty.length() > count) {
			throw new ProtocolException(layer + " light mask uses bit " + (Math.max(mask.length(), empty.length()) - 1) + ", only " + count
				+ " light sections");
		}
		if (mask.intersects(empty)) {
			throw new ProtocolException(layer + " light section marked both present and empty");
		}
		if (arrays.size() != mask.cardinality()) {
			throw new ProtocolException(layer + " light: " + arrays.size() + " arrays for " + mask.cardinality() + " mask bits");
		}
		int next = 0;
		for (int i = mask.nextSetBit(0); i >= 0; i = mask.nextSetBit(i + 1)) {
			chunk.setLight(sky, i, arrays.get(next++));
		}
		for (int i = empty.nextSetBit(0); i >= 0; i = empty.nextSetBit(i + 1)) {
			chunk.setLight(sky, i, Chunk.EMPTY_LIGHT);
		}
	}
}
