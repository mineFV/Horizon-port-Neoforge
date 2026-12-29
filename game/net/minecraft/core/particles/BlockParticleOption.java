package net.minecraft.core.particles;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockParticleOption: bits of a block (observed: LoadingProbe). NeoForge's: where it is, which its picture may depend on. */
public class BlockParticleOption implements ParticleOptions {
    private final ParticleType<BlockParticleOption> type;
    private final BlockState state;
    /** Null until it is said (observed). */
    private net.minecraft.core.BlockPos pos;

    public static MapCodec<BlockParticleOption> codec(ParticleType<BlockParticleOption> particleType) {
        return net.minecraft.world.level.block.state.BlockState.CODEC.xmap(state -> new BlockParticleOption(particleType, state), option -> option.state).fieldOf("block_state");
    }

    public static net.minecraft.network.codec.StreamCodec<Object, BlockParticleOption> streamCodec(ParticleType<BlockParticleOption> type) {
        return new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("BlockParticleOption.streamCodec");
    }

    public BlockParticleOption(ParticleType<BlockParticleOption> type, BlockState state) {
        this.type = type;
        this.state = state;
    }

    @Override
    public ParticleType<BlockParticleOption> getType() {
        return type;
    }

    public BlockState getState() {
        return state;
    }

    public BlockParticleOption setPos(net.minecraft.core.BlockPos pos) {
        this.pos = pos;
        return this;
    }

    public net.minecraft.core.BlockPos getPos() {
        return pos;
    }
}
