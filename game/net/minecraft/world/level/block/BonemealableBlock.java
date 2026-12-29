package net.minecraft.world.level.block;

/** The stand-in for the game's BonemealableBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface BonemealableBlock {
    default net.minecraft.world.level.block.BonemealableBlock.Type getType() {
        return Type.GROWER;
    }

    boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2);

    boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3);

    void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3);

    default net.minecraft.core.BlockPos getParticlePos(net.minecraft.core.BlockPos p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BonemealableBlock.getParticlePos");
    }

    public enum Type {
        NEIGHBOR_SPREADER, GROWER;
    }
}
