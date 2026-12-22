package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.neoforged.neoforge.common.crafting.HorizonIngredientTypes;
import net.neoforged.neoforge.fluids.FluidStack;

/** The stand-in for NeoForge's IntersectionFluidIngredient: what every child takes. Observed (IngredientProbe). */
public final class IntersectionFluidIngredient extends FluidIngredient {
    public static final MapCodec<IntersectionFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            FluidIngredient.LIST_CODEC_NON_EMPTY.fieldOf("children").forGetter(IntersectionFluidIngredient::children)).apply(i, IntersectionFluidIngredient::new));

    private final List<FluidIngredient> children;

    public IntersectionFluidIngredient(List<FluidIngredient> children) {
        if (children.isEmpty()) throw new IllegalArgumentException("Cannot create an IntersectionFluidIngredient with no children, use FluidIngredient.of() to create an empty ingredient");
        this.children = children;
    }

    /** Observed: none the empty ingredient, one itself. */
    public static FluidIngredient of(FluidIngredient... ingredients) {
        if (ingredients.length == 0) return empty();
        return ingredients.length == 1 ? ingredients[0] : new IntersectionFluidIngredient(Arrays.asList(ingredients));
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : children) if (!child.test(stack)) return false;
        return true;
    }

    @Override
    public Stream<FluidStack> generateStacks() {
        return children.stream().flatMap(FluidIngredient::generateStacks).filter(this::test);
    }

    @Override
    public boolean isSimple() {
        for (FluidIngredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return HorizonIngredientTypes.FLUID_INTERSECTION;
    }

    public List<FluidIngredient> children() {
        return children;
    }

    @Override
    public int hashCode() {
        return Objects.hash(children);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof IntersectionFluidIngredient intersection && intersection.children.equals(children);
    }
}
