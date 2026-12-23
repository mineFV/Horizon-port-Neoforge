package net.minecraft.client.renderer.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class EntityRenderer {
    protected EntityRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderer.<init>");
    }
    public void render(net.minecraft.world.entity.Entity p0, float p1, float p2, com.mojang.blaze3d.vertex.PoseStack p3, net.minecraft.client.renderer.MultiBufferSource p4, int p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderer.render");
    }
    public boolean shouldRender(net.minecraft.world.entity.Entity p0, net.minecraft.client.renderer.culling.Frustum p1, double p2, double p3, double p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderer.shouldRender");
    }
}
