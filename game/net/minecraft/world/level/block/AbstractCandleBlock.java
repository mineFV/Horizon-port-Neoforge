package net.minecraft.world.level.block;

/** The stand-in for the game's AbstractCandleBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class AbstractCandleBlock extends net.minecraft.world.level.block.Block {
    public static final int LIGHT_PER_CANDLE = 3;
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty LIT = net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

    protected AbstractCandleBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.AbstractCandleBlock> codec();

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCandleBlock.animateTick");
    }

    protected void onExplosionHit(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.Explosion p3, java.util.function.BiConsumer<net.minecraft.world.item.ItemStack, net.minecraft.core.BlockPos> p4) {
        if (horizonOther()) {
            super.onExplosionHit(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCandleBlock.onExplosionHit");
    }

    protected void onProjectileHit(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.phys.BlockHitResult p2, net.minecraft.world.entity.projectile.Projectile p3) {
        if (horizonOther()) {
            super.onProjectileHit(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCandleBlock.onProjectileHit");
    }

    protected abstract java.lang.Iterable<net.minecraft.world.phys.Vec3> getParticleOffsets(net.minecraft.world.level.block.state.BlockState p0);

    public static void extinguish(net.minecraft.world.entity.player.Player p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.LevelAccessor p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCandleBlock.extinguish");
    }

    public static boolean isLit(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractCandleBlock.isLit");
    }

    protected boolean canBeLit(net.minecraft.world.level.block.state.BlockState p0) {
        return !p0.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT);
    }
}
