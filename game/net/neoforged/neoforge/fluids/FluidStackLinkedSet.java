package net.neoforged.neoforge.fluids;

import it.unimi.dsi.fastutil.Hash;

/**
 * The stand-in for NeoForge's FluidStackLinkedSet: its strategy (Mekanism's fluid recipe caches, FluidInputCache, and
 * the fluids a slot's item holds, IFluidHandlerSlot.gatherKnownFluids, in an Object2ObjectOpenCustomHashMap). Observed
 * in a server (CustomMapProbe.strategies): two stacks are the same when they are one stack, or neither is null and
 * isSameFluidSameComponents says so, their amounts left out; a stack's hash is hashFluidAndComponents'. Its set
 * (createTypeAndComponentsSet, a linked custom set) isn't modelled.
 */
public class FluidStackLinkedSet {
    public static final Hash.Strategy<? super FluidStack> TYPE_AND_COMPONENTS = new Hash.Strategy<FluidStack>() {
        @Override
        public int hashCode(FluidStack stack) {
            return FluidStack.hashFluidAndComponents(stack);
        }

        @Override
        public boolean equals(FluidStack a, FluidStack b) {
            return a == b || a != null && b != null && FluidStack.isSameFluidSameComponents(a, b);
        }
    };

    public FluidStackLinkedSet() {}
}
