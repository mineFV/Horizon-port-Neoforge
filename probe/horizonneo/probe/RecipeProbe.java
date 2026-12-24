package horizonneo.probe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Recipes: what the game's Recipe answers by default, a holder's equality, a cooking recipe and its file, and a server's
 * recipe manager on the probe's own type, whose files (probe/server/data/horizonprobe/recipe/) are good, wrong, or left
 * out by their conditions: which are kept, in what order, what matches first. As GameProbe observes the rest; in a server
 * only. The stand-ins are given the same files as the bridge gives them Horizon's (given()).
 */
final class RecipeProbe {
    private RecipeProbe() {}

    /** The probe's recipes whose files the stand-ins are given: those of a type read by them, whose conditions hold. */
    static final String[] GRIND = {"grind/coal", "grind/coal_again", "grind/compound", "grind/condition_holds", "grind/no_count", "grind/no_input", "grind/none", "grind/refused", "grind/unknown_item",
        "grind/woods", "order/a", "order/bb", "order/ccc", "order/d", "order/ee", "order/fff", "order/g", "order/hh"};
    static final String[] SMELT = {"smelt/dirt", "smelt/empty", "smelt/none", "smelt/woods"};
    /** The game's own recipe files and the probe's, those left out too: 1290 and 30. */
    static final int FILES = 1290 + 30;

