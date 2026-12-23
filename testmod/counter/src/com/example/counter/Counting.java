package com.example.counter;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** A recipe of the mod's own type: an item that counts for some seconds. Its files are in the data packs. */
public record Counting(Ingredient input, int seconds) implements Recipe<SingleRecipeInput> {
    public static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Counter.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Counter.MODID);
    public static final DeferredHolder<RecipeType<?>, RecipeType<Counting>> TYPE =
            TYPES.register("counting", () -> RecipeType.simple(ResourceLocation.fromNamespaceAndPath(Counter.MODID, "counting")));
    public static final DeferredHolder<RecipeSerializer<?>, Serializer> SERIALIZER = SERIALIZERS.register("counting", Serializer::new);
    /** A crafting kind of the mod's own (KitRecipe). */
    public static final DeferredHolder<RecipeSerializer<?>, KitRecipe.Serializer> KIT = SERIALIZERS.register("kit", KitRecipe.Serializer::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return this.input.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE.get();
    }

    /** Reads {"input": an ingredient, "seconds": 1 or more}. */
    public static final class Serializer implements RecipeSerializer<Counting> {
        private static final MapCodec<Counting> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Ingredient.CODEC_NONEMPTY.fieldOf("input").forGetter(Counting::input),
                Codec.intRange(1, 1000).fieldOf("seconds").forGetter(Counting::seconds)).apply(i, Counting::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, Counting> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Counting::input, ByteBufCodecs.VAR_INT, Counting::seconds, Counting::new);

        @Override
        public MapCodec<Counting> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, Counting> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
