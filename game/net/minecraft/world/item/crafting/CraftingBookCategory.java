package net.minecraft.world.item.crafting;

import net.minecraft.util.StringRepresentable;

/** The stand-in for the game's CraftingBookCategory: the recipe book's tabs for crafting recipes, their names observed (probe/CraftingProbe.java). */
public enum CraftingBookCategory implements StringRepresentable {
    BUILDING("building"),
    REDSTONE("redstone"),
    EQUIPMENT("equipment"),
    MISC("misc");

    public static final com.mojang.serialization.Codec<CraftingBookCategory> CODEC = StringRepresentable.fromEnum(CraftingBookCategory::values);

    private final String name;

    CraftingBookCategory(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
