package net.minecraft.world.level.block;

/** The stand-in for the game's CarvedPumpkinBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CarvedPumpkinBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

    public CarvedPumpkinBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.CarvedPumpkinBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CarvedPumpkinBlock.codec");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CarvedPumpkinBlock.getStateForPlacement");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CarvedPumpkinBlock.onPlace");
    }

    public boolean canSpawnGolem(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CarvedPumpkinBlock.canSpawnGolem");
    }
}
