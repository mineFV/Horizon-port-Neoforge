package net.minecraft.world.level;

/** The stand-in for the game's CommonLevelAccessor: what a level is asked of its blocks and its entities alike. */
public interface CommonLevelAccessor extends net.minecraft.world.level.EntityGetter, net.minecraft.world.level.LevelReader, net.minecraft.world.level.LevelSimulatedRW {

    @Override
    default boolean isUnobstructed(net.minecraft.world.entity.Entity entity, net.minecraft.world.phys.shapes.VoxelShape shape) {
        return net.minecraft.world.level.EntityGetter.super.isUnobstructed(entity, shape);
    }
}
