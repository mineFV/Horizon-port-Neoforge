package net.minecraft.world.level.block;

/** The stand-in for the game's FaceAttachedHorizontalDirectionalBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class FaceAttachedHorizontalDirectionalBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.AttachFace> FACE = net.minecraft.world.level.block.state.properties.BlockStateProperties.ATTACH_FACE;

    protected FaceAttachedHorizontalDirectionalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock> codec();

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.getStateForPlacement");
    }

    protected static net.minecraft.core.Direction getConnectedDirection(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.getConnectedDirection");
    }

    public static boolean canAttach(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.canAttach");
    }
}
