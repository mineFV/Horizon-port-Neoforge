package net.neoforged.neoforge.client.event;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;

/** The stand-in for NeoForge's ModelEvent: the mod's models: its loaders, those it wants by themselves, then all of them once they are made. */
public abstract class ModelEvent extends Event {
    protected ModelEvent() {}

    /** The stand-in for ModelEvent.ModifyBakingResult: the models the mod asked for, not every block's and item's. */
    public static class ModifyBakingResult extends ModelEvent implements net.neoforged.fml.event.IModBusEvent {
        private final Map<ModelResourceLocation, BakedModel> models;
        private final Function<Material, TextureAtlasSprite> textureGetter;
        private final ModelBakery modelBakery;

        public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models, Function<Material, TextureAtlasSprite> textureGetter, ModelBakery modelBakery) {
            this.models = models;
            this.textureGetter = textureGetter;
            this.modelBakery = modelBakery;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return models;
        }

        public Function<Material, TextureAtlasSprite> getTextureGetter() {
            return textureGetter;
        }

        public ModelBakery getModelBakery() {
            return modelBakery;
        }
    }

    /** The stand-in for ModelEvent.BakingCompleted. */
    public static class BakingCompleted extends ModelEvent implements net.neoforged.fml.event.IModBusEvent {
        private final ModelManager modelManager;
        private final Map<ModelResourceLocation, BakedModel> models;
        private final ModelBakery modelBakery;

        public BakingCompleted(ModelManager modelManager, Map<ModelResourceLocation, BakedModel> models, ModelBakery modelBakery) {
            this.modelManager = modelManager;
            this.models = models;
            this.modelBakery = modelBakery;
        }

        public ModelManager getModelManager() {
            return modelManager;
        }

        public Map<ModelResourceLocation, BakedModel> getModels() {
            return models;
        }

        public ModelBakery getModelBakery() {
            return modelBakery;
        }
    }

    /** The stand-in for ModelEvent.RegisterAdditional. */
    public static class RegisterAdditional extends ModelEvent implements net.neoforged.fml.event.IModBusEvent {
        private final Set<ModelResourceLocation> models;

        public RegisterAdditional(Set<ModelResourceLocation> models) {
            this.models = models;
        }

        public void register(ModelResourceLocation model) {
            if (!model.getVariant().equals(ModelResourceLocation.STANDALONE_VARIANT)) throw new IllegalArgumentException("Side-loaded models must use the '" + ModelResourceLocation.STANDALONE_VARIANT + "' variant");
            models.add(model);
        }
    }

    /** The stand-in for ModelEvent.RegisterGeometryLoaders. */
    public static class RegisterGeometryLoaders extends ModelEvent implements net.neoforged.fml.event.IModBusEvent {
        /** Not NeoForge's, which is given the map of them. */
        public RegisterGeometryLoaders() {}

        public void register(ResourceLocation key, IGeometryLoader<?> loader) {
            net.neoforged.neoforge.client.model.geometry.GeometryLoaderManager.horizonLoader(key, loader);
        }
    }
}
