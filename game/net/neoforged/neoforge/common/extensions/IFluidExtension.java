package net.neoforged.neoforge.common.extensions;

/** The stand-in for the game's IFluidExtension: a fluid's type. */
public interface IFluidExtension {
    net.neoforged.neoforge.fluids.FluidType getFluidType();

    default float getExplosionResistance(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.Explosion explosion) {
        return state.getExplosionResistance();
    }
}
