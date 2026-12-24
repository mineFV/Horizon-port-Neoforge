package net.minecraft.world.level.levelgen.blockpredicates;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface BlockPredicate extends java.util.function.BiPredicate {
    final com.mojang.serialization.Codec CODEC = com.mojang.serialization.HorizonCodecs.game("BlockPredicate.CODEC");
}
