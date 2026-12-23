package net.minecraft.world.item.enchantment;

import net.minecraft.core.component.DataComponentType;

/** The stand-in for the game's EnchantmentEffectComponents: the kinds of effects of an enchantment a mod names. */
public interface EnchantmentEffectComponents {
    /** What is worn stays on. */
    DataComponentType<net.minecraft.util.Unit> PREVENT_ARMOR_CHANGE = named("minecraft:prevent_armor_change");

    private static DataComponentType<net.minecraft.util.Unit> named(String id) {
        DataComponentType<net.minecraft.util.Unit> type = DataComponentType.<net.minecraft.util.Unit>builder().persistent(com.mojang.serialization.Codec.unit(net.minecraft.util.Unit.INSTANCE)).build();
        HorizonEnchantments.Effects.NAMED.put(type, id);
        return type;
    }
}
