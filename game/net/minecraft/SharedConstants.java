package net.minecraft;

/** The stand-in for the game's SharedConstants: what a mod asks of how the game was made. */
public class SharedConstants {
    /** Only for the game's own makers: no (observed: essais' explore Potions). */
    public static boolean debugVoidTerrain(net.minecraft.world.level.ChunkPos chunkPos) {
        return false;
    }
}
