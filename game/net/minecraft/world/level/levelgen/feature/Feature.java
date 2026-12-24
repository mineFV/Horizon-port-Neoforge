package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** The stand-in for the game's Feature: something put in the world as it is made, which is Horizon's to do: the mod's own are made, and not asked for. */
public abstract class Feature<FC extends FeatureConfiguration> {
    public static final Feature<FeatureConfiguration> DISK = new HorizonGameFeature("disk");
    private final Codec<FC> codec;

    public Feature(Codec<FC> codec) {
        this.codec = codec;
    }

    public Codec<FC> configuredCodec() {
        return codec;
    }

    /** Whether any of the six blocks beside it is air. */
    public static boolean isAdjacentToAir(Function<BlockPos, BlockState> adjacentStateAccessor, BlockPos pos) {
        for (Direction d : Direction.values()) if (adjacentStateAccessor.apply(pos.relative(d)).isAir()) return true;
        return false;
    }

    public abstract boolean place(FeaturePlaceContext<FC> context);
}
