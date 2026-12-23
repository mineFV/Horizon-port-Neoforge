package net.minecraft.world.item.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Not the game's: the crafting recipes of the mod's own kinds (their type is the game's crafting, their serializer the mod's), for
 * Horizon's crafting grids. Horizon keeps each one's file as it is, and asks here what a grid gives by it.
 */
public final class HorizonCrafting {
    private HorizonCrafting() {}

    /** Each recipe read, by its serializer and its file's text; null for one that can't be, said once. */
    private static final Map<String, CraftingRecipe> READ = new HashMap<>();

    /** The data packs were read again: an ingredient's tag may hold other items. */
    public static void forget() {
        READ.clear();
    }

    /** The recipe read now, with the items its ingredients take, which a tag of the world's may tell: a crafting grid is asked about where the world isn't at hand. */
    public static void read(String serializer, String file) {
        CraftingRecipe recipe = recipe(serializer, file);
        if (recipe != null) for (Ingredient ingredient : recipe.getIngredients()) ingredient.getItems();
    }

    private static CraftingRecipe recipe(String serializer, String file) {
        String key = serializer + "\n" + file;
        if (READ.containsKey(key)) return READ.get(key);
        CraftingRecipe recipe = null;
        String why = null;
        try {
            JsonObject json = (JsonObject) JsonParser.parseString(file);
            json.addProperty("type", serializer);
            DataResult<Recipe<?>> read = HorizonRecipes.codec().parse(RegistryOps.create(JsonOps.INSTANCE, HorizonAccess.INSTANCE), json);
            if (read.result().isEmpty()) why = read.error().get().message();
            else if (read.result().get() instanceof CraftingRecipe crafting) recipe = crafting;
            else why = "it isn't a crafting recipe";
        } catch (IllegalArgumentException | com.google.gson.JsonParseException | UnsupportedOperationException e) {
            why = e.toString();
        }
        if (why != null) com.mojang.logging.LogUtils.getLogger().error("Parsing error loading a recipe of {}: {} ({})", serializer, why, file);
        READ.put(key, recipe);
        return recipe;
    }

    /**
     * What a grid gives by that recipe: null when it doesn't match, else `result`, the stack, and `remains`, what is left in each cell that
     * leaves something, by its place in the grid, row by row (the game's Recipe.getRemainingItems is of the grid cut to what it holds).
     */
    public static CompoundTag craft(Level level, String serializer, String file, int width, int height, CompoundTag cells) {
        CraftingRecipe recipe = recipe(serializer, file);
        if (recipe == null) return null;
        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < width * height; i++) items.add(ItemStack.parseOptional(HorizonAccess.INSTANCE, cells.getCompound(String.valueOf(i))));
        CraftingInput.Positioned grid = CraftingInput.ofPositioned(width, height, items);
        CraftingInput input = grid.input();
        if (!recipe.matches(input, level)) return null;
        CompoundTag out = new CompoundTag(), remains = new CompoundTag();
        out.put("result", recipe.assemble(input, HorizonAccess.INSTANCE).saveOptional(HorizonAccess.INSTANCE));
        NonNullList<ItemStack> left = recipe.getRemainingItems(input);
        for (int i = 0; i < left.size(); i++) {
            if (left.get(i).isEmpty()) continue;
            int x = grid.left() + i % input.width(), y = grid.top() + i / input.width();
            remains.put(String.valueOf(x + y * width), left.get(i).save(HorizonAccess.INSTANCE));
        }
        out.put("remains", remains);
        return out;
    }
}
