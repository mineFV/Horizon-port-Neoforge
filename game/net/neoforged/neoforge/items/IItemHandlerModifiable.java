package net.neoforged.neoforge.items;

import net.minecraft.world.item.ItemStack;

/** The stand-in for NeoForge's IItemHandlerModifiable: an item handler whose slots are set (a mod's implement it). */
public interface IItemHandlerModifiable extends IItemHandler {
    void setStackInSlot(int slot, ItemStack stack);
}
