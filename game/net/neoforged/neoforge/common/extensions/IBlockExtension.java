package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's IBlockExtension: its supertypes, a block's stack for a player's pick, what a neighbour's change does. */
public interface IBlockExtension {
    /** What a tool makes of it; null: nothing. */
    default net.minecraft.world.level.block.state.BlockState getToolModifiedState(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.item.context.UseOnContext context,
            net.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate) {
        return net.minecraft.world.level.block.HorizonToolStates.of(state, context, itemAbility, simulate);
    }

    default net.minecraft.world.level.block.SoundType getSoundType(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return ((net.minecraft.world.level.block.Block) this).horizonSound(state);
    }

    /** What one that finds its way makes of it; null: as the game makes it by its shape (observed: probe/ShownProbe). */
    default net.minecraft.world.level.pathfinder.PathType getBlockPathType(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return null;
    }

    /** Whether redstone dust beside it turns to it: when it gives a signal (observed: probe/ShownProbe). */
    default boolean canConnectRedstone(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return state.isSignalSource() && direction != null;
    }

    /** Turned in the world: as its state is (observed: SaysProbe). */
    default net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Rotation direction) {
        return state.rotate(direction);
    }

    /** Whether a fluid beside it is drawn with its overlay: not beside a block of a mod's (observed: SaysProbe), but one that says so. */
    default boolean shouldDisplayFluidOverlay(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.FluidState fluidState) {
        if (state.getBlock().horizonOther()) throw new UnsupportedOperationException("whether a fluid beside " + state + " is drawn with its overlay isn't modelled (horizon-port-neoforge)");
        return false;
    }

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

    /** Its block's own, whoever walks on it. */
    default float getFriction(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.Entity entity) {
        return state.getBlock().getFriction();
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
        return net.minecraft.world.level.HorizonWorld.playerBreaks(level, pos, player, willHarvest);
    }

    /** The experience it gives broken: none; the game's own isn't modelled. */
    default int getExpDrop(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, net.minecraft.world.item.ItemStack tool) {
        if (state.getBlock().horizonOther()) throw new UnsupportedOperationException("the experience of " + state + " isn't modelled (horizon-port-neoforge)");
        return 0;
    }

    /** Something set it alight (observed: only TNT does anything: it is lit): Horizon's own TNT; another of the game's, nothing. */
    default void onCaughtFire(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction, net.minecraft.world.entity.LivingEntity igniter) {
        if (state.getBlock().horizonOther() && String.valueOf(state.getBlock().horizonId()).equals("minecraft:tnt")) net.minecraft.world.level.HorizonWorld.lightTnt(level, pos, igniter);
    }

    /** The odds it goes by once it burns (observed on each state of the game's: HorizonFire); a mod's own as it said them. */
    default int getFlammability(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return net.minecraft.world.level.block.HorizonFire.burnsBy(state);
    }

    /** The odds it takes fire by. */
    default int getFireSpreadSpeed(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return net.minecraft.world.level.block.HorizonFire.ignites(state);
    }

    /** Whether it goes by any (observed on each state of the game's); a mod's own burns when it says so. */
    default boolean isFlammable(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getFlammability(level, pos, direction) > 0;
    }

    /** Whether a soil bears a plant, whatever the plant says: none of the game's own says (compared: probe/PlantProbe). */
    default net.neoforged.neoforge.common.util.TriState canSustainPlant(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos soilPosition, net.minecraft.core.Direction facing, net.minecraft.world.level.block.state.BlockState plant) {
        return net.neoforged.neoforge.common.util.TriState.DEFAULT;
    }

    /** Farmland that is wet. */
    default boolean isFertile(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return state.is(net.minecraft.world.level.block.Blocks.FARMLAND) && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.MOISTURE) > 0;
    }

    /** What a map shows of it there, its state's own unless its class says. */
    default net.minecraft.world.level.material.MapColor getMapColor(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.material.MapColor defaultColor) {
        return defaultColor;
    }
}
