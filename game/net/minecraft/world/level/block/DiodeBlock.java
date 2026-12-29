package net.minecraft.world.level.block;

/** The stand-in for the game's DiodeBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class DiodeBlock extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty POWERED = net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED;

    protected DiodeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public boolean isLocked(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.isLocked");
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.DiodeBlock> codec();

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.canSurvive");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getStateForPlacement");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.onPlace");
    }

    public void setPlacedBy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.LivingEntity p3, net.minecraft.world.item.ItemStack p4) {
        if (horizonOther()) {
            super.setPlacedBy(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.setPlacedBy");
    }

    protected boolean isSignalSource(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected void neighborChanged(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.Block p3, net.minecraft.core.BlockPos p4, boolean p5) {
        if (horizonOther()) {
            super.neighborChanged(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.neighborChanged");
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.onRemove");
    }

    protected int getSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        if (horizonOther()) return super.getSignal(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getSignal");
    }

    protected int getDirectSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        if (horizonOther()) return super.getDirectSignal(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getDirectSignal");
    }

    public static boolean isDiode(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.isDiode");
    }

    protected boolean canSurviveOn(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.canSurviveOn");
    }

    protected int getOutputSignal(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getOutputSignal");
    }

    protected abstract int getDelay(net.minecraft.world.level.block.state.BlockState p0);

    protected int getAlternateSignal(net.minecraft.world.level.SignalGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getAlternateSignal");
    }

    protected boolean sideInputDiodesOnly() {
        return false;
    }

    protected boolean shouldTurnOn(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.shouldTurnOn");
    }

    protected void checkTickOnNeighbor(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.checkTickOnNeighbor");
    }

    public boolean shouldPrioritize(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.shouldPrioritize");
    }

    protected int getInputSignal(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.getInputSignal");
    }

    protected void updateNeighborsInFront(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DiodeBlock.updateNeighborsInFront");
    }
}
