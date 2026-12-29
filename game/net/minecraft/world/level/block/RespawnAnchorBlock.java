package net.minecraft.world.level.block;

/** The stand-in for the game's RespawnAnchorBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class RespawnAnchorBlock extends net.minecraft.world.level.block.Block {
    public static final int MIN_CHARGES = 0;
    public static final int MAX_CHARGES = 4;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty CHARGE = net.minecraft.world.level.block.state.properties.BlockStateProperties.RESPAWN_ANCHOR_CHARGES;

    public RespawnAnchorBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.RESPAWN_ANCHOR_CHARGES);
    }

    public static java.util.Optional<net.minecraft.world.phys.Vec3> findStandUpPosition(net.minecraft.world.entity.EntityType<?> p0, net.minecraft.world.level.CollisionGetter p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.findStandUpPosition");
    }

    public static int getScaledChargeLevel(net.minecraft.world.level.block.state.BlockState p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.getScaledChargeLevel");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.RespawnAnchorBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.codec");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.animateTick");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.useItemOn");
    }

    protected boolean hasAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.getAnalogOutputSignal");
    }

    public static void charge(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.charge");
    }

    public static boolean canSetSpawn(net.minecraft.world.level.Level p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.RespawnAnchorBlock.canSetSpawn");
    }
}
