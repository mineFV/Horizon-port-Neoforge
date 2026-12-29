package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's EntityTypeTags: each of its tags by its id (all of them, observed: essais' explore Constants). What a mod doesn't name isn't written with it (Library.named). */
public interface EntityTypeTags {
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> SKELETONS = named("skeletons");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> ZOMBIES = named("zombies");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> RAIDERS = named("raiders");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> UNDEAD = named("undead");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> BEEHIVE_INHABITORS = named("beehive_inhabitors");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> ARROWS = named("arrows");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> IMPACT_PROJECTILES = named("impact_projectiles");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> POWDER_SNOW_WALKABLE_MOBS = named("powder_snow_walkable_mobs");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> AXOLOTL_ALWAYS_HOSTILES = named("axolotl_always_hostiles");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> AXOLOTL_HUNT_TARGETS = named("axolotl_hunt_targets");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> FREEZE_IMMUNE_ENTITY_TYPES = named("freeze_immune_entity_types");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> FREEZE_HURTS_EXTRA_TYPES = named("freeze_hurts_extra_types");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> CAN_BREATHE_UNDER_WATER = named("can_breathe_under_water");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> FROG_FOOD = named("frog_food");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> FALL_DAMAGE_IMMUNE = named("fall_damage_immune");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> DISMOUNTS_UNDERWATER = named("dismounts_underwater");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> NON_CONTROLLING_RIDER = named("non_controlling_rider");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> DEFLECTS_PROJECTILES = named("deflects_projectiles");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> CAN_TURN_IN_BOATS = named("can_turn_in_boats");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> ILLAGER = named("illager");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> AQUATIC = named("aquatic");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> ARTHROPOD = named("arthropod");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> IGNORES_POISON_AND_REGEN = named("ignores_poison_and_regen");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> INVERTED_HEALING_AND_HARM = named("inverted_healing_and_harm");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> WITHER_FRIENDS = named("wither_friends");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> ILLAGER_FRIENDS = named("illager_friends");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> NOT_SCARY_FOR_PUFFERFISH = named("not_scary_for_pufferfish");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> SENSITIVE_TO_IMPALING = named("sensitive_to_impaling");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> SENSITIVE_TO_BANE_OF_ARTHROPODS = named("sensitive_to_bane_of_arthropods");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> SENSITIVE_TO_SMITE = named("sensitive_to_smite");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> NO_ANGER_FROM_WIND_CHARGE = named("no_anger_from_wind_charge");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> IMMUNE_TO_OOZING = named("immune_to_oozing");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> IMMUNE_TO_INFESTED = named("immune_to_infested");
    public static final TagKey<net.minecraft.world.entity.EntityType<?>> REDIRECTABLE_PROJECTILE = named("redirectable_projectile");

    private static TagKey<net.minecraft.world.entity.EntityType<?>> named(String id) {
        return TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.withDefaultNamespace(id));
    }
}
