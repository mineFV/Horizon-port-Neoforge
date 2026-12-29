package net.minecraft.world.level.block;

/** The stand-in for the game's MossBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MossBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.BonemealableBlock {

    public MossBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.level.block.BonemealableBlock.Type getType() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MossBlock.getType");
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MossBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MossBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MossBlock.performBonemeal");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.MossBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MossBlock.codec");
    }
}
