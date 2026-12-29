package net.minecraft.world.item;

/** The stand-in for the game's HoeItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HoeItem extends net.minecraft.world.item.DiggerItem {

    public HoeItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, net.minecraft.tags.BlockTags.MINEABLE_WITH_HOE, p1);
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoeItem.canPerformAction");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoeItem.useOn");
    }

    public static java.util.function.Consumer<net.minecraft.world.item.context.UseOnContext> changeIntoState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoeItem.changeIntoState");
    }

    public static java.util.function.Consumer<net.minecraft.world.item.context.UseOnContext> changeIntoStateAndDropItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.ItemLike p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoeItem.changeIntoStateAndDropItem");
    }

    public static boolean onlyIfAirAbove(net.minecraft.world.item.context.UseOnContext p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HoeItem.onlyIfAirAbove");
    }
}
