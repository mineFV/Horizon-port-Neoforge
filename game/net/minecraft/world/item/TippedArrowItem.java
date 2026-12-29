package net.minecraft.world.item;

/** The stand-in for the game's TippedArrowItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TippedArrowItem extends net.minecraft.world.item.ArrowItem {

    public TippedArrowItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public java.lang.String getDescriptionId(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getDescriptionId(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TippedArrowItem.getDescriptionId");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TippedArrowItem.appendHoverText");
    }

    public net.minecraft.world.item.ItemStack getDefaultInstance() {
        if (horizonGames()) return super.getDefaultInstance();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TippedArrowItem.getDefaultInstance");
    }
}
