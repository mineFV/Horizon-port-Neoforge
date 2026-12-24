package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.geometry.BlockGeometryBakingContext;
import org.joml.Vector3f;

/**
 * The stand-in for the game's BlockModel: a model file: its parent, its textures, its boxes, how it is placed as an item, and what NeoForge
 * adds (a mod's own loader, how it is drawn, a turn of its own). Read after Horizon's model.rs (MIT) and asked of the game's own
 * (ModelProbe). Its "overrides" aren't read: an item that has some keeps its own model.
 */
public class BlockModel implements UnbakedModel {
    public static final String PARTICLE_TEXTURE_REFERENCE = "particle";
    private static final char REFERENCE_CHAR = '#';

    private final List<BlockElement> elements;
    private final GuiLight guiLight;
    public final Boolean hasAmbientOcclusion;
    private final ItemTransforms transforms;
    private final List<ItemOverride> overrides;
    public String name = "";
    public final Map<String, Either<Material, String>> textureMap;
    public BlockModel parent;
    protected ResourceLocation parentLocation;
    public final BlockGeometryBakingContext customData = new BlockGeometryBakingContext(this);

    public static BlockModel fromStream(Reader reader) {
        StringBuilder text = new StringBuilder();
        char[] some = new char[4096];
        try {
            for (int n = reader.read(some, 0, some.length); n > 0; n = reader.read(some, 0, some.length)) text.append(some, 0, n);
        } catch (java.io.IOException e) {
            throw new JsonParseException(e);
        }
        return fromString(text.toString());
    }

    public static BlockModel fromString(String json) {
        return HorizonModelFiles.read(JsonParser.parseString(json).getAsJsonObject());
    }

    public BlockModel(ResourceLocation parentLocation, List<BlockElement> elements, Map<String, Either<Material, String>> textureMap, Boolean hasAmbientOcclusion, GuiLight guiLight,
            ItemTransforms transforms, List<ItemOverride> overrides) {
        this.elements = elements;
        this.hasAmbientOcclusion = hasAmbientOcclusion;
        this.guiLight = guiLight;
        this.textureMap = textureMap;
        this.parentLocation = parentLocation;
        this.transforms = transforms;
        this.overrides = overrides;
    }

    /** Its own boxes, else its parent's; none under a mod's own loader. */
    public List<BlockElement> getElements() {
        if (customData.hasCustomGeometry()) return List.of();
        return elements.isEmpty() && parent != null ? parent.getElements() : elements;
    }

    public ResourceLocation getParentLocation() {
        return parentLocation;
    }

    public boolean hasAmbientOcclusion() {
        if (hasAmbientOcclusion != null) return hasAmbientOcclusion;
        return parent == null || parent.hasAmbientOcclusion();
    }

    public GuiLight getGuiLight() {
        if (guiLight != null) return guiLight;
        return parent != null ? parent.getGuiLight() : GuiLight.SIDE;
    }

    public boolean isResolved() {
        return parentLocation == null || parent != null && parent.isResolved();
    }

    public List<ItemOverride> getOverrides() {
        return overrides;
    }

    public ItemOverrides getOverrides(ModelBaker baker, BlockModel model, Function<Material, TextureAtlasSprite> spriteGetter) {
        return ItemOverrides.EMPTY;
    }

    @Override
    public Collection<ResourceLocation> getDependencies() {
        Set<ResourceLocation> out = new HashSet<>();
        if (parentLocation != null) out.add(parentLocation);
        return out;
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> resolver) {
        Set<UnbakedModel> seen = new java.util.LinkedHashSet<>();
        for (BlockModel model = this; model.parentLocation != null && model.parent == null; model = model.parent) {
            seen.add(model);
            UnbakedModel up = resolver.apply(model.parentLocation);
            if (up == null || seen.contains(up)) {
                model.parentLocation = net.minecraft.client.resources.model.ModelBakery.MISSING_MODEL_LOCATION;
                up = resolver.apply(model.parentLocation);
            }
            if (!(up instanceof BlockModel above)) throw new IllegalStateException("BlockModel parent has to be a block model.");
            model.parent = above;
        }
        if (customData.hasCustomGeometry()) customData.getCustomGeometry().resolveParents(resolver, customData);
    }

