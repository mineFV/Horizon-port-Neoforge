package net.minecraft.world.item;

/** The stand-in for the game's GameMasterBlockItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class GameMasterBlockItem extends net.minecraft.world.item.BlockItem {

    public GameMasterBlockItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    protected net.minecraft.world.level.block.state.BlockState getPlacementState(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonGames()) return super.getPlacementState(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.GameMasterBlockItem.getPlacementState");
    }
}
