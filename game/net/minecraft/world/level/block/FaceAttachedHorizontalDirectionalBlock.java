package net.minecraft.world.level.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The stand-in for the game's FaceAttachedHorizontalDirectionalBlock: what holds to a floor, a wall or a ceiling (after Horizon's level/place.rs and block_survival.rs, MIT; compared: probe/PlantProbe). */
public abstract class FaceAttachedHorizontalDirectionalBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<AttachFace> FACE = BlockStateProperties.ATTACH_FACE;

    protected FaceAttachedHorizontalDirectionalBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec();

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (horizonOther()) return super.canSurvive(state, level, pos);
        return canAttach(level, pos, getConnectedDirection(state).getOpposite());
    }

    public static boolean canAttach(LevelReader reader, BlockPos pos, Direction direction) {
        BlockPos at = pos.relative(direction);
        return reader.getBlockState(at).isFaceSturdy(reader, at, direction.getOpposite());
    }

    /** On the first face it can hold to, of those one looks at. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (horizonOther()) return super.getStateForPlacement(context);
        for (Direction direction : context.getNearestLookingDirections()) {
            BlockState state = direction.getAxis() == Direction.Axis.Y
                    ? defaultBlockState().setValue(FACE, direction == Direction.UP ? AttachFace.CEILING : AttachFace.FLOOR).setValue(FACING, context.getHorizontalDirection())
                    : defaultBlockState().setValue(FACE, AttachFace.WALL).setValue(FACING, direction.getOpposite());
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) return state;
        }
        return null;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
        if (horizonOther()) return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
        return getConnectedDirection(state).getOpposite() == facing && !state.canSurvive(level, currentPos) ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, facing, facingState, level, currentPos, facingPos);
    }

    protected static Direction getConnectedDirection(BlockState state) {
        AttachFace face = state.getValue(FACE);
        return face == AttachFace.CEILING ? Direction.DOWN : face == AttachFace.FLOOR ? Direction.UP : state.getValue(FACING);
    }
}
