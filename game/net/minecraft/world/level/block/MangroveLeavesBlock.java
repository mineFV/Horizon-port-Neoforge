package net.minecraft.world.level.block;

/** The stand-in for the game's MangroveLeavesBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MangroveLeavesBlock extends net.minecraft.world.level.block.LeavesBlock implements net.minecraft.world.level.block.BonemealableBlock {

    public MangroveLeavesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.DISTANCE, 7).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.PERSISTENT, false).setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangroveLeavesBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangroveLeavesBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangroveLeavesBlock.performBonemeal");
    }

    public net.minecraft.core.BlockPos getParticlePos(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangroveLeavesBlock.getParticlePos");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.MangroveLeavesBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.MangroveLeavesBlock.codec");
    }
}
