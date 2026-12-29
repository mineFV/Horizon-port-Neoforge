package net.minecraft.world.item;

/** The stand-in for the game's ItemNameBlockItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ItemNameBlockItem extends net.minecraft.world.item.BlockItem {

    public ItemNameBlockItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    public java.lang.String getDescriptionId() {
        if (horizonGames()) return super.getDescriptionId();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ItemNameBlockItem.getDescriptionId");
    }
}
