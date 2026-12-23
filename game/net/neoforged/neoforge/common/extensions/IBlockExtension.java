package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's IBlockExtension: its supertypes, a block's stack for a player's pick, what a neighbour's change does. */
public interface IBlockExtension {
    /** Observed (probe/BlockItemProbe.java, neighbours): nothing, unless the block says otherwise. */
    default void onNeighborChange(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighbor) {}

    /** Observed on every state of the game's (probe/BlockItemProbe.java, weakly; essais' explore WeakChanges): no, but for a comparator (HorizonGameBlocks). */
    default boolean getWeakChanges(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
        return false;
    }

    /** Observed (probe/BlockItemProbe.java, clones): the block's own getCloneItemStack, given the level, the position and the state. */
    default net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.phys.HitResult target, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        return ((net.minecraft.world.level.block.Block) this).getCloneItemStack(level, pos, state);
    }

    /** Whether a block passes the redstone power around it on: when it conducts redstone (observed on every state of the game's: essais' explore WeakPower). */
    default boolean shouldCheckWeakPower(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.SignalGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) {
        return state.isRedstoneConductor(level, pos);
    }

    /** Observed (probe/LightProbe.java): false, whatever the state's light (none, its properties', a block's own). */
    default boolean hasDynamicLightEmission(net.minecraft.world.level.block.state.BlockState state) {
        return false;
    }

    /**
     * Observed (probe/LightProbe.java): the state's own light (BlockStateBase.getLightEmission), the getter asked nothing,
     * its auxiliary light manager not even when the block says its light is dynamic; a null getter too.
     */
    default int getLightEmission(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return state.getLightEmission();
    }
}
