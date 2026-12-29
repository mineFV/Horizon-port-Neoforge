package net.minecraft.world.item;

/** The stand-in for the game's HangingSignItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HangingSignItem extends net.minecraft.world.item.SignItem {

    public HangingSignItem(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.item.Item.Properties p2) {
        super(p2, p0, p1);
    }

    protected boolean canPlace(net.minecraft.world.level.LevelReader p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.HangingSignItem.canPlace");
    }
}
