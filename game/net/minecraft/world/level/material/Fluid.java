package net.minecraft.world.level.material;

import net.neoforged.neoforge.common.extensions.IFluidExtension;

/** The stand-in for the game's Fluid: its id, given when it is made (HorizonRegistries). */
public abstract class Fluid implements IFluidExtension {
    private net.minecraft.resources.ResourceLocation horizonId;

    protected final net.minecraft.world.level.block.state.StateDefinition<Fluid, FluidState> stateDefinition;
    private FluidState defaultFluidState;

    protected Fluid() {
        net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder = new net.minecraft.world.level.block.state.StateDefinition.Builder<>(this);
        createFluidStateDefinition(builder);
        this.stateDefinition = builder.horizonCreate(FluidState::new);
        registerDefaultState(stateDefinition.any());
    }

    protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder) {}

    /** Observed: none, the empty fluid's (water's and lava's are their buckets' fill sounds: HorizonRegistries). */
    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        return java.util.Optional.empty();
    }

    protected final void registerDefaultState(FluidState state) {
        this.defaultFluidState = state;
    }

    /** Its first state. */
    public final FluidState defaultFluidState() {
        return defaultFluidState;
    }

    public net.minecraft.world.level.block.state.StateDefinition<Fluid, FluidState> getStateDefinition() {
        return stateDefinition;
    }

    /** The block a state of it is in the world. */
    protected abstract net.minecraft.world.level.block.state.BlockState createLegacyBlock(FluidState state);

    protected boolean isEmpty() {
        return false;
    }

    /** The bucket it fills: air for a fluid that has none (observed, BucketProbe). */
    public abstract net.minecraft.world.item.Item getBucket();

    public abstract boolean isSource(FluidState state);

    public abstract int getAmount(FluidState state);

    /** How many ticks between a flow of it and the next. */
    public abstract int getTickDelay(net.minecraft.world.level.LevelReader level);

    /** How high it stands in its block, what is over it counted; or not. */
    public abstract float getHeight(FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos);

    public abstract float getOwnHeight(FluidState state);

    public boolean is(net.minecraft.tags.TagKey<Fluid> tag) {
        return builtInRegistryHolder().is(tag);
    }

    public boolean isSame(Fluid fluid) {
        return fluid == this;
    }

    /** HorizonRegistries': the id this fluid was registered under. Not the game's API. */
    public void horizonRegistered(net.minecraft.resources.ResourceLocation id) {
        this.horizonId = id;
        // One asked for its holder before it is registered (a mod's, as it is made) has it bound now, as the game binds it.
        if (holder != null) holder.horizonBind(horizonKey());
    }

    private net.minecraft.resources.ResourceKey<Fluid> horizonKey() {
        return horizonId == null ? null : net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.FLUID, horizonId);
    }

    public net.minecraft.resources.ResourceLocation horizonId() {
        return horizonId;
    }

    private net.minecraft.core.Holder.Reference<Fluid> holder;

    /** Its holder: one for each fluid, its key the fluid registry's and its id (observed). */
    public net.minecraft.core.Holder.Reference<Fluid> builtInRegistryHolder() {
        if (holder == null) holder = new net.minecraft.core.Holder.Reference<>(horizonKey(), this);
        return holder;
    }

    /** Observed in a server (`standins --horizon-src`): see ItemProbe. */
    @Override
    public String toString() {
        return String.valueOf(horizonId);
    }

    /** How it resists a blast (observed: probe/PlacingProbe): water and lava as much, nothing not at all; a mod's own says so (BaseFlowingFluid). */
    protected float getExplosionResistance() {
        return switch (String.valueOf(horizonId)) {
            case "minecraft:water", "minecraft:flowing_water", "minecraft:lava", "minecraft:flowing_lava" -> 100.0F;
            case "minecraft:empty" -> 0.0F;
            default -> throw new UnsupportedOperationException("how " + horizonId + " resists a blast isn't known (horizon-port-neoforge)");
        };
    }

    /** Not the game's: the same, for its states (FluidState). */
    final float horizonResistance() {
        return getExplosionResistance();
    }
}
