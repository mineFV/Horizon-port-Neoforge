package net.neoforged.neoforge.fluids;

import java.util.function.Supplier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * The stand-in for NeoForge's BaseFlowingFluid. Its properties are kept as a mod gives them (Properties, made where a
 * mod registers its fluids, each setter giving them back, observed). Its fluids (Source, Flowing) are made with them, as
 * a mod's buckets make them: their states (a flowing one's level, 7 first), amounts, whether they are sources, their
 * type, source and flowing fluid and whether another is the same (observed: FluidProbe); what they do in a world isn't
 * modelled (each other member refuses).
 */
public abstract class BaseFlowingFluid extends net.minecraft.world.level.material.FlowingFluid {
    private final Supplier<? extends FluidType> fluidType;
    private final Supplier<? extends Fluid> still;
    private final Supplier<? extends Fluid> flowing;
    private final Supplier<? extends net.minecraft.world.item.Item> bucket;

    protected BaseFlowingFluid(Properties properties) {
        this.fluidType = properties.fluidType;
        this.still = properties.still;
        this.flowing = properties.flowing;
        this.bucket = properties.bucket;
        this.explosionResistance = properties.explosionResistance == null ? 1.0F : properties.explosionResistance;
    }

    private final float explosionResistance;

    /** As its properties say; 1 when they don't (observed: probe/ModFluidProbe). */
    @Override
    protected float getExplosionResistance() {
        return explosionResistance;
    }

    static UnsupportedOperationException refused(String member) {
        return new UnsupportedOperationException("net.neoforged.neoforge.fluids.BaseFlowingFluid." + member + ": a mod's own fluid isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public FluidType getFluidType() {
        return fluidType.get();
    }

    @Override
    public Fluid getFlowing() {
        return flowing.get();
    }

    @Override
    public Fluid getSource() {
        return still.get();
    }

    /** Observed: air when its properties gave none. */
    @Override
    public net.minecraft.world.item.Item getBucket() {
        return bucket == null ? net.minecraft.world.item.Items.AIR : bucket.get();
    }

    @Override
    public boolean isSame(Fluid fluid) {
        return fluid == still.get() || fluid == flowing.get();
    }

    @Override
    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        throw refused("getPickupSound");
    }

    @Override
    protected net.minecraft.world.level.block.state.BlockState createLegacyBlock(FluidState state) {
        throw refused("createLegacyBlock");
    }

    /** The stand-in for BaseFlowingFluid.Properties: what a mod gives of its fluid, kept; each setter gives it back. */
    public static class Properties {
        private final Supplier<? extends FluidType> fluidType;
        private final Supplier<? extends Fluid> still;
        private final Supplier<? extends Fluid> flowing;
        private Supplier<? extends net.minecraft.world.item.Item> bucket;
        private Supplier<? extends net.minecraft.world.level.block.LiquidBlock> block;
        private Integer slopeFindDistance, levelDecreasePerBlock, tickRate;
        private Float explosionResistance;

        public Properties(Supplier<? extends FluidType> fluidType, Supplier<? extends Fluid> still, Supplier<? extends Fluid> flowing) {
            this.fluidType = fluidType;
            this.still = still;
            this.flowing = flowing;
        }

        public Properties bucket(Supplier<? extends net.minecraft.world.item.Item> bucket) {
            this.bucket = bucket;
            return this;
        }

        public Properties block(Supplier<? extends net.minecraft.world.level.block.LiquidBlock> block) {
            this.block = block;
            return this;
        }

        public Properties slopeFindDistance(int distance) {
            this.slopeFindDistance = distance;
            return this;
        }

        public Properties levelDecreasePerBlock(int decrease) {
            this.levelDecreasePerBlock = decrease;
            return this;
        }

        public Properties explosionResistance(float resistance) {
            this.explosionResistance = resistance;
            return this;
        }

        public Properties tickRate(int rate) {
            this.tickRate = rate;
            return this;
        }
    }

    /** The stand-in for BaseFlowingFluid.Source: a source, of 8 (observed). */
    public static class Source extends BaseFlowingFluid {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }

    /** The stand-in for BaseFlowingFluid.Flowing: its states' level, 7 first, which is its amount; not a source (observed). */
    public static class Flowing extends BaseFlowingFluid {
        public Flowing(Properties properties) {
            super(properties);
            registerDefaultState(getStateDefinition().any().setValue(LEVEL, 7));
        }

        @Override
        protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }
}
