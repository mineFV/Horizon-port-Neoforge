package net.minecraft.world.item;

/** The stand-in for the game's BottleItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BottleItem extends net.minecraft.world.item.Item {

    public BottleItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BottleItem.use");
    }

    protected net.minecraft.world.item.ItemStack turnBottleIntoItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.item.ItemStack p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BottleItem.turnBottleIntoItem");
    }
}
