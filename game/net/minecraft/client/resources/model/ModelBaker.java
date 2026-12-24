package net.minecraft.client.resources.model;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's ModelBaker: gives a model by its name, baked or not. */
public interface ModelBaker extends net.neoforged.neoforge.client.extensions.IModelBakerExtension {
    UnbakedModel getModel(ResourceLocation location);

    BakedModel bake(ResourceLocation location, ModelState transform);
}
