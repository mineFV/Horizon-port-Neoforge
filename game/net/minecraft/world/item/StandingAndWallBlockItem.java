package net.minecraft.world.item;

/** The stand-in for the game's StandingAndWallBlockItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class StandingAndWallBlockItem extends net.minecraft.world.item.BlockItem {
    protected net.minecraft.world.level.block.Block wallBlock;

    public StandingAndWallBlockItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.item.Item.Properties p2, net.minecraft.core.Direction p3) {
        super(p0, p2);
    }

    protected boolean canPlace(net.minecraft.world.level.LevelReader p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.StandingAndWallBlockItem.canPlace");
    }

    public void registerBlocks(java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.item.Item> p0, net.minecraft.world.item.Item p1) {
        if (horizonGames()) {
            super.registerBlocks(p0, p1);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.StandingAndWallBlockItem.registerBlocks");
    }

    protected net.minecraft.world.level.block.state.BlockState getPlacementState(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonGames()) return super.getPlacementState(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.StandingAndWallBlockItem.getPlacementState");
    }

    public void removeFromBlockToItemMap(java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.item.Item> p0, net.minecraft.world.item.Item p1) {
        if (horizonGames()) {
            super.removeFromBlockToItemMap(p0, p1);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.StandingAndWallBlockItem.removeFromBlockToItemMap");
    }
}
