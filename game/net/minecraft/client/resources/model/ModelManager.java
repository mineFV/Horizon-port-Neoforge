package net.minecraft.client.resources.model;

import java.util.Map;
import net.minecraft.client.renderer.block.BlockModelShaper;

/** The stand-in for the game's ModelManager: the models a mod had baked by themselves. */
public class ModelManager implements net.minecraft.server.packs.resources.PreparableReloadListener, AutoCloseable {
    private ModelBakery modelBakery = new ModelBakery();
    private final Map<ModelResourceLocation, BakedModel> bakedRegistry = new HorizonBakedModels(this::horizonItem);
    private final BlockModelShaper blockModelShaper = new BlockModelShaper(this);
    private BakedModel missingModel;

    /** Not the game's, which is given the textures' manager. */
    public ModelManager() {}

    public BakedModel getModel(ModelResourceLocation modelLocation) {
        BakedModel found = bakedRegistry.get(modelLocation);
        return found != null ? found : getMissingModel();
    }

    public BakedModel getMissingModel() {
        if (missingModel == null) {
            missingModel = modelBakery.new ModelBakerImpl((location, material) -> material.sprite(), ModelBakery.MISSING_MODEL_VARIANT).bake(ModelBakery.MISSING_MODEL_LOCATION, BlockModelRotation.X0_Y0);
        }
        return missingModel;
    }

    public ModelBakery getModelBakery() {
        return modelBakery;
    }

    public BlockModelShaper getBlockModelShaper() {
        return blockModelShaper;
    }

    /** An item's model as the mod's file has it, baked when the mod asks for it: Horizon draws the item from its own. Null for any other. */
    private BakedModel horizonItem(ModelResourceLocation location) {
        if (!location.getVariant().equals(ModelResourceLocation.INVENTORY_VARIANT) || !modelBakery.horizonHas(location.id().withPrefix("item/"))) return null;
        ModelBakery.ModelBakerImpl baker = modelBakery.new ModelBakerImpl((top, material) -> material.sprite(), location);
        return baker.bake(location.id().withPrefix("item/"), BlockModelRotation.X0_Y0, baker.getModelTextureGetter());
    }

    /** Not the game's: a model's file baked, turned so. */
    public BakedModel horizonBaked(net.minecraft.resources.ResourceLocation file, ModelState state) {
        ModelBakery.ModelBakerImpl baker = modelBakery.new ModelBakerImpl((top, material) -> material.sprite(), new ModelResourceLocation(file, "horizon"));
        return baker.bake(file, state, baker.getModelTextureGetter());
    }

    /** Not the game's: every model the mod asked for baked anew, by its name (what ModelEvent's last two are given). */
    public Map<ModelResourceLocation, BakedModel> horizonBake() {
        missingModel = null;
        bakedRegistry.clear();
        net.minecraft.client.renderer.block.BlockRenderDispatcher.HORIZON.onResourceManagerReload(null);
        for (ModelResourceLocation top : modelBakery.horizonTops()) {
            ModelBakery.ModelBakerImpl baker = modelBakery.new ModelBakerImpl((location, material) -> material.sprite(), top);
            try {
                bakedRegistry.put(top, baker.bakeUncached(baker.getTopLevelModel(top), BlockModelRotation.X0_Y0, baker.getModelTextureGetter()));
            } catch (RuntimeException e) {
                com.mojang.logging.LogUtils.getLogger().warn("Unable to bake model: '" + top + "': " + e);
                bakedRegistry.put(top, getMissingModel());
            }
        }
        return bakedRegistry;
    }

    @Override
    public void close() {}
}
