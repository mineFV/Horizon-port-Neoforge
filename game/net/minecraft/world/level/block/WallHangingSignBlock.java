package net.minecraft.world.level.block;

/** The stand-in for the game's WallHangingSignBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WallHangingSignBlock extends net.minecraft.world.level.block.SignBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

    public WallHangingSignBlock(net.minecraft.world.level.block.state.properties.WoodType p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return p0.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, p1.rotate(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return p0.rotate(p1.getRotation(p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WallHangingSignBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.codec");
    }

    public java.lang.String getDescriptionId() {
        if (horizonOther()) return super.getDescriptionId();
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.getDescriptionId");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.getStateForPlacement");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.getTicker");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.useItemOn");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getBlockSupportShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getBlockSupportShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.getBlockSupportShape");
    }

    public float getYRotationDegrees(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.getYRotationDegrees");
    }

    public boolean canPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.canPlace");
    }

    public boolean canAttachTo(net.minecraft.world.level.LevelReader p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WallHangingSignBlock.canAttachTo");
    }
}
