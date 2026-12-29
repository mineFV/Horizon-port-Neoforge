package net.minecraft.world.level.block;

/** The stand-in for the game's BannerBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BannerBlock extends net.minecraft.world.level.block.AbstractBannerBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty ROTATION = net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16;

    public BannerBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16), 16));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16, p1.mirror(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.ROTATION_16), 16));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BannerBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BannerBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BannerBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BannerBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BannerBlock.getStateForPlacement");
    }

    public static net.minecraft.world.level.block.Block byColor(net.minecraft.world.item.DyeColor p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BannerBlock.byColor");
    }
}
