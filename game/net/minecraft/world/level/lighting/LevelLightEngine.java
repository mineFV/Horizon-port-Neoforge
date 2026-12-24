package net.minecraft.world.level.lighting;

/**
 * The stand-in for the game's LevelLightEngine: a level's light (Level.getLightEngine), which is Horizon's. Checking a
 * block's light again is Horizon's LevelRef::check_light, whose documentation names LevelLightEngine.checkBlock
 * ("checklight x y z", HorizonWorld); its other members aren't modelled.
 */
public class LevelLightEngine implements LightEventListener {
    /** The one each level of Horizon's world has (Level.getLightEngine). Not the game's constructor. */
    LevelLightEngine(net.minecraft.world.level.Level level) {
        this.level = level;
    }

    private final net.minecraft.world.level.Level level;

    /** The level's light engine, for Level. Not the game's API. */
    public static LevelLightEngine horizonMade(net.minecraft.world.level.Level level) {
        return new LevelLightEngine(level);
    }

    /** Horizon checks the block light at the position again at the level's next light update (LevelRef::check_light). */
    @Override
    public void checkBlock(net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.HorizonWorld.checkLight(level, pos);
    }
}
