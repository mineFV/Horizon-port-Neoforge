package net.minecraft.world.level.levelgen.feature.stateproviders;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class BlockStateProvider {
    public BlockStateProvider() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider.<init>");
    }
}
