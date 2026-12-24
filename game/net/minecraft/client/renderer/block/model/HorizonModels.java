package net.minecraft.client.renderer.block.model;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Not the game's: a model's boxes as faces, after Horizon's own baker (crates/horizon-assets/src/bake.rs, MIT), and what models' matrices
 * do to places, sides and normals. Each number asked of the game's own classes (the client probe's ModelProbe).
 */
public final class HorizonModels {
    private HorizonModels() {}

    /** The corners of a box's face, seen from outside: top left, bottom left, bottom right, top right (0: `from`, 1: `to`). */
    private static final int[][][] CORNERS = {
        {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}},
        {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}},
        {{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}},
        {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}},
        {{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}},
        {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}},
    };

    private static float[] corner(float[] from, float[] to, Direction side, int i) {
        int[] c = CORNERS[side.ordinal()][i];
        return new float[] {c[0] == 0 ? from[0] : to[0], c[1] == 0 ? from[1] : to[1], c[2] == 0 ? from[2] : to[2]};
    }

    static BakedQuad bake(BlockElement box, BlockElementFace face, TextureAtlasSprite sprite, Direction side, ModelState state) {
        if (state.isUvLocked() && !state.getRotation().isIdentity()) {
            throw net.minecraft.HorizonRefused.of("FaceBakery.bakeQuad of a turned model whose textures aren't turned with it (uvlock)");
        }
        float[] from = {box.from.x() / 16.0F, box.from.y() / 16.0F, box.from.z() / 16.0F}, to = {box.to.x() / 16.0F, box.to.y() / 16.0F, box.to.z() / 16.0F};
        float[][] at = new float[4][];
        float[][] uv = new float[4][];
        // Observed: a state that turns nothing, but with a turn of its own (X0_Y0), has its corners moved to the block's middle and back, which rounds them.
        Matrix4f turned = state.getRotation() == com.mojang.math.Transformation.identity() ? null : state.getRotation().getMatrix();
        for (int i = 0; i < 4; i++) {
            at[i] = corner(from, to, side, i);
            if (box.rotation != null) turn(at[i], box.rotation);
            if (turned != null) {
                Vector4f v = turned.transform(new Vector4f(at[i][0] - 0.5F, at[i][1] - 0.5F, at[i][2] - 0.5F, 1.0F));
                at[i] = new float[] {v.x + 0.5F, v.y + 0.5F, v.z + 0.5F};
            }
            uv[i] = new float[] {sprite.getU(face.uv().getU(i) / 16.0F), sprite.getV(face.uv().getV(i) / 16.0F)};
        }
        Direction facing = facing(at);
        if (facing == null) facing = Direction.UP;
        // A model turned by quarters has each side's corners in that side's own order (observed: not one a mod turns as it likes).
        if (box.rotation == null && !state.mayApplyArbitraryRotation()) reorder(at, uv, facing);
        int[] vertices = new int[32];
        for (int i = 0; i < 4; i++) corner(vertices, i, at[i], uv[i]);
        fillNormal(vertices, facing);
        net.neoforged.neoforge.client.model.ExtraFaceData data = face.faceData();
        BakedQuad quad = new BakedQuad(vertices, face.tintIndex(), facing, sprite, box.shade, data.ambientOcclusion());
        if (!data.equals(net.neoforged.neoforge.client.model.ExtraFaceData.DEFAULT)) {
            for (int i = 0; i < 4; i++) {
                vertices[i * 8 + 3] = abgr(data.color());
                vertices[i * 8 + 6] = data.blockLight() << 4 | data.skyLight() << 20;
            }
        }
        return quad;
    }

    private static int abgr(int argb) {
        return argb & 0xFF00FF00 | argb >> 16 & 0xFF | argb << 16 & 0xFF0000;
    }

    static void corner(int[] vertices, int i, float[] at, float[] uv) {
        int n = i * 8;
        vertices[n] = Float.floatToRawIntBits(at[0]);
        vertices[n + 1] = Float.floatToRawIntBits(at[1]);
        vertices[n + 2] = Float.floatToRawIntBits(at[2]);
        vertices[n + 3] = -1;
        vertices[n + 4] = Float.floatToRawIntBits(uv[0]);
        vertices[n + 5] = Float.floatToRawIntBits(uv[1]);
    }

    /** A box's own turn, about its origin; stretched back to the size it had along the two other axes. */
    private static void turn(float[] at, BlockElementRotation rotation) {
        Vector3f axis = switch (rotation.axis()) {
            case X -> new Vector3f(1.0F, 0.0F, 0.0F);
            case Y -> new Vector3f(0.0F, 1.0F, 0.0F);
            case Z -> new Vector3f(0.0F, 0.0F, 1.0F);
        };
        org.joml.Quaternionf q = new org.joml.Quaternionf().rotationAxis(rotation.angle() * (float) (Math.PI / 180.0), axis);
        float sx = 1.0F, sy = 1.0F, sz = 1.0F;
        if (rotation.rescale()) {
            float by = 1.0F / (float) Math.cos(Math.abs(rotation.angle()) == 22.5F ? Math.PI / 8 : Math.PI / 4);
            sx = rotation.axis() == Direction.Axis.X ? 1.0F : by;
            sy = rotation.axis() == Direction.Axis.Y ? 1.0F : by;
            sz = rotation.axis() == Direction.Axis.Z ? 1.0F : by;
        }
        Vector3f o = rotation.origin();
        Vector4f v = new Matrix4f().rotate(q).transform(new Vector4f(at[0] - o.x(), at[1] - o.y(), at[2] - o.z(), 1.0F));
        at[0] = v.x * sx + o.x();
        at[1] = v.y * sy + o.y();
        at[2] = v.z * sz + o.z();
    }

    /** The side a face looks to, by its first three corners; null when they are in line. */
    static Direction facing(float[][] at) {
        Vector3f a = new Vector3f(at[0][0] - at[1][0], at[0][1] - at[1][1], at[0][2] - at[1][2]), b = new Vector3f(at[2][0] - at[1][0], at[2][1] - at[1][1], at[2][2] - at[1][2]);
        Vector3f n = b.cross(a).normalize();
        if (!Float.isFinite(n.x) || !Float.isFinite(n.y) || !Float.isFinite(n.z)) return null;
        Direction found = null;
        float best = 0.0F;
        for (Direction side : Direction.values()) {
            float dot = n.x * side.getStepX() + n.y * side.getStepY() + n.z * side.getStepZ();
            if (dot >= 0.0F && dot > best) {
                best = dot;
                found = side;
            }
        }
        return found;
    }

    /** The corners in the order that side's own face has them. */
    private static void reorder(float[][] at, float[][] uv, Direction facing) {
        float[] min = {999.0F, 999.0F, 999.0F}, max = {-999.0F, -999.0F, -999.0F};
        for (float[] v : at) {
            for (int k = 0; k < 3; k++) {
                if (v[k] < min[k]) min[k] = v[k];
                if (v[k] > max[k]) max[k] = v[k];
            }
        }
        float[][] was = at.clone(), wasUv = uv.clone();
        for (int i = 0; i < 4; i++) {
            float[] want = corner(min, max, facing, i);
            for (int k = 0; k < 4; k++) {
                if (Math.abs(want[0] - was[k][0]) < 1.0E-5F && Math.abs(want[1] - was[k][1]) < 1.0E-5F && Math.abs(want[2] - was[k][2]) < 1.0E-5F) {
                    at[i] = want;
                    uv[i] = wasUv[k];
                }
            }
        }
    }

    /** Each corner's normal, that of the face: its bytes as the graphics card takes them. */
    static void fillNormal(int[] vertices, Direction facing) {
        float[][] at = new float[4][];
        for (int i = 0; i < 4; i++) at[i] = new float[] {Float.intBitsToFloat(vertices[i * 8]), Float.intBitsToFloat(vertices[i * 8 + 1]), Float.intBitsToFloat(vertices[i * 8 + 2])};
        Vector3f a = new Vector3f(at[3][0] - at[1][0], at[3][1] - at[1][1], at[3][2] - at[1][2]), b = new Vector3f(at[2][0] - at[0][0], at[2][1] - at[0][1], at[2][2] - at[0][2]);
        Vector3f n = b.cross(a).normalize();
        int packed = (byte) Math.round(n.x * 127.0F) & 0xFF | ((byte) Math.round(n.y * 127.0F) & 0xFF) << 8 | ((byte) Math.round(n.z * 127.0F) & 0xFF) << 16;
        for (int i = 0; i < 4; i++) vertices[i * 8 + 7] = packed;
    }

    /** The side a side becomes. */
    public static Direction turned(Matrix4f m, Direction side) {
        Vector4f v = m.transform(new Vector4f(side.getStepX(), side.getStepY(), side.getStepZ(), 0.0F));
        Direction found = Direction.NORTH;
        float best = Float.MIN_VALUE;
        for (Direction d : Direction.values()) {
            float dot = v.x * d.getStepX() + v.y * d.getStepY() + v.z * d.getStepZ();
            if (dot > best) {
                best = dot;
                found = d;
            }
        }
        return found;
    }

    /** The matrix's turn and scale, inverted then transposed: what turns a normal. */
    public static Matrix3f normals(Matrix4f m) {
        return new Matrix3f(m).invert().transpose();
    }
}
