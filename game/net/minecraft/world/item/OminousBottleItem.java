package net.minecraft.world.item;

/** The stand-in for the game's OminousBottleItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class OminousBottleItem extends net.minecraft.world.item.Item {
    public static final int EFFECT_DURATION = 120000;
    public static final int MIN_AMPLIFIER = 0;
    public static final int MAX_AMPLIFIER = 4;

    public OminousBottleItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.OminousBottleItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.OminousBottleItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.OminousBottleItem.getUseAnimation");
    }

    public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.finishUsingItem(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.OminousBottleItem.finishUsingItem");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.OminousBottleItem.appendHoverText");
    }
}
