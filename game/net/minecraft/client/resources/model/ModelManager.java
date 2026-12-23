package net.minecraft.client.resources.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ModelManager implements net.minecraft.server.packs.resources.PreparableReloadListener, java.lang.AutoCloseable {
    protected ModelManager() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelManager.<init>");
    }
    public net.minecraft.client.renderer.block.BlockModelShaper getBlockModelShaper() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelManager.getBlockModelShaper");
    }
    public net.minecraft.client.resources.model.BakedModel getMissingModel() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelManager.getMissingModel");
    }
    public net.minecraft.client.resources.model.ModelBakery getModelBakery() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelManager.getModelBakery");
    }
    public void close() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelManager.close");
    }
}
