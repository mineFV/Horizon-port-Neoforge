package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IFluidStateExtension: a fluid state's type, its fluid's. */
public interface IFluidStateExtension {
    default net.neoforged.neoforge.fluids.FluidType getFluidType() {
        return ((net.minecraft.world.level.material.FluidState) this).getType().getFluidType();
    }

    default float getExplosionResistance(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        net.minecraft.world.level.material.FluidState state = (net.minecraft.world.level.material.FluidState) this;
        return state.getType().getExplosionResistance(state, level, pos, explosion);
    }
}
