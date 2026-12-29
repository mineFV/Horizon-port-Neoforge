package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.item.ItemStack;

/** Not the game's: one slot of an ItemContainerContents as it is saved. */
record HorizonContainerSlot(int index, ItemStack item) {
    static final Codec<HorizonContainerSlot> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.intRange(0, 255).fieldOf("slot").forGetter(HorizonContainerSlot::index),
            ItemStack.CODEC.fieldOf("item").forGetter(HorizonContainerSlot::item)
    ).apply(i, HorizonContainerSlot::new));
}
