package net.minecraft.world.level.block;

/** The stand-in for the game's ComposterBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ComposterBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.WorldlyContainerHolder {
    public static final int READY = 8;
    public static final int MIN_LEVEL = 0;
    public static final int MAX_LEVEL = 7;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL = net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_COMPOSTER;

    public ComposterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_COMPOSTER);
    }

    public static float getValue(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.getValue");
    }

    static net.minecraft.world.level.block.state.BlockState empty(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.LevelAccessor p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.empty");
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public net.minecraft.world.WorldlyContainer getContainer(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.getContainer");
    }

    static net.minecraft.world.level.block.state.BlockState addItem(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.LevelAccessor p2, net.minecraft.core.BlockPos p3, net.minecraft.world.item.ItemStack p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.addItem");
    }

    public static void bootStrap() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.bootStrap");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.ComposterBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.codec");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.onPlace");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.onRemove");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.useItemOn");
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getInteractionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.getInteractionShape");
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.getAnalogOutputSignal");
    }

    public static net.minecraft.world.level.block.state.BlockState extractProduce(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.extractProduce");
    }

    public static void handleFill(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, boolean p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.handleFill");
    }

    public static net.minecraft.world.level.block.state.BlockState insertItem(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.server.level.ServerLevel p2, net.minecraft.world.item.ItemStack p3, net.minecraft.core.BlockPos p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.ComposterBlock.insertItem");
    }
}
