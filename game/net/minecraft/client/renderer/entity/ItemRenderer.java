package net.minecraft.client.renderer.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ItemRenderer implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    protected ItemRenderer() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.<init>");
    }
    public static com.mojang.blaze3d.vertex.VertexConsumer getFoilBuffer(net.minecraft.client.renderer.MultiBufferSource p0, net.minecraft.client.renderer.RenderType p1, boolean p2, boolean p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.getFoilBuffer");
    }
    public static com.mojang.blaze3d.vertex.VertexConsumer getFoilBufferDirect(net.minecraft.client.renderer.MultiBufferSource p0, net.minecraft.client.renderer.RenderType p1, boolean p2, boolean p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.getFoilBufferDirect");
    }
    public net.minecraft.client.resources.model.BakedModel getModel(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2, int p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.getModel");
    }
    public void renderQuadList(com.mojang.blaze3d.vertex.PoseStack p0, com.mojang.blaze3d.vertex.VertexConsumer p1, java.util.List p2, net.minecraft.world.item.ItemStack p3, int p4, int p5) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.renderQuadList");
    }
    public void renderStatic(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemDisplayContext p1, int p2, int p3, com.mojang.blaze3d.vertex.PoseStack p4, net.minecraft.client.renderer.MultiBufferSource p5, net.minecraft.world.level.Level p6, int p7) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.renderStatic");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.ItemRenderer.onResourceManagerReload");
    }
}
