package net.minecraft.world.level.block;

/** The stand-in for the game's FlowerBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FlowerBlock extends net.minecraft.world.level.block.BushBlock implements net.minecraft.world.level.block.SuspiciousEffectHolder {
    protected static final float AABB_OFFSET = 3.0F;

    public FlowerBlock(net.minecraft.world.item.component.SuspiciousStewEffects p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    public FlowerBlock(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> p0, float p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p2);
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.FlowerBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerBlock.codec");
    }

    public net.minecraft.world.item.component.SuspiciousStewEffects getSuspiciousEffects() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerBlock.getSuspiciousEffects");
    }

    protected static net.minecraft.world.item.component.SuspiciousStewEffects makeEffectList(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> p0, float p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerBlock.makeEffectList");
    }
}
