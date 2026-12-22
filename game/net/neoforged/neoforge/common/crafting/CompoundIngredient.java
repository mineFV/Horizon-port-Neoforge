package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;

/** The stand-in for NeoForge's CompoundIngredient: what any of its children takes. Observed (IngredientProbe). */
public record CompoundIngredient(List<Ingredient> children) implements ICustomIngredient {
    /** Its children under "children", read under "ingredients" too. */
    public static final MapCodec<CompoundIngredient> CODEC = NeoForgeExtraCodecs.aliasedFieldOf(Ingredient.LIST_CODEC_NONEMPTY, "children", "ingredients")
            .xmap(CompoundIngredient::new, CompoundIngredient::children);

    public CompoundIngredient {
        if (children.isEmpty()) throw new IllegalArgumentException("Compound ingredient must have at least one child");
    }

    /** Observed: none the empty ingredient, one itself. */
    public static Ingredient of(Ingredient... children) {
        if (children.length == 0) return Ingredient.EMPTY;
        if (children.length == 1) return children[0];
        return new CompoundIngredient(List.of(children)).toVanilla();
    }

    @Override
    public Stream<ItemStack> getItems() {
        return children.stream().flatMap(child -> java.util.Arrays.stream(child.getItems()));
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Ingredient child : children) if (child.test(stack)) return true;
        return false;
    }

    @Override
    public boolean isSimple() {
        for (Ingredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public IngredientType<?> getType() {
        return HorizonIngredientTypes.COMPOUND;
    }
}
