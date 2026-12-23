package com.mojang.blaze3d.vertex;

/** The stand-in for the game's MeshData: a buffer filled, to be drawn (BufferUploader). */
public class MeshData implements AutoCloseable {
    final BufferBuilder of;

    MeshData(BufferBuilder of) {
        this.of = of;
    }

    @Override
    public void close() {}
}
