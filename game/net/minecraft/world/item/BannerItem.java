package net.minecraft.world.item;

/** The stand-in for the game's BannerItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BannerItem extends net.minecraft.world.item.StandingAndWallBlockItem {

    public BannerItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.item.Item.Properties p2) {
        super(p0, p1, p2, (net.minecraft.core.Direction) null);
    }

    public net.minecraft.world.item.DyeColor getColor() {
        return ((net.minecraft.world.level.block.AbstractBannerBlock) getBlock()).getColor();
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BannerItem.appendHoverText");
    }

    public static void appendHoverTextFromBannerBlockEntityTag(net.minecraft.world.item.ItemStack p0, java.util.List<net.minecraft.network.chat.Component> p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BannerItem.appendHoverTextFromBannerBlockEntityTag");
    }
}
