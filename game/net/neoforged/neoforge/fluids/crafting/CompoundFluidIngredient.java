package net.neoforged.neoforge.fluids.crafting;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.neoforged.neoforge.common.crafting.HorizonIngredientTypes;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import net.neoforged.neoforge.fluids.FluidStack;

/** The stand-in for NeoForge's CompoundFluidIngredient: what any of its children takes. Observed (IngredientProbe). */
public final class CompoundFluidIngredient extends FluidIngredient {
    /** Its children under "children", read under "ingredients" too. */
    public static final MapCodec<CompoundFluidIngredient> CODEC = NeoForgeExtraCodecs.aliasedFieldOf(FluidIngredient.LIST_CODEC_NON_EMPTY, "children", "ingredients")
            .xmap(CompoundFluidIngredient::new, CompoundFluidIngredient::children);

    private final List<FluidIngredient> children;

    public CompoundFluidIngredient(List<? extends FluidIngredient> children) {
        if (children.isEmpty()) throw new IllegalArgumentException("Compound fluid ingredient must have at least one child");
        this.children = List.copyOf(children);
    }

    public static FluidIngredient of(FluidIngredient... children) {
        return of(List.of(children));
    }

    /** Observed: none the empty ingredient, one itself. */
    public static FluidIngredient of(List<FluidIngredient> children) {
        if (children.isEmpty()) return empty();
        return children.size() == 1 ? children.get(0) : new CompoundFluidIngredient(children);
    }

    public static FluidIngredient of(Stream<FluidIngredient> stream) {
        return of(stream.toList());
    }

    /** Observed: its children's, one after the other. */
    @Override
    public Stream<FluidStack> generateStacks() {
        return children.stream().flatMap(FluidIngredient::generateStacks);
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : children) if (child.test(stack)) return true;
        return false;
    }

    @Override
    public boolean isSimple() {
        for (FluidIngredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return HorizonIngredientTypes.FLUID_COMPOUND;
    }

    @Override
    public int hashCode() {
        return Objects.hash(children);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof CompoundFluidIngredient compound && compound.children.equals(children);
    }

    public List<FluidIngredient> children() {
        return children;
    }
}
