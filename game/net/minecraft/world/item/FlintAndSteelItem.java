package net.minecraft.world.item;

/** The stand-in for the game's FlintAndSteelItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FlintAndSteelItem extends net.minecraft.world.item.Item {

    public FlintAndSteelItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FlintAndSteelItem.canPerformAction");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.FlintAndSteelItem.useOn");
    }
}
