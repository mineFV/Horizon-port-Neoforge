package com.mojang.serialization;

/**
 * The stand-in for DataFixerUpper's KeyCompressor: its type. Compressed maps (ops whose compressMaps is true) aren't
 * modelled: no ops of the game's that a mod is given compresses them.
 */
public final class KeyCompressor<T> {
    public KeyCompressor(DynamicOps<T> ops, java.util.stream.Stream<T> keys) {
        throw new UnsupportedOperationException("compressed maps aren't modelled (horizon-port-neoforge)");
    }
}
