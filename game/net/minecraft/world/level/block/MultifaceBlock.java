package net.minecraft.world.level.block;

/** The stand-in for the game's MultifaceBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class MultifaceBlock extends net.minecraft.world.level.block.Block {

    public MultifaceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST, net.minecraft.world.level.block.state.properties.BlockStateProperties.SOUTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH, net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST, net.minecraft.world.level.block.state.properties.BlockStateProperties.UP, net.minecraft.world.level.block.state.properties.BlockStateProperties.DOWN);
    }

    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Rotation p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected net.minecraft.world.level.block.state.BlockState mirror(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.Mirror p1) {
        return net.minecraft.world.level.block.HorizonTurns.around(p0, p1);
    }

    public static java.util.Set<net.minecraft.core.Direction> unpack(byte p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.unpack");
    }

    public static byte pack(java.util.Collection<net.minecraft.core.Direction> p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.pack");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.MultifaceBlock> codec();

    protected boolean canBeReplaced(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.item.context.BlockPlaceContext p1) {
        if (horizonOther()) return super.canBeReplaced(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.canBeReplaced");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.getStateForPlacement");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.getStateForPlacement");
    }

    public static boolean canAttachTo(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.Direction p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.canAttachTo");
    }

    protected static boolean hasAnyFace(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.hasAnyFace");
    }

    protected boolean isFaceSupported(net.minecraft.core.Direction p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.isFaceSupported");
    }

    public static java.util.Set<net.minecraft.core.Direction> availableFaces(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.availableFaces");
    }

    public static boolean hasFace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.hasFace");
    }

    public static net.minecraft.world.level.block.state.properties.BooleanProperty getFaceProperty(net.minecraft.core.Direction p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.getFaceProperty");
    }

    public boolean isValidStateForPlacement(net.minecraft.world.level.BlockGetter p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MultifaceBlock.isValidStateForPlacement");
    }
}
