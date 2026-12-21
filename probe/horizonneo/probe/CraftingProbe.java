package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.world.item.crafting.CraftingInput;

/** The game's empty crafting input and its positioned record (Mekanism's RecipeFormula.EMPTY is made of it). */
final class CraftingProbe {
    private CraftingProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static void run() {
        p("crafting input empty", () -> {
            CraftingInput e = CraftingInput.EMPTY;
            return e.width() + " " + e.height() + " " + e.size() + " " + e.isEmpty() + " " + e.items() + " " + e.items().getClass().getName() + " " + e.ingredientCount()
                    + " " + e.equals(CraftingInput.EMPTY) + " " + e.equals(null) + " " + e.equals("") + " " + (e.items() == e.items()) + " " + e.hashCode()
                    + " " + e.toString().equals("net.minecraft.world.item.crafting.CraftingInput@" + Integer.toHexString(e.hashCode()));
        });
        p("crafting input positioned empty", () -> {
            CraftingInput.Positioned e = CraftingInput.Positioned.EMPTY;
            CraftingInput.Positioned same = new CraftingInput.Positioned(CraftingInput.EMPTY, 0, 0), moved = new CraftingInput.Positioned(CraftingInput.EMPTY, 1, 2);
            return (e.input() == CraftingInput.EMPTY) + " " + e.left() + " " + e.top() + " " + e.equals(same) + " " + e.equals(moved) + " " + e.equals(null)
                    + " " + moved.toString().replace(String.valueOf(CraftingInput.EMPTY), "EMPTY") + " " + e.toString().replace(String.valueOf(CraftingInput.EMPTY), "EMPTY")
                    + " " + e.hashCode() + " " + same.hashCode() + " " + moved.hashCode();
        });
    }
}
