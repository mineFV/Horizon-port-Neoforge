package net.minecraft.client.renderer.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ItemPropertyFunction: a number of a stack's, by which its model changes. */
public interface ItemPropertyFunction {
    float call(ItemStack stack, ClientLevel level, LivingEntity entity, int seed);
}
