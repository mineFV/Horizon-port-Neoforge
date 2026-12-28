package com.example.counter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * A loot function of the mod's own: what a broken counter's block entity held goes on a list elsewhere, and the item says its number there, as
 * Mekanism's personal chests keep theirs in the world's data.
 */
public record Stamp(String word) implements LootItemFunction {
    public static final DeferredRegister<LootItemFunctionType<?>> TYPES = DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, Counter.MODID);
    static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<Stamp>> TYPE = TYPES.register("stamp",
            () -> new LootItemFunctionType<>(RecordCodecBuilder.<Stamp>mapCodec(i -> i.group(Codec.STRING.fieldOf("word").forGetter(Stamp::word)).apply(i, Stamp::new))));
    static final List<String> HELD = new ArrayList<>();

    @Override
    public LootItemFunctionType<Stamp> getType() {
        return TYPE.get();
    }

    @Override
    public ItemStack apply(ItemStack stack, LootContext context) {
        if (context.getParam(LootContextParams.BLOCK_ENTITY) instanceof CounterBlockEntity counter) {
            HELD.add(counter.getStackInSlot(0).getCount() + "+" + counter.getStackInSlot(1).getCount());
            stack.set(ModComponents.START, new ModComponents.Start(HELD.size(), word + " " + HELD));
        }
        return stack;
    }
}
