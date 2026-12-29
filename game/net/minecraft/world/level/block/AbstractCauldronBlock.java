package net.minecraft.world.level.block;

/** The stand-in for the game's AbstractCauldronBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class AbstractCauldronBlock extends net.minecraft.world.level.block.Block {
    protected static final int FLOOR_LEVEL = 4;
    protected net.minecraft.core.cauldron.CauldronInteraction.InteractionMap interactions;

    public AbstractCauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0, net.minecraft.core.cauldron.CauldronInteraction.InteractionMap p1) {
        super(p0);
        interactions = p1;
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.tick");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.AbstractCauldronBlock> codec();

    public void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.onPlace");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    public void onRemove(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        if (horizonOther()) {
            super.onRemove(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.onRemove");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.useItemOn");
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getInteractionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getInteractionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.getInteractionShape");
    }

    protected boolean canReceiveStalactiteDrip(net.minecraft.world.level.material.Fluid p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.canReceiveStalactiteDrip");
    }

    protected void receiveStalactiteDrip(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.material.Fluid p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.receiveStalactiteDrip");
    }

    protected double getContentHeight(net.minecraft.world.level.block.state.BlockState p0) {
        return 0.0;
    }

    protected boolean isEntityInsideContent(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.BlockPos p1, net.minecraft.world.entity.Entity p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCauldronBlock.isEntityInsideContent");
    }

    public abstract boolean isFull(net.minecraft.world.level.block.state.BlockState p0);
}
