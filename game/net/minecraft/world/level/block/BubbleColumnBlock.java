package net.minecraft.world.level.block;

/** The stand-in for the game's BubbleColumnBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BubbleColumnBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.BucketPickup {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty DRAG_DOWN = net.minecraft.world.level.block.state.properties.BlockStateProperties.DRAG;

    public BubbleColumnBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.DRAG);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        if (horizonOther()) return HorizonGameBlocks.taken(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.pickupBlock");
    }

    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        return net.minecraft.world.level.material.Fluids.WATER.getPickupSound();
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BubbleColumnBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("BubbleColumnBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.canSurvive");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (HorizonTouch.theirs(this, p3)) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        HorizonTouch.bubbles(p0, p1, p2, p3);
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.animateTick");
    }

    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        if (horizonOther()) return super.getFluidState(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.getFluidState");
    }

    protected net.minecraft.world.level.block.RenderShape getRenderShape(net.minecraft.world.level.block.state.BlockState p0) {
        return net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    public static void updateColumn(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.updateColumn");
    }

    public static void updateColumn(net.minecraft.world.level.LevelAccessor p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BubbleColumnBlock.updateColumn");
    }
}
