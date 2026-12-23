package net.minecraft.world.damagesource;

import net.minecraft.resources.ResourceKey;

/** The stand-in for the game's DamageTypes (observed, EntityProbe): the keys of the game's own. */
public interface DamageTypes {
    ResourceKey<DamageType> IN_FIRE = HorizonDamageTypes.key("in_fire");
    ResourceKey<DamageType> CAMPFIRE = HorizonDamageTypes.key("campfire");
    ResourceKey<DamageType> LIGHTNING_BOLT = HorizonDamageTypes.key("lightning_bolt");
    ResourceKey<DamageType> ON_FIRE = HorizonDamageTypes.key("on_fire");
    ResourceKey<DamageType> LAVA = HorizonDamageTypes.key("lava");
    ResourceKey<DamageType> HOT_FLOOR = HorizonDamageTypes.key("hot_floor");
    ResourceKey<DamageType> IN_WALL = HorizonDamageTypes.key("in_wall");
    ResourceKey<DamageType> CRAMMING = HorizonDamageTypes.key("cramming");
    ResourceKey<DamageType> DROWN = HorizonDamageTypes.key("drown");
    ResourceKey<DamageType> STARVE = HorizonDamageTypes.key("starve");
    ResourceKey<DamageType> CACTUS = HorizonDamageTypes.key("cactus");
    ResourceKey<DamageType> FALL = HorizonDamageTypes.key("fall");
    ResourceKey<DamageType> FLY_INTO_WALL = HorizonDamageTypes.key("fly_into_wall");
    ResourceKey<DamageType> FELL_OUT_OF_WORLD = HorizonDamageTypes.key("fell_out_of_world");
    ResourceKey<DamageType> GENERIC = HorizonDamageTypes.key("generic");
    ResourceKey<DamageType> MAGIC = HorizonDamageTypes.key("magic");
    ResourceKey<DamageType> WITHER = HorizonDamageTypes.key("wither");
    ResourceKey<DamageType> DRAGON_BREATH = HorizonDamageTypes.key("dragon_breath");
    ResourceKey<DamageType> DRY_OUT = HorizonDamageTypes.key("dry_out");
    ResourceKey<DamageType> SWEET_BERRY_BUSH = HorizonDamageTypes.key("sweet_berry_bush");
    ResourceKey<DamageType> FREEZE = HorizonDamageTypes.key("freeze");
    ResourceKey<DamageType> STALAGMITE = HorizonDamageTypes.key("stalagmite");
    ResourceKey<DamageType> FALLING_BLOCK = HorizonDamageTypes.key("falling_block");
    ResourceKey<DamageType> FALLING_ANVIL = HorizonDamageTypes.key("falling_anvil");
    ResourceKey<DamageType> FALLING_STALACTITE = HorizonDamageTypes.key("falling_stalactite");
    ResourceKey<DamageType> STING = HorizonDamageTypes.key("sting");
    ResourceKey<DamageType> MOB_ATTACK = HorizonDamageTypes.key("mob_attack");
    ResourceKey<DamageType> MOB_ATTACK_NO_AGGRO = HorizonDamageTypes.key("mob_attack_no_aggro");
    ResourceKey<DamageType> PLAYER_ATTACK = HorizonDamageTypes.key("player_attack");
    ResourceKey<DamageType> ARROW = HorizonDamageTypes.key("arrow");
    ResourceKey<DamageType> TRIDENT = HorizonDamageTypes.key("trident");
    ResourceKey<DamageType> MOB_PROJECTILE = HorizonDamageTypes.key("mob_projectile");
    ResourceKey<DamageType> SPIT = HorizonDamageTypes.key("spit");
    ResourceKey<DamageType> WIND_CHARGE = HorizonDamageTypes.key("wind_charge");
    ResourceKey<DamageType> FIREWORKS = HorizonDamageTypes.key("fireworks");
    ResourceKey<DamageType> FIREBALL = HorizonDamageTypes.key("fireball");
    ResourceKey<DamageType> UNATTRIBUTED_FIREBALL = HorizonDamageTypes.key("unattributed_fireball");
    ResourceKey<DamageType> WITHER_SKULL = HorizonDamageTypes.key("wither_skull");
    ResourceKey<DamageType> THROWN = HorizonDamageTypes.key("thrown");
    ResourceKey<DamageType> INDIRECT_MAGIC = HorizonDamageTypes.key("indirect_magic");
    ResourceKey<DamageType> THORNS = HorizonDamageTypes.key("thorns");
    ResourceKey<DamageType> EXPLOSION = HorizonDamageTypes.key("explosion");
    ResourceKey<DamageType> PLAYER_EXPLOSION = HorizonDamageTypes.key("player_explosion");
    ResourceKey<DamageType> SONIC_BOOM = HorizonDamageTypes.key("sonic_boom");
    ResourceKey<DamageType> BAD_RESPAWN_POINT = HorizonDamageTypes.key("bad_respawn_point");
    ResourceKey<DamageType> OUTSIDE_BORDER = HorizonDamageTypes.key("outside_border");
    ResourceKey<DamageType> GENERIC_KILL = HorizonDamageTypes.key("generic_kill");
}
