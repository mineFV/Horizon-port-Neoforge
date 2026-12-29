package net.minecraft.world.item;

/** The stand-in for the game's DoubleHighBlockItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DoubleHighBlockItem extends net.minecraft.world.item.BlockItem {

    public DoubleHighBlockItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    protected boolean placeBlock(net.minecraft.world.item.context.BlockPlaceContext p0, net.minecraft.world.level.block.state.BlockState p1) {
        if (horizonGames()) return super.placeBlock(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DoubleHighBlockItem.placeBlock");
    }
}
