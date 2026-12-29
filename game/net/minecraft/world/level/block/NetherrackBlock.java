package net.minecraft.world.level.block;

/** The stand-in for the game's NetherrackBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class NetherrackBlock extends net.minecraft.world.level.block.Block implements net.minecraft.world.level.block.BonemealableBlock {

    public NetherrackBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.level.block.BonemealableBlock.Type getType() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NetherrackBlock.getType");
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NetherrackBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NetherrackBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NetherrackBlock.performBonemeal");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.NetherrackBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.NetherrackBlock.codec");
    }
}
