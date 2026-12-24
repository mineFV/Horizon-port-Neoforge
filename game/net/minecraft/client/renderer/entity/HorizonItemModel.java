package net.minecraft.client.renderer.entity;

import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Not the game's: an item's model as Horizon has it: the sprite its crumbs are of, by the item's own files (items/, then the model it names); its faces aren't given. */
final class HorizonItemModel implements BakedModel {
    private final ItemStack stack;

    HorizonItemModel(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
        throw net.minecraft.HorizonRefused.of("the faces of an item's model of Horizon's");
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        throw net.minecraft.HorizonRefused.of("whether an item's model of Horizon's is a block's");
    }

    @Override
    public boolean usesBlockLight() {
        throw net.minecraft.HorizonRefused.of("how an item's model of Horizon's is lit");
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        ResourceLocation sprite = SPRITES.computeIfAbsent(id, HorizonItemModel::sprite);
        if (sprite.getPath().isEmpty()) throw net.minecraft.HorizonRefused.of("the sprite of the crumbs of " + id);
        return new TextureAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(sprite);
    }

    private static final java.util.Map<ResourceLocation, ResourceLocation> SPRITES = new java.util.HashMap<>();
    private static final ResourceLocation NONE = ResourceLocation.withDefaultNamespace("");

    private static com.google.gson.JsonObject file(String id, String folder) {
        ResourceLocation at = ResourceLocation.parse(id);
        String text = net.minecraft.client.resources.model.HorizonAssets.find(at.withPath(folder + "/" + at.getPath() + ".json"));
        return text == null ? null : com.google.gson.JsonParser.parseString(text).getAsJsonObject();
    }

    /** The first plain model an item's definition names. */
    private static String model(com.google.gson.JsonElement of) {
        if (of.isJsonArray()) {
            for (com.google.gson.JsonElement one : of.getAsJsonArray()) {
                String found = model(one);
                if (found != null) return found;
            }
        }
        if (!of.isJsonObject()) return null;
        com.google.gson.JsonObject o = of.getAsJsonObject();
        if (o.has("model") && o.get("model").isJsonPrimitive()) return o.get("model").getAsString();
        for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : o.entrySet()) {
            String found = model(e.getValue());
            if (found != null) return found;
        }
        return null;
    }

    /** What a model's file says it is broken into ("particle"), else its first layer, through its parents. */
    private static ResourceLocation sprite(ResourceLocation item) {
        com.google.gson.JsonObject definition = file(item.toString(), "items");
        String model = definition == null ? item.withPrefix("item/").toString() : model(definition);
        java.util.Map<String, String> textures = new java.util.HashMap<>();
        for (int i = 0; i < 32 && model != null; i++) {
            com.google.gson.JsonObject file = file(model, "models");
            if (file == null) break;
            if (file.has("textures")) {
                for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : file.getAsJsonObject("textures").entrySet()) {
                    if (e.getValue().isJsonPrimitive()) textures.putIfAbsent(e.getKey(), e.getValue().getAsString());
                }
            }
            model = file.has("parent") ? file.get("parent").getAsString() : null;
        }
        String found = textures.containsKey("particle") ? "#particle" : "#layer0";
        for (int i = 0; i < 32 && found != null && found.startsWith("#"); i++) found = textures.get(found.substring(1));
        return found == null || found.startsWith("#") ? NONE : ResourceLocation.parse(found);
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }
}
