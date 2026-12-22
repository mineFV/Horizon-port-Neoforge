package net.neoforged.neoforge.fluids;

import net.minecraft.world.item.ItemStack;

/** The stand-in for NeoForge's FluidUtil: a fluid's bucket (observed, BucketProbe). What it does in a world, to a player or between handlers isn't here. */
public class FluidUtil {
    private FluidUtil() {}

    /** The bucket of a fluid: its own, without what the fluid had besides; none, an empty stack, for one without a bucket. */
    public static ItemStack getFilledBucket(FluidStack fluidStack) {
        return fluidStack.getFluidType().getBucket(fluidStack);
    }
}
