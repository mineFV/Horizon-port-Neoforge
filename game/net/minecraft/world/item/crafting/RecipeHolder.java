package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's RecipeHolder: a recipe under its id. Observed (RecipeProbe): equal, hashed and written by its id alone. */
public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {
    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof RecipeHolder<?> holder && id.equals(holder.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
