package net.minecraft.world.level.block;

/** The stand-in for the game's PressurePlateBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PressurePlateBlock extends net.minecraft.world.level.block.BasePressurePlateBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

    public PressurePlateBlock(net.minecraft.world.level.block.state.properties.BlockSetType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.PressurePlateBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PressurePlateBlock.codec");
    }

    protected int getSignalForState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PressurePlateBlock.getSignalForState");
    }

    protected net.minecraft.world.level.block.state.BlockState setSignalForState(net.minecraft.world.level.block.state.BlockState p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PressurePlateBlock.setSignalForState");
    }

    protected int getSignalStrength(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PressurePlateBlock.getSignalStrength");
    }
}
