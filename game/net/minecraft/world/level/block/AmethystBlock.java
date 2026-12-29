package net.minecraft.world.level.block;

/** The stand-in for the game's AmethystBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class AmethystBlock extends net.minecraft.world.level.block.Block {

    public AmethystBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.AmethystBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AmethystBlock.codec");
    }

    protected void onProjectileHit(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.phys.BlockHitResult p2, net.minecraft.world.entity.projectile.Projectile p3) {
        if (horizonOther()) {
            super.onProjectileHit(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AmethystBlock.onProjectileHit");
    }
}
