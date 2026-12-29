package net.minecraft.core.component;

import java.util.Map;
import java.util.Set;

/** Not the game's: what some of its own items come with, of the types a list of theirs only says there is one of (HorizonGivenComponents' "other"). Put among an item's as it is made, so that asking one's components names none of these classes. */
public final class HorizonOwnComponents {
    private HorizonOwnComponents() {}

    // Those of the game's own that come with one of these, each the same (observed on its 1333 items: essais' explore DefaultComponents).
    private static final Set<String> CONTAINERS = Set.of(("chiseled_bookshelf chest furnace ender_chest shulker_box white_shulker_box orange_shulker_box magenta_shulker_box light_blue_shulker_box " +
            "yellow_shulker_box lime_shulker_box pink_shulker_box gray_shulker_box light_gray_shulker_box cyan_shulker_box purple_shulker_box blue_shulker_box " +
            "brown_shulker_box green_shulker_box red_shulker_box black_shulker_box hopper dispenser dropper trapped_chest crafter brewing_stand barrel smoker " +
            "blast_furnace campfire soul_campfire").split(" "));
    private static final Set<String> SHINING = Set.of(("enchanted_golden_apple experience_bottle written_book nether_star enchanted_book end_crystal debug_stick").split(" "));
    private static final Set<String> POTIONS = Set.of(("potion splash_potion tipped_arrow lingering_potion").split(" "));
    private static final Set<String> BUCKETS = Set.of(("pufferfish_bucket salmon_bucket cod_bucket tropical_fish_bucket axolotl_bucket tadpole_bucket").split(" "));

    public static void put(String item, Map<DataComponentType<?>, Object> values) {
        if (!item.startsWith("minecraft:")) return;
        String name = item.substring(10);
        if (CONTAINERS.contains(name)) values.put(DataComponents.CONTAINER, net.minecraft.world.item.component.ItemContainerContents.EMPTY);
        if (SHINING.contains(name)) values.put(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Boolean.TRUE);
        if (POTIONS.contains(name)) values.put(DataComponents.POTION_CONTENTS, net.minecraft.world.item.alchemy.PotionContents.EMPTY);
        if (BUCKETS.contains(name)) values.put(DataComponents.BUCKET_ENTITY_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
        if (name.equals("crossbow")) values.put(DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.EMPTY);
        if (name.equals("filled_map")) values.put(DataComponents.MAP_COLOR, net.minecraft.world.item.component.MapItemColor.DEFAULT);
        if (name.equals("ominous_bottle")) values.put(DataComponents.OMINOUS_BOTTLE_AMPLIFIER, 0);
    }
}
