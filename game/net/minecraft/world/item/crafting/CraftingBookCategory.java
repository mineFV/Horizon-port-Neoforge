package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum CraftingBookCategory implements net.minecraft.util.StringRepresentable {
    BUILDING, REDSTONE, EQUIPMENT, MISC;

    public java.lang.String getSerializedName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingBookCategory.getSerializedName");
    }
}
