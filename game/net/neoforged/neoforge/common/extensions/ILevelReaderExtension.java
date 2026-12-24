package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's ILevelReaderExtension: its supertypes alone (game/README.md, "What isn't here"). */
public interface ILevelReaderExtension {
    /** What its registries have of that key. */
    default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> key) {
        return ((net.minecraft.world.level.LevelReader) this).registryAccess().holder(key);
    }
}
