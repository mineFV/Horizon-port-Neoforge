package net.minecraft.client.renderer.block.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/** The stand-in for the game's FaceBakery: a face of a model's box, as it is drawn (HorizonModels). */
public class FaceBakery {
    public static final int VERTEX_INT_SIZE = 8;
    public static final int VERTEX_COUNT = 4;
    public static final int UV_INDEX = 4;

    public BakedQuad bakeQuad(Vector3f from, Vector3f to, BlockElementFace face, TextureAtlasSprite sprite, Direction facing, ModelState state, BlockElementRotation rotation, boolean shade) {
        return HorizonModels.bake(new BlockElement(from, to, java.util.Map.of(), rotation, shade), face, sprite, facing, state);
    }

    public static BlockFaceUV recomputeUVs(BlockFaceUV uv, Direction facing, Transformation rotation) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.FaceBakery.recomputeUVs");
    }

    public void applyModelRotation(Vector3f position, Transformation rotation) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.block.model.FaceBakery.applyModelRotation");
    }

    public static Direction calculateFacing(int[] vertices) {
        float[][] at = new float[4][];
        for (int i = 0; i < 4; i++) at[i] = new float[] {Float.intBitsToFloat(vertices[i * 8]), Float.intBitsToFloat(vertices[i * 8 + 1]), Float.intBitsToFloat(vertices[i * 8 + 2])};
        Direction facing = HorizonModels.facing(at);
        return facing == null ? Direction.UP : facing;
    }
}
