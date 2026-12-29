package net.minecraft.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's EnchantmentTags: each of its tags by its id (all of them, observed: essais' explore Constants). What a mod doesn't name isn't written with it (Library.named). */
public interface EnchantmentTags {
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TOOLTIP_ORDER = named("tooltip_order");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ARMOR_EXCLUSIVE = named("exclusive_set/armor");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> BOOTS_EXCLUSIVE = named("exclusive_set/boots");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> BOW_EXCLUSIVE = named("exclusive_set/bow");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> CROSSBOW_EXCLUSIVE = named("exclusive_set/crossbow");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> DAMAGE_EXCLUSIVE = named("exclusive_set/damage");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> MINING_EXCLUSIVE = named("exclusive_set/mining");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> RIPTIDE_EXCLUSIVE = named("exclusive_set/riptide");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADEABLE = named("tradeable");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> DOUBLE_TRADE_PRICE = named("double_trade_price");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> IN_ENCHANTING_TABLE = named("in_enchanting_table");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ON_MOB_SPAWN_EQUIPMENT = named("on_mob_spawn_equipment");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ON_TRADED_EQUIPMENT = named("on_traded_equipment");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> ON_RANDOM_LOOT = named("on_random_loot");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> CURSE = named("curse");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> SMELTS_LOOT = named("smelts_loot");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> PREVENTS_BEE_SPAWNS_WHEN_MINING = named("prevents_bee_spawns_when_mining");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> PREVENTS_DECORATED_POT_SHATTERING = named("prevents_decorated_pot_shattering");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> PREVENTS_ICE_MELTING = named("prevents_ice_melting");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> PREVENTS_INFESTED_SPAWNS = named("prevents_infested_spawns");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TREASURE = named("treasure");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> NON_TREASURE = named("non_treasure");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_DESERT_COMMON = named("trades/desert_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_JUNGLE_COMMON = named("trades/jungle_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_PLAINS_COMMON = named("trades/plains_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SAVANNA_COMMON = named("trades/savanna_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SNOW_COMMON = named("trades/snow_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SWAMP_COMMON = named("trades/swamp_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_TAIGA_COMMON = named("trades/taiga_common");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_DESERT_SPECIAL = named("trades/desert_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_JUNGLE_SPECIAL = named("trades/jungle_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_PLAINS_SPECIAL = named("trades/plains_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SAVANNA_SPECIAL = named("trades/savanna_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SNOW_SPECIAL = named("trades/snow_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_SWAMP_SPECIAL = named("trades/swamp_special");
    public static final TagKey<net.minecraft.world.item.enchantment.Enchantment> TRADES_TAIGA_SPECIAL = named("trades/taiga_special");

    private static TagKey<net.minecraft.world.item.enchantment.Enchantment> named(String id) {
        return TagKey.create(Registries.ENCHANTMENT, ResourceLocation.withDefaultNamespace(id));
    }
}
