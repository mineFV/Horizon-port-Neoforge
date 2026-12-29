package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's ILevelReaderExtension: its supertypes alone (game/README.md, "What isn't here"). */
public interface ILevelReaderExtension {
    /** What its registries have of that key. */
    default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> key) {
        return ((net.minecraft.world.level.LevelReader) this).registryAccess().holder(key);
    }

    /** Whether every chunk is loaded that a square of so many blocks around touches. */
    default boolean isAreaLoaded(net.minecraft.core.BlockPos center, int range) {
        net.minecraft.world.level.LevelReader level = (net.minecraft.world.level.LevelReader) this;
        for (int x = center.getX() - range >> 4; x <= center.getX() + range >> 4; x++) {
            for (int z = center.getZ() - range >> 4; z <= center.getZ() + range >> 4; z++) if (!level.hasChunk(x, z)) return false;
        }
        return true;
    }
}
