package net.minecraft.world.item.crafting;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.HorizonStacks;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.HorizonIngredientCodecs;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

/**
 * The stand-in for the game's Ingredient, as NeoForge has it: the items of its values (stacks, tags), or a custom
 * ingredient of NeoForge's (compound, difference, intersection, components) or a mod's. What it answers, how it is made
 * and how it is read and written are observed in a server (IngredientProbe). Not modelled: its stacking ids (the recipe
 * book's).
 */
public final class Ingredient implements Predicate<ItemStack> {
    public static final Ingredient EMPTY = new Ingredient(Stream.empty());
    public static final net.minecraft.network.codec.StreamCodec<Object, Ingredient> CONTENTS_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("Ingredient.CONTENTS_STREAM_CODEC");
    /** The map form, of one that isn't empty. */
    public static final MapCodec<Ingredient> MAP_CODEC_NONEMPTY = HorizonIngredientCodecs.map();
    private static final Codec<Ingredient> MAP_CODEC = MAP_CODEC_NONEMPTY.codec();
    public static final Codec<List<Ingredient>> LIST_CODEC = MAP_CODEC.listOf();
    public static final Codec<List<Ingredient>> LIST_CODEC_NONEMPTY = LIST_CODEC.validate(list -> list.isEmpty()
            ? com.mojang.serialization.DataResult.error(() -> "Item array cannot be empty, at least one item must be defined") : com.mojang.serialization.DataResult.success(list));
    /** The map form or a list of them, none the empty one. */
    public static final Codec<Ingredient> CODEC = HorizonIngredientCodecs.codec(true);
    public static final Codec<Ingredient> CODEC_NONEMPTY = HorizonIngredientCodecs.codec(false);

    private final Value[] values;
    private final ICustomIngredient customIngredient;
    private ItemStack[] itemStacks;

    private Ingredient(Stream<? extends Value> values) {
        this.values = values.toArray(Value[]::new);
        this.customIngredient = null;
    }

    public Ingredient(ICustomIngredient customIngredient) {
        this.values = new Value[0];
        this.customIngredient = customIngredient;
    }

    /** Observed: the values' stacks (or the custom one's), of those alike but for their count the first alone; the same array each time. */
    public ItemStack[] getItems() {
        if (itemStacks == null) {
            Stream<ItemStack> all = customIngredient != null ? customIngredient.getItems() : Arrays.stream(values).flatMap(value -> value.getItems().stream());
            itemStacks = HorizonStacks.distinct(all).toArray(ItemStack[]::new);
        }
        return itemStacks;
    }

    /** Observed: the custom one's answer; else an empty one takes an empty stack alone, another what has the item of one of its stacks. */
    @Override
    public boolean test(ItemStack stack) {
        if (stack == null) return false;
        if (customIngredient != null) return customIngredient.test(stack);
        if (isEmpty()) return stack.isEmpty();
        for (ItemStack item : getItems()) {
            if (item.is(stack.getItem())) return true;
        }
        return false;
    }

    public it.unimi.dsi.fastutil.ints.IntList getStackingIds() {
        throw new UnsupportedOperationException("the recipe book's stacking ids aren't modelled (horizon-port-neoforge)");
    }

    /** Observed: without a value, a custom one never. */
    public boolean isEmpty() {
        return customIngredient == null && values.length == 0;
    }

    /** Observed: no stack, or the barrier alone that stands for a tag with nothing in it, by its name. */
    public boolean hasNoItems() {
        ItemStack[] items = getItems();
        if (items.length == 0) return true;
        return items.length == 1 && items[0].is(HorizonStacks.barrier()) && items[0].getHoverName().getString().startsWith("Empty Tag: ");
    }

    /** Observed: the same custom one, or the same values in the same order. */
    @Override
    public boolean equals(Object other) {
        return other instanceof Ingredient ingredient && Objects.equals(customIngredient, ingredient.customIngredient) && Arrays.equals(values, ingredient.values);
    }

