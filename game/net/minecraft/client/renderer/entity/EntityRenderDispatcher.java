package net.minecraft.client.renderer.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class EntityRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    public net.minecraft.client.Camera camera;
    public EntityRenderDispatcher(net.minecraft.client.Minecraft p0, net.minecraft.client.renderer.texture.TextureManager p1, net.minecraft.client.renderer.entity.ItemRenderer p2, net.minecraft.client.renderer.block.BlockRenderDispatcher p3, net.minecraft.client.gui.Font p4, net.minecraft.client.Options p5, net.minecraft.client.model.geom.EntityModelSet p6) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderDispatcher.<init>");
    }
    public net.minecraft.client.renderer.entity.EntityRenderer getRenderer(net.minecraft.world.entity.Entity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderDispatcher.getRenderer");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRenderDispatcher.onResourceManagerReload");
    }
}
