package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IBlockStateExtension: what a state is in the world, Horizon's, refused when asked, but what its block says. */
public interface IBlockStateExtension {
    /** Observed (probe/BlockItemProbe.java, neighbours): its block's onNeighborChange, given this state and the rest as they come. */
    default void onNeighborChange(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighbor) {
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        state.getBlock().onNeighborChange(state, level, pos, neighbor);
    }

    /** Observed (probe/BlockItemProbe.java, clones): its block's getCloneItemStack, given this state and the rest as they come. */
    default net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.phys.HitResult target, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        return state.getBlock().getCloneItemStack(state, target, level, pos, player);
    }

    /** Observed (probe/BlockItemProbe.java, weakly): its block's getWeakChanges, given this state and the rest as they come. */
    default boolean getWeakChanges(net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        return state.getBlock().getWeakChanges(state, level, pos);
    }

    default boolean isFlammable(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) {
        throw new UnsupportedOperationException("whether a block state burns in the world isn't modelled (horizon-port-neoforge)");
    }

    /**
     * Observed (probe/LightProbe.java): its block's getLightEmission, given this state, the getter (null too) and the
     * position as they come, once; the getter itself asked nothing.
     */
    default int getLightEmission(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        return state.getBlock().getLightEmission(state, level, pos);
    }

    /** Observed (probe/LightProbe.java): its block's hasDynamicLightEmission, given this state, once. */
    default boolean hasDynamicLightEmission() {
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        return state.getBlock().hasDynamicLightEmission(state);
    }
}
