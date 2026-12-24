package net.minecraft.world.item;

import java.util.Set;

/**
 * Not the game's: which of the game's own items and blocks have a class with its own of a method of Item's or Block's; the others do as
 * the plain one. Observed in a server, every one of them (which class declares the method); what one of these does by itself isn't
 * modelled, and is Horizon's.
 */
public final class HorizonOwnItems {
    private HorizonOwnItems() {}

    /** Items that add lines of their own to a tooltip (appendHoverText). */
    private static final Set<String> TOOLTIP = Set.of(("air axolotl_bucket black_banner blue_banner bolt_armor_trim_smithing_template brown_banner bundle coast_armor_trim_smithing_template cod_bucket creeper_banner_pattern "
            + "crossbow cyan_banner disc_fragment_5 dune_armor_trim_smithing_template eye_armor_trim_smithing_template filled_map firework_rocket firework_star "
            + "flow_armor_trim_smithing_template flow_banner_pattern flower_banner_pattern globe_banner_pattern glow_item_frame goat_horn gray_banner green_banner guster_banner_pattern "
            + "host_armor_trim_smithing_template item_frame light_blue_banner light_gray_banner lime_banner lingering_potion magenta_banner mojang_banner_pattern "
            + "netherite_upgrade_smithing_template ominous_bottle orange_banner painting piglin_banner_pattern pink_banner potion pufferfish_bucket purple_banner "
            + "raiser_armor_trim_smithing_template red_banner rib_armor_trim_smithing_template salmon_bucket sentry_armor_trim_smithing_template shaper_armor_trim_smithing_template "
            + "shield silence_armor_trim_smithing_template skull_banner_pattern snout_armor_trim_smithing_template spire_armor_trim_smithing_template splash_potion suspicious_stew "
            + "tadpole_bucket tide_armor_trim_smithing_template tipped_arrow tropical_fish_bucket vex_armor_trim_smithing_template ward_armor_trim_smithing_template "
            + "wayfinder_armor_trim_smithing_template white_banner wild_armor_trim_smithing_template written_book yellow_banner").split(" "));
    /** Blocks that do. */
    private static final Set<String> BLOCK_TOOLTIP = Set.of(("black_shulker_box blue_shulker_box brown_shulker_box cyan_shulker_box decorated_pot gray_shulker_box green_shulker_box light_blue_shulker_box light_gray_shulker_box "
            + "lime_shulker_box magenta_shulker_box orange_shulker_box pink_shulker_box purple_shulker_box red_shulker_box shulker_box spawner trial_spawner white_shulker_box "
            + "yellow_shulker_box").split(" "));

    private static boolean in(Set<String> which, net.minecraft.resources.ResourceLocation id) {
        return id != null && id.getNamespace().equals("minecraft") && which.contains(id.getPath());
    }

    static void tooltip(net.minecraft.resources.ResourceLocation item) {
        if (in(TOOLTIP, item)) throw new UnsupportedOperationException("what " + item + " adds to its tooltip is Horizon's: appendHoverText (horizon-port-neoforge)");
    }

    public static void blockTooltip(net.minecraft.resources.ResourceLocation block) {
        if (in(BLOCK_TOOLTIP, block)) throw new UnsupportedOperationException("what " + block + " adds to its tooltip is Horizon's: appendHoverText (horizon-port-neoforge)");
    }
}
