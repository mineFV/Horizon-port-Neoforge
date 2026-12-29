package net.minecraft.world.item;

/** The stand-in for the game's BundleItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BundleItem extends net.minecraft.world.item.Item {

    public BundleItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.use");
    }

    public void onDestroyed(net.minecraft.world.entity.item.ItemEntity p0) {
        if (horizonGames()) {
            super.onDestroyed(p0);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.onDestroyed");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.appendHoverText");
    }

    public boolean overrideStackedOnOther(net.minecraft.world.item.ItemStack p0, net.minecraft.world.inventory.Slot p1, net.minecraft.world.inventory.ClickAction p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonGames()) return super.overrideStackedOnOther(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.overrideStackedOnOther");
    }

    public boolean overrideOtherStackedOnMe(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.inventory.Slot p2, net.minecraft.world.inventory.ClickAction p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.entity.SlotAccess p5) {
        if (horizonGames()) return super.overrideOtherStackedOnMe(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.overrideOtherStackedOnMe");
    }

    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getTooltipImage(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.getTooltipImage");
    }

    public boolean isBarVisible(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.isBarVisible(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.isBarVisible");
    }

    public int getBarWidth(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getBarWidth(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.getBarWidth");
    }

    public int getBarColor(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getBarColor(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.getBarColor");
    }

    public static float getFullnessDisplay(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BundleItem.getFullnessDisplay");
    }
}
