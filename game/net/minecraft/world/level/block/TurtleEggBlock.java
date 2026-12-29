package net.minecraft.world.level.block;

/** The stand-in for the game's TurtleEggBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TurtleEggBlock extends net.minecraft.world.level.block.Block {
    public static final int MAX_HATCH_LEVEL = 2;
    public static final int MIN_EGGS = 1;
    public static final int MAX_EGGS = 4;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty HATCH = net.minecraft.world.level.block.state.properties.BlockStateProperties.HATCH;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty EGGS = net.minecraft.world.level.block.state.properties.BlockStateProperties.EGGS;

    public TurtleEggBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.EGGS, net.minecraft.world.level.block.state.properties.BlockStateProperties.HATCH);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.TurtleEggBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("TurtleEggBlock.codec");
    }

    protected boolean canBeReplaced(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.item.context.BlockPlaceContext p1) {
        if (horizonOther()) return super.canBeReplaced(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.canBeReplaced");
    }

    public net.minecraft.world.level.block.state.BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext p0) {
        if (horizonOther()) return super.getStateForPlacement(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.getStateForPlacement");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.onPlace");
    }

    public void stepOn(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.Entity p3) {
        if (!horizonOther() && !p3.isSteppingCarefully()) HorizonTouch.breaksEgg(p0, p2, p1, p3, 100);
        super.stepOn(p0, p1, p2, p3);
    }

    public void playerDestroy(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, net.minecraft.world.level.block.entity.BlockEntity p4, net.minecraft.world.item.ItemStack p5) {
        if (horizonOther()) {
            super.playerDestroy(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.playerDestroy");
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        if (!HorizonTouch.spares(p3)) HorizonTouch.breaksEgg(p0, p1, p2, p3, 3);
        super.fallOn(p0, p1, p2, p3, p4);
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.randomTick");
    }

    public static boolean onSand(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.onSand");
    }

    public static boolean isSand(net.minecraft.world.level.BlockGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TurtleEggBlock.isSand");
    }
}
