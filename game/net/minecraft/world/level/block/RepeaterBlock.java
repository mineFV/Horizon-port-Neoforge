package net.minecraft.world.level.block;

/** The stand-in for the game's RepeaterBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class RepeaterBlock extends net.minecraft.world.level.block.DiodeBlock {
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty LOCKED = net.minecraft.world.level.block.state.properties.BlockStateProperties.LOCKED;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty DELAY = net.minecraft.world.level.block.state.properties.BlockStateProperties.DELAY;

    public RepeaterBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LOCKED, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.DELAY, net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, net.minecraft.world.level.block.state.properties.BlockStateProperties.LOCKED);
    }

    public boolean isLocked(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.isLocked");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.RepeaterBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.updateShape");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.getStateForPlacement");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.animateTick");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.useWithoutItem");
    }

    protected int getDelay(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RepeaterBlock.getDelay");
    }

    protected boolean sideInputDiodesOnly() {
        return true;
    }
}
