package net.minecraft.client.renderer;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class LevelRenderer implements net.minecraft.server.packs.resources.ResourceManagerReloadListener, java.lang.AutoCloseable {
    public LevelRenderer(net.minecraft.client.Minecraft p0, net.minecraft.client.renderer.entity.EntityRenderDispatcher p1, net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher p2, net.minecraft.client.renderer.RenderBuffers p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.<init>");
    }
    public static int getLightColor(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.getLightColor");
    }
    public int getTicks() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.getTicks");
    }
    public void renderHitOutline(com.mojang.blaze3d.vertex.PoseStack p0, com.mojang.blaze3d.vertex.VertexConsumer p1, net.minecraft.world.entity.Entity p2, double p3, double p4, double p5, net.minecraft.core.BlockPos p6, net.minecraft.world.level.block.state.BlockState p7) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.renderHitOutline");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.close");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.LevelRenderer.onResourceManagerReload");
    }
}
