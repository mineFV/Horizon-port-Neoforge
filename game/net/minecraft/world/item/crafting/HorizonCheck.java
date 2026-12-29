package net.minecraft.world.item.crafting;

import java.util.Optional;
import net.minecraft.world.level.Level;

/** Not the game's by that name: RecipeManager.createCheck's, which keeps the last recipe it found. */
final class HorizonCheck<I extends RecipeInput, T extends Recipe<I>> implements RecipeManager.CachedCheck<I, T> {
    private final RecipeType<T> type;
    private RecipeHolder<T> last;

    HorizonCheck(RecipeType<T> type) {
        this.type = type;
    }

    @Override
    public Optional<RecipeHolder<T>> getRecipeFor(I input, Level level) {
        Optional<RecipeHolder<T>> found = level.getRecipeManager().getRecipeFor(type, input, level, last);
        if (found.isPresent()) last = found.get();
        return found;
    }
}
