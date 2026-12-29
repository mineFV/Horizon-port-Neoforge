package net.minecraft.core;

/**
 * Not the game's: what some of its registries hold, in their own order (observed in a server without a mod: essais' explore Wholes), NeoForge's own after the game's. What a mod registers there comes after. One of the game's own is
 * named by its path alone.
 */
final class HorizonOrders {
    private HorizonOrders() {}

    /** The ids a registry of the game's holds, a space between; null for one that isn't listed here. */
    static String of(String registry) {
        return switch (registry) {
            case "mob_effect" -> "speed slowness haste mining_fatigue strength instant_health instant_damage jump_boost nausea regeneration resistance fire_resistance water_breathing invisibility blindness night_vision " +
                    "hunger weakness poison wither health_boost absorption saturation glowing levitation luck unluck slow_falling conduit_power dolphins_grace bad_omen hero_of_the_village darkness trial_omen " +
                    "raid_omen wind_charged weaving oozing infested";
            case "potion" -> "water mundane thick awkward night_vision long_night_vision invisibility long_invisibility leaping long_leaping strong_leaping fire_resistance long_fire_resistance swiftness long_swiftness " +
                    "strong_swiftness slowness long_slowness strong_slowness turtle_master long_turtle_master strong_turtle_master water_breathing long_water_breathing healing strong_healing harming " +
                    "strong_harming poison long_poison strong_poison regeneration long_regeneration strong_regeneration strength long_strength strong_strength weakness long_weakness luck slow_falling " +
                    "long_slow_falling wind_charged weaving oozing infested";
            case "attribute" -> "generic.armor generic.armor_toughness generic.attack_damage generic.attack_knockback generic.attack_speed player.block_break_speed player.block_interaction_range generic.burning_time " +
                    "generic.explosion_knockback_resistance player.entity_interaction_range generic.fall_damage_multiplier generic.flying_speed generic.follow_range generic.gravity generic.jump_strength " +
                    "generic.knockback_resistance generic.luck generic.max_absorption generic.max_health player.mining_efficiency generic.movement_efficiency generic.movement_speed generic.oxygen_bonus " +
                    "generic.safe_fall_distance generic.scale player.sneaking_speed zombie.spawn_reinforcements generic.step_height player.submerged_mining_speed player.sweeping_damage_ratio " +
                    "generic.water_movement_efficiency neoforge:swim_speed neoforge:nametag_distance neoforge:creative_flight";
            case "particle_type" -> "angry_villager block block_marker bubble cloud crit damage_indicator dragon_breath dripping_lava falling_lava landing_lava dripping_water falling_water dust dust_color_transition effect " +
                    "elder_guardian enchanted_hit enchant end_rod entity_effect explosion_emitter explosion gust small_gust gust_emitter_large gust_emitter_small sonic_boom falling_dust firework fishing flame " +
                    "infested cherry_leaves sculk_soul sculk_charge sculk_charge_pop soul_fire_flame soul flash happy_villager composter heart instant_effect item vibration item_slime item_cobweb item_snowball " +
                    "large_smoke lava mycelium note poof portal rain smoke white_smoke sneeze spit squid_ink sweep_attack totem_of_undying underwater splash witch bubble_pop current_down bubble_column_up " +
                    "nautilus dolphin campfire_cosy_smoke campfire_signal_smoke dripping_honey falling_honey landing_honey falling_nectar falling_spore_blossom ash crimson_spore warped_spore spore_blossom_air " +
                    "dripping_obsidian_tear falling_obsidian_tear landing_obsidian_tear reverse_portal white_ash small_flame snowflake dripping_dripstone_lava falling_dripstone_lava dripping_dripstone_water " +
                    "falling_dripstone_water glow_squid_ink glow wax_on wax_off electric_spark scrape shriek egg_crack dust_plume trial_spawner_detection trial_spawner_detection_ominous vault_connection " +
                    "dust_pillar ominous_spawning raid_omen trial_omen";
            case "recipe_type" -> "crafting smelting blasting smoking campfire_cooking stonecutting smithing";
            default -> null;
        };
    }
}
