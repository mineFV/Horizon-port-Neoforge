package net.minecraft.world.level.block;

/** The stand-in for the game's MagmaBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MagmaBlock extends net.minecraft.world.level.block.Block {

    public MagmaBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected void tick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.tick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MagmaBlock.tick");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.MagmaBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("MagmaBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MagmaBlock.updateShape");
    }

    protected void onPlace(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MagmaBlock.onPlace");
    }

    public void stepOn(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.Entity p3) {
        if (!horizonOther() && !p3.isSteppingCarefully() && p3 instanceof net.minecraft.world.entity.LivingEntity) p3.hurt(p0.damageSources().hotFloor(), 1.0F);
        super.stepOn(p0, p1, p2, p3);
    }
}
