package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The stand-in for the game's ShapelessRecipe: things put anywhere in a crafting grid, and what they give (observed: probe/StationProbe). */
public class ShapelessRecipe implements CraftingRecipe {
    final String group;
    final CraftingBookCategory category;
    final ItemStack result;
    final NonNullList<Ingredient> ingredients;

    public ShapelessRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SHAPELESS_RECIPE;
    }

    @Override
    public String getGroup() {
        return group;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    /** The recipe's own, not a copy. */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    /** As many things as it takes, each of them another's: one ingredient for each. */
    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.ingredientCount() != ingredients.size()) return false;
        List<ItemStack> held = new ArrayList<>();
        for (ItemStack stack : input.items()) if (!stack.isEmpty()) held.add(stack);
        return held.size() == ingredients.size() && HorizonMatching.each(held, ingredients);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
    }

    /** The stand-in for the game's ShapelessRecipe.Serializer: a shapeless recipe's data file. */
    public static class Serializer implements RecipeSerializer<ShapelessRecipe> {
        private static final MapCodec<ShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter((ShapelessRecipe recipe) -> recipe.group),
                CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(recipe -> recipe.category),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(recipe -> recipe.result),
                Ingredient.CODEC_NONEMPTY.listOf().fieldOf("ingredients").flatXmap(Serializer::taken, DataResult::success).forGetter(recipe -> recipe.ingredients))
                .apply(i, ShapelessRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> STREAM_CODEC = new HorizonStreamCodecs.Opaque<>("ShapelessRecipe.Serializer.STREAM_CODEC");

        private static DataResult<NonNullList<Ingredient>> taken(List<Ingredient> list) {
            List<Ingredient> some = new ArrayList<>();
            for (Ingredient one : list) if (!one.isEmpty()) some.add(one);
            int most = ShapedRecipePattern.getMaxHeight() * ShapedRecipePattern.getMaxWidth();
            if (some.isEmpty()) return DataResult.error(() -> "No ingredients for shapeless recipe");
            if (some.size() > most) return DataResult.error(() -> "Too many ingredients for shapeless recipe. The maximum is: " + most);
            return DataResult.success(NonNullList.of(Ingredient.EMPTY, some.toArray(new Ingredient[0])));
        }

        public Serializer() {}

        @Override
        public MapCodec<ShapelessRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
