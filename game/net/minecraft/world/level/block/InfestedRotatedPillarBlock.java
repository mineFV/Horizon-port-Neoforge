package net.minecraft.world.level.block;

/** The stand-in for the game's InfestedRotatedPillarBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class InfestedRotatedPillarBlock extends net.minecraft.world.level.block.InfestedBlock {

    public InfestedRotatedPillarBlock(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Y));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return net.minecraft.world.level.block.HorizonTurns.axis(p0, net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, p1);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.InfestedRotatedPillarBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedRotatedPillarBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedRotatedPillarBlock.getStateForPlacement");
    }
}
