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
        net.minecraft.world.level.block.state.BlockState state = (net.minecraft.world.level.block.state.BlockState) this;
        return state.getBlock().isFlammable(state, level, pos, face);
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

    private net.minecraft.world.level.block.state.BlockState horizonSelf() {
        return (net.minecraft.world.level.block.state.BlockState) this;
    }

    default float getExplosionResistance(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        return horizonSelf().getBlock().getExplosionResistance(horizonSelf(), level, pos, explosion);
    }

    default void onBlockExploded(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        horizonSelf().getBlock().onBlockExploded(horizonSelf(), level, pos, explosion);
    }

    default boolean onDestroyedByPlayer(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        return horizonSelf().getBlock().onDestroyedByPlayer(horizonSelf(), level, pos, player, willHarvest, fluid);
    }

    default int getExpDrop(net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, net.minecraft.world.item.ItemStack tool) {
        return horizonSelf().getBlock().getExpDrop(horizonSelf(), level, pos, blockEntity, breaker, tool);
    }

    default void onCaughtFire(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face, net.minecraft.world.entity.LivingEntity igniter) {
        horizonSelf().getBlock().onCaughtFire(horizonSelf(), level, pos, face, igniter);
    }
}
