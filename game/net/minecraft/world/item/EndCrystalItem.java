package net.minecraft.world.item;

/** The stand-in for the game's EndCrystalItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class EndCrystalItem extends net.minecraft.world.item.Item {

    public EndCrystalItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext p0) {
        if (horizonGames()) return super.useOn(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.EndCrystalItem.useOn");
    }
}
