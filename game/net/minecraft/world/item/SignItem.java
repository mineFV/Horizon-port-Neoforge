package net.minecraft.world.item;

/** The stand-in for the game's SignItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SignItem extends net.minecraft.world.item.StandingAndWallBlockItem {

    public SignItem(net.minecraft.world.item.Item.Properties p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.level.block.Block p2) {
        super(p1, p2, p0, (net.minecraft.core.Direction) null);
    }

    public SignItem(net.minecraft.world.item.Item.Properties p0, net.minecraft.world.level.block.Block p1, net.minecraft.world.level.block.Block p2, net.minecraft.core.Direction p3) {
        super(p1, p2, p0, p3);
    }

    protected boolean updateCustomBlockEntityTag(net.minecraft.core.BlockPos p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.player.Player p2, net.minecraft.world.item.ItemStack p3, net.minecraft.world.level.block.state.BlockState p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SignItem.updateCustomBlockEntityTag");
    }
}
