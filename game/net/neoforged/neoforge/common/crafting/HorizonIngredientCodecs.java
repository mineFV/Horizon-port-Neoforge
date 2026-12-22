package net.neoforged.neoforge.common.crafting;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredientType;
import net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Not the game's: how ingredients are read and written, items' and fluids' alike, observed in a server (IngredientProbe:
 * what each reads, its errors and partial values, what it writes, its text). As a map: a custom one by its "type", or
 * the plain form (an item or a tag; a fluid or a tag), several values a compound; the empty one refused. As either a
 * list of such maps or one: none in the list the empty one, several a compound, which is written as the list.
 */
public final class HorizonIngredientCodecs {
    private HorizonIngredientCodecs() {}

    public static MapCodec<Ingredient> map() {
        return NeoForgeExtraCodecs.<IngredientType<?>, ICustomIngredient, Ingredient.Value>dispatchMapOrElse(NeoForgeRegistries.INGREDIENT_TYPES.byNameCodec(),
                        ICustomIngredient::getType, IngredientType::codec, Ingredient.Value.MAP_CODEC)
                .xmap(either -> either.map(ICustomIngredient::toVanilla, value -> Ingredient.fromValues(Stream.of(value))), HorizonIngredientCodecs::mapForm)
                .validate(ingredient -> ingredient.isEmpty() ? DataResult.error(() -> "Cannot serialize empty ingredient using the map codec") : DataResult.success(ingredient));
    }

    private static Either<ICustomIngredient, Ingredient.Value> mapForm(Ingredient ingredient) {
        if (ingredient.isCustom()) return Either.left(ingredient.getCustomIngredient());
        if (ingredient.getValues().length == 1) return Either.right(ingredient.getValues()[0]);
        return Either.left(new CompoundIngredient(each(ingredient)));
    }

    /** One ingredient for each value. */
    private static List<Ingredient> each(Ingredient ingredient) {
        return Arrays.stream(ingredient.getValues()).map(value -> Ingredient.fromValues(Stream.of(value))).toList();
    }

    public static Codec<Ingredient> codec(boolean allowEmpty) {
        Codec<List<Ingredient>> list = Codec.lazyInitialized(() -> allowEmpty ? Ingredient.LIST_CODEC : Ingredient.LIST_CODEC_NONEMPTY);
        return Codec.either(list, Ingredient.MAP_CODEC_NONEMPTY.codec())
                .xmap(either -> either.map(several -> CompoundIngredient.of(several.toArray(Ingredient[]::new)), one -> one), HorizonIngredientCodecs::form);
    }

    private static Either<List<Ingredient>, Ingredient> form(Ingredient ingredient) {
        if (ingredient.getCustomIngredient() instanceof CompoundIngredient compound) return Either.left(compound.children());
        if (ingredient.isCustom() || ingredient.getValues().length == 1) return Either.right(ingredient);
        return Either.left(each(ingredient));
    }

    /** An item's value or a tag's, to write it. */
    public static Either<Ingredient.ItemValue, Ingredient.TagValue> kind(Ingredient.Value value) {
        if (value instanceof Ingredient.ItemValue item) return Either.left(item);
        if (value instanceof Ingredient.TagValue tag) return Either.right(tag);
        throw new UnsupportedOperationException("writing an ingredient's value of a mod's own kind isn't modelled: " + value + " (horizon-port-neoforge)");
    }

    public static MapCodec<FluidIngredient> fluidMap() {
        // Made at its first use: these two are kinds of FluidIngredient's, whose own codecs need this one.
        MapCodec<FluidIngredient> plain = MapCodec.recursive("FluidIngredient.SINGLE_OR_TAG_CODEC", self -> NeoForgeExtraCodecs.xor(SingleFluidIngredient.CODEC, TagFluidIngredient.CODEC)
                .xmap(either -> either.map(single -> single, tag -> tag), HorizonIngredientCodecs::fluidKind));
        return NeoForgeExtraCodecs.<FluidIngredientType<?>, FluidIngredient, FluidIngredient>dispatchMapOrElse(NeoForgeRegistries.FLUID_INGREDIENT_TYPES.byNameCodec(),
                        FluidIngredient::getType, FluidIngredientType::codec, plain)
                .xmap(either -> either.map(custom -> custom, known -> known),
                        ingredient -> ingredient instanceof SingleFluidIngredient || ingredient instanceof TagFluidIngredient ? Either.right(ingredient) : Either.left(ingredient))
                .validate(ingredient -> ingredient.isEmpty() ? DataResult.error(() -> "Cannot serialize empty fluid ingredient using the map codec") : DataResult.success(ingredient));
    }

    private static Either<SingleFluidIngredient, TagFluidIngredient> fluidKind(FluidIngredient ingredient) {
        return ingredient instanceof SingleFluidIngredient single ? Either.left(single) : Either.right((TagFluidIngredient) ingredient);
    }

    public static Codec<FluidIngredient> fluidCodec(boolean allowEmpty) {
        Codec<List<FluidIngredient>> list = Codec.lazyInitialized(() -> allowEmpty ? FluidIngredient.LIST_CODEC : FluidIngredient.LIST_CODEC_NON_EMPTY);
        return Codec.either(list, FluidIngredient.MAP_CODEC_NONEMPTY.codec())
                .xmap(either -> either.map(CompoundFluidIngredient::of, one -> one), ingredient -> {
                    if (ingredient instanceof CompoundFluidIngredient compound) return Either.left(compound.children());
                    return ingredient.isEmpty() ? Either.left(List.of()) : Either.right(ingredient);
                });
    }
}
