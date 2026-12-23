package net.minecraft.world.level;

/** The stand-in for the game's LevelWriter: setting, removing and breaking a block (Level does it, Horizon's own way). */
public interface LevelWriter {
    boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags, int recursionLeft);

    default boolean setBlock(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, int flags) {
        return setBlock(pos, state, flags, 512);
    }

    boolean removeBlock(net.minecraft.core.BlockPos pos, boolean isMoving);

    default boolean destroyBlock(net.minecraft.core.BlockPos pos, boolean dropBlock) {
        return destroyBlock(pos, dropBlock, null);
    }

    default boolean destroyBlock(net.minecraft.core.BlockPos pos, boolean dropBlock, net.minecraft.world.entity.Entity entity) {
        return destroyBlock(pos, dropBlock, entity, 512);
    }

    boolean destroyBlock(net.minecraft.core.BlockPos pos, boolean dropBlock, net.minecraft.world.entity.Entity entity, int recursionLeft);

    /** A level that takes none (a client's): a server's does (ServerLevel). */
    default boolean addFreshEntity(net.minecraft.world.entity.Entity entity) {
        return false;
    }
}
