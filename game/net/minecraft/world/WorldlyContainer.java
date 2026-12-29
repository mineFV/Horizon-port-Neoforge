package net.minecraft.world;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's WorldlyContainer: a container that says which of its slots each side reaches, and what goes in and comes out there. */
public interface WorldlyContainer extends Container {
    int[] getSlotsForFace(Direction side);

    boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side);

    boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side);
}
