package net.neoforged.neoforge.client.extensions;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.block.model.BakedQuad;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** The stand-in for NeoForge's IVertexConsumerExtension: a model's face drawn whole: its corners moved, its own light and normals kept where it has some. */
public interface IVertexConsumerExtension {
    default VertexConsumer misc(VertexFormatElement element, int... rawData) {
        return (VertexConsumer) this;
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int packedLight, int packedOverlay, boolean readExistingColor) {
        VertexConsumer to = (VertexConsumer) this;
        int[] of = quad.getVertices();
        Matrix4f place = pose.pose();
        Vector3f side = pose.transformNormal(quad.getDirection().getStepX(), quad.getDirection().getStepY(), quad.getDirection().getStepZ(), new Vector3f());
        for (int i = 0; i < of.length / 8; i++) {
            int n = i * 8;
            float r = red, g = green, b = blue, a = alpha;
            if (readExistingColor) {
                r = red * (of[n + 3] & 255) / 255.0F;
                g = green * (of[n + 3] >> 8 & 255) / 255.0F;
                b = blue * (of[n + 3] >> 16 & 255) / 255.0F;
                a = alpha * (of[n + 3] >> 24 & 255) / 255.0F;
            }
            Vector3f at = place.transformPosition(Float.intBitsToFloat(of[n]), Float.intBitsToFloat(of[n + 1]), Float.intBitsToFloat(of[n + 2]), new Vector3f());
            Vector3f normal = side;
            int own = of[n + 7];
            if ((own & 0xFFFFFF) != 0) normal = pose.normal().transform(new Vector3f((byte) own / 127.0F, (byte) (own >> 8) / 127.0F, (byte) (own >> 16) / 127.0F));
            to.addVertex(at.x(), at.y(), at.z(), net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b), Float.intBitsToFloat(of[n + 4]), Float.intBitsToFloat(of[n + 5]), packedOverlay,
                    light(packedLight, of[n + 6]), normal.x(), normal.y(), normal.z());
        }
    }

    /** The more of the light there and of the face's own, the sky's and the blocks' each. */
    private static int light(int there, int own) {
        int block = Math.max(there & 0xFFFF, own & 0xFFFF), sky = Math.max(there >> 16 & 0xFFFF, own >> 16 & 0xFFFF);
        return block | sky << 16;
    }
}
