package net.minecraft.world.level.chunk.status;

/**
 * The stand-in for the game's ChunkStatus: FULL alone, the status of a chunk a level holds whole, which a mod asks a
 * level for (LevelReader.getChunk). Its name, text and index observed in a server (`standins`,
 * probe/horizonneo/probe/ChunkProbe.java). Not here: the generation's statuses before it, their order and heightmaps.
 */
public class ChunkStatus {
    public static final ChunkStatus FULL = new ChunkStatus("minecraft:full", 11);
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final ChunkStatus EMPTY = named("minecraft:empty 0");
    public static final ChunkStatus STRUCTURE_STARTS = named("minecraft:structure_starts 1");
    public static final ChunkStatus STRUCTURE_REFERENCES = named("minecraft:structure_references 2");
    public static final ChunkStatus BIOMES = named("minecraft:biomes 3");
    public static final ChunkStatus NOISE = named("minecraft:noise 4");
    public static final ChunkStatus SURFACE = named("minecraft:surface 5");
    public static final ChunkStatus CARVERS = named("minecraft:carvers 6");
    public static final ChunkStatus FEATURES = named("minecraft:features 7");
    public static final ChunkStatus INITIALIZE_LIGHT = named("minecraft:initialize_light 8");
    public static final ChunkStatus LIGHT = named("minecraft:light 9");
    public static final ChunkStatus SPAWN = named("minecraft:spawn 10");

    private final String name;
    private final int index;

    private ChunkStatus(String name, int index) {
        this.name = name;
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    private static ChunkStatus named(String nameAndNumber) {
        String[] of = nameAndNumber.split(" ");
        return new ChunkStatus(of[0], Integer.parseInt(of[1]));
    }
}
