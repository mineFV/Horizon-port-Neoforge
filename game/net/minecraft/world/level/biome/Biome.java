package net.minecraft.world.level.biome;

/**
 * The stand-in for the game's Biome: a biome of Horizon's world, made by HorizonBiomes from its climate as Horizon gives
 * it (its base temperature, downfall, precipitation and temperature modifier). getTemperature is public as Mekanism's
 * access transformer makes it (private in the game).
 */
public final class Biome {
    private final float baseTemperature;
    private final float downfall;
    private final boolean hasPrecipitation;
    private final boolean frozen;
    /** Horizon's answer it was made from ("climate id"), to tell a changed climate. Not the game's. */
    final String horizonClimate;

    Biome(float baseTemperature, float downfall, boolean hasPrecipitation, boolean frozen, String horizonClimate) {
        this.baseTemperature = baseTemperature;
        this.downfall = downfall;
        this.hasPrecipitation = hasPrecipitation;
        this.frozen = frozen;
        this.horizonClimate = horizonClimate;
    }

    /**
     * Its temperature at a position: its base temperature, frozen where its modifier says, lowered with the height
     * (HorizonBiomes.temperature, after Horizon's; observed). The game keeps a thread's last 1024 answers by position,
     * which gives the same values for a block's position (BlockPos.asLong tells them apart).
     */
    public float getTemperature(net.minecraft.core.BlockPos pos) {
        return HorizonBiomes.temperature(baseTemperature, frozen, pos);
    }
}
