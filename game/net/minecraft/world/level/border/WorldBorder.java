package net.minecraft.world.level.border;

/** The stand-in for the game's WorldBorder: a level's, Horizon's to tell. */
public class WorldBorder {
    public boolean isWithinBounds(net.minecraft.core.BlockPos pos) {
        return isWithinBounds(pos.getX(), pos.getZ());
    }

    public boolean isWithinBounds(double x, double z) {
        return net.minecraft.world.level.HorizonWorld.inBorder(x, z);
    }
}
