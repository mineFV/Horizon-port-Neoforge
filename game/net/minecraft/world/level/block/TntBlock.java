package net.minecraft.world.level.block;

/** The stand-in for the game's TntBlock: which block of the game's it is (HorizonGameBlocks); lit, it is Horizon's (IBlockExtension.onCaughtFire). */
public class TntBlock extends Block {
    @Override
    public com.mojang.serialization.MapCodec<TntBlock> codec() {
        return simpleCodec(TntBlock::new);
    }

    public TntBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    @Override
    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, Block neighborBlock, net.minecraft.core.BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
    }

    @Override
    public net.minecraft.world.level.block.state.BlockState playerWillDestroy(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.entity.player.Player player) {
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack stack, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hitResult) {
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    /** A burning one lights it: not modelled of one of the mod's. */
    @Override
    protected void onProjectileHit(net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.phys.BlockHitResult hit, net.minecraft.world.entity.projectile.Projectile projectile) {
        if (projectile.isOnFire()) throw new UnsupportedOperationException("a burning projectile that lights TNT isn't modelled (horizon-port-neoforge)");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void onPlace(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.level.Level a1, net.minecraft.core.BlockPos a2, net.minecraft.world.level.block.state.BlockState a3, boolean a4) {
        super.onPlace(a0, a1, a2, a3, a4);
    }
}
