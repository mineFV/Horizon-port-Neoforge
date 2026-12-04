package com.mojang.serialization;

/** The stand-in for DataFixerUpper's CompressorHolder: compressed maps aren't modelled (KeyCompressor), and refused. */
public abstract class CompressorHolder implements Compressable {
    public CompressorHolder() {}

    @Override
    public <T> KeyCompressor<T> compressor(DynamicOps<T> ops) {
        throw new UnsupportedOperationException("compressed maps aren't modelled (horizon-port-neoforge)");
    }
}
