package net.minecraft.client.model.geom;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.builders.LayerDefinition;

/** The stand-in for the game's EntityModelSet: the layers the mod defines, made of its boxes; the game's own, as Horizon has them. */
public class EntityModelSet implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    private final Map<ModelLayerLocation, Supplier<LayerDefinition>> layers = new HashMap<>();

    public EntityModelSet() {}

    public ModelPart bakeLayer(ModelLayerLocation modelLayerLocation) {
        Supplier<LayerDefinition> layer = layers.get(modelLayerLocation);
        if (layer == null) {
            if (modelLayerLocation.getModel().getNamespace().equals("minecraft")) return game(modelLayerLocation);
            throw new IllegalArgumentException("No model for layer " + modelLayerLocation);
        }
        return layer.get().bakeRoot();
    }

    /** One of the game's, as Horizon has it ("layer id", DrawsRust): each part a line, "P name x y z xRot yRot zRot faces parts", its faces ("nx ny nz", then each corner's place and its texture's), its parts. */
    private static ModelPart game(ModelLayerLocation layer) {
        String told = net.minecraft.world.level.HorizonAsk.ask("layer " + layer);
        if (told == null) throw net.minecraft.HorizonRefused.of("the boxes of the game's model layer " + layer);
        java.util.Iterator<String> lines = java.util.Arrays.asList(told.split("\n")).iterator();
        return ModelPart.horizonRead(lines, lines.next().split(" "));
    }

    /** Not the game's: a layer of the mod's (EntityRenderersEvent.RegisterLayerDefinitions). */
    public void horizonLayer(ModelLayerLocation location, Supplier<LayerDefinition> supplier) {
        layers.put(location, supplier);
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}
}
