package net.minecraft.world.level.lighting;

/** The stand-in for the game's LightEventListener: a block's light checked again (its other members aren't here). */
public interface LightEventListener {
    void checkBlock(net.minecraft.core.BlockPos pos);
}
