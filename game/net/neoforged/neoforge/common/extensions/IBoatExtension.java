package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IBoatExtension: whether a boat is carried by a fluid, which Horizon's do by themselves. */
public interface IBoatExtension {
    default boolean canBoatInFluid(net.minecraft.world.level.material.FluidState state) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBoatExtension.canBoatInFluid");
    }

    default boolean canBoatInFluid(net.neoforged.neoforge.fluids.FluidType type) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.extensions.IBoatExtension.canBoatInFluid");
    }
}
