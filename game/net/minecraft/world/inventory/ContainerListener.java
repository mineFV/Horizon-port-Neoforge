package net.minecraft.world.inventory;

import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ContainerListener: who is told what of a menu has changed. */
public interface ContainerListener {
    void slotChanged(AbstractContainerMenu containerToSend, int slot, ItemStack stack);

    void dataChanged(AbstractContainerMenu containerMenu, int dataSlotIndex, int value);
}
