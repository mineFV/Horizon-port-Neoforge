package net.minecraft.world.item;

import it.unimi.dsi.fastutil.Hash;

/**
 * The stand-in for the game's ItemStackLinkedSet: its strategy, public as NeoForge's access transformer makes it
 * (Mekanism's recipe caches key their stacks by it: ItemInputCache, in an Object2ObjectOpenCustomHashMap). Observed in a
 * server (CustomMapProbe.strategies): two stacks are the same when they are one stack, or neither is null and
 * isSameItemSameComponents says so, their counts left out (Horizon's creative.rs compares them so too); a stack's hash
 * is hashItemAndComponents'. Its set (createTypeAndComponentsSet, a linked custom set) isn't modelled.
 */
public class ItemStackLinkedSet {
    public static final Hash.Strategy<? super ItemStack> TYPE_AND_TAG = new Hash.Strategy<ItemStack>() {
        @Override
        public int hashCode(ItemStack stack) {
            return ItemStack.hashItemAndComponents(stack);
        }

        @Override
        public boolean equals(ItemStack a, ItemStack b) {
            return a == b || a != null && b != null && ItemStack.isSameItemSameComponents(a, b);
        }
    };

    public ItemStackLinkedSet() {}
}
