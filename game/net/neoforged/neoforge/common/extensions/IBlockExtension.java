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

    /** Observed (probe/PlacingProbe): its block's own. */
    default float getExplosionResistance(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        return state.getBlock().getExplosionResistance();
    }

    /** Blown up (observed): air in its place. That its block hears of it first is the game's own. */
    default void onBlockExploded(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
    }

    /** Observed: its properties' say. */
    default net.minecraft.world.level.material.PushReaction getPistonPushReaction(net.minecraft.world.level.block.state.BlockState state) {
        return null;
    }

    /**
     * A player breaks it: Horizon's own (PlayerRef::destroy_block: what is seen and heard, the drops their tool gives, their statistics and
     * their hunger): whether it broke. NeoForge's own has its block told first (playerWillDestroy), then sets what fluid was there.
     */
    default boolean onDestroyedByPlayer(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        return net.minecraft.world.level.HorizonWorld.playerBreaks(pos, player, willHarvest);
    }

    /** The experience it gives broken: none; the game's own isn't modelled. */
    default int getExpDrop(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, net.minecraft.world.item.ItemStack tool) {
        if (state.getBlock().horizonOther()) throw new UnsupportedOperationException("the experience of " + state + " isn't modelled (horizon-port-neoforge)");
        return 0;
    }

    /** Something set it alight (observed: only TNT does anything: it is lit): Horizon's own TNT; another of the game's, nothing. */
    default void onCaughtFire(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction, net.minecraft.world.entity.LivingEntity igniter) {
        if (state.getBlock().horizonOther() && String.valueOf(state.getBlock().horizonId()).equals("minecraft:tnt")) net.minecraft.world.level.HorizonWorld.lightTnt(pos, igniter);
    }

    /** Observed on each state of the game's (HorizonFire); a mod's own burns when it says so. */
    default boolean isFlammable(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return net.minecraft.world.level.block.HorizonFire.burns(state);
    }
}
