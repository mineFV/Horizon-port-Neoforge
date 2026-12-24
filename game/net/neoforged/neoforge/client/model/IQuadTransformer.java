package net.neoforged.neoforge.client.model;

import net.minecraft.client.renderer.block.model.BakedQuad;

/** The stand-in for NeoForge's IQuadTransformer: a change made to a model's faces; where each thing a corner holds is among its eight ints (DefaultVertexFormat.BLOCK). */
public interface IQuadTransformer {
    int STRIDE = 8;
    int POSITION = 0;
    int COLOR = 3;
    int UV0 = 4;
    int UV1 = -1;
    int UV2 = 6;
    int NORMAL = 7;

    void processInPlace(BakedQuad quad);
}
