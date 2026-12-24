package net.minecraft.world.item.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.HorizonRegistries;
import org.slf4j.Logger;

/**
 * Not the game's: the recipes in force in Horizon's data, for RecipeManager, each as its file's JSON, read by the
 * serializer its "type" names. The bridge has them asked of Horizon's world each time its data packs are read (ask,
 * HorizonBridge.dataLoaded); the stand-ins' probe gives its own. A mod's own types keep their files as 1.21.1 has them;
 * smelting's and the crafting table's, whose files are a later version's, are read as 1.21.1 writes them (older). The files whose load
 * conditions fail aren't among them.
 */
public final class HorizonRecipes {
    private HorizonRecipes() {}

    private static final Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
    private static final Map<String, String> GIVEN = new HashMap<>();
    private static int files;

    /** A type's recipes: an id, then its JSON, a line each. Not the game's API. */
    public static synchronized void given(String type, String text) {
        GIVEN.put(type, text);
    }

    /** How many recipe files a NeoForge server with the mod alone has, those left out by their conditions too: their number decides the recipes' order. */
    public static synchronized void files(int number) {
        files = number;
    }

    /** Each type's recipes asked of Horizon's world, in place of those before; a type it can't tell has none given. Not the game's API. */
    public static void ask() {
        List<RecipeType<?>> types = types();
        types.add(RecipeType.CRAFTING);
        for (RecipeType<?> type : types) {
            String id = BuiltInRegistries.RECIPE_TYPE.getKey(type).toString();
            String text = net.minecraft.world.level.HorizonWorld.recipes(id);
            synchronized (HorizonRecipes.class) {
                if (text == null) GIVEN.remove(id);
                else GIVEN.put(id, text);
            }
        }
    }

    /** The types whose recipes are read here, each of them: the mod's own, as registered, then the game's smelting. The crafting table's are read too, but for those worked out in code. */
    static List<RecipeType<?>> types() {
        List<RecipeType<?>> types = new ArrayList<>();
        for (Object own : HorizonRegistries.registered(Registries.RECIPE_TYPE)) types.add((RecipeType<?>) own);
        types.add(RecipeType.SMELTING);
        return types;
    }

