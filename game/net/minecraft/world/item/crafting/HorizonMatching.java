package net.minecraft.world.item.crafting;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Not the game's: whether each of some stacks can be given an ingredient of its own that takes it. */
final class HorizonMatching {
    private HorizonMatching() {}

    static boolean each(List<ItemStack> stacks, List<Ingredient> ingredients) {
        int[] stackOf = new int[ingredients.size()];
        java.util.Arrays.fill(stackOf, -1);
        for (int i = 0; i < stacks.size(); i++) if (!given(i, stacks, ingredients, stackOf, new boolean[ingredients.size()])) return false;
        return true;
    }

    /** One for that stack, another found for the stack that has it when that is needed. */
    private static boolean given(int stack, List<ItemStack> stacks, List<Ingredient> ingredients, int[] stackOf, boolean[] seen) {
        for (int i = 0; i < ingredients.size(); i++) {
            if (seen[i] || !ingredients.get(i).test(stacks.get(stack))) continue;
            seen[i] = true;
            if (stackOf[i] >= 0 && !given(stackOf[i], stacks, ingredients, stackOf, seen)) continue;
            stackOf[i] = stack;
            return true;
        }
        return false;
    }
}