    static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, "horizonprobe");
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, "horizonprobe");
    static final DeferredHolder<RecipeType<?>, RecipeType<Grind>> GRIND_TYPE = TYPES.register("grind", () -> new RecipeType<Grind>() {
        @Override
        public String toString() {
            return "horizonprobe:grind";
        }
    });
    static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<Grind>> GRIND_SERIALIZER = SERIALIZERS.register("grind", () -> new Serializer(Grind.CODEC));

    record Serializer(MapCodec<Grind> codec) implements RecipeSerializer<Grind> {
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Grind> streamCodec() {
            return null;
        }
    }

    /** A recipe of the probe's own: some of an item, a fluid or none, what it gives, how long it takes (never less than none: refused as made). */
    record Grind(SizedIngredient input, Optional<SizedFluidIngredient> fluid, ItemStack output, int ticks) implements Recipe<SingleRecipeInput> {
        static final MapCodec<Grind> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(SizedIngredient.FLAT_CODEC.fieldOf("input").forGetter(Grind::input),
                SizedFluidIngredient.FLAT_CODEC.optionalFieldOf("fluid").forGetter(Grind::fluid), ItemStack.CODEC.fieldOf("output").forGetter(Grind::output),
                Codec.INT.optionalFieldOf("ticks", 200).forGetter(Grind::ticks)).apply(i, Grind::new));

        Grind {
            if (ticks < 0) throw new IllegalArgumentException("Ticks can't be less than none.");
        }

        @Override
        public boolean matches(SingleRecipeInput in, Level level) {
            return input.test(in.item());
        }

        @Override
        public ItemStack assemble(SingleRecipeInput in, HolderLookup.Provider registries) {
            return output.copy();
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return true;
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return output;
        }

        @Override
        public NonNullList<Ingredient> getIngredients() {
            return NonNullList.of(Ingredient.EMPTY, input.ingredient());
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return GRIND_SERIALIZER.get();
        }

        @Override
        public RecipeType<?> getType() {
            return GRIND_TYPE.get();
        }

        String shown() {
            return input.count() + "x" + IngredientProbe.stacks(Stream.of(input.getItems())) + (fluid.isEmpty() ? "" : " and " + fluid.get().amount() + " " + IngredientProbe.fluidStacks(fluid.get().getFluids()))
                    + " gives " + output + " in " + ticks + (isIncomplete() ? " incomplete" : "");
        }
    }

    /** The least of a recipe: these ingredients, the rest by default (as a RecipeInput of any length, not a crafting one). */
    record Plain(List<Ingredient> of) implements Recipe<CraftingInput> {
        @Override
        public boolean matches(CraftingInput in, Level level) {
            return false;
        }

        @Override
        public ItemStack assemble(CraftingInput in, HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return false;
        }

        @Override
        public ItemStack getResultItem(HolderLookup.Provider registries) {
            return ItemStack.EMPTY;
        }

        @Override
        public NonNullList<Ingredient> getIngredients() {
            return of == null ? Recipe.super.getIngredients() : NonNullList.copyOf(of);
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return null;
        }

        @Override
        public RecipeType<?> getType() {
            return null;
        }
    }

    /** A crafting recipe worked out in code, as a mod's extends the game's class. */
    static final class Custom extends CustomRecipe {
        Custom(CraftingBookCategory category) {
            super(category);
        }

        @Override
        public boolean matches(CraftingInput in, Level level) {
            return in.size() == 1;
        }

        @Override
        public ItemStack assemble(CraftingInput in, HolderLookup.Provider registries) {
            return in.getItem(0).copy();
        }

        @Override
        public boolean canCraftInDimensions(int width, int height) {
            return width * height >= 1;
        }

        @Override
        public RecipeSerializer<?> getSerializer() {
            return null;
        }
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static ItemStack stack(net.minecraft.world.level.ItemLike item, int n) {
        return new ItemStack(item, n);
    }

    static net.minecraft.world.item.Item item(String id) {
        return IngredientProbe.item(id);
    }

    private static String file(String name) {
        try (InputStream in = RecipeProbe.class.getResourceAsStream("/data/horizonprobe/recipe/" + name + ".json")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** A smelting file of 1.21.1's as Minecraft 26.3 writes it: {"item": id} as "id", {"tag": id} as "#id". */
    private static String later(String file) {
        return file.replaceAll("\\{\"item\":(\"[^\"]*\")\\}", "$1").replaceAll("\\{\"tag\":\"([^\"]*)\"\\}", "\"#$1\"");
    }

    /** The stand-ins' recipes, as the bridge gives them Horizon's: each type's ids and files. The game reads its own. */
    private static void given() {
        try {
            Class<?> recipes = Class.forName("net.minecraft.world.item.crafting.HorizonRecipes");
            java.lang.reflect.Method given = recipes.getMethod("given", String.class, String.class);
            // The game's own that take what the probe asks of: charcoal's by the one of its tag's items asked for.
            StringBuilder grind = new StringBuilder(), smelting = new StringBuilder();
            String[][] own = {{"stone", "blocks", "0.1", "cobblestone"}, {"smooth_stone", "blocks", "0.1", "stone"}, {"charcoal", "misc", "0.15", "oak_log"}};
            for (String[] r : own) {
                smelting.append("minecraft:").append(r[0]).append("\n{\"type\":\"minecraft:smelting\",\"category\":\"").append(r[1]).append("\",\"cookingtime\":200,\"experience\":").append(r[2])
                        .append(",\"ingredient\":\"minecraft:").append(r[3]).append("\",\"result\":\"minecraft:").append(r[0]).append("\"}\n");
            }
            for (String name : GRIND) grind.append("horizonprobe:").append(name).append('\n').append(file(name)).append('\n');
            // Smelting's as Minecraft 26.3's files have them, the form Horizon's data gives: an item's id, "#" and a tag's.
            for (String name : SMELT) smelting.append("horizonprobe:").append(name).append('\n').append(later(file(name))).append('\n');
            given.invoke(null, "horizonprobe:grind", grind.toString());
            given.invoke(null, "minecraft:smelting", smelting.toString());
            StringBuilder crafting = new StringBuilder();
            for (String name : StationProbe.CRAFTS) crafting.append("horizonprobe:").append(name).append('\n').append(later(file(name))).append('\n');
            given.invoke(null, "minecraft:crafting", crafting.toString());
            recipes.getMethod("files", int.class).invoke(null, FILES);
        } catch (ClassNotFoundException e) {
            // The game's own.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static RecipeManager manager() {
        try {
            RecipeManager made = (RecipeManager) Class.forName("net.minecraft.world.item.crafting.RecipeManager").getMethod("horizonMade").invoke(null);
            RecipeManager.class.getMethod("horizonFilled").invoke(made);
            return made;
        } catch (NoSuchMethodException e) {
            return GameProbe.LEVEL.getRecipeManager();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static String shown(Recipe<?> r) {
        if (r instanceof Grind g) return g.shown();
        return r instanceof SmeltingRecipe s ? cooking(s) : r.getClass().getSimpleName();
    }

    static String cooking(SmeltingRecipe s) {
        return s.getGroup() + "|" + s.category() + "|" + s.getExperience() + "|" + s.getCookingTime() + "|" + IngredientProbe.stacks(Stream.of(s.getIngredients().get(0).getItems())) + "|" + s.getResultItem(null)
                + "|" + s.isIncomplete() + s.isSpecial() + s.showNotification() + s.canCraftInDimensions(0, 0) + "|" + s.getToastSymbol() + "|" + s.getType() + "|" + BuiltInRegistries.RECIPE_SERIALIZER.getKey(s.getSerializer())
                + "|" + s.getIngredients().getClass().getSimpleName() + s.getIngredients().size() + (s.getIngredients() == s.getIngredients()) + (s.getIngredients().get(0) == s.getIngredients().get(0)) + (s.getResultItem(null) == s.getResultItem(null));
    }

    static void run() {
        given();
        defaults();
        smelting();
        manager(manager());
    }

    private static void defaults() {
        Map<String, List<Ingredient>> lists = new LinkedHashMap<>();
        Ingredient dirt = Ingredient.of(item("dirt")), none = Ingredient.of(IngredientProbe.NONE);
        lists.put("by default", null);
        lists.put("none", List.of());
        lists.put("one", List.of(dirt));
        lists.put("one empty", List.of(Ingredient.EMPTY));
        lists.put("one and an empty", List.of(dirt, Ingredient.EMPTY));
        lists.put("one of nothing", List.of(dirt, none));
        lists.put("two", List.of(dirt, Ingredient.of(IngredientProbe.WOODS)));
        lists.forEach((name, list) -> {
            Plain r = new Plain(list);
            p("recipe " + name, () -> r.isIncomplete() + " " + r.getIngredients().size() + " " + r.isSpecial() + r.showNotification() + " " + r.getGroup() + "| " + r.getToastSymbol() + " " + (r.getToastSymbol() == r.getToastSymbol())
                    + " " + (r.getIngredients() == r.getIngredients()));
        });
        Plain r = new Plain(null);
        List<List<ItemStack>> grids = List.of(List.of(), List.of(stack(Items.LAVA_BUCKET, 1)), List.of(stack(Items.LAVA_BUCKET, 3), stack(Items.COAL, 2), ItemStack.EMPTY, stack(Items.BUCKET, 1)));
        for (int i = 0; i < grids.size(); i++) {
            List<ItemStack> grid = grids.get(i);
            p("recipe leaves " + i, () -> {
                NonNullList<ItemStack> left = r.getRemainingItems(CraftingInput.of(grid.size(), 1, grid));
                return left + " " + left.getClass().getSimpleName() + (left == r.getRemainingItems(CraftingInput.of(grid.size(), 1, grid)));
            });
        }
        p("recipe leaves of one stack", () -> new Grind(SizedIngredient.of(item("dirt"), 1), Optional.empty(), stack(Items.COAL, 1), 1).getRemainingItems(new SingleRecipeInput(stack(Items.LAVA_BUCKET, 2))));
        Custom custom = new Custom(CraftingBookCategory.REDSTONE);
        p("recipe custom", () -> custom.isSpecial() + " " + (custom.getResultItem(null) == ItemStack.EMPTY) + " " + custom.category() + " " + (custom.getType() == RecipeType.CRAFTING) + " " + custom.isIncomplete()
                + " " + custom.getIngredients() + " " + custom.showNotification() + " " + new Custom(null).category() + " " + ((CraftingRecipe) custom).category());
        ResourceLocation id = ResourceLocation.parse("a:b");
        p("recipe type of a mod's", () -> {
            RecipeType<Plain> made = RecipeType.simple(id);
            return made + " " + made.getClass().getName() + " " + (made == RecipeType.<Plain>simple(id)) + made.equals(RecipeType.<Plain>simple(id)) + " " + LightProbe.t(() -> RecipeType.simple(null)) + " " + RecipeType.CRAFTING.getClass().getName();
        });
        RecipeHolder<Plain> holder = new RecipeHolder<>(id, r);
        p("recipe holder", () -> holder + " " + (holder.id() == id) + (holder.value() == r) + " " + holder.equals(new RecipeHolder<>(ResourceLocation.parse("a:b"), null)) + holder.equals(new RecipeHolder<>(ResourceLocation.parse("a:c"), r))
                + holder.equals(null) + holder.equals("a:b") + holder.equals(holder) + " " + (holder.hashCode() == id.hashCode()));
        RecipeHolder<Plain> nothing = new RecipeHolder<>(null, null);
        p("recipe holder of nothing", () -> nothing.equals(nothing) + " " + nothing.id() + nothing.value());
        p("recipe holder of nothing equals", () -> nothing.equals(holder));
        p("recipe holder of nothing hash", () -> nothing.hashCode());
        p("recipe holder of nothing text", () -> nothing.toString());
        p("recipe holder equals nothing", () -> holder.equals(nothing));
        p("recipe categories", () -> {
            StringBuilder b = new StringBuilder();
            for (CookingBookCategory c : CookingBookCategory.values()) b.append(c).append(' ').append(c.getSerializedName()).append(' ').append(CookingBookCategory.CODEC.byName(c.getSerializedName()) == c).append(' ');
            return b + " " + CookingBookCategory.CODEC.byName("nope");
        });
    }

    private static void smelting() {
        List<Supplier<Ingredient>> inputs = List.of(() -> Ingredient.of(Items.COBBLESTONE), () -> Ingredient.EMPTY, () -> Ingredient.of(ItemStack.EMPTY), () -> Ingredient.of(IngredientProbe.NONE), () -> Ingredient.of(IngredientProbe.WOODS));
        for (int i = 0; i < inputs.size(); i++) {
            Supplier<Ingredient> input = inputs.get(i);
            p("smelting made " + i, () -> cooking(new SmeltingRecipe("g", CookingBookCategory.FOOD, input.get(), stack(Items.STONE, 2), 0.25F, 7)));
            p("smelting made takes " + i, () -> {
                SmeltingRecipe s = new SmeltingRecipe("", CookingBookCategory.MISC, input.get(), stack(Items.STONE, 2), 0, 200);
                StringBuilder b = new StringBuilder();
                for (ItemStack in : new ItemStack[] {stack(Items.COBBLESTONE, 1), stack(Items.COBBLESTONE, 64), stack(item("oak_log"), 1), stack(item("dirt"), 1), stack(item("barrier"), 1), ItemStack.EMPTY}) {
                    b.append(s.matches(new SingleRecipeInput(in), null)).append(' ');
                }
                ItemStack made = s.assemble(new SingleRecipeInput(ItemStack.EMPTY), null);
                return b + " " + made + " " + (made == s.getResultItem(null)) + (made == s.assemble(null, null));
            });
        }
        p("smelting result empty", () -> cooking(new SmeltingRecipe(null, null, Ingredient.of(item("dirt")), ItemStack.EMPTY, 0, 0)));
        String[] files = {"{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\"}}",
            "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\",\"count\":3},\"group\":\"g\",\"category\":\"blocks\",\"experience\":1,\"cookingtime\":100}",
            "{\"ingredient\":[{\"item\":\"minecraft:dirt\"},{\"tag\":\"horizonprobe:woods\"}],\"result\":{\"id\":\"minecraft:coal\"},\"category\":\"nope\",\"experience\":\"x\",\"cookingtime\":\"y\"}",
            "{\"ingredient\":[],\"result\":{\"id\":\"minecraft:coal\"}}", "{\"ingredient\":{\"item\":\"minecraft:dirt\"}}", "{\"result\":{\"id\":\"minecraft:coal\"}}", "{}", "[]",
            "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":\"minecraft:coal\"}", "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"item\":\"minecraft:coal\"}}",
            "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\",\"count\":100}}", "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:air\"}}",
            "{\"ingredient\":{\"item\":\"nope:x\"},\"result\":{\"id\":\"minecraft:coal\"}}", "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\"},\"group\":3}",
            "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\"},\"experience\":0.7,\"cookingtime\":-4}",
            "{\"ingredient\":{\"item\":\"minecraft:dirt\"},\"result\":{\"id\":\"minecraft:coal\"},\"cookingtime\":1.9}", "{\"ingredient\":\"minecraft:dirt\",\"result\":{\"id\":\"minecraft:coal\"}}"};
        Codec<SmeltingRecipe> codec = RecipeSerializer.SMELTING_RECIPE.codec().codec();
        for (String file : files) {
            p("smelting file " + file, () -> {
                com.mojang.serialization.DataResult<SmeltingRecipe> read = codec.parse(RegistryCodecProbe.json(), JsonParser.parseString(file));
                if (read.result().isEmpty()) return IngredientProbe.shown(read.map(RecipeProbe::cooking));
                com.mojang.serialization.DataResult<JsonElement> back = codec.encodeStart(RegistryCodecProbe.json(), read.result().get());
                return cooking(read.result().get()) + " " + read.lifecycle() + " back " + IngredientProbe.shown(back);
            });
        }
        p("smelting serializer", () -> BuiltInRegistries.RECIPE_SERIALIZER.getKey(RecipeSerializer.SMELTING_RECIPE) + " " + (BuiltInRegistries.RECIPE_SERIALIZER.get(ResourceLocation.parse("smelting")) == RecipeSerializer.SMELTING_RECIPE)
                + " " + BuiltInRegistries.RECIPE_SERIALIZER.getKey(GRIND_SERIALIZER.get()) + " " + (BuiltInRegistries.RECIPE_SERIALIZER.get(ResourceLocation.parse("horizonprobe:grind")) == GRIND_SERIALIZER.get())
                + " " + BuiltInRegistries.RECIPE_SERIALIZER.get(ResourceLocation.parse("horizonprobe:none")) + " " + BuiltInRegistries.RECIPE_TYPE.getKey(GRIND_TYPE.get()) + " " + BuiltInRegistries.RECIPE_TYPE.getKey(RecipeType.SMELTING));
    }

    private static <T extends Recipe<?>> String id(Optional<RecipeHolder<T>> found) {
        return found.map(h -> h.id().toString()).orElse("none");
    }

    private static void manager(RecipeManager m) {
        p("recipes of the probe's type", () -> {
            List<RecipeHolder<Grind>> all = m.getAllRecipesFor(GRIND_TYPE.get());
            List<String> ids = new ArrayList<>();
            for (RecipeHolder<Grind> h : all) ids.add(h.id().toString());
            return ids + " " + all.getClass().getName() + " " + (all == m.getAllRecipesFor(GRIND_TYPE.get())) + (all.get(0) == m.getAllRecipesFor(GRIND_TYPE.get()).get(0));
        });
        p("recipes of the probe's type changed", () -> m.getAllRecipesFor(GRIND_TYPE.get()).remove(0));
        for (String name : GRIND) {
            p("recipe read " + name, () -> {
                for (RecipeHolder<Grind> h : m.getAllRecipesFor(GRIND_TYPE.get())) {
                    if (h.id().getPath().equals(name)) return shown(h.value()) + " " + (m.byKey(h.id()).get() == h) + " " + h.value().getSerializer().getClass().getSimpleName();
                }
                return "not kept";
            });
        }
        p("recipes smelted", () -> {
            List<String> ids = new ArrayList<>();
            for (RecipeHolder<SmeltingRecipe> h : m.getAllRecipesFor(RecipeType.SMELTING)) {
                if (h.id().getNamespace().equals("horizonprobe") || h.id().getPath().equals("stone")) ids.add(h.id() + " " + shown(h.value()));
            }
            return ids;
        });
        p("recipes of a type with none", () -> {
            RecipeType<Grind> other = new RecipeType<>() {};
            return m.getAllRecipesFor(other) + " " + m.getAllRecipesFor(null) + " " + id(m.getRecipeFor(other, new SingleRecipeInput(stack(Items.COAL, 1)), null)) + " " + m.byKey(null);
        });
        ItemStack[] inputs = {stack(Items.COAL, 1), stack(Items.COAL, 2), stack(Items.COAL, 64), stack(item("dirt"), 1), stack(item("dirt"), 5), stack(Items.STONE, 1), stack(Items.STONE, 2), stack(Items.STONE, 9),
            stack(item("oak_log"), 1), stack(item("oak_planks"), 1), stack(Items.DIAMOND, 1), stack(Items.DIAMOND, 3), stack(item("barrier"), 1), stack(Items.LAVA_BUCKET, 1), ItemStack.EMPTY};
        for (ItemStack in : inputs) {
            p("recipe for " + in, () -> id(m.getRecipeFor(GRIND_TYPE.get(), new SingleRecipeInput(in), null)) + " " + id(m.getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(in), GameProbe.LEVEL)));
        }
        p("recipe for the same", () -> {
            SingleRecipeInput in = new SingleRecipeInput(stack(item("dirt"), 1));
            return (m.getRecipeFor(GRIND_TYPE.get(), in, null).get() == m.getRecipeFor(GRIND_TYPE.get(), in, null).get()) + " " + (m.byKey(m.getRecipeFor(GRIND_TYPE.get(), in, null).get().id()).get() == m.getRecipeFor(GRIND_TYPE.get(), in, null).get());
        });
    }
}
