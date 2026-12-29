package net.minecraft.world.item;

/** The stand-in for the game's BannerPatternItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BannerPatternItem extends net.minecraft.world.item.Item {

    public BannerPatternItem(net.minecraft.tags.TagKey p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
    }

    public net.minecraft.network.chat.MutableComponent getDisplayName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BannerPatternItem.getDisplayName");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BannerPatternItem.appendHoverText");
    }

    public net.minecraft.tags.TagKey getBannerPattern() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BannerPatternItem.getBannerPattern");
    }
}
