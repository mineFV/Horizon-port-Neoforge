package net.minecraft.world.level.block;

/** The stand-in for the game's SoulFireBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SoulFireBlock extends net.minecraft.world.level.block.BaseFireBlock {

    public SoulFireBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, 0.0F);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.SoulFireBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SoulFireBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SoulFireBlock.updateShape");
    }

    protected boolean canSurvive(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelReader p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.canSurvive(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SoulFireBlock.canSurvive");
    }

    protected boolean canBurn(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    public static boolean canSurviveOnBlock(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.SoulFireBlock.canSurviveOnBlock");
    }
}
