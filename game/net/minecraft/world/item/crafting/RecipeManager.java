package net.minecraft.world.item.crafting;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * The stand-in for the game's RecipeManager: the one the bridge's server has (MinecraftServer.getRecipeManager), another
 * each time the data is read again. It holds the recipes in force in Horizon's data, read when a type's are first asked
 * (HorizonRecipes): a mod's own types', the game's smelting and the crafting table's, of which those worked out in code are asked of Horizon
 * (HorizonGridRecipe); the game's other types refuse, but for an empty input.
 * What it answers and in what order is observed in a server (RecipeProbe, CraftingProbe).
 */
public class RecipeManager extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
    private final Map<RecipeType<?>, List<RecipeHolder<?>>> byType = new HashMap<>();

    /** The bridge's (horizonMade). */
    private RecipeManager() {}

    /** The game's own, reading a server's recipes for itself: refused. */
    public RecipeManager(HolderLookup.Provider registries) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.RecipeManager.<init>");
    }

    private boolean filled;

    /** Not the game's: a recipe manager for Horizon's server, without recipes until its data is read into it (horizonFilled). */
    public static RecipeManager horizonMade() {
        return new RecipeManager();
    }

    /** The data is read: its recipes are those given (HorizonRecipes). Not the game's API. */
    public synchronized void horizonFilled() {
        filled = true;
    }

    /** A type's recipes, for what is said of them (HorizonRecipes.lacks). Not the game's API. */
    List<RecipeHolder<?>> horizonRecipes(RecipeType<?> type) {
        return of(type);
    }

    /** A type's recipes, in their order, read the first time. */
    private synchronized List<RecipeHolder<?>> of(RecipeType<?> type) {
        if (!filled) return List.of();
        List<RecipeHolder<?>> recipes = byType.get(type);
        if (recipes == null) {
            recipes = HorizonRecipes.read(type);
            byType.put(type, recipes);
        }
        return recipes;
    }

    /** Observed: the first that matches, in their order; none for an empty input, whatever the type and the level (null ones too). */
    @SuppressWarnings("unchecked")
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> type, I input, Level level) {
        if (input.isEmpty()) return Optional.empty();
        for (RecipeHolder<?> recipe : of(type)) {
            RecipeHolder<T> holder = (RecipeHolder<T>) recipe;
            if (holder.value().matches(input, level)) return Optional.of(holder);
        }
        if (type == (RecipeType<?>) RecipeType.CRAFTING) return Optional.ofNullable((RecipeHolder<T>) (RecipeHolder<?>) HorizonGridRecipe.find((CraftingInput) input));
        return Optional.empty();
    }

    /** What finds a type's recipes and looks at the last one it found first. */
    public interface CachedCheck<I extends RecipeInput, T extends Recipe<I>> {
        Optional<RecipeHolder<T>> getRecipeFor(I input, Level level);
    }

    /** Observed (StorageProbe): the last one found is looked at first, by its id among the level's recipes, once one was. */
    public static <I extends RecipeInput, T extends Recipe<I>> CachedCheck<I, T> createCheck(RecipeType<T> type) {
        return new HorizonCheck<>(type);
    }

    /** Observed: that one as long as it matches, before any other. */
    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(RecipeType<T> type, I input, Level level, RecipeHolder<T> lastRecipe) {
        if (input.isEmpty()) return Optional.empty();
        return lastRecipe != null && lastRecipe.value().matches(input, level) ? Optional.of(lastRecipe) : getRecipeFor(type, input, level);
    }

    /** Observed: what the recipe that matches leaves in each cell; without one, what is there. */
    public <I extends RecipeInput, T extends Recipe<I>> net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> getRemainingItemsFor(RecipeType<T> type, I input, Level level) {
        Optional<RecipeHolder<T>> found = getRecipeFor(type, input, level);
        if (found.isPresent()) return found.get().value().getRemainingItems(input);
        net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> there = net.minecraft.core.NonNullList.withSize(input.size(), net.minecraft.world.item.ItemStack.EMPTY);
        for (int i = 0; i < there.size(); i++) there.set(i, input.getItem(i));
        return there;
    }

    /** Observed: a new immutable list each time, of the same holders; none for null and for a type with none. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> getAllRecipesFor(RecipeType<T> type) {
        return (List) List.of(of(type).toArray());
    }

    /**
     * Observed: a recipe by its id, the holder the lists give; none for null and an id there isn't. Looked for in the
     * types read here (HorizonRecipes.types); whether another type has one of that id isn't known, and refused.
     */
    public Optional<RecipeHolder<?>> byKey(ResourceLocation id) {
        if (id == null) return Optional.empty();
        for (RecipeType<?> type : HorizonRecipes.types()) {
            for (RecipeHolder<?> recipe : of(type)) if (recipe.id().equals(id)) return Optional.of(recipe);
        }
        if (!filled) return Optional.empty();
        throw new UnsupportedOperationException("whether the game has a recipe " + id + " isn't known: its own types' recipes aren't modelled (horizon-port-neoforge)");
    }
}
