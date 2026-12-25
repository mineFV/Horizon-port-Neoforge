package com.example.counter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The spark: a pane one sees through where it is, wider the longer it has lived. */
final class SparkRenderer extends EntityRenderer<Beings.Spark> {
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(Counter.MODID, "textures/entity/glow.png");

    SparkRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Beings.Spark spark, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        VertexConsumer to = buffers.getBuffer(RenderType.entityTranslucent(GLOW));
        float size = 1 + spark.tickCount;
        float[][] corners = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (float[] c : corners) {
            to.addVertex(pose.last(), c[0] * size, 0, c[1] * size).setColor(0x80FFFF00).setUv(c[0], c[1]).setOverlay(0).setLight(light).setNormal(pose.last(), 0, 1, 0);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Beings.Spark spark) {
        return GLOW;
    }
}
