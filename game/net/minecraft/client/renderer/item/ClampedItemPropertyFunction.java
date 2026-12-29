package net.minecraft.client.renderer.item;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's ClampedItemPropertyFunction: a stack's number, kept from 0 to 1 (compared: probe/client/ArrowDrawnProbe). */
public interface ClampedItemPropertyFunction extends ItemPropertyFunction {
    @Override
    default float call(ItemStack stack, ClientLevel level, LivingEntity entity, int seed) {
        return Mth.clamp(unclampedCall(stack, level, entity, seed), 0.0F, 1.0F);
    }

    float unclampedCall(ItemStack stack, ClientLevel level, LivingEntity entity, int seed);
}
