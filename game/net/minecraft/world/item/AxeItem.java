package net.minecraft.world.item;

/** The stand-in for the game's AxeItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class AxeItem extends net.minecraft.world.item.DiggerItem {

    public AxeItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE, p1);
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AxeItem.canPerformAction");
    }

    public static net.minecraft.world.level.block.state.BlockState getAxeStrippingState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AxeItem.getAxeStrippingState");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.AxeItem.useOn");
    }
}
