package net.minecraft.world.item;

/** The stand-in for the game's InstrumentItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class InstrumentItem extends net.minecraft.world.item.Item {

    public InstrumentItem(net.minecraft.world.item.Item.Properties p0, net.minecraft.tags.TagKey p1) {
        super(p0);
    }

    public static net.minecraft.world.item.ItemStack create(net.minecraft.world.item.Item p0, net.minecraft.core.Holder p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.create");
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.getUseAnimation");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.appendHoverText");
    }

    public static void setRandom(net.minecraft.world.item.ItemStack p0, net.minecraft.tags.TagKey p1, net.minecraft.util.RandomSource p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.InstrumentItem.setRandom");
    }
}
