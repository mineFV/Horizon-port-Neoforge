package net.minecraft.world.item;

/** The stand-in for the game's MinecartItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MinecartItem extends net.minecraft.world.item.Item {
    final net.minecraft.world.entity.vehicle.AbstractMinecart.Type type;

    public MinecartItem(net.minecraft.world.entity.vehicle.AbstractMinecart.Type p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
        type = p0;
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MinecartItem.useOn");
    }
}
