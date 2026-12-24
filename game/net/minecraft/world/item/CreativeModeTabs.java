package net.minecraft.world.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's CreativeModeTabs: the keys of the tabs a mod adds to (observed: TabsProbe). */
public class CreativeModeTabs {
    public static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS = key("building_blocks");
    public static final ResourceKey<CreativeModeTab> COMBAT = key("combat");
    public static final ResourceKey<CreativeModeTab> FOOD_AND_DRINKS = key("food_and_drinks");
    public static final ResourceKey<CreativeModeTab> FUNCTIONAL_BLOCKS = key("functional_blocks");
    public static final ResourceKey<CreativeModeTab> INGREDIENTS = key("ingredients");
    public static final ResourceKey<CreativeModeTab> NATURAL_BLOCKS = key("natural_blocks");
    public static final ResourceKey<CreativeModeTab> REDSTONE_BLOCKS = key("redstone_blocks");
    public static final ResourceKey<CreativeModeTab> TOOLS_AND_UTILITIES = key("tools_and_utilities");

    private static ResourceKey<CreativeModeTab> key(String name) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace(name));
    }

    public CreativeModeTabs() {}
}
