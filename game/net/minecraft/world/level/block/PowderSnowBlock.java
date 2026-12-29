package net.minecraft.world.level.block;

/** The stand-in for the game's PowderSnowBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PowderSnowBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.BucketPickup {

    public PowderSnowBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        if (horizonOther()) return HorizonGameBlocks.taken(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.pickupBlock");
    }

    public java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.getPickupSound");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.PowderSnowBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.entityInside");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    protected boolean skipRendering(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.Direction p2) {
        if (horizonOther()) return super.skipRendering(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.skipRendering");
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.fallOn");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return true;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getOcclusionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getOcclusionShape(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.getOcclusionShape");
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getVisualShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        if (horizonOther()) return super.getVisualShape(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.getVisualShape");
    }

    public static boolean canEntityWalkOnPowderSnow(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PowderSnowBlock.canEntityWalkOnPowderSnow");
    }
}