    /**
     * A type's recipes, in the game's order. Observed: that of a HashMap of all the recipe files' ids, put in it sorted
     * (so the ids' order in its table, which their number sizes, and between two of one place there the ids' own); a
     * recipe that can't be read is left out, and said.
     */
    static synchronized List<RecipeHolder<?>> read(RecipeType<?> type) {
        ResourceLocation id = type == null ? null : BuiltInRegistries.RECIPE_TYPE.getKey(type);
        if (id == null) return List.of();
        if (type != RecipeType.SMELTING && type != RecipeType.CRAFTING && HorizonRecipeTypes.idOf(type) != null) {
            throw new UnsupportedOperationException("the game's recipes of the type " + id + " aren't modelled (horizon-port-neoforge)");
        }
        String text = GIVEN.get(id.toString());
        if (text == null) throw new IllegalStateException("the recipes of the type " + id + " weren't given: no data was read yet (horizon-port-neoforge)");
        Map<ResourceLocation, String> sorted = new TreeMap<>();
        String[] lines = text.split("\n");
        for (int i = 0; i + 1 < lines.length; i += 2) sorted.put(ResourceLocation.parse(lines[i]), lines[i + 1]);
        int table = 16;
        while (Math.max(files, sorted.size()) > table / 4 * 3) table *= 2;
        Map<ResourceLocation, RecipeHolder<?>> ordered = new HashMap<>(table);
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, HorizonAccess.INSTANCE);
        Codec<Recipe<?>> codec = codec();
        for (Map.Entry<ResourceLocation, String> file : sorted.entrySet()) {
            RecipeHolder<?> recipe = type == RecipeType.CRAFTING ? crafting(codec, ops, file.getKey(), file.getValue())
                    : recipe(codec, ops, file.getKey(), file.getValue(), type == RecipeType.SMELTING);
            if (recipe != null) ordered.put(file.getKey(), recipe);
        }
        return List.copyOf(ordered.values());
    }

    /** Observed (RecipeProbe): a recipe by its "type", the id of its serializer. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Codec<Recipe<?>> codec() {
        return (Codec) BuiltInRegistries.RECIPE_SERIALIZER.byNameCodec().dispatch((Recipe<?> recipe) -> recipe.getSerializer(), serializer -> (com.mojang.serialization.MapCodec) serializer.codec());
    }

    /**
     * A crafting recipe's file; null for one that isn't read here: Horizon is asked of those (HorizonGridRecipe). The game's own two kinds are the later version's files, a mod's
     * own kinds are its own.
     */
    private static RecipeHolder<?> crafting(Codec<Recipe<?>> codec, RegistryOps<JsonElement> ops, ResourceLocation id, String text) {
        JsonElement json = JsonParser.parseString(text);
        String kind = json instanceof JsonObject file && file.has("type") ? text(file.get("type")) : null;
        if (kind == null) return null;
        boolean game = kind.equals("minecraft:crafting_shaped") || kind.equals("minecraft:crafting_shapeless");
        if (!game && (kind.startsWith("minecraft:") || BuiltInRegistries.RECIPE_SERIALIZER.get(ResourceLocation.parse(kind)) == null)) return null;
        try {
            Recipe<?> read = codec.parse(ops, game ? older(json) : json).result().orElse(null);
            return read == null ? null : new RecipeHolder<>(id, read);
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            return null;
        }
    }

    /** One file's recipe; null for one that can't be read, which is said, as the game says it. */
    private static RecipeHolder<?> recipe(Codec<Recipe<?>> codec, RegistryOps<JsonElement> ops, ResourceLocation id, String text, boolean later) {
        String why;
        try {
            JsonElement json = JsonParser.parseString(text);
            DataResult<Recipe<?>> read = codec.parse(ops, later ? older(json) : json);
            if (read.result().isPresent()) return new RecipeHolder<>(id, read.result().get());
            why = read.error().get().message();
        } catch (IllegalArgumentException | com.google.gson.JsonParseException | UnsupportedOperationException e) {
            why = e.toString();
        }
        LOGGER.error("Parsing error loading recipe {}: {}", id, why);
        return null;
    }

    /**
     * A cooking or a crafting recipe's file as 1.21.1 writes it, from Minecraft 26.3's, whose data Horizon has: an ingredient there is
     * an item's id, "#" and a tag's, or a list of them ({"item": id}, {"tag": id} and a list in 1.21.1), those of a crafting table's too, in their
     * "key" or their "ingredients", and a result may be an item's id alone ({"id": id}). All 70 of 1.21.1's smelting files compare the same so, but for the default
     * category 26.3 leaves out and the items it added to two lists (2026-12-22). What isn't of that form is kept as it is.
     */
    private static JsonElement older(JsonElement file) {
        if (!(file instanceof JsonObject from)) return file;
        JsonObject to = new JsonObject();
        for (Map.Entry<String, JsonElement> member : from.entrySet()) {
            JsonElement value = member.getValue();
            if (member.getKey().equals("ingredient")) {
                value = ingredients(value);
            } else if (member.getKey().equals("ingredients") && value instanceof JsonArray list) {
                JsonArray each = new JsonArray();
                for (JsonElement one : list) each.add(ingredients(one));
                value = each;
            } else if (member.getKey().equals("key") && value instanceof JsonObject symbols) {
                JsonObject each = new JsonObject();
                for (Map.Entry<String, JsonElement> symbol : symbols.entrySet()) each.add(symbol.getKey(), ingredients(symbol.getValue()));
                value = each;
            } else if (member.getKey().equals("result") && text(value) != null) {
                value = one("id", text(value));
            }
            to.add(member.getKey(), value);
        }
        return to;
    }

    /** One, or a list of what one may be. */
    private static JsonElement ingredients(JsonElement value) {
        if (!(value instanceof JsonArray list)) return ingredient(value);
        JsonArray each = new JsonArray();
        for (JsonElement one : list) each.add(ingredient(one));
        return each;
    }

    private static JsonElement ingredient(JsonElement value) {
        String id = text(value);
        if (id == null) return value;
        return id.startsWith("#") ? one("tag", id.substring(1)) : one("item", id);
    }

    private static JsonObject one(String key, String value) {
        JsonObject object = new JsonObject();
        object.addProperty(key, value);
        return object;
    }

    /** A JSON text's value; null for anything else. */
    private static String text(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString() ? value.getAsString() : null;
    }

    /**
     * What a manager's recipes lack here, for the error output, or null: how many Horizon's data has that couldn't be read
     * (each was said), and those that say they are incomplete (Recipe.isIncomplete: nothing here is one of what they
     * take, its tag empty in this data), which the mod leaves out, as in NeoForge. A type all of whose recipes say so
     * tells nothing: a recipe that lists no ingredients says it by default. Reads every type's. Not the game's API.
     */
    public static String lacks(RecipeManager manager) {
        int listed = 0, read = 0;
        List<String> incomplete = new ArrayList<>();
        for (RecipeType<?> type : types()) {
            String text;
            synchronized (HorizonRecipes.class) {
                text = GIVEN.get(BuiltInRegistries.RECIPE_TYPE.getKey(type).toString());
            }
            if (text == null) continue;
            listed += text.split("\n").length / 2;
            List<RecipeHolder<?>> recipes = manager.horizonRecipes(type);
            read += recipes.size();
            List<String> own = new ArrayList<>();
            for (RecipeHolder<?> recipe : recipes) if (recipe.value().isIncomplete()) own.add(recipe.id().toString());
            if (own.size() < recipes.size()) incomplete.addAll(own);
        }
        if (listed == read && incomplete.isEmpty()) return null;
        return read + " of " + listed + " recipes read" + (incomplete.isEmpty() ? "" : "; " + incomplete.size() + " take what nothing here is: " + String.join(", ", incomplete));
    }
}
