package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.HorizonStacks;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.HorizonIngredientCodecs;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * The stand-in for NeoForge's FluidIngredient: which fluids a recipe takes, whatever the amount; its kinds are the
 * classes beside it. What it answers, how it is made and how it is read and written are observed in a server
 * (IngredientProbe).
 */
public abstract class FluidIngredient implements Predicate<FluidStack> {
    /** The map form, of one that isn't empty. */
    public static final MapCodec<FluidIngredient> MAP_CODEC_NONEMPTY = HorizonIngredientCodecs.fluidMap();
    public static final Codec<List<FluidIngredient>> LIST_CODEC = MAP_CODEC_NONEMPTY.codec().listOf();
    public static final Codec<List<FluidIngredient>> LIST_CODEC_NON_EMPTY = LIST_CODEC.validate(list -> list.isEmpty()
            ? DataResult.error(() -> "Fluid ingredient cannot be empty, at least one item must be defined") : DataResult.success(list));
    /** The map form or a list of them, none the empty one. */
    public static final Codec<FluidIngredient> CODEC = HorizonIngredientCodecs.fluidCodec(true);
    public static final Codec<FluidIngredient> CODEC_NON_EMPTY = HorizonIngredientCodecs.fluidCodec(false);
    public static final StreamCodec<Object, FluidIngredient> STREAM_CODEC = new HorizonStreamCodecs.Opaque<>("FluidIngredient.STREAM_CODEC");

    private FluidStack[] stacks;

    public FluidIngredient() {}

    /** Observed: what it generates, of the stacks alike the first alone; the same array each time. */
    public final FluidStack[] getStacks() {
        if (stacks == null) stacks = HorizonStacks.distinctFluids(generateStacks()).toArray(FluidStack[]::new);
        return stacks;
    }

    @Override
    public abstract boolean test(FluidStack stack);

    protected abstract Stream<FluidStack> generateStacks();

    /** Whether the fluid alone decides. */
    public abstract boolean isSimple();

    public abstract FluidIngredientType<?> getType();

    /** Observed: the empty one alone, not one that takes nothing. */
    public final boolean isEmpty() {
        return this == empty();
    }

    public final boolean hasNoFluids() {
        return getStacks().length == 0;
    }

    @Override
    public abstract int hashCode();

    @Override
    public abstract boolean equals(Object other);

    public static FluidIngredient empty() {
        return EmptyFluidIngredient.INSTANCE;
    }

    public static FluidIngredient of() {
        return empty();
    }

    /** Observed: the stacks' fluids, their amounts and components left out. */
    public static FluidIngredient of(FluidStack... fluids) {
        return CompoundFluidIngredient.of(Arrays.stream(fluids).map(stack -> single(stack.getFluid())));
    }

    public static FluidIngredient of(Fluid... fluids) {
        return CompoundFluidIngredient.of(Arrays.stream(fluids).map(FluidIngredient::single));
    }

    public static FluidIngredient single(FluidStack stack) {
        return single(stack.getFluid());
    }

    @SuppressWarnings("unchecked")
    public static FluidIngredient single(Fluid fluid) {
        return single((Holder<Fluid>) fluid.builtInRegistryHolder());
    }

    public static FluidIngredient single(Holder<Fluid> holder) {
        return new SingleFluidIngredient(holder);
    }

    public static FluidIngredient tag(TagKey<Fluid> tag) {
        return new TagFluidIngredient(tag);
    }
}
