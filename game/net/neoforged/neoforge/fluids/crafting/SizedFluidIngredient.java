package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;

/** The stand-in for NeoForge's SizedFluidIngredient: a fluid ingredient and how much of it. Observed (IngredientProbe). */
public final class SizedFluidIngredient {
    /** The ingredient's own map with an "amount", always written, a bucket where there is none. */
    public static final Codec<SizedFluidIngredient> FLAT_CODEC = RecordCodecBuilder.create(i -> i.group(
            FluidIngredient.MAP_CODEC_NONEMPTY.forGetter(SizedFluidIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "amount", FluidType.BUCKET_VOLUME).forGetter(SizedFluidIngredient::amount)).apply(i, SizedFluidIngredient::new));
    /** The ingredient under "ingredient", beside the "amount". */
    public static final Codec<SizedFluidIngredient> NESTED_CODEC = RecordCodecBuilder.create(i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("ingredient").forGetter(SizedFluidIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "amount", FluidType.BUCKET_VOLUME).forGetter(SizedFluidIngredient::amount)).apply(i, SizedFluidIngredient::new));
    public static final StreamCodec<Object, SizedFluidIngredient> STREAM_CODEC = new HorizonStreamCodecs.Opaque<>("SizedFluidIngredient.STREAM_CODEC");

    private final FluidIngredient ingredient;
    private final int amount;
    private FluidStack[] cachedStacks;

    public SizedFluidIngredient(FluidIngredient ingredient, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Size must be positive");
        this.ingredient = ingredient;
        this.amount = amount;
    }

    public static SizedFluidIngredient of(Fluid fluid, int amount) {
        return new SizedFluidIngredient(FluidIngredient.of(fluid), amount);
    }

    public static SizedFluidIngredient of(FluidStack stack) {
        return new SizedFluidIngredient(FluidIngredient.single(stack), stack.getAmount());
    }

    public static SizedFluidIngredient of(TagKey<Fluid> tag, int amount) {
        return new SizedFluidIngredient(FluidIngredient.tag(tag), amount);
    }

    public FluidIngredient ingredient() {
        return ingredient;
    }

    public int amount() {
        return amount;
    }

    public boolean test(FluidStack stack) {
        return ingredient.test(stack) && stack.getAmount() >= amount;
    }

    /** Observed: the ingredient's stacks, each of the amount; the same array each time. */
    public FluidStack[] getFluids() {
        if (cachedStacks == null) cachedStacks = Stream.of(ingredient.getStacks()).map(stack -> stack.copyWithAmount(amount)).toArray(FluidStack[]::new);
        return cachedStacks;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof SizedFluidIngredient other && amount == other.amount && Objects.equals(ingredient, other.ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredient, amount);
    }

    @Override
    public String toString() {
        return amount + "x " + ingredient;
    }
}
