package net.minecraft.world.entity.projectile;

import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemSupplier: a thrown thing that is drawn as a stack. */
public interface ItemSupplier {
    ItemStack getItem();
}