    @Override
    public int hashCode() {
        return customIngredient != null ? customIngredient.hashCode() : Arrays.hashCode(values);
    }

    /** Observed: its own array; a custom one has none and says so. */
    public Value[] getValues() {
        if (customIngredient != null) throw new IllegalStateException("Cannot retrieve values from custom ingredient!");
        return values;
    }

    /** Whether the item alone decides. */
    public boolean isSimple() {
        return customIngredient == null || customIngredient.isSimple();
    }

    public ICustomIngredient getCustomIngredient() {
        return customIngredient;
    }

    public boolean isCustom() {
        return customIngredient != null;
    }

    /** Observed: EMPTY itself without a value. */
    public static Ingredient fromValues(Stream<? extends Value> values) {
        Ingredient ingredient = new Ingredient(values);
        return ingredient.isEmpty() ? EMPTY : ingredient;
    }

    public static Ingredient of() {
        return EMPTY;
    }

    public static Ingredient of(ItemLike... items) {
        return of(Arrays.stream(items).map(ItemStack::new));
    }

    public static Ingredient of(ItemStack... stacks) {
        return of(Arrays.stream(stacks));
    }

    /** Observed: the stacks themselves, the empty ones left out. */
    public static Ingredient of(Stream<ItemStack> stacks) {
        return fromValues(stacks.filter(stack -> !stack.isEmpty()).map(ItemValue::new));
    }

    public static Ingredient of(TagKey<Item> tag) {
        return fromValues(Stream.of(new TagValue(tag)));
    }

    /** The stand-in for Ingredient.Value: some of an ingredient's stacks. */
    public interface Value {
        /** Observed: an item or a tag, one of them alone (NeoForgeExtraCodecs.xor). Writing a mod's own kind isn't modelled. */
        MapCodec<Value> MAP_CODEC = NeoForgeExtraCodecs.xor(ItemValue.MAP_CODEC, TagValue.MAP_CODEC)
                .xmap(either -> either.map(item -> item, tag -> tag), HorizonIngredientCodecs::kind);
        Codec<Value> CODEC = MAP_CODEC.codec();

        Collection<ItemStack> getItems();
    }

    /** The stand-in for Ingredient.ItemValue: a stack; equal by its item and count (observed), only its item written. */
    public record ItemValue(ItemStack item) implements Value {
        static final MapCodec<ItemValue> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(ItemStack.SIMPLE_ITEM_CODEC.fieldOf("item").forGetter(ItemValue::item)).apply(i, ItemValue::new));

        @Override
        public boolean equals(Object other) {
            return other instanceof ItemValue value && value.item.getItem().equals(item.getItem()) && value.item.getCount() == item.getCount();
        }

        /** Observed: 31 times the item's and the count. */
        @Override
        public int hashCode() {
            return 31 * item.getItem().hashCode() + item.getCount();
        }

        @Override
        public Collection<ItemStack> getItems() {
            return Collections.singleton(item);
        }
    }

    /** The stand-in for Ingredient.TagValue: the items a tag holds, one of each in its order; without any, the barrier named "Empty Tag: " and its id (observed). */
    public record TagValue(TagKey<Item> tag) implements Value {
        static final MapCodec<TagValue> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(TagKey.<Item>codec(Registries.ITEM).fieldOf("tag").forGetter(TagValue::tag)).apply(i, TagValue::new));

        @Override
        public boolean equals(Object other) {
            return other instanceof TagValue value && value.tag.location().equals(tag.location());
        }

        @Override
        public Collection<ItemStack> getItems() {
            List<ItemStack> items = new ArrayList<>();
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) items.add(new ItemStack(holder));
            if (items.isEmpty()) {
                ItemStack none = new ItemStack(HorizonStacks.barrier());
                none.set(DataComponents.CUSTOM_NAME, Component.literal("Empty Tag: " + tag.location()));
                items.add(none);
            }
            return items;
        }
    }
}
