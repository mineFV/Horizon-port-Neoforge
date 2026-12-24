package net.minecraft.client.renderer.block.model;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.apache.commons.lang3.mutable.MutableObject;

/** The stand-in for the game's BlockElementFace: a face of a model's box; what NeoForge adds to it, else its box's (its parent). */
public record BlockElementFace(Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv, ExtraFaceData faceData, MutableObject<BlockElement> parent) {
    public static final int NO_TINT = -1;

    public BlockElementFace(Direction cullForDirection, int tintIndex, String texture, BlockFaceUV uv) {
        this(cullForDirection, tintIndex, texture, uv, null, new MutableObject<>());
    }

    @Override
    public ExtraFaceData faceData() {
        if (faceData != null) return faceData;
        return parent.getValue() != null ? parent.getValue().getFaceData() : ExtraFaceData.DEFAULT;
    }
}
