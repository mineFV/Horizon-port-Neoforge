package net.minecraft.world.item;

/** The stand-in for the game's ScaffoldingBlockItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ScaffoldingBlockItem extends net.minecraft.world.item.BlockItem {

    public ScaffoldingBlockItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    public net.minecraft.world.item.context.BlockPlaceContext updatePlacementContext(net.minecraft.world.item.context.BlockPlaceContext p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ScaffoldingBlockItem.updatePlacementContext");
    }

    protected boolean mustSurvive() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ScaffoldingBlockItem.mustSurvive");
    }
}
