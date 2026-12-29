package net.minecraft.world.level.block;

/** The stand-in for the game's BasePressurePlateBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class BasePressurePlateBlock extends net.minecraft.world.level.block.Block {
    protected net.minecraft.world.level.block.state.properties.BlockSetType type;

    protected BasePressurePlateBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, net.minecraft.world.level.block.state.properties.BlockSetType p1) {
        super(p0);
        type = p1;
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BasePressurePlateBlock> codec();

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.canSurvive");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.entityInside");
    }

    public boolean isPossibleToRespawnInThis(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected boolean isSignalSource(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.onRemove");
    }

    protected int getSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        if (horizonOther()) return super.getSignal(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.getSignal");
    }

    protected int getDirectSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        if (horizonOther()) return super.getDirectSignal(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.getDirectSignal");
    }

    protected abstract int getSignalForState(net.minecraft.world.level.block.state.BlockState p0);

    protected abstract net.minecraft.world.level.block.state.BlockState setSignalForState(net.minecraft.world.level.block.state.BlockState p0, int p1);

    protected abstract int getSignalStrength(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1);

    protected static int getEntityCount(net.minecraft.world.level.Level p0, net.minecraft.world.phys.AABB p1, java.lang.Class<? extends net.minecraft.world.entity.Entity> p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.getEntityCount");
    }

    protected int getPressedTime() {
        return 20;
    }

    protected void updateNeighbours(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BasePressurePlateBlock.updateNeighbours");
    }
}
