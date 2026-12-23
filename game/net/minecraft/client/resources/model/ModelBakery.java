package net.minecraft.client.resources.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ModelBakery {
    protected ModelBakery() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelBakery.<init>");
    }
    public static final net.minecraft.resources.ResourceLocation MISSING_MODEL_LOCATION = net.minecraft.HorizonRefused.<net.minecraft.resources.ResourceLocation>value("net.minecraft.client.resources.model.ModelBakery.MISSING_MODEL_LOCATION");
    public net.minecraft.client.resources.model.UnbakedModel getModel(net.minecraft.resources.ResourceLocation p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelBakery.getModel");
    }
}
