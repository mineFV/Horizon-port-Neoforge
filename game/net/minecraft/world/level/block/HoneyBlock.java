package net.minecraft.world.level.block;

/** The stand-in for the game's HoneyBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HoneyBlock extends net.minecraft.world.level.block.HalfTransparentBlock {

    public HoneyBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.HoneyBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("HoneyBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (HorizonTouch.theirs(this, p3)) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        HorizonTouch.honey(p1, p2, p3);
        super.entityInside(p0, p1, p2, p3);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, true);
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        HorizonTouch.onHoney(p0, p1, p2, p3, p4);
    }

    public static void showJumpParticles(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HoneyBlock.showJumpParticles");
    }

    public static void showSlideParticles(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.HoneyBlock.showSlideParticles");
    }
}
