package net.minecraft.world.level.levelgen;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Heightmap {
    public Heightmap(net.minecraft.world.level.chunk.ChunkAccess p0, net.minecraft.world.level.levelgen.Heightmap.Types p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.Heightmap.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static enum Types implements net.minecraft.util.StringRepresentable {
        WORLD_SURFACE_WG, WORLD_SURFACE, OCEAN_FLOOR_WG, OCEAN_FLOOR, MOTION_BLOCKING, MOTION_BLOCKING_NO_LEAVES;

        /** Observed: its name (essais' explore Own2). */
        @Override
        public String getSerializedName() {
            return name();
        }
    }
}
