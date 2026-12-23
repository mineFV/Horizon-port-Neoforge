package net.minecraft.world.level.block;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but its properties (observed, OpenersProbe). */
public class BarrelBlock extends net.minecraft.world.level.block.BaseEntityBlock {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty OPEN = net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN;
    public BarrelBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(net.minecraft.HorizonRefused.<net.minecraft.world.level.block.state.BlockBehaviour.Properties>value("net.minecraft.world.level.block.BarrelBlock.<init>"));
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BarrelBlock.<init>");
    }
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BarrelBlock.createBlockStateDefinition");
    }
    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BarrelBlock.onRemove");
    }
    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BarrelBlock.useWithoutItem");
    }
    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BarrelBlock.newBlockEntity");
    }

    @Override
    protected void tick(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        throw new UnsupportedOperationException("the tick of a block of the game is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    /** How one of the game's is placed is the game's own, and Horizon's to do. */
    @Override
    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext context) {
        throw new UnsupportedOperationException("how a block of the game is placed is the game's own, Horizon's to do (horizon-port-neoforge)");
    }
}
