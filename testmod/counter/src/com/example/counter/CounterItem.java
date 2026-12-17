package com.example.counter;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

/**
 * The counter block's item, whose own code draws its looks, as Mekanism's energy items do: a stack with a start (its
 * component) draws a bar under it, as long as the seconds it starts at (13 at most), in green when it is uncommon (its
 * default, once the mod patched it: Counter), else red; its tooltip says, in green, where it starts, then, in italic
 * grey, a text whose key no language has.
 */
public class CounterItem extends BlockItem {
    public CounterItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return stack.has(ModComponents.START.get());
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        ModComponents.Start start = stack.get(ModComponents.START.get());
        return start == null ? 0 : (int) Math.min(13, start.seconds());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return stack.get(DataComponents.RARITY) == Rarity.UNCOMMON ? 0x55FF55 : 0xFF5555;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        ModComponents.Start start = stack.get(ModComponents.START.get());
        tooltip.add(Component.translatable("counter.starts", start == null ? 0L : start.seconds()).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("counter.unnamed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }
}
