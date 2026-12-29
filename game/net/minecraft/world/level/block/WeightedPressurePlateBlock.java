package net.minecraft.world.level.block;

/** The stand-in for the game's WeightedPressurePlateBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeightedPressurePlateBlock extends net.minecraft.world.level.block.BasePressurePlateBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty POWER = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER;

    public WeightedPressurePlateBlock(int p0, net.minecraft.world.level.block.state.properties.BlockSetType p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p2, p1);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeightedPressurePlateBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeightedPressurePlateBlock.codec");
    }

    protected int getSignalForState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWER);
    }

    protected net.minecraft.world.level.block.state.BlockState setSignalForState(net.minecraft.world.level.block.state.BlockState p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeightedPressurePlateBlock.setSignalForState");
    }

    protected int getSignalStrength(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeightedPressurePlateBlock.getSignalStrength");
    }

    protected int getPressedTime() {
        return 10;
    }
}
