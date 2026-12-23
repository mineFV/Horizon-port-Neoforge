package net.neoforged.neoforge.client.extensions.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * The stand-in for NeoForge's IClientFluidTypeExtensions: how a fluid looks, as its mod says it (RegisterClientExtensionsEvent), as
 * NeoForge says it of the game's, else nothing and white (observed on the client's classes: essais' explore Fluids). What it does
 * in the world (its fog, an overlay) isn't modelled.
 */
public interface IClientFluidTypeExtensions {
    IClientFluidTypeExtensions DEFAULT = new HorizonFluidLooks(null, null, null, -1);

    static IClientFluidTypeExtensions of(FluidState state) {
        return of(state.getFluidType());
    }

    static IClientFluidTypeExtensions of(Fluid fluid) {
        return of(fluid.getFluidType());
    }

    static IClientFluidTypeExtensions of(FluidType type) {
        return HorizonFluidLooks.of(type);
    }

    default int getTintColor() {
        return -1;
    }

    default ResourceLocation getStillTexture() {
        return null;
    }

    default ResourceLocation getFlowingTexture() {
        return null;
    }

    default ResourceLocation getOverlayTexture() {
        return null;
    }

    default int getTintColor(FluidStack stack) {
        return getTintColor();
    }

    default ResourceLocation getStillTexture(FluidStack stack) {
        return getStillTexture();
    }

    default ResourceLocation getFlowingTexture(FluidStack stack) {
        return getFlowingTexture();
    }

    default ResourceLocation getOverlayTexture(FluidStack stack) {
        return getOverlayTexture();
    }
}
