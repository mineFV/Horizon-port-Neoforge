package net.minecraft.core.dispenser;

import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's DispenseItemBehavior: what a dispenser does with a stack; NOOP gives it back (observed). */
public interface DispenseItemBehavior {
    DispenseItemBehavior NOOP = (source, stack) -> stack;

    ItemStack dispense(BlockSource source, ItemStack stack);
}
