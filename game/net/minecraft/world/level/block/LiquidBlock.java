package net.minecraft.world.level.block;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The stand-in for the game's LiquidBlock: a fluid as a block, by its level: a source at 0, as much less from 1 to 7, falling from 8 (observed: probe/ModFluidProbe). How it flows is Horizon's. */
public class LiquidBlock extends Block implements BucketPickup {
    public static final IntegerProperty LEVEL = BlockStateProperties.LEVEL;
    public final FlowingFluid fluid;

    /** Read by the game's data generators alone (BlockBehaviour.simpleCodec). */
    @Override
    public com.mojang.serialization.MapCodec<LiquidBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("LiquidBlock.codec");
    }

    public LiquidBlock(FlowingFluid fluid, BlockBehaviour.Properties properties) {
        super(properties);
        this.fluid = fluid;
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(LEVEL, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        int level = state.getValue(LEVEL);
        return level == 0 ? fluid.getSource(false) : fluid.getFlowing(level >= 8 ? 8 : 8 - level, level >= 8);
    }

    /** Horizon has it flow on. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (horizonOther()) super.neighborChanged(state, level, pos, block, fromPos, isMoving);
    }

    /** A source, taken from where it is: its bucket. Nothing of what flows. */
    @Override
    public ItemStack pickupBlock(Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        if (horizonOther()) return HorizonGameBlocks.taken(player, level, pos, state);
        if (state.getValue(LEVEL) != 0) return ItemStack.EMPTY;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        return new ItemStack(fluid.getBucket());
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return fluid.getPickupSound();
    }

    /** Nothing to be seen of it as a shape (observed: probe/PlacingProbe). */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    /** Only what walks on it meets it, and none here says it does. */
    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    /** It flows on, there, as Horizon has it. */
    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return !state.getFluidState().is(net.minecraft.tags.FluidTags.LAVA);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** Its own say in the game: Horizon draws fluids. */
    @Override
    protected boolean skipRendering(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.state.BlockState adjacentState, net.minecraft.core.Direction direction) {
        throw new UnsupportedOperationException("which faces of a fluid's block are drawn isn't modelled (horizon-port-neoforge)");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void onPlace(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, boolean a4) {
        super.onPlace(a0, a1, a2, a3, a4);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected boolean isRandomlyTicking(net.minecraft.world.level.block.state.BlockState a0) {
        return super.isRandomlyTicking(a0);
    }

    @Override
    protected void randomTick(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.server.level.ServerLevel a1, net.minecraft.core.BlockPos a2, net.minecraft.util.RandomSource a3) {
        super.randomTick(a0, a1, a2, a3);
    }

    @Override
    protected boolean propagatesSkylightDown(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.BlockGetter a1, net.minecraft.core.BlockPos a2) {
        return super.propagatesSkylightDown(a0, a1, a2);
    }
}
