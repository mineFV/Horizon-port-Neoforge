package net.neoforged.neoforge.registries;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/** The stand-in for NeoForge's DeferredBlock: a registered block. */
public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements ItemLike {
    protected DeferredBlock(ResourceKey<Block> key) {
        super(key);
    }

    public static <T extends Block> DeferredBlock<T> createBlock(ResourceKey<Block> key) {
        return new DeferredBlock<>(key);
    }

    public static <T extends Block> DeferredBlock<T> createBlock(net.minecraft.resources.ResourceLocation key) {
        return createBlock(ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, key));
    }

    public net.minecraft.world.item.ItemStack toStack() {
        return toStack(1);
    }

    public net.minecraft.world.item.ItemStack toStack(int count) {
        net.minecraft.world.item.ItemStack stack = asItem().getDefaultInstance();
        if (stack.isEmpty()) throw new IllegalStateException("Block does not have a corresponding item: " + key);
        stack.setCount(count);
        return stack;
    }

    /** Its block's item (Block.asItem). */
    @Override
    public net.minecraft.world.item.Item asItem() {
        return get().asItem();
    }
}
