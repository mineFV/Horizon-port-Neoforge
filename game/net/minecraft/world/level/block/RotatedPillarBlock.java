package net.minecraft.world.level.block;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** The stand-in for the game's RotatedPillarBlock: one that lies along an axis, that of the face it was placed on (observed: probe/ShownProbe). */
public class RotatedPillarBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS;

    @Override
    public com.mojang.serialization.MapCodec<? extends RotatedPillarBlock> codec() {
        return simpleCodec(RotatedPillarBlock::new);
    }

    public RotatedPillarBlock(BlockBehaviour.Properties properties) {
        super(properties);
        if (!horizonOther()) registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
    }

    /** Its own say in the game: Horizon's, for its game's blocks. */
    @Override
    protected net.minecraft.world.level.block.state.BlockState rotate(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.Rotation rotation) {
        throw new UnsupportedOperationException("how a block of its kind is turned isn't modelled (horizon-port-neoforge)");
    }
}
