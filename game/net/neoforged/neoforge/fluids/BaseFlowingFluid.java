package net.neoforged.neoforge.fluids;

import java.util.function.Supplier;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * The stand-in for NeoForge's BaseFlowingFluid. Its properties are kept as a mod gives them (Properties, made where a
 * mod registers its fluids, each setter giving them back, observed). The fluids themselves (Source, Flowing) are made
 * by a registry's supplier, which Horizon calls only when the fluid is asked for: making one refuses, a mod's own
 * fluids in a world not being modelled, and so does each of their members.
 */
public abstract class BaseFlowingFluid extends net.minecraft.world.level.material.FlowingFluid {
    protected BaseFlowingFluid(Properties properties) {
        throw refused("<init>");
    }

    static UnsupportedOperationException refused(String member) {
        return new UnsupportedOperationException("net.neoforged.neoforge.fluids.BaseFlowingFluid." + member + ": a mod's own fluid isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public FluidType getFluidType() {
        throw refused("getFluidType");
    }

    @Override
    public Fluid getFlowing() {
        throw refused("getFlowing");
    }

    @Override
    public Fluid getSource() {
        throw refused("getSource");
    }

    @Override
    public boolean isSame(Fluid fluid) {
        throw refused("isSame");
    }

    @Override
    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        throw refused("getPickupSound");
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

    /** The stand-in for BaseFlowingFluid.Source: made by a supplier, refusing (above). */
    public static class Source extends BaseFlowingFluid {
        public Source(Properties properties) {
            super(properties);
        }

        @Override
        public int getAmount(FluidState state) {
            throw refused("Source.getAmount");
        }

        @Override
        public boolean isSource(FluidState state) {
            throw refused("Source.isSource");
        }
    }

    /** The stand-in for BaseFlowingFluid.Flowing: made by a supplier, refusing (above). */
    public static class Flowing extends BaseFlowingFluid {
        public Flowing(Properties properties) {
            super(properties);
        }

        @Override
        protected void createFluidStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Fluid, FluidState> builder) {
            throw refused("Flowing.createFluidStateDefinition");
        }

        @Override
        public int getAmount(FluidState state) {
            throw refused("Flowing.getAmount");
        }

        @Override
        public boolean isSource(FluidState state) {
            throw refused("Flowing.isSource");
        }
    }
}
