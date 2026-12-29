package net.minecraft.world.level.block;

/** The stand-in for the game's LoomBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class LoomBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {

    public LoomBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.LoomBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("LoomBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LoomBlock.getStateForPlacement");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LoomBlock.useWithoutItem");
    }

    protected net.minecraft.world.MenuProvider getMenuProvider(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getMenuProvider(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LoomBlock.getMenuProvider");
    }
}
