package net.minecraft.client.resources.model;

import com.google.gson.JsonParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's ModelBakery: the models a mod asks by their names, read from its files when it does and kept: not every
 * block's and item's, which Horizon bakes itself.
 */
public class ModelBakery {
    public static final ResourceLocation MISSING_MODEL_LOCATION = ResourceLocation.withDefaultNamespace("builtin/missing");
    public static final ModelResourceLocation MISSING_MODEL_VARIANT = new ModelResourceLocation(MISSING_MODEL_LOCATION, "missing");
    /** The model whose items are their flat textures given a depth (ItemModelGenerator). */
    public static final BlockModel GENERATION_MARKER = marker("generation marker");
    private static final net.minecraft.client.renderer.block.model.ItemModelGenerator FLAT = new net.minecraft.client.renderer.block.model.ItemModelGenerator();
    public static final BlockModel BLOCK_ENTITY_MARKER = marker("block entity marker");

    private static final String MISSING_MODEL_MESH = "{\"textures\":{\"particle\":\"missingno\",\"missingno\":\"missingno\"},\"elements\":[{\"from\":[0,0,0],\"to\":[16,16,16],\"faces\":{"
            + "\"down\":{\"uv\":[0,0,16,16],\"cullface\":\"down\",\"texture\":\"#missingno\"},\"up\":{\"uv\":[0,0,16,16],\"cullface\":\"up\",\"texture\":\"#missingno\"},"
            + "\"north\":{\"uv\":[0,0,16,16],\"cullface\":\"north\",\"texture\":\"#missingno\"},\"south\":{\"uv\":[0,0,16,16],\"cullface\":\"south\",\"texture\":\"#missingno\"},"
            + "\"west\":{\"uv\":[0,0,16,16],\"cullface\":\"west\",\"texture\":\"#missingno\"},\"east\":{\"uv\":[0,0,16,16],\"cullface\":\"east\",\"texture\":\"#missingno\"}}}]}";

    private final Map<ResourceLocation, UnbakedModel> unbakedCache = new HashMap<>();
    private final Map<ModelResourceLocation, UnbakedModel> topLevelModels = new HashMap<>();

    /** Not the game's, which is given every model file and blockstate there is. */
    public ModelBakery() {
        BlockModel missing = BlockModel.fromString(MISSING_MODEL_MESH);
        missing.name = MISSING_MODEL_LOCATION.toString();
        unbakedCache.put(MISSING_MODEL_LOCATION, missing);
        topLevelModels.put(MISSING_MODEL_VARIANT, missing);
    }

    private static BlockModel marker(String name) {
        BlockModel model = new BlockModel(null, List.of(), Map.of(), null, BlockModel.GuiLight.FRONT, ItemTransforms.NO_TRANSFORMS, List.of());
        model.name = name;
        return model;
    }

    /** That model as its file says it: the missing one where no pack has it, or it can't be read. */
    public UnbakedModel getModel(ResourceLocation location) {
        UnbakedModel found = unbakedCache.get(location);
        if (found == null) {
            found = read(location);
            unbakedCache.put(location, found);
        }
        return found;
    }

    /** A model's file: as the mod's jar has it, where the package gives Horizon another (ItemModels). */
    private static String file(ResourceLocation location) {
        String text = HorizonAssets.find(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "models/horizon_port/original/" + location.getPath() + ".json"));
        return text != null ? text : HorizonAssets.find(ResourceLocation.fromNamespaceAndPath(location.getNamespace(), "models/" + location.getPath() + ".json"));
    }

    /** Not the game's: whether there is such a model. */
    boolean horizonHas(ResourceLocation location) {
        return unbakedCache.containsKey(location) || file(location) != null;
    }

    private UnbakedModel read(ResourceLocation location) {
        if (location.getNamespace().equals("minecraft")) {
            if (location.getPath().equals("builtin/generated")) return GENERATION_MARKER;
            if (location.getPath().equals("builtin/entity")) return BLOCK_ENTITY_MARKER;
        }
        String text = file(location);
        if (text == null) {
            com.mojang.logging.LogUtils.getLogger().warn("No model file for " + location);
            return unbakedCache.get(MISSING_MODEL_LOCATION);
        }
        try {
            BlockModel model = BlockModel.fromString(text);
            model.name = location.toString();
            return model;
        } catch (JsonParseException | IllegalStateException | NullPointerException | ClassCastException e) {
            com.mojang.logging.LogUtils.getLogger().warn("The model " + location + " can't be read: " + e);
            return unbakedCache.get(MISSING_MODEL_LOCATION);
        }
    }

    /** Not the game's: a model the mod asked to have by itself (ModelEvent.RegisterAdditional). */
    public void horizonTop(ModelResourceLocation location) {
        UnbakedModel model = getModel(location.id());
        model.resolveParents(this::getModel);
        topLevelModels.put(location, model);
    }

    /** Not the game's: those, by their names. */
    public java.util.Set<ModelResourceLocation> horizonTops() {
        return topLevelModels.keySet();
    }

    /** The stand-in for ModelBakery.TextureGetter. */
    @FunctionalInterface
    public interface TextureGetter {
        TextureAtlasSprite get(ModelResourceLocation modelLocation, Material material);
    }

    /** The stand-in for ModelBakery.ModelBakerImpl: a model by its name, its faces made once for each turn. */
    public class ModelBakerImpl implements ModelBaker {
        private final Function<Material, TextureAtlasSprite> modelTextureGetter;
        private final Map<ResourceLocation, Map<ModelState, BakedModel>> baked = new HashMap<>();

        public ModelBakerImpl(TextureGetter textureGetter, ModelResourceLocation modelLocation) {
            this.modelTextureGetter = material -> textureGetter.get(modelLocation, material);
        }

        @Override
        public UnbakedModel getModel(ResourceLocation location) {
            return ModelBakery.this.getModel(location);
        }

        @Override
        public UnbakedModel getTopLevelModel(ModelResourceLocation location) {
            return topLevelModels.get(location);
        }

        @Override
        public Function<Material, TextureAtlasSprite> getModelTextureGetter() {
            return modelTextureGetter;
        }

        @Override
        public BakedModel bake(ResourceLocation location, ModelState transform) {
            return bake(location, transform, modelTextureGetter);
        }

        @Override
        public BakedModel bake(ResourceLocation location, ModelState state, Function<Material, TextureAtlasSprite> sprites) {
            BakedModel made = baked.computeIfAbsent(location, l -> new HashMap<>()).get(state);
            if (made == null) {
                UnbakedModel model = getModel(location);
                model.resolveParents(this::getModel);
                made = bakeUncached(model, state, sprites);
                baked.get(location).put(state, made);
            }
            return made;
        }

        @Override
        public BakedModel bakeUncached(UnbakedModel model, ModelState state, Function<Material, TextureAtlasSprite> sprites) {
            if (model instanceof BlockModel block && block.getRootModel() == GENERATION_MARKER && !block.customData.hasCustomGeometry()) {
                return FLAT.generateBlockModel(sprites, block).bake(this, block, sprites, state, false);
            }
            return model.bake(this, sprites, state);
        }
    }
}
