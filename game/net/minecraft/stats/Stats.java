package net.minecraft.stats;

/**
 * The stand-in for the game's Stats: the ids of the custom stats a mod names (Mekanism's: opening a chest, a barrel),
 * observed in a server (`standins --horizon-src`, probe/ChunkProbe.java), and the types of statistics (observed: essais'
 * explore StatAwards), but the entities' killed. Not here: the other ids, the registry they are in.
 */
public class Stats {
    public static final net.minecraft.resources.ResourceLocation OPEN_CHEST = net.minecraft.resources.ResourceLocation.withDefaultNamespace("open_chest");
    public static final net.minecraft.resources.ResourceLocation OPEN_BARREL = net.minecraft.resources.ResourceLocation.withDefaultNamespace("open_barrel");

    public static final net.minecraft.resources.ResourceLocation FILL_CAULDRON = net.minecraft.resources.ResourceLocation.withDefaultNamespace("fill_cauldron");
    public static final net.minecraft.resources.ResourceLocation USE_CAULDRON = net.minecraft.resources.ResourceLocation.withDefaultNamespace("use_cauldron");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_BLOCKED_BY_SHIELD = net.minecraft.resources.ResourceLocation.withDefaultNamespace("damage_blocked_by_shield");

    public static final StatType<net.minecraft.world.level.block.Block> BLOCK_MINED = new StatType<>(net.minecraft.core.registries.BuiltInRegistries.BLOCK, "mined");
    public static final StatType<net.minecraft.world.item.Item> ITEM_CRAFTED = items("crafted");
    public static final StatType<net.minecraft.world.item.Item> ITEM_USED = items("used");
    public static final StatType<net.minecraft.world.item.Item> ITEM_BROKEN = items("broken");
    public static final StatType<net.minecraft.world.item.Item> ITEM_PICKED_UP = items("picked_up");
    public static final StatType<net.minecraft.world.item.Item> ITEM_DROPPED = items("dropped");
    public static final StatType<net.minecraft.resources.ResourceLocation> CUSTOM = new StatType<>(custom(), "custom");
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final net.minecraft.resources.ResourceLocation LEAVE_GAME = named("leave_game");
    public static final net.minecraft.resources.ResourceLocation PLAY_TIME = named("play_time");
    public static final net.minecraft.resources.ResourceLocation TOTAL_WORLD_TIME = named("total_world_time");
    public static final net.minecraft.resources.ResourceLocation TIME_SINCE_DEATH = named("time_since_death");
    public static final net.minecraft.resources.ResourceLocation TIME_SINCE_REST = named("time_since_rest");
    public static final net.minecraft.resources.ResourceLocation CROUCH_TIME = named("sneak_time");
    public static final net.minecraft.resources.ResourceLocation WALK_ONE_CM = named("walk_one_cm");
    public static final net.minecraft.resources.ResourceLocation CROUCH_ONE_CM = named("crouch_one_cm");
    public static final net.minecraft.resources.ResourceLocation SPRINT_ONE_CM = named("sprint_one_cm");
    public static final net.minecraft.resources.ResourceLocation WALK_ON_WATER_ONE_CM = named("walk_on_water_one_cm");
    public static final net.minecraft.resources.ResourceLocation FALL_ONE_CM = named("fall_one_cm");
    public static final net.minecraft.resources.ResourceLocation CLIMB_ONE_CM = named("climb_one_cm");
    public static final net.minecraft.resources.ResourceLocation FLY_ONE_CM = named("fly_one_cm");
    public static final net.minecraft.resources.ResourceLocation WALK_UNDER_WATER_ONE_CM = named("walk_under_water_one_cm");
    public static final net.minecraft.resources.ResourceLocation MINECART_ONE_CM = named("minecart_one_cm");
    public static final net.minecraft.resources.ResourceLocation BOAT_ONE_CM = named("boat_one_cm");
    public static final net.minecraft.resources.ResourceLocation PIG_ONE_CM = named("pig_one_cm");
    public static final net.minecraft.resources.ResourceLocation HORSE_ONE_CM = named("horse_one_cm");
    public static final net.minecraft.resources.ResourceLocation AVIATE_ONE_CM = named("aviate_one_cm");
    public static final net.minecraft.resources.ResourceLocation SWIM_ONE_CM = named("swim_one_cm");
    public static final net.minecraft.resources.ResourceLocation STRIDER_ONE_CM = named("strider_one_cm");
    public static final net.minecraft.resources.ResourceLocation JUMP = named("jump");
    public static final net.minecraft.resources.ResourceLocation DROP = named("drop");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_DEALT = named("damage_dealt");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_DEALT_ABSORBED = named("damage_dealt_absorbed");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_DEALT_RESISTED = named("damage_dealt_resisted");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_TAKEN = named("damage_taken");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_ABSORBED = named("damage_absorbed");
    public static final net.minecraft.resources.ResourceLocation DAMAGE_RESISTED = named("damage_resisted");
    public static final net.minecraft.resources.ResourceLocation DEATHS = named("deaths");
    public static final net.minecraft.resources.ResourceLocation MOB_KILLS = named("mob_kills");
    public static final net.minecraft.resources.ResourceLocation ANIMALS_BRED = named("animals_bred");
    public static final net.minecraft.resources.ResourceLocation PLAYER_KILLS = named("player_kills");
    public static final net.minecraft.resources.ResourceLocation FISH_CAUGHT = named("fish_caught");
    public static final net.minecraft.resources.ResourceLocation TALKED_TO_VILLAGER = named("talked_to_villager");
    public static final net.minecraft.resources.ResourceLocation TRADED_WITH_VILLAGER = named("traded_with_villager");
    public static final net.minecraft.resources.ResourceLocation EAT_CAKE_SLICE = named("eat_cake_slice");
    public static final net.minecraft.resources.ResourceLocation CLEAN_ARMOR = named("clean_armor");
    public static final net.minecraft.resources.ResourceLocation CLEAN_BANNER = named("clean_banner");
    public static final net.minecraft.resources.ResourceLocation CLEAN_SHULKER_BOX = named("clean_shulker_box");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_BREWINGSTAND = named("interact_with_brewingstand");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_BEACON = named("interact_with_beacon");
    public static final net.minecraft.resources.ResourceLocation INSPECT_DROPPER = named("inspect_dropper");
    public static final net.minecraft.resources.ResourceLocation INSPECT_HOPPER = named("inspect_hopper");
    public static final net.minecraft.resources.ResourceLocation INSPECT_DISPENSER = named("inspect_dispenser");
    public static final net.minecraft.resources.ResourceLocation PLAY_NOTEBLOCK = named("play_noteblock");
    public static final net.minecraft.resources.ResourceLocation TUNE_NOTEBLOCK = named("tune_noteblock");
    public static final net.minecraft.resources.ResourceLocation POT_FLOWER = named("pot_flower");
    public static final net.minecraft.resources.ResourceLocation TRIGGER_TRAPPED_CHEST = named("trigger_trapped_chest");
    public static final net.minecraft.resources.ResourceLocation OPEN_ENDERCHEST = named("open_enderchest");
    public static final net.minecraft.resources.ResourceLocation ENCHANT_ITEM = named("enchant_item");
    public static final net.minecraft.resources.ResourceLocation PLAY_RECORD = named("play_record");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_FURNACE = named("interact_with_furnace");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_CRAFTING_TABLE = named("interact_with_crafting_table");
    public static final net.minecraft.resources.ResourceLocation SLEEP_IN_BED = named("sleep_in_bed");
    public static final net.minecraft.resources.ResourceLocation OPEN_SHULKER_BOX = named("open_shulker_box");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_BLAST_FURNACE = named("interact_with_blast_furnace");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_SMOKER = named("interact_with_smoker");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_LECTERN = named("interact_with_lectern");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_CAMPFIRE = named("interact_with_campfire");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_CARTOGRAPHY_TABLE = named("interact_with_cartography_table");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_LOOM = named("interact_with_loom");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_STONECUTTER = named("interact_with_stonecutter");
    public static final net.minecraft.resources.ResourceLocation BELL_RING = named("bell_ring");
    public static final net.minecraft.resources.ResourceLocation RAID_TRIGGER = named("raid_trigger");
    public static final net.minecraft.resources.ResourceLocation RAID_WIN = named("raid_win");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_ANVIL = named("interact_with_anvil");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_GRINDSTONE = named("interact_with_grindstone");
    public static final net.minecraft.resources.ResourceLocation TARGET_HIT = named("target_hit");
    public static final net.minecraft.resources.ResourceLocation INTERACT_WITH_SMITHING_TABLE = named("interact_with_smithing_table");
    public static final StatType<net.minecraft.world.entity.EntityType<?>> ENTITY_KILLED = namedKind("killed");
    public static final StatType<net.minecraft.world.entity.EntityType<?>> ENTITY_KILLED_BY = namedKind("killed_by");

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.Registry<net.minecraft.resources.ResourceLocation> custom() {
        return (net.minecraft.core.Registry<net.minecraft.resources.ResourceLocation>) net.minecraft.core.registries.BuiltInRegistries.CUSTOM_STAT;
    }

    private static StatType<net.minecraft.world.item.Item> items(String id) {
        return new StatType<>(net.minecraft.core.registries.BuiltInRegistries.ITEM, id);
    }

    public Stats() {}

    private static net.minecraft.resources.ResourceLocation named(String id) {
        return net.minecraft.resources.ResourceLocation.withDefaultNamespace(id);
    }

    private static StatType<net.minecraft.world.entity.EntityType<?>> namedKind(String id) {
        return new StatType<>(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE, id);
    }
}
