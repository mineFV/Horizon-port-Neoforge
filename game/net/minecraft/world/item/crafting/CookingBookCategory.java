package net.minecraft.world.item.crafting;

import net.minecraft.util.StringRepresentable;

/** The stand-in for the game's CookingBookCategory: the recipe book's tabs for cooking recipes, their names observed. */
public enum CookingBookCategory implements StringRepresentable {
    FOOD("food"),
    BLOCKS("blocks"),
    MISC("misc");

    public static final StringRepresentable.EnumCodec<CookingBookCategory> CODEC = StringRepresentable.fromEnum(CookingBookCategory::values);

    private final String name;

    CookingBookCategory(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
