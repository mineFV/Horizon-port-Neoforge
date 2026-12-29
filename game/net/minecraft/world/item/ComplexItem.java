package net.minecraft.world.item;

/** The stand-in for the game's ComplexItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ComplexItem extends net.minecraft.world.item.Item {

    public ComplexItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.network.protocol.Packet<?> getUpdatePacket(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.player.Player p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ComplexItem.getUpdatePacket");
    }

    public boolean isComplex() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ComplexItem.isComplex");
    }
}
