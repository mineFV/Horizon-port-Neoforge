package net.minecraft.client.renderer.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface EntityRendererProvider {

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Context {
        protected Context() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRendererProvider$Context.<init>");
        }
        public net.minecraft.client.resources.model.ModelManager getModelManager() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRendererProvider$Context.getModelManager");
        }
        public net.minecraft.client.model.geom.EntityModelSet getModelSet() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.EntityRendererProvider$Context.getModelSet");
        }
    }
}
