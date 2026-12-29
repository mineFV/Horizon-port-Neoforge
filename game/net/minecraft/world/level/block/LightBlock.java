package net.minecraft.world.level.block;

/** The stand-in for the game's LightBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class LightBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.SimpleWaterloggedBlock {
    public static final int MAX_LEVEL = 15;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL = net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WATERLOGGED = net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED;

    public LightBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL, 15).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.LightBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LightBlock.codec");
    }

    public static net.minecraft.world.item.ItemStack setLightOnStack(net.minecraft.world.item.ItemStack p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LightBlock.setLightOnStack");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LightBlock.updateShape");
    }

    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        if (horizonOther()) return super.getCloneItemStack(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LightBlock.getCloneItemStack");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        return p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(p0);
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LightBlock.useWithoutItem");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return !p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED);
    }

    protected float getShadeBrightness(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return 1.0F;
    }
}
