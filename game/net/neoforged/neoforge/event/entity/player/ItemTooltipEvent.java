package net.neoforged.neoforge.event.entity.player;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** The stand-in for NeoForge's ItemTooltipEvent: what a stack says under the mouse, a list its listeners change; its player null where there is none. */
public class ItemTooltipEvent extends PlayerEvent {
    private final TooltipFlag flags;
    private final ItemStack itemStack;
    private final List<Component> toolTip;
    private final Item.TooltipContext context;

    public ItemTooltipEvent(ItemStack itemStack, Player entityPlayer, List<Component> list, TooltipFlag flags, Item.TooltipContext context) {
        super(entityPlayer);
        this.itemStack = itemStack;
        this.toolTip = list;
        this.flags = flags;
        this.context = context;
    }

    public TooltipFlag getFlags() {
        return flags;
    }

    public ItemStack getItemStack() {
        return itemStack;
    }

    public List<Component> getToolTip() {
        return toolTip;
    }

    @Override
    public Player getEntity() {
        return super.getEntity();
    }

    public Item.TooltipContext getContext() {
        return context;
    }
}
