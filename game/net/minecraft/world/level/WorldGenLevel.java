package net.minecraft.world.level;

/** The stand-in for the game's WorldGenLevel: a level features are placed in. */
public interface WorldGenLevel extends net.minecraft.world.level.ServerLevelAccessor {
    long getSeed();

    default boolean ensureCanWrite(net.minecraft.core.BlockPos pos) {
        return true;
    }

    /** What is placed now, for a crash's report alone. */
    default void setCurrentlyGenerating(java.util.function.Supplier<String> currentlyGenerating) {}
}
