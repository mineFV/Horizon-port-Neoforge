package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * The stand-in for the game's RecipeSerializer: how recipes of a kind are read and sent. Of the game's own, a crafting table's two are here
 * (shaped and shapeless: a mod's own kinds are made of them) and smelting's (its recipes are the ones a mod's machine takes over).
 */
public interface RecipeSerializer<T extends Recipe<?>> {
    RecipeSerializer<ShapedRecipe> SHAPED_RECIPE = new ShapedRecipe.Serializer();
    RecipeSerializer<ShapelessRecipe> SHAPELESS_RECIPE = new ShapelessRecipe.Serializer();
    RecipeSerializer<SmeltingRecipe> SMELTING_RECIPE = new SimpleCookingSerializer<>(SmeltingRecipe::new, 200);

    MapCodec<T> codec();

    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();
}
