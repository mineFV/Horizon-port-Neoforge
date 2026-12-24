package com.mojang.blaze3d.vertex;

import net.neoforged.neoforge.client.extensions.IVertexConsumerExtension;
import org.joml.Matrix4f;

/** The stand-in for the game's VertexConsumer: a buffer's corners, one after the other (observed, ClientProbe). A model's quads aren't modelled. */
public interface VertexConsumer extends IVertexConsumerExtension {
    VertexConsumer addVertex(float x, float y, float z);

    VertexConsumer setColor(int red, int green, int blue, int alpha);

    VertexConsumer setUv(float u, float v);

    VertexConsumer setUv1(int u, int v);

    VertexConsumer setUv2(int u, int v);

    VertexConsumer setNormal(float normalX, float normalY, float normalZ);

    default VertexConsumer setColor(float red, float green, float blue, float alpha) {
        return setColor((int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F), (int) (alpha * 255.0F));
    }

    default VertexConsumer setColor(int color) {
        return setColor(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);
    }

    default VertexConsumer setWhiteAlpha(int alpha) {
        return setColor(alpha << 24 | 16777215);
    }

    default VertexConsumer setLight(int packedLight) {
        return setUv2(packedLight & 65535, packedLight >> 16 & 65535);
    }

    default VertexConsumer setOverlay(int packedOverlay) {
        return setUv1(packedOverlay & 65535, packedOverlay >> 16 & 65535);
    }

    default void addVertex(float x, float y, float z, int color, float u, float v, int packedOverlay, int packedLight, float normalX, float normalY, float normalZ) {
        addVertex(x, y, z);
        setColor(color);
        setUv(u, v);
        setOverlay(packedOverlay);
        setLight(packedLight);
        setNormal(normalX, normalY, normalZ);
    }

    default void putBulkData(PoseStack.Pose pose, net.minecraft.client.renderer.block.model.BakedQuad quad, float red, float green, float blue, float alpha, int packedLight, int packedOverlay) {
        putBulkData(pose, quad, red, green, blue, alpha, packedLight, packedOverlay, false);
    }

    default VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return addVertex(pose.pose(), x, y, z);
    }

    default VertexConsumer addVertex(Matrix4f pose, float x, float y, float z) {
        return addVertex(pose.m00() * x + (pose.m10() * y + (pose.m20() * z + pose.m30())), pose.m01() * x + (pose.m11() * y + (pose.m21() * z + pose.m31())),
                pose.m02() * x + (pose.m12() * y + (pose.m22() * z + pose.m32())));
    }

    default VertexConsumer setNormal(PoseStack.Pose pose, float normalX, float normalY, float normalZ) {
        org.joml.Vector3f turned = pose.transformNormal(normalX, normalY, normalZ, new org.joml.Vector3f());
        return setNormal(turned.x(), turned.y(), turned.z());
    }
}
