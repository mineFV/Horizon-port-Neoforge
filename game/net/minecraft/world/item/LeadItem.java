package net.minecraft.world.item;

/** The stand-in for the game's LeadItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class LeadItem extends net.minecraft.world.item.Item {

    public LeadItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public static net.minecraft.world.InteractionResult bindPlayerMobs(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.LeadItem.bindPlayerMobs");
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.LeadItem.useOn");
    }

    public static java.util.List<net.minecraft.world.entity.Leashable> leashableInArea(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, java.util.function.Predicate<net.minecraft.world.entity.Leashable> p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.LeadItem.leashableInArea");
    }
}
