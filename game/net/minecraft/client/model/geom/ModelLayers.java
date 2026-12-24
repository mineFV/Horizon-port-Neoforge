package net.minecraft.client.model.geom;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's ModelLayers: the names of its models' layers a mod draws with. */
public class ModelLayers {
    public static final ModelLayerLocation CHEST = main("chest");
    public static final ModelLayerLocation PLAYER = main("player");
    public static final ModelLayerLocation PLAYER_SLIM = main("player_slim");

    private static ModelLayerLocation main(String path) {
        return new ModelLayerLocation(ResourceLocation.withDefaultNamespace(path), "main");
    }
}
