package net.minecraft.tags;

import net.minecraft.world.damagesource.DamageType;

/** The stand-in for the game's DamageTypeTags (observed, EntityProbe): the game's tags of what harms. */
public interface DamageTypeTags {
    TagKey<DamageType> DAMAGES_HELMET = HorizonDamageTags.of("damages_helmet");
    TagKey<DamageType> BYPASSES_ARMOR = HorizonDamageTags.of("bypasses_armor");
    TagKey<DamageType> BYPASSES_SHIELD = HorizonDamageTags.of("bypasses_shield");
    TagKey<DamageType> BYPASSES_INVULNERABILITY = HorizonDamageTags.of("bypasses_invulnerability");
    TagKey<DamageType> BYPASSES_COOLDOWN = HorizonDamageTags.of("bypasses_cooldown");
    TagKey<DamageType> BYPASSES_EFFECTS = HorizonDamageTags.of("bypasses_effects");
    TagKey<DamageType> BYPASSES_RESISTANCE = HorizonDamageTags.of("bypasses_resistance");
    TagKey<DamageType> BYPASSES_ENCHANTMENTS = HorizonDamageTags.of("bypasses_enchantments");
    TagKey<DamageType> IS_FIRE = HorizonDamageTags.of("is_fire");
    TagKey<DamageType> IS_PROJECTILE = HorizonDamageTags.of("is_projectile");
    TagKey<DamageType> WITCH_RESISTANT_TO = HorizonDamageTags.of("witch_resistant_to");
    TagKey<DamageType> IS_EXPLOSION = HorizonDamageTags.of("is_explosion");
    TagKey<DamageType> IS_FALL = HorizonDamageTags.of("is_fall");
    TagKey<DamageType> IS_DROWNING = HorizonDamageTags.of("is_drowning");
    TagKey<DamageType> IS_FREEZING = HorizonDamageTags.of("is_freezing");
    TagKey<DamageType> IS_LIGHTNING = HorizonDamageTags.of("is_lightning");
    TagKey<DamageType> NO_ANGER = HorizonDamageTags.of("no_anger");
    TagKey<DamageType> NO_IMPACT = HorizonDamageTags.of("no_impact");
    TagKey<DamageType> ALWAYS_MOST_SIGNIFICANT_FALL = HorizonDamageTags.of("always_most_significant_fall");
    TagKey<DamageType> WITHER_IMMUNE_TO = HorizonDamageTags.of("wither_immune_to");
    TagKey<DamageType> IGNITES_ARMOR_STANDS = HorizonDamageTags.of("ignites_armor_stands");
    TagKey<DamageType> BURNS_ARMOR_STANDS = HorizonDamageTags.of("burns_armor_stands");
    TagKey<DamageType> AVOIDS_GUARDIAN_THORNS = HorizonDamageTags.of("avoids_guardian_thorns");
    TagKey<DamageType> ALWAYS_TRIGGERS_SILVERFISH = HorizonDamageTags.of("always_triggers_silverfish");
    TagKey<DamageType> ALWAYS_HURTS_ENDER_DRAGONS = HorizonDamageTags.of("always_hurts_ender_dragons");
    TagKey<DamageType> NO_KNOCKBACK = HorizonDamageTags.of("no_knockback");
    TagKey<DamageType> ALWAYS_KILLS_ARMOR_STANDS = HorizonDamageTags.of("always_kills_armor_stands");
    TagKey<DamageType> CAN_BREAK_ARMOR_STAND = HorizonDamageTags.of("can_break_armor_stand");
    TagKey<DamageType> BYPASSES_WOLF_ARMOR = HorizonDamageTags.of("bypasses_wolf_armor");
    TagKey<DamageType> IS_PLAYER_ATTACK = HorizonDamageTags.of("is_player_attack");
    TagKey<DamageType> BURN_FROM_STEPPING = HorizonDamageTags.of("burn_from_stepping");
    TagKey<DamageType> PANIC_CAUSES = HorizonDamageTags.of("panic_causes");
    TagKey<DamageType> PANIC_ENVIRONMENTAL_CAUSES = HorizonDamageTags.of("panic_environmental_causes");
}
