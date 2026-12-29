package net.minecraft.world.level.block;

/** The stand-in for the game's WitherRoseBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WitherRoseBlock extends net.minecraft.world.level.block.FlowerBlock {

    public WitherRoseBlock(net.minecraft.world.item.component.SuspiciousStewEffects p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p0, p1);
    }

    public WitherRoseBlock(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> p0, float p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p0, p1, p2);
    }

    protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2) {
        return false;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WitherRoseBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("WitherRoseBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherRoseBlock.entityInside");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherRoseBlock.animateTick");
    }
}
