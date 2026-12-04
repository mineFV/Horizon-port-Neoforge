package com.mojang.serialization;

/** The stand-in for DataFixerUpper's Compressable (MIT). */
public interface Compressable extends Keyable {
    <T> KeyCompressor<T> compressor(DynamicOps<T> ops);
}
