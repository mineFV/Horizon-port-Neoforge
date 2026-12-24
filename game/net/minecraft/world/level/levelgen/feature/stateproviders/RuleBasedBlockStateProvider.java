package net.minecraft.world.level.levelgen.feature.stateproviders;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record RuleBasedBlockStateProvider(net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider fallback, java.util.List rules) {
    public RuleBasedBlockStateProvider {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedBlockStateProvider.<init>");
    }
    public static final com.mojang.serialization.Codec CODEC = com.mojang.serialization.HorizonCodecs.game("RuleBasedBlockStateProvider.CODEC");
}
