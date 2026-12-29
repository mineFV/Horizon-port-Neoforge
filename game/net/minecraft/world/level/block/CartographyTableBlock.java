package net.minecraft.world.level.block;

/** The stand-in for the game's CartographyTableBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CartographyTableBlock extends net.minecraft.world.level.block.Block {

    public CartographyTableBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CartographyTableBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("CartographyTableBlock.codec");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CartographyTableBlock.useWithoutItem");
    }

    protected net.minecraft.world.MenuProvider getMenuProvider(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getMenuProvider(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CartographyTableBlock.getMenuProvider");
    }
}
