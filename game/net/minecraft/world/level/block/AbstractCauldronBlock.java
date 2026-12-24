package net.minecraft.world.level.block;

/** The stand-in for the game's AbstractCauldronBlock: what its kinds have in common, none of it here: a cauldron is Horizon's (HorizonGameBlocks). */
public abstract class AbstractCauldronBlock extends Block {
    protected AbstractCauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return state.getShape(level, pos, context);
    }

    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
        return super.getInteractionShape(state, level, pos);
    }

    @Override
    protected void tick(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {}

    @Override
    public void onRemove(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.pathfinder.PathComputationType a1) {
        return false;
    }

    /** Its own say in the game: Horizon's, for its game's blocks. */
    @Override
    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state) {
        throw new UnsupportedOperationException("whether comparators read a block of its kind isn't modelled (horizon-port-neoforge)");
    }
}
