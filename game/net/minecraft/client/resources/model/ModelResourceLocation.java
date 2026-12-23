package net.minecraft.client.resources.model;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's ModelResourceLocation: a model's name, its variant in small letters (observed, ClientProbe). Horizon keeps the models. */
public record ModelResourceLocation(ResourceLocation id, String variant) {
    public static final String INVENTORY_VARIANT = "inventory";
    public static final String STANDALONE_VARIANT = "standalone";

    public ModelResourceLocation {
        variant = variant.toLowerCase(java.util.Locale.ROOT);
    }

    public static ModelResourceLocation vanilla(String path, String variant) {
        return new ModelResourceLocation(ResourceLocation.withDefaultNamespace(path), variant);
    }

    public static ModelResourceLocation inventory(ResourceLocation id) {
        return new ModelResourceLocation(id, INVENTORY_VARIANT);
    }

    public static ModelResourceLocation standalone(ResourceLocation id) {
        return new ModelResourceLocation(id, STANDALONE_VARIANT);
    }

    public String getVariant() {
        return variant;
    }

    @Override
    public String toString() {
        return id + "#" + variant;
    }
}
