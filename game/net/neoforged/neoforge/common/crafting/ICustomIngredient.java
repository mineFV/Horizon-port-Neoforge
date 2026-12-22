package net.neoforged.neoforge.common.crafting;

import java.util.stream.Stream;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** The stand-in for NeoForge's ICustomIngredient: an ingredient of a kind of its own, whose type reads and writes it. */
public interface ICustomIngredient {
    boolean test(ItemStack stack);

    Stream<ItemStack> getItems();

    boolean isSimple();

    IngredientType<?> getType();

    /** Observed (IngredientProbe): a new ingredient of it each time. */
    default Ingredient toVanilla() {
        return new Ingredient(this);
    }
}
