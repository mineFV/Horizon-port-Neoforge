package net.minecraft.world.item.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;

/** The stand-in for the game's SimpleCraftingRecipeSerializer: a crafting recipe worked out in code, its file its category alone (observed: probe/CraftingProbe.java). */
public class SimpleCraftingRecipeSerializer<T extends CraftingRecipe> implements RecipeSerializer<T> {
    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec = new HorizonStreamCodecs.Opaque<>("SimpleCraftingRecipeSerializer.streamCodec");

    public SimpleCraftingRecipeSerializer(Factory<T> constructor) {
        this.codec = RecordCodecBuilder.mapCodec(i -> i.group(CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter((T recipe) -> recipe.category())).apply(i, constructor::create));
    }

    @Override
    public MapCodec<T> codec() {
        return codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }

    @FunctionalInterface
    public interface Factory<T extends CraftingRecipe> {
        T create(CraftingBookCategory category);
    }
}
