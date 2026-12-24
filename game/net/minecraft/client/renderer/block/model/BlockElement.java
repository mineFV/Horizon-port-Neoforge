package net.minecraft.client.renderer.block.model;

import java.util.Map;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3f;

/**
 * The stand-in for the game's BlockElement: a box of a model, in sixteenths of a block. A face with no part of its texture said shows
 * the part where the box is (after Horizon's bake.rs, default_uv).
 */
public class BlockElement {
    public final Vector3f from;
    public final Vector3f to;
    public final Map<Direction, BlockElementFace> faces;
    public final BlockElementRotation rotation;
    public final boolean shade;
    private ExtraFaceData faceData;

    public BlockElement(Vector3f from, Vector3f to, Map<Direction, BlockElementFace> faces, BlockElementRotation rotation, boolean shade) {
        this(from, to, faces, rotation, shade, ExtraFaceData.DEFAULT);
    }

    public BlockElement(Vector3f from, Vector3f to, Map<Direction, BlockElementFace> faces, BlockElementRotation rotation, boolean shade, ExtraFaceData faceData) {
        this.from = from;
        this.to = to;
        this.faces = faces;
        this.rotation = rotation;
        this.shade = shade;
        for (Map.Entry<Direction, BlockElementFace> face : faces.entrySet()) face.getValue().uv().setMissingUv(uvsByFace(face.getKey()));
        this.faceData = faceData;
        for (BlockElementFace face : faces.values()) face.parent().setValue(this);
    }

    public float[] uvsByFace(Direction face) {
        return switch (face) {
            case DOWN -> new float[] {from.x(), 16.0F - to.z(), to.x(), 16.0F - from.z()};
            case UP -> new float[] {from.x(), from.z(), to.x(), to.z()};
            case NORTH -> new float[] {16.0F - to.x(), 16.0F - to.y(), 16.0F - from.x(), 16.0F - from.y()};
            case SOUTH -> new float[] {from.x(), 16.0F - to.y(), to.x(), 16.0F - from.y()};
            case WEST -> new float[] {from.z(), 16.0F - to.y(), to.z(), 16.0F - from.y()};
            case EAST -> new float[] {16.0F - to.z(), 16.0F - to.y(), 16.0F - from.z(), 16.0F - from.y()};
        };
    }

    public ExtraFaceData getFaceData() {
        return faceData;
    }

    public void setFaceData(ExtraFaceData faceData) {
        this.faceData = java.util.Objects.requireNonNull(faceData);
    }
}
