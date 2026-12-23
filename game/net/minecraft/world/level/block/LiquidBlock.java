package net.minecraft.world.level.block;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class LiquidBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.BucketPickup {
    public net.minecraft.world.level.material.FlowingFluid fluid;
    public LiquidBlock(net.minecraft.world.level.material.FlowingFluid p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.level.block.state.BlockBehaviour.Properties>value("net.minecraft.world.level.block.LiquidBlock.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.<init>");
    }
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.createBlockStateDefinition");
    }
    protected net.minecraft.world.level.material.FluidState getFluidState(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.getFluidState");
    }
    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.neighborChanged");
    }
    public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.pickupBlock");
    }
    @Override
    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LiquidBlock.getPickupSound");
    }

    /** Nothing to be seen of it as a shape (observed: probe/PlacingProbe). */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    /** Only what walks on it meets it, and none here says it does. */
    @Override
    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    /** It flows on, there, as Horizon has it. */
    @Override
    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.Direction direction, net.minecraft.world.level.block.state.BlockState neighborState, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighborPos) {
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
}
