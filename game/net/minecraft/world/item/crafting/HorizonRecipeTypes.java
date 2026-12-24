package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceLocation;

/** Not the game's: the game's recipe types and serializers by their ids in BuiltInRegistries, and their ids. */
public final class HorizonRecipeTypes {
    private HorizonRecipeTypes() {}

    private static final RecipeType<?>[] GAME = {RecipeType.CRAFTING, RecipeType.SMELTING, RecipeType.BLASTING, RecipeType.SMOKING, RecipeType.CAMPFIRE_COOKING,
        RecipeType.STONECUTTING, RecipeType.SMITHING};

    /** The game's recipe type of an id ("minecraft:crafting"); null when the game has none of that id. */
    public static RecipeType<?> byId(String id) {
        for (RecipeType<?> t : GAME) if (("minecraft:" + t).equals(id)) return t;
        return null;
    }

    /** The id of one of the game's recipe types; null for any other object. */
    public static ResourceLocation idOf(Object value) {
        for (RecipeType<?> t : GAME) if (t == value) return ResourceLocation.withDefaultNamespace(t.toString());
        return null;
    }

    /** The game's serializer of an id: smelting's and the crafting table's two; null for an id the game hasn't, one of its others refused. */
    public static RecipeSerializer<?> serializer(String id) {
        if (id.equals("minecraft:smelting")) return RecipeSerializer.SMELTING_RECIPE;
        if (id.equals("minecraft:crafting_shaped")) return RecipeSerializer.SHAPED_RECIPE;
        if (id.equals("minecraft:crafting_shapeless")) return RecipeSerializer.SHAPELESS_RECIPE;
        if (!id.startsWith("minecraft:")) return null;
        throw new UnsupportedOperationException("the game's recipe serializer " + id + " isn't modelled (horizon-port-neoforge)");
    }

    /** The id of one of the game's serializers; null for any other object. */
    public static ResourceLocation serializerId(Object value) {
        if (value == RecipeSerializer.SHAPED_RECIPE) return ResourceLocation.withDefaultNamespace("crafting_shaped");
        if (value == RecipeSerializer.SHAPELESS_RECIPE) return ResourceLocation.withDefaultNamespace("crafting_shapeless");
        return value == RecipeSerializer.SMELTING_RECIPE ? ResourceLocation.withDefaultNamespace("smelting") : null;
    }
}
