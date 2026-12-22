package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

/** The stand-in for NeoForge's SizedIngredient: an ingredient and how many of it. Observed (IngredientProbe). */
public final class SizedIngredient {
    /** The ingredient's own map with a "count", always written, 1 where there is none. */
    public static final Codec<SizedIngredient> FLAT_CODEC = RecordCodecBuilder.create(i -> i.group(
            Ingredient.MAP_CODEC_NONEMPTY.forGetter(SizedIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(SizedIngredient::count)).apply(i, SizedIngredient::new));
    /** The ingredient under "ingredient", beside the "count". */
    public static final Codec<SizedIngredient> NESTED_CODEC = RecordCodecBuilder.create(i -> i.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SizedIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(SizedIngredient::count)).apply(i, SizedIngredient::new));
    public static final StreamCodec<Object, SizedIngredient> STREAM_CODEC = new HorizonStreamCodecs.Opaque<>("SizedIngredient.STREAM_CODEC");

    private final Ingredient ingredient;
    private final int count;
    private ItemStack[] cachedStacks;

    public SizedIngredient(Ingredient ingredient, int count) {
        if (count <= 0) throw new IllegalArgumentException("Size must be positive");
        this.ingredient = ingredient;
        this.count = count;
    }

    public static SizedIngredient of(ItemLike item, int count) {
        return new SizedIngredient(Ingredient.of(item), count);
    }

    public static SizedIngredient of(TagKey<Item> tag, int count) {
        return new SizedIngredient(Ingredient.of(tag), count);
    }

    public Ingredient ingredient() {
        return ingredient;
    }

    public int count() {
        return count;
    }

    public boolean test(ItemStack stack) {
        return ingredient.test(stack) && stack.getCount() >= count;
    }

    /** Observed: the ingredient's stacks, each of the count; the same array each time. */
    public ItemStack[] getItems() {
        if (cachedStacks == null) cachedStacks = Stream.of(ingredient.getItems()).map(stack -> stack.copyWithCount(count)).toArray(ItemStack[]::new);
        return cachedStacks;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof SizedIngredient other && count == other.count && Objects.equals(ingredient, other.ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredient, count);
    }

    @Override
    public String toString() {
        return count + "x " + ingredient;
    }
}