    @Override
    public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state) {
        return bake(baker, this, spriteGetter, state, true);
    }

    public BakedModel bake(ModelBaker baker, BlockModel model, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state, boolean guiLight3d) {
        return net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper.bake(this, baker, model, spriteGetter, state, guiLight3d);
    }

    public BakedModel bakeVanilla(ModelBaker baker, BlockModel model, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state, boolean guiLight3d) {
        SimpleBakedModel.Builder out = new SimpleBakedModel.Builder(this, getOverrides(baker, model, spriteGetter), guiLight3d).particle(spriteGetter.apply(getMaterial(PARTICLE_TEXTURE_REFERENCE)));
        for (BlockElement element : getElements()) {
            for (Map.Entry<Direction, BlockElementFace> face : element.faces.entrySet()) {
                BlockElementFace f = face.getValue();
                BakedQuad quad = bakeFace(element, f, spriteGetter.apply(getMaterial(f.texture())), face.getKey(), state);
                if (f.cullForDirection() == null) out.addUnculledFace(quad);
                else out.addCulledFace(HorizonModels.turned(state.getRotation().getMatrix(), f.cullForDirection()), quad);
            }
        }
        ResourceLocation drawn = customData.getRenderTypeHint();
        return out.build(drawn == null ? net.neoforged.neoforge.client.RenderTypeGroup.EMPTY : customData.getRenderType(drawn));
    }

    public static BakedQuad bakeFace(BlockElement element, BlockElementFace face, TextureAtlasSprite sprite, Direction side, ModelState state) {
        return HorizonModels.bake(element, face, sprite, side, state);
    }

    public boolean hasTexture(String name) {
        return !MissingTextureAtlasSprite.getLocation().equals(getMaterial(name).texture());
    }

    /** A name's sprite, its references followed; the missing one's when they lead nowhere, or round. */
    public Material getMaterial(String name) {
        String at = !name.isEmpty() && name.charAt(0) == REFERENCE_CHAR ? name.substring(1) : name;
        List<String> seen = new ArrayList<>();
        while (true) {
            Either<Material, String> found = find(at);
            if (found.left().isPresent()) return found.left().get();
            at = found.right().get();
            if (seen.contains(at)) return missing();
            seen.add(at);
        }
    }

    private static Material missing() {
        return new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation());
    }

    private Either<Material, String> find(String name) {
        for (BlockModel model = this; model != null; model = model.parent) {
            Either<Material, String> found = model.textureMap.get(name);
            if (found != null) return found;
        }
        return Either.left(missing());
    }

    public BlockModel getRootModel() {
        return parent == null ? this : parent.getRootModel();
    }

    public ItemTransforms getTransforms() {
        return new ItemTransforms(placed(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_LEFT_HAND), placed(net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND),
                placed(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_LEFT_HAND), placed(net.minecraft.world.item.ItemDisplayContext.FIRST_PERSON_RIGHT_HAND),
                placed(net.minecraft.world.item.ItemDisplayContext.HEAD), placed(net.minecraft.world.item.ItemDisplayContext.GUI), placed(net.minecraft.world.item.ItemDisplayContext.GROUND),
                placed(net.minecraft.world.item.ItemDisplayContext.FIXED));
    }

    private ItemTransform placed(net.minecraft.world.item.ItemDisplayContext context) {
        return parent != null && !transforms.hasTransform(context) ? parent.placed(context) : transforms.getTransform(context);
    }

    @Override
    public String toString() {
        return name;
    }

    /** The stand-in for BlockModel.GuiLight: whether an item of the model is lit from the front or from its sides. */
    public enum GuiLight {
        FRONT("front"), SIDE("side");

        private final String name;

        GuiLight(String name) {
            this.name = name;
        }

        public static GuiLight getByName(String name) {
            for (GuiLight light : values()) if (light.name.equals(name)) return light;
            throw new IllegalArgumentException("Invalid gui light: " + name);
        }

        public boolean lightLikeBlock() {
            return this == SIDE;
        }

        public String getSerializedName() {
            return name;
        }
    }
}
