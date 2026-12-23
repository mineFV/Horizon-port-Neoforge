package net.minecraft.client.model.geom;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run, but made (its renderers of items keep the client's). */
public class EntityModelSet implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    public EntityModelSet() {}
    public net.minecraft.client.model.geom.ModelPart bakeLayer(net.minecraft.client.model.geom.ModelLayerLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.EntityModelSet.bakeLayer");
    }
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.EntityModelSet.onResourceManagerReload");
    }
}
