package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.google.gson.JsonParser;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;

/** The game's shaped recipes: how their files are read (patterns, keys, errors), what they match, what they give. In a server alone. */
final class ShapedProbe {
    private ShapedProbe() {}

    static HolderLookup.Provider registries;

    static String shown(ShapedRecipePattern p) {
        StringBuilder b = new StringBuilder().append(p.width()).append('x').append(p.height()).append(' ');
        for (Ingredient i : p.ingredients()) b.append(i.isEmpty() ? "-" : Arrays.stream(i.getItems()).map(s -> s.getItem().toString().replace("minecraft:", "")).reduce("", (x, y) -> x.isEmpty() ? y : x + "/" + y)).append(' ');
        return b.toString().trim();
    }

    static String shown(ItemStack s) {
        return s.isEmpty() ? "nothing" : String.valueOf(s.save(registries));
    }

    static void run() {
        registries = GameProbe.registries();
        var ops = registries.createSerializationContext(JsonOps.INSTANCE);
        String key = "\"key\":{\"#\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"}}";
        String[] patterns = {"[\"#d\",\"d#\"]", "[\"#\"]", "[\"#d#\",\" d \",\"###\"]", "[]", "[\"####\",\"dddd\"]", "[\"#\",\"d\",\"#\",\"d\"]", "[\"#d\",\"#\"]", "[\"   \",\" #d\",\"   \"]", "[\"#  \",\"d  \"]", "[\" d \",\" # \"]",
                "[\"   \"]", "[\"\"]", "[\"\",\"\"]", "[\"#x\",\"d#\"]", "[\"##\"]", "[\"  #\",\"   \",\"d  \"]", "[\"#d \",\"   \",\"   \"]", "\"#d\"", "[1]", "[\"# \",\" d\"]"};
        for (String pattern : patterns) {
            p("pattern " + pattern, () -> {
                DataResult<ShapedRecipePattern> read = ShapedRecipePattern.MAP_CODEC.codec().parse(ops, JsonParser.parseString("{" + key + ",\"pattern\":" + pattern + "}"));
                String s = read.result().map(ShapedProbe::shown).orElse("none") + " " + read.error().map(DataResult.Error::message).orElse("") + " " + read.lifecycle();
                if (read.result().isPresent()) s += " | " + ShapedRecipePattern.MAP_CODEC.codec().encodeStart(ops, read.result().get()).result().map(String::valueOf).orElse("not written");
                return s;
            });
        }
        String[] keys = {"{\"#\":{\"item\":\"minecraft:stone\"}}", "{\"#\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"},\"x\":{\"item\":\"minecraft:coal\"}}", "{\"##\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"}}", "{}",
                "{\" \":{\"item\":\"minecraft:stone\"},\"#\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"}}", "{\"#\":{\"item\":\"minecraft:nope\"},\"d\":{\"item\":\"minecraft:diamond\"}}", "{\"#\":{\"tag\":\"horizonprobe:nobody\"},\"d\":[{\"item\":\"minecraft:diamond\"},{\"item\":\"minecraft:coal\"}]}", "{\"q\":{\"item\":\"minecraft:stone\"},\"#\":{\"item\":\"minecraft:stone\"},\"x\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"},\"a\":{\"item\":\"minecraft:coal\"}}",
                "{\"\":{\"item\":\"minecraft:stone\"},\"#\":{\"item\":\"minecraft:stone\"},\"d\":{\"item\":\"minecraft:diamond\"}}", "{\"#\":[],\"d\":{\"item\":\"minecraft:diamond\"}}"};
        for (String k : keys) {
            p("key " + k, () -> {
                DataResult<ShapedRecipePattern> read = ShapedRecipePattern.MAP_CODEC.codec().parse(ops, JsonParser.parseString("{\"key\":" + k + ",\"pattern\":[\"#d\",\"d#\"]}"));
                return read.result().map(ShapedProbe::shown).orElse("none") + " " + read.error().map(DataResult.Error::message).orElse("") + " " + read.lifecycle();
            });
        }
        p("pattern without key", () -> ShapedRecipePattern.MAP_CODEC.codec().parse(ops, JsonParser.parseString("{\"pattern\":[\"#\"]}")).error().map(DataResult.Error::message));
        p("pattern of", () -> shown(ShapedRecipePattern.of(Map.of('#', Ingredient.of(Items.STONE), 'd', Ingredient.of(Items.DIAMOND)), "#d ", "d# ")));
        p("pattern of, a symbol lacking", () -> shown(ShapedRecipePattern.of(Map.of('#', Ingredient.of(Items.STONE)), "#d")));
        p("pattern of, a key unused", () -> shown(ShapedRecipePattern.of(Map.of('#', Ingredient.of(Items.STONE), 'd', Ingredient.of(Items.DIAMOND)), "#")));
        p("sizes", () -> ShapedRecipePattern.getMaxWidth() + " " + ShapedRecipePattern.getMaxHeight());
        String[] files = {"{\"category\":\"equipment\",\"group\":\"g\",\"show_notification\":false,KEY,\"pattern\":[\"#d\",\"d \"],\"result\":{\"id\":\"minecraft:coal\",\"count\":3}}", "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:coal\"}}",
                "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:coal\",\"count\":100}}", "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:nope\"}}", "{KEY,\"pattern\":[\"#d\"]}", "{\"category\":\"nope\",KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:coal\"}}",
                "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:diamond_sword\",\"count\":2}}", "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:coal\",\"count\":0}}", "{KEY,\"pattern\":[\"#d\"],\"result\":{\"id\":\"minecraft:diamond_sword\",\"components\":{\"minecraft:damage\":5}}}"};
        List<ShapedRecipe> recipes = new ArrayList<>();
        for (String f : files) {
            p("shaped " + f, () -> {
                DataResult<ShapedRecipe> read = RecipeSerializer.SHAPED_RECIPE.codec().codec().parse(ops, JsonParser.parseString(f.replace("KEY", key)));
                if (read.result().isEmpty()) return "none " + read.error().map(DataResult.Error::message).orElse("") + " " + read.lifecycle();
                ShapedRecipe r = read.result().get();
                recipes.add(r);
                return shown(r.pattern) + " " + r.getGroup() + " " + r.category() + " " + r.showNotification() + " " + r.getWidth() + r.getHeight() + " " + shown(r.getResultItem(registries)) + " " + (r.getSerializer() == RecipeSerializer.SHAPED_RECIPE) + (r.getType() == RecipeType.CRAFTING)
                        + r.isSpecial() + r.isIncomplete() + r.canCraftInDimensions(2, 1) + r.canCraftInDimensions(1, 2) + r.canCraftInDimensions(2, 2) + r.canCraftInDimensions(3, 3) + r.canCraftInDimensions(0, 0) + " " + r.getIngredients().size() + " "
                        + (r.getIngredients() == r.pattern.ingredients()) + (r.getResultItem(registries) == r.getResultItem(registries)) + " " + read.lifecycle();
            });
        }
        // What a pattern matches: grids at random of a few items, its own and its mirror among them.
        String[] shapes = {"#d,d ", "#", "#d#", "#d,#d", "d  , # ,  d", "# #,   ,ddd", "##,##", "dd ,#d , # "};
        for (String shape : shapes) {
            p("matches " + shape, () -> {
                Map<Character, Ingredient> k = new HashMap<>();
                if (shape.contains("#")) k.put('#', Ingredient.of(Items.STONE));
                if (shape.contains("d")) k.put('d', Ingredient.of(Items.DIAMOND, Items.COAL));
                ShapedRecipePattern pattern = ShapedRecipePattern.of(k, shape.split(","));
                Random random = new Random(shape.hashCode());
                StringBuilder all = new StringBuilder();
                int yes = 0;
                for (int n = 0; n < 6000; n++) {
                    int w = 1 + random.nextInt(3), h = 1 + random.nextInt(3);
                    List<ItemStack> cells = new ArrayList<>();
                    boolean near = n % 2 == 0, mirror = random.nextBoolean();
                    int ox = random.nextInt(3), oy = random.nextInt(3);
                    if (near) w = h = 3;
                    for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
                        ItemStack s = switch (random.nextInt(4)) { case 0 -> new ItemStack(Items.STONE, 1 + random.nextInt(5)); case 1 -> new ItemStack(Items.DIAMOND); case 2 -> new ItemStack(Items.COAL); default -> ItemStack.EMPTY; };
                        if (near && random.nextInt(60) != 0) {
                            int px = x - ox, py = y - oy;
                            if (mirror) px = pattern.width() - 1 - px;
                            Ingredient i = px >= 0 && py >= 0 && px < pattern.width() && py < pattern.height() ? pattern.ingredients().get(px + py * pattern.width()) : Ingredient.EMPTY;
                            s = i.isEmpty() ? ItemStack.EMPTY : i.getItems()[random.nextInt(i.getItems().length)].copy();
                        }
                        cells.add(s);
                    }
                    boolean m = pattern.matches(CraftingInput.of(w, h, cells));
                    if (m) yes++;
                    all.append(m ? 1 : 0);
                }
                return all.toString().hashCode() + " " + yes;
            });
        }
        p("assembled", () -> {
            StringBuilder b = new StringBuilder();
            for (ShapedRecipe r : recipes) {
                List<ItemStack> cells = new ArrayList<>();
                for (Ingredient i : r.pattern.ingredients()) cells.add(i.isEmpty() ? ItemStack.EMPTY : i.getItems()[0].copy());
                CraftingInput input = CraftingInput.of(r.getWidth(), r.getHeight(), cells);
                ItemStack made = r.assemble(input, registries);
                b.append(r.matches(input, null)).append(' ').append(shown(made)).append(' ').append(made == r.getResultItem(registries)).append(' ').append(r.getRemainingItems(input)).append("; ");
            }
            return b;
        });
        p("remains", () -> {
            List<ItemStack> cells = List.of(new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.STONE, 3), ItemStack.EMPTY, new ItemStack(Items.LAVA_BUCKET, 2));
            return recipes.get(0).getRemainingItems(CraftingInput.of(2, 2, cells)).stream().map(ShapedProbe::shown).toList();
        });
        p("book categories", () -> {
            StringBuilder b = new StringBuilder();
            for (CraftingBookCategory c : CraftingBookCategory.values()) b.append(c).append(' ').append(c.getSerializedName()).append(' ').append(CraftingBookCategory.CODEC.parse(JsonOps.INSTANCE, new com.google.gson.JsonPrimitive(c.getSerializedName())).result()).append(' ');
            return b;
        });
        p("incomplete", () -> {
            ShapedRecipe r = RecipeSerializer.SHAPED_RECIPE.codec().codec().parse(ops, JsonParser.parseString("{\"key\":{\"#\":{\"tag\":\"horizonprobe:nobody\"}},\"pattern\":[\"# #\"],\"result\":{\"id\":\"minecraft:stone\"}}")).result().get();
            return r.isIncomplete() + " " + shown(r.pattern);
        });
        for (int n = 0; n < 2; n++) {
            int k = n;
            p("shaped written " + n, () -> RecipeSerializer.SHAPED_RECIPE.codec().codec().encodeStart(ops, recipes.get(k)));
        }
        p("simple serializer", () -> {
            var s = new SimpleCraftingRecipeSerializer<>(category -> { throw new IllegalStateException("made " + category); });
            return s.codec().codec().parse(ops, JsonParser.parseString("{\"category\":\"equipment\"}"));
        });
        p("simple serializer without", () -> {
            var s = new SimpleCraftingRecipeSerializer<>(category -> { throw new IllegalStateException("made " + category); });
            return s.codec().codec().parse(ops, JsonParser.parseString("{}"));
        });
    }
}
