package net.minecraft.world.item;

/** The stand-in for the game's SuspiciousStewItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SuspiciousStewItem extends net.minecraft.world.item.Item {
    public static final int DEFAULT_DURATION = 160;

    public SuspiciousStewItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.finishUsingItem(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SuspiciousStewItem.finishUsingItem");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SuspiciousStewItem.appendHoverText");
    }
}
