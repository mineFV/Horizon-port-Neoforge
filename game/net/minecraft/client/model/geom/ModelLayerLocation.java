package net.minecraft.client.model.geom;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's ModelLayerLocation: a layer of a model, by its names. */
public final class ModelLayerLocation {
    private final ResourceLocation model;
    private final String layer;

    public ModelLayerLocation(ResourceLocation model, String layer) {
        this.model = model;
        this.layer = layer;
    }

    public ResourceLocation getModel() {
        return model;
    }

    public String getLayer() {
        return layer;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ModelLayerLocation l && model.equals(l.model) && layer.equals(l.layer);
    }

    @Override
    public int hashCode() {
        return model.hashCode() * 31 + layer.hashCode();
    }

    @Override
    public String toString() {
        return model + "#" + layer;
    }
}
