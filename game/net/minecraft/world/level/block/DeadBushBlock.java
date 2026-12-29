package net.minecraft.world.level.block;

/** The stand-in for the game's DeadBushBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DeadBushBlock extends net.minecraft.world.level.block.BushBlock implements net.neoforged.neoforge.common.IShearable {
    protected static final float AABB_OFFSET = 6.0F;

    public DeadBushBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.DeadBushBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DeadBushBlock.codec");
    }
}
