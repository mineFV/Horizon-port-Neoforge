package net.minecraft.world.item;

/** The stand-in for the game's WrittenBookItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WrittenBookItem extends net.minecraft.world.item.Item {

    public WrittenBookItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getName(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WrittenBookItem.getName");
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WrittenBookItem.use");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WrittenBookItem.appendHoverText");
    }

    public static boolean resolveBookComponents(net.minecraft.world.item.ItemStack p0, net.minecraft.commands.CommandSourceStack p1, net.minecraft.world.entity.player.Player p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.WrittenBookItem.resolveBookComponents");
    }
}
