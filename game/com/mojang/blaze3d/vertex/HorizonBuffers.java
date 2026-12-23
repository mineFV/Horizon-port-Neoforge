package com.mojang.blaze3d.vertex;

import net.minecraft.client.renderer.RenderType;

/**
 * Not the game's: the buffers of the render types a screen draws with: the interface's, rectangles of colours; one of the world's or of
 * the mod's own (an effect: Mekanism's bolts), its quads of colours whatever their slant, blended as the interface's are, with no light.
 */
public final class HorizonBuffers {
    private HorizonBuffers() {}

    public static BufferBuilder of(RenderType type) {
        BufferBuilder buffer = new BufferBuilder(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buffer.slanted = type != RenderType.gui() && type != RenderType.guiOverlay();
        return buffer;
    }
}
