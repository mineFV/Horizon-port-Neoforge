package net.minecraft.world.level;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The stand-ins' world native (game/net/minecraft/world/level/HorizonAsk.java) on the JVM that runs the probe: compiled over
 * the model's class for `standins` alone. No world answers until the probe opens one: a small one, which keeps the blocks
 * set in it and says of the game's what the probe was told Horizon says (GameBlocksProbe.BLOCKS), as lib.rs answers them.
 */
public final class HorizonAsk {
    private HorizonAsk() {}

    /** Each block's "states" answer and its "stateinfo", by id; null while no world answers. */
    private static Map<String, String[]> known;
    private static final Map<String, String> BLOCKS = new HashMap<>();
    private static final java.util.Set<String> WATER = java.util.Set.of("minecraft:bubble_column", "minecraft:kelp", "minecraft:kelp_plant", "minecraft:seagrass", "minecraft:tall_seagrass");
    /** The game rules by Minecraft 26.3's names, and what the world was told (game events), a line each. */
    private static final Map<String, String> RULES = new java.util.HashMap<>();

    static {
        // Horizon's defaults, by its names (1.21.1's own values: essais' explore Constants2).
        for (String rule : ("show_advancement_messages=true fire_spread_radius_around_player=128 mob_griefing=true keep_inventory=false spawn_mobs=true mob_drops=true projectiles_can_break_blocks=true block_drops=true entity_drops=true command_block_output=true natural_health_regeneration=true advance_time=true log_admin_commands=true show_death_messages=true random_tick_speed=3 send_command_feedback=true reduced_debug_info=false spectators_generate_chunks=true respawn_radius=10 elytra_movement_check=true max_entity_cramming=24 advance_weather=true limited_crafting=false max_command_sequence_length=65536 max_command_forks=65536 max_block_modifications=32768 raids=true spawn_phantoms=true immediate_respawn=false players_nether_portal_default_delay=80 players_nether_portal_creative_delay=1 drowning_damage=true fall_damage=true fire_damage=true freeze_damage=true spawn_patrols=true spawn_wandering_traders=true spawn_wardens=true forgive_dead_players=true universal_anger=false players_sleeping_percentage=100 block_explosion_drop_decay=true mob_explosion_drop_decay=true tnt_explosion_drop_decay=false max_snow_accumulation_height=1 water_source_conversion=true lava_source_conversion=false global_sound_events=true spread_vines=true ender_pearls_vanish_on_death=true").split(" ")) RULES.put(rule.substring(0, rule.indexOf('=')), rule.substring(rule.indexOf('=') + 1));
    }
    public static final StringBuilder HEARD = new StringBuilder();
    /** What the probe's player threw, and the levels of experience Horizon says they have (StationProbe). */
    public static final StringBuilder THROWN = new StringBuilder();
    public static int levels;
    /** An empty world for the probe's menus: air everywhere, every rule off (StationProbe). */
    public static boolean empty;
    /** What items are as food, by id: "-" for one that isn't here. */
    private static final Map<String, String> FOODS = new HashMap<>();

    /** Opens the world: each block's id, "states" answer and "stateinfo", spaces between; the rules and the foods, "name=value". */
    public static void open(String[] blocks, String[] rules, String[] foods) {
        for (String f : foods) FOODS.put(f.substring(0, f.indexOf('=')), f.substring(f.indexOf('=') + 1));
        known = new LinkedHashMap<>();
        for (String b : blocks) {
            String[] parts = b.split(" ", 3);
            known.put(parts[0], new String[] {parts[1], parts[2]});
        }
        for (String r : rules) RULES.put(r.substring(0, r.indexOf('=')), r.substring(r.indexOf('=') + 1));
    }

    public static void close() {
        known = null;
        BLOCKS.clear();
    }

    /** The damage types the probe names, as the game's data has them, and what of its tags it asks (EntityProbe). */
    private static final Map<String, String> HARMS = new HashMap<>(Map.of("generic", "{\"message_id\":\"generic\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0}",
            "mob_attack", "{\"message_id\":\"mob\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.1}",
            "arrow", "{\"message_id\":\"arrow\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.1}",
            "in_fire", "{\"message_id\":\"inFire\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.1,\"effects\":\"burning\"}",
            "fall", "{\"message_id\":\"fall\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0,\"death_message_type\":\"fall_variants\"}",
            "bad_respawn_point", "{\"message_id\":\"badRespawnPoint\",\"scaling\":\"always\",\"exhaustion\":0.1,\"death_message_type\":\"intentional_game_design\"}"));

    static {
        for (String harm : new String[] {"on_fire onFire 0.0 burning", "lava lava 0.1 burning", "generic_kill genericKill 0.0", "stalagmite stalagmite 0.0", "out_of_world outOfWorld 0.0", "player_attack player 0.1", "drown drown 0.0 drowning", "sweet_berry_bush sweetBerryBush 0.1 poking"}) {
            String[] of = harm.split(" ");
            HARMS.put(of[0], "{\"message_id\":\"" + of[1] + "\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":" + of[2] + (of.length > 3 ? ",\"effects\":\"" + of[3] + "\"" : "") + "}");
        }
    }

    private static final java.util.Set<String> TAGGED = java.util.Set.of("generic panic_causes",
            "out_of_world bypasses_resistance", "generic_kill bypasses_resistance", "drown no_impact", "arrow always_kills_armor_stands", "out_of_world bypasses_invulnerability", "generic_kill bypasses_invulnerability",
            "drown wither_immune_to", "in_fire is_fire", "on_fire is_fire", "lava is_fire", "arrow is_projectile", "player_attack can_break_armor_stand", "bad_respawn_point is_explosion",
            "in_fire panic_environmental_causes", "lava panic_environmental_causes", "on_fire panic_environmental_causes", "on_fire bypasses_shield", "drown bypasses_shield", "generic bypasses_shield",
            "fall bypasses_shield", "stalagmite bypasses_shield", "out_of_world bypasses_shield", "generic_kill bypasses_shield", "bad_respawn_point always_hurts_ender_dragons", "player_attack is_player_attack",
            "fall is_fall", "stalagmite is_fall", "drown is_drowning", "out_of_world bypasses_wolf_armor", "generic_kill bypasses_wolf_armor", "drown bypasses_wolf_armor", "on_fire burns_armor_stands",
            "bad_respawn_point avoids_guardian_thorns", "bad_respawn_point no_knockback", "in_fire no_knockback", "on_fire no_knockback", "lava no_knockback", "drown no_knockback", "fall no_knockback",
            "out_of_world no_knockback", "generic no_knockback", "stalagmite no_knockback", "generic_kill no_knockback", "in_fire panic_causes", "lava panic_causes", "on_fire panic_causes", "arrow panic_causes",
            "mob_attack panic_causes", "player_attack panic_causes", "on_fire bypasses_armor", "drown bypasses_armor", "generic bypasses_armor", "fall bypasses_armor", "stalagmite bypasses_armor",
            "out_of_world bypasses_armor", "generic_kill bypasses_armor", "in_fire ignites_armor_stands", "out_of_world always_most_significant_fall");

    /** The enchantments EnchantProbe asks, what the game's data say of them by the items it asks of. */
    private static final Map<String, String> ENCHANTS = Map.of(
            "sharpness", enchant("sharpness", "\"minecraft:diamond_sword\",\"minecraft:diamond_axe\"", "\"minecraft:diamond_sword\"", 10, 5, 1, 11, 21, 11, 1, "mainhand", "", "{}"),
            "looting", enchant("looting", "\"minecraft:diamond_sword\"", null, 2, 3, 15, 9, 65, 9, 4, "mainhand", "", "{}"),
            "mending", enchant("mending", "\"minecraft:diamond_sword\"", null, 2, 1, 25, 25, 75, 25, 4, "any", "", "{}"),
            "silk_touch", enchant("silk_touch", "\"minecraft:diamond_axe\",\"minecraft:diamond_pickaxe\"", null, 1, 1, 15, 0, 65, 0, 8, "mainhand", "\"minecraft:fortune\",\"minecraft:silk_touch\"", "{}"),
            "fortune", enchant("fortune", "\"minecraft:diamond_axe\",\"minecraft:diamond_pickaxe\"", null, 2, 3, 15, 9, 65, 9, 4, "mainhand", "\"minecraft:fortune\",\"minecraft:silk_touch\"", "{}"),
            "binding_curse", enchant("binding_curse", "\"minecraft:iron_helmet\"", null, 1, 1, 25, 0, 50, 0, 8, "armor", "", "{\"minecraft:prevent_armor_change\":{}}"),
            "flame", enchant("flame", "\"minecraft:bow\"", null, 2, 1, 20, 0, 50, 0, 4, "mainhand", "", "{\"minecraft:projectile_spawned\":[{\"effect\":{\"type\":\"minecraft:ignite\",\"duration\":100.0}}]}"));
    /** Those of a bow's and a crossbow's (ShotProbe): what each does to a number. */
    private static final Map<String, String> SHOTS = Map.of("power", shot("power", 5, "damage", linear(1, 0.5), "add"), "punch", shot("punch", 2, "knockback", linear(1, 1), "add"),
            "infinity", shot("infinity", 1, "ammo_use", "0.0", "set"), "multishot", shot("multishot", 1, "projectile_count", linear(2, 2), "add"),
            "piercing", shot("piercing", 4, "projectile_piercing", linear(1, 1), "add"), "quick_charge", shot("quick_charge", 3, "crossbow_charge_time", linear(-0.25, -0.25), "add"));

    private static String linear(double base, double more) {
        return "{\"type\":\"minecraft:linear\",\"base\":" + base + ",\"per_level_above_first\":" + more + "}";
    }

    private static String shot(String name, int most, String what, String value, String how) {
        String one = "{\"effect\":{\"type\":\"minecraft:" + how + "\",\"value\":" + value + "}" + (what.equals("ammo_use") ? ",\"requirements\":{\"condition\":\"minecraft:match_tool\",\"predicate\":{\"items\":\"minecraft:arrow\"}}" : "") + "}";
        String more = name.equals("multishot") ? ",\"minecraft:projectile_spread\":[{\"effect\":{\"type\":\"minecraft:add\",\"value\":" + linear(10, 10) + "}}]" : "";
        String effects = "{\"minecraft:" + what + "\":" + (what.equals("crossbow_charge_time") ? "{\"type\":\"minecraft:add\",\"value\":" + value + "}" : "[" + one + "]") + more + "}";
        return enchant(name, "\"minecraft:bow\"", null, 2, most, 20, 0, 50, 0, 4, "mainhand", "", effects);
    }

    private static String enchant(String name, String on, String first, int weight, int most, int min, int minPer, int max, int maxPer, int anvil, String slot, String without, String effects) {
        return "{\"description\":{\"translate\":\"enchantment.minecraft." + name + "\"},\"supported_items\":[" + on + "]" + (first == null ? "" : ",\"primary_items\":[" + first + "]") + ",\"weight\":" + weight + ",\"max_level\":" + most
                + ",\"min_cost\":{\"base\":" + min + ",\"per_level_above_first\":" + minPer + "},\"max_cost\":{\"base\":" + max + ",\"per_level_above_first\":" + maxPer + "},\"anvil_cost\":" + anvil + ",\"slots\":[\"" + slot + "\"]"
                + (without.isEmpty() ? "" : ",\"exclusive_set\":[" + without + "]") + ",\"effects\":" + effects + "}";
    }

    public static net.minecraft.nbt.Tag tag(String question) {
        if (visitor == null || !question.startsWith("inventory ")) return null;
        net.minecraft.nbt.CompoundTag all = new net.minecraft.nbt.CompoundTag();
        all.putInt("selected", 0);
        if (many <= 0) return all;
        net.minecraft.nbt.CompoundTag one = new net.minecraft.nbt.CompoundTag();
        one.putString("id", held);
        one.putInt("count", many);
        all.put("0", one);
        return all;
    }

    /** The config files the mod's own code wrote again (ConfigFiles). */
    private static final Map<String, String> SAVED = new HashMap<>();

    public static String saved(String file) {
        return SAVED.get(file);
    }

    public static String ask(String question) {
        if (question.startsWith("configsave ")) {
            SAVED.put(question.substring(11, question.indexOf('\n')), question.substring(question.indexOf('\n') + 1));
            return "true";
        }
        if (question.startsWith("resource minecraft:damage_type/")) return "=" + HARMS.get(question.substring(31, question.length() - 5));
        if (question.startsWith("resource minecraft:enchantment/")) return SHOTS.containsKey(question.substring(31, question.length() - 5)) ? "=" + SHOTS.get(question.substring(31, question.length() - 5)) : ENCHANTS.containsKey(question.substring(31, question.length() - 5)) ? "=" + ENCHANTS.get(question.substring(31, question.length() - 5)) : "-";
        if (question.startsWith("resource ")) return "-";
        if (question.startsWith("intag damage_type ")) return String.valueOf(TAGGED.contains(question.substring(18).replace("minecraft:", "")));
        if (question.startsWith("drop ")) {
            String[] of = question.split(" ", 4);
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:\\{components:\\{(.*)\\},|\\{)count:(\\d+),id:\"([^\"]*)\"\\}").matcher(of[3]);
            if (!m.matches()) throw new IllegalStateException(of[3]);
            String more = m.group(1) == null ? "" : m.group(1);
            THROWN.append(m.group(2)).append(' ').append(m.group(3)).append(more.contains("custom_name") ? " '" + more.replaceAll(".*custom_name\":'\"([^\"]*)\"'.*", "$1") + "'" : "")
                    .append(more.contains("minecraft:damage") ? " worn " + more.replaceAll(".*minecraft:damage\":(\\d+).*", "$1") : "").append(of[2].equals("true") ? " by them" : "").append("; ");
            return "true";
        }
        if (question.startsWith("levels ")) return String.valueOf(levels);
        if (question.startsWith("givelevels ")) {
            levels = Math.max(0, levels + Integer.parseInt(question.split(" ")[2]));
            return "true";
        }
        if (question.startsWith("repairs ")) return String.valueOf(question.equals("repairs minecraft:diamond_sword minecraft:diamond"));
        if (question.startsWith("sees ")) return sees(question.split(" "));
        if (visitor != null && (question.contains(" p") || question.equals("entity 7") || question.equals("entityname 7") || question.equals("entitymore 7"))) {
            String said = visitor(question.split(" "));
            if (said != null) return said;
        }
        // A player the probe made, at the world's corner, and those of a level with no one in it (InventoryProbe, AttachmentProbe): with no world open too.
        if (question.equals("players")) return visitor == null ? "" : ask("entity p" + VISITOR);
        if (question.startsWith("entity ") && !question.startsWith("entity p")) {
            // A dead one lies there for a second.
            ROWS.values().removeIf(r -> r.health <= 0 && net.minecraft.world.entity.HorizonEntities.known(r.id) instanceof net.minecraft.world.entity.LivingEntity it && it.deathTime >= 20);
            for (Row r : ROWS.values()) if (question.equals("entity " + r.id) || question.equals("entity u" + new java.util.UUID(r.most, r.least))) return r.line();
            return "-";
        }
        if (question.startsWith("entity ")) {
            java.util.UUID who = java.util.UUID.fromString(question.substring(8));
            return "7 minecraft:player " + who.getMostSignificantBits() + " " + who.getLeastSignificantBits() + " _PLA" + " 0".repeat(9);
        }
        if (question.startsWith("entitymore ") && ROWS.containsKey(Integer.valueOf(question.substring(11)))) return ROWS.get(Integer.valueOf(question.substring(11))).more();
        if (question.startsWith("entitymore ")) return "0 ".repeat(8) + "-1 300 300 0 " + Float.floatToRawIntBits(20) + " " + Float.floatToRawIntBits(20) + " 0 player";
        if (empty && question.startsWith("block ")) return "minecraft:air";
        if (empty && question.startsWith("gamerule ")) return "false";
        if (empty && question.startsWith("levelevent ")) return "true";
        if (empty && question.startsWith("awardrecipes ")) return "0";
        if (question.startsWith("gamerule ")) return RULES.get(question.substring(9));
        if (known == null) return null;
        String[] w = question.split(" ");
        Row row = w.length > 1 && w[1].matches("[0-9]+") ? ROWS.get(Integer.valueOf(w[1])) : null;
        if (row != null || w[0].equals("addown") || w[0].equals("summon") || w[0].equals("entitiesin")) return entities(question, w, row);
        String at = w.length > 3 ? w[1] + " " + w[2] + " " + w[3] : "";
        switch (w[0]) {
            case "block":
                return BLOCKS.getOrDefault(at, "minecraft:air");
            case "states":
                return known.containsKey(w[1]) ? known.get(w[1])[0] : null;
            case "stateinfo":
                String info = known.get(id(w[1]))[1];
                // A light's is its level, a furnace's 13 when lit: the others' one for all their states.
                String[] of = info.split(" ");
                if (id(w[1]).equals("minecraft:light")) of[2] = value(w[1], "level");
                if (id(w[1]).equals("minecraft:furnace")) of[2] = value(w[1], "lit").equals("true") ? "13" : "0";
                info = String.join(" ", of);
                return info;
            case "setblock":
                String was = BLOCKS.getOrDefault(at, "minecraft:air");
                if (was.equals(w[4])) return "false";
                BLOCKS.put(at, w[4]);
                halves(w, w[4], w.length > 5 ? Integer.parseInt(w[5]) : 0);
                return "true";
            case "set":
                String now = BLOCKS.getOrDefault(at, "minecraft:air");
                String then = now.replace(w[4] + "=" + value(now, w[4]), w[4] + "=" + w[5]);
                BLOCKS.put(at, then);
                halves(w, then, w.length > 6 ? Integer.parseInt(w[6]) : 0);
                return String.valueOf(!then.equals(now));
            case "removeblock":
            case "destroyblock":
                if (id(BLOCKS.getOrDefault(at, "minecraft:air")).endsWith("_door")) {
                    String half = w[1] + " " + (Integer.parseInt(w[2]) + (value(BLOCKS.get(at), "half").equals("lower") ? 1 : -1)) + " " + w[3];
                    if (id(BLOCKS.getOrDefault(half, "minecraft:air")).endsWith("_door")) BLOCKS.remove(half);
                }
                // The block of its fluid is left, as the game leaves it: no change where a source or a falling fluid stood.
                String there = BLOCKS.getOrDefault(at, "minecraft:air");
                String left = "minecraft:air";
                if (id(there).equals("minecraft:water") || id(there).equals("minecraft:lava")) left = id(there) + "[level=" + Math.min(8, Integer.parseInt(value(there, "level"))) + "]";
                else if (there.contains("waterlogged=true") || WATER.contains(id(there))) left = "minecraft:water[level=0]";
                BLOCKS.put(at, left);
                return String.valueOf(!left.equals(there));
            case "gameevent":
                HEARD.append(question.substring(10)).append('\n');
                return "true";
            case "dimension":
                return "minecraft:overworld";
            case "height":
                return "-64 384";
            case "dimensiontype":
                return "minecraft:overworld false true false " + Double.doubleToLongBits(1) + " false -64 384 384 0";
            case "permission":
                return "0";
            case "inborder":
            case "loaded":
                return "true";
            // What stops one there, of the few ShownProbe walks through: whole ones, a chest, snow a layer less than it is deep, stairs' lower half.
            case "shape":
                String what = id(w[5]);
                // What it looks like is what one meets, but of glass, seen through.
                if (w[4].equals("visual")) return what.equals("minecraft:glass") ? "" : ask("shape " + at + " collision " + w[5]);
                if (java.util.Set.of("minecraft:glass", "minecraft:clay", "minecraft:moss_block", "minecraft:podzol").contains(what)) return "0 0 0 1 1 1";
                if (what.equals("minecraft:mud")) return w[4].equals("collision") ? "0 0 0 1 0.875 1" : "0 0 0 1 1 1";
                if (what.equals("minecraft:oak_slab")) return value(w[5], "type").equals("bottom") ? "0 0 0 1 0.5 1" : value(w[5], "type").equals("top") ? "0 0.5 0 1 1 1" : "0 0 0 1 1 1";
                if (what.equals("minecraft:cactus")) return w[4].equals("collision") ? "0.0625 0 0.0625 0.9375 0.9375 0.9375" : "0.0625 0 0.0625 0.9375 1 0.9375";
                if (what.equals("minecraft:torch")) return w[4].equals("collision") ? "" : "0.375 0 0.375 0.625 0.625 0.625";
                if (what.equals("minecraft:sweet_berry_bush") && !w[4].equals("collision")) return value(w[5], "age").equals("0") ? "0.1875 0 0.1875 0.8125 0.5 0.8125" : value(w[5], "age").equals("3") ? "0 0 0 1 1 1" : "0.0625 0 0.0625 0.9375 1 0.9375";
                if (java.util.Set.of("minecraft:stone", "minecraft:furnace", "minecraft:glowstone", "minecraft:bedrock", "minecraft:oak_log", "minecraft:barrier").contains(what)) return "0 0 0 1 1 1";
                if (what.equals("minecraft:chest")) return "0.0625 0 0.0625 0.9375 0.875 0.9375";
                if (what.equals("minecraft:oak_stairs")) return "0 0 0 1 0.5 1;" + (value(w[5], "facing").equals("east") ? "0.5 0.5 0 1 1 1" : "0 0.5 0 1 1 0.5");
                if (what.equals("minecraft:repeater")) return "0 0 0 1 0.125 1";
                if (java.util.Set.of("minecraft:ice", "minecraft:magma_block", "minecraft:grass_block", "minecraft:dirt", "minecraft:slime_block", "minecraft:sand", "minecraft:oak_planks", "minecraft:white_wool", "minecraft:amethyst_block", "minecraft:hay_block").contains(what)) return "0 0 0 1 1 1";
                if (what.equals("minecraft:soul_sand")) return "0 0 0 1 0.875 1";
                if (what.equals("minecraft:honey_block")) return w[4].equals("collision") ? "0.0625 0 0.0625 0.9375 0.9375 0.9375" : "0 0 0 1 1 1";
                if (what.equals("minecraft:white_carpet")) return "0 0 0 1 0.0625 1";
                if (what.equals("minecraft:farmland")) return "0 0 0 1 0.9375 1";
                if (what.equals("minecraft:red_bed")) return "0 0.1875 0 1 0.5625 1";
                if (what.equals("minecraft:cobweb") || what.equals("minecraft:sweet_berry_bush") || what.equals("minecraft:vine") || what.equals("minecraft:bubble_column")) return "";
                if (what.equals("minecraft:oak_fence")) return w[4].equals("collision") ? "0.375 0 0.375 0.625 1.5 0.625" : "0.375 0 0.375 0.625 1 0.625";
                if (what.equals("minecraft:oak_door")) {
                    // Shut, across its block on the side it was put from; open, along the side of its hinge.
                    java.util.List<String> round = java.util.List.of("north", "east", "south", "west");
                    int facing = round.indexOf(value(w[5], "facing"));
                    if (value(w[5], "open").equals("true")) facing = (facing + (value(w[5], "hinge").equals("left") ? 1 : 3)) % 4;
                    return new String[] {"0 0 0.8125 1 1 1", "0 0 0 0.1875 1 1", "0 0 0 1 1 0.1875", "0.8125 0 0 1 1 1"}[facing];
                }
                return what.equals("minecraft:snow") && !value(w[5], "layers").equals("1") ? "0 0 0 1 " + (Integer.parseInt(value(w[5], "layers")) - 1) / 8.0 + " 1" : "";
            case "clip":
                return clip(w);
            case "sound":
                return "true";
            case "rainingat":
                return "false";
            case "difficulty":
                return "easy";
            case "isloaded":
                return "true";
            case "food":
                return FOODS.getOrDefault(w[1], "-");
            // What one's way is looked for in (BeingProbe): eight blocks each way; what a box meets, and all it may.
            case "cube":
                return cube(Integer.parseInt(w[1]), Integer.parseInt(w[2]), Integer.parseInt(w[3]));
            case "fluidsin":
                return fluids(w);
            case "collides":
                return String.valueOf(!boxes(w, true).isEmpty());
            case "boxes":
                return boxes(w, false);
            case "lights":
                return sky(Integer.parseInt(w[1]), Integer.parseInt(w[2]), Integer.parseInt(w[3])) + " 0";
            case "sturdy":
                // Whether its one box covers that side.
                String[] boxes = ask("shape " + at + " collision " + BLOCKS.getOrDefault(at, "minecraft:air")).split(" ");
                if (boxes.length != 6) return "false";
                double[] box = java.util.Arrays.stream(boxes).mapToDouble(Double::parseDouble).toArray();
                int which = java.util.List.of("west", "down", "north", "east", "up", "south").indexOf(w[4]);
                for (int i = 0; i < 3; i++) if (i != which % 3 && (box[i] > 0 || box[i + 3] < 1)) return "false";
                return String.valueOf(which < 3 ? box[which] == 0 : box[which] == 1);
            case "blocksof":
                return blocksOf(w);
            case "cracks":
                return "true";
            case "solidrender":
                return String.valueOf(java.util.Set.of("minecraft:stone", "minecraft:grass_block", "minecraft:dirt", "minecraft:magma_block", "minecraft:oak_log", "minecraft:soul_sand", "minecraft:furnace", "minecraft:glowstone", "minecraft:bedrock",
                        "minecraft:sand", "minecraft:oak_planks", "minecraft:white_wool", "minecraft:amethyst_block", "minecraft:hay_block").contains(id(w[1])));
            case "localdifficulty":
                return "1 " + Float.floatToRawIntBits(0.75F);
            case "cansee":
                return String.valueOf(ask("lights " + at).startsWith("15"));
            case "levelevent":
                return "true";
            case "time":
                return Long.toString(time);
            case "skydarken":
                return "0";
            case "blocksound":
                String heard = SOUNDS_AS.get(id(w[1]));
                if (heard != null) return Float.floatToRawIntBits(1) + " " + Float.floatToRawIntBits(1) + (" minecraft:block." + heard + ".break minecraft:block." + heard + ".step minecraft:block." + heard + ".place minecraft:block." + heard
                        + ".hit minecraft:block." + heard + ".fall");
                return Float.floatToRawIntBits(1) + " " + Float.floatToRawIntBits(1) + " minecraft:block.stone.break minecraft:block.stone.step minecraft:block.stone.place minecraft:block.stone.hit minecraft:block.stone.fall";
            default:
                return null;
        }
    }

    /** The game's time, as BeingProbe puts it. */
    public static long time;

    /** The one who comes (BeingProbe): where they stand, and what they hold; null for no one. */
    private static double[] visitor;
    private static String held;
    private static int many;
    private static final java.util.UUID VISITOR = java.util.UUID.fromString("41c82c87-7afb-4024-ba57-13d2c99cae77");

    public static void visit(double x, double y, double z, String item) {
        visitor = new double[] {x, y, z};
        held = item;
        many = item.isEmpty() ? 0 : 5;
    }

    public static void leaves() {
        visitor = null;
    }

    private static String visitor(String[] w) {
        switch (w[0]) {
            case "entity":
                if (!w[1].equals("p" + VISITOR) && !w[1].equals("7")) return null;
                StringBuilder b = new StringBuilder("7 minecraft:player " + VISITOR.getMostSignificantBits() + " " + VISITOR.getLeastSignificantBits() + " _PLA");
                for (double v : new double[] {visitor[0], visitor[1], visitor[2], visitor[0] - 0.3F, visitor[1], visitor[2] - 0.3F, visitor[0] + 0.3F, visitor[1] + 1.8F, visitor[2] + 0.3F}) b.append(' ').append(Double.doubleToRawLongBits(v));
                return b.toString();
            case "entitymore":
                return "0 ".repeat(7) + Float.floatToRawIntBits(1.62F) + " -1 300 300 0 " + Float.floatToRawIntBits(20) + " " + Float.floatToRawIntBits(20) + " 0 player";
            case "entityname":
                return "0 [Minecraft]";
            case "setslot":
                java.util.regex.Matcher left = java.util.regex.Pattern.compile("count:(\\d+)").matcher(String.join(" ", w));
                many = left.find() ? Integer.parseInt(left.group(1)) : 0;
                return "true";
            case "abilities":
                return "false false false false true";
            case "effects":
                return "";
            case "number":
                return "0";
            case "using":
                return "-";
            case "allied":
                return "false";
            // No one struck them, nor did they.
            case "attacker":
            case "struck":
            case "credit":
                return "-";
            case "attacked":
            case "struckat":
                return "0";
            default:
                return null;
        }
    }

    private static String eyes(String key) {
        if (key.startsWith("p")) return visitor[0] + " " + (visitor[1] + 1.62F) + " " + visitor[2];
        Row row = ROWS.get(Integer.valueOf(key));
        return row.at[0] + " " + (row.at[1] + LIVE.get(row.kind)[2]) + " " + row.at[2];
    }

    /** Whether no block is between their eyes. */
    private static String sees(String[] w) {
        return String.valueOf(clip(("clip " + eyes(w[1]) + " " + eyes(w[2])).split(" ")).equals("-"));
    }

    /** Those that touch push each other, as one's tick ends: Horizon does it of their bodies. */
    private static void pushes(Row one) {
        double[] box = one.box();
        for (Row other : ROWS.values()) {
            double[] there = other.box();
            boolean meets = other != one && other.lives() && one.lives() && other.health > 0 && one.health > 0;
            for (int i = 0; i < 3; i++) meets &= there[i] < box[i + 3] && there[i + 3] > box[i];
            if (!meets) continue;
            double x = one.at[0] - other.at[0], z = one.at[2] - other.at[2], far = Math.max(Math.abs(x), Math.abs(z));
            if (far < 0.01F) continue;
            far = Math.sqrt(far);
            double by = Math.min(1.0 / far, 1.0);
            x = x / far * by * 0.05F;
            z = z / far * by * 0.05F;
            other.at[5] -= x;
            other.at[7] -= z;
            one.at[5] += x;
            one.at[7] += z;
            net.minecraft.world.entity.HorizonEntities.takes(other.id);
            net.minecraft.world.entity.HorizonEntities.takes(one.id);
        }
    }

    /** A blow as the game deals it to one that wears nothing: its health goes down, it is pushed back, its Java is told, then of its death (the package's says.rs). */
    private static boolean harmed(Row row, String[] w) {
        if (!(net.minecraft.world.entity.HorizonEntities.known(row.id) instanceof net.minecraft.world.entity.LivingEntity it) || row.health <= 0) return false;
        float amount = Float.intBitsToFloat(Integer.parseInt(w[3]));
        net.minecraft.world.entity.Entity by = w[4].equals("-") ? null : w[4].startsWith("p") ? net.minecraft.world.entity.HorizonEntities.players(it.level()).get(0) : net.minecraft.world.entity.HorizonEntities.byNumber(Integer.parseInt(w[4]));
        boolean safe = it.tickCount - row.struck < 10;
        if (safe && amount <= row.blow) return false;
        float harm = safe ? amount - row.blow : amount;
        row.blow = amount;
        if (!safe) row.struck = it.tickCount;
        row.health = Math.max(0, row.health - harm);
        net.minecraft.world.damagesource.DamageSource source = new net.minecraft.world.damagesource.DamageSource(it.level().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                .getHolderOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, net.minecraft.resources.ResourceLocation.parse(w[2]))), by);
        if (by != null && !safe) {
            net.minecraft.world.phys.Vec3 away = new net.minecraft.world.phys.Vec3(by.getX() - it.getX(), 0.0, by.getZ() - it.getZ()).normalize().scale(0.4F);
            row.at[5] = row.at[5] / 2.0 - away.x;
            if (row.stands) row.at[6] = Math.min(0.4, row.at[6] / 2.0 + 0.4F);
            row.at[7] = row.at[7] / 2.0 - away.z;
        }
        it.horizonHarmed(source, harm);
        if (row.health <= 0) it.die(source);
        return true;
    }

    /** A door's other half opens and shuts with it, where the neighbours' shapes follow. */
    private static void halves(String[] w, String state, int flags) {
        if (!id(state).endsWith("_door") || (flags & 16) != 0) return;
        String half = w[1] + " " + (Integer.parseInt(w[2]) + (value(state, "half").equals("lower") ? 1 : -1)) + " " + w[3], other = BLOCKS.getOrDefault(half, "minecraft:air");
        if (id(other).equals(id(state))) BLOCKS.put(half, other.replace("open=" + value(other, "open"), "open=" + value(state, "open")));
    }

    private static String cube(int x, int y, int z) {
        java.util.List<String> names = new java.util.ArrayList<>();
        StringBuilder rows = new StringBuilder();
        for (int dy = 0; dy < 8; dy++) for (int dz = 0; dz < 8; dz++) for (int dx = 0; dx < 8; dx++) {
            String there = BLOCKS.getOrDefault((x + dx) + " " + (y + dy) + " " + (z + dz), "minecraft:air");
            if (!names.contains(there)) names.add(there);
            rows.append(rows.isEmpty() ? "" : ",").append("1:").append(names.indexOf(there));
        }
        return String.join(";", names) + "|" + rows;
    }

    /** The boxes of the blocks that one met there meets, or may: the first alone when that is enough. */
    /** What each of those that sound otherwise than stone is heard as. */
    private static final Map<String, String> SOUNDS_AS = Map.ofEntries(Map.entry("minecraft:sand", "sand"), Map.entry("minecraft:oak_planks", "wood"), Map.entry("minecraft:white_wool", "wool"), Map.entry("minecraft:white_carpet", "wool"),
            Map.entry("minecraft:amethyst_block", "amethyst_block"), Map.entry("minecraft:grass_block", "grass"), Map.entry("minecraft:soul_sand", "soul_sand"), Map.entry("minecraft:snow", "snow"),
            Map.entry("minecraft:powder_snow", "powder_snow"), Map.entry("minecraft:honey_block", "honey_block"), Map.entry("minecraft:slime_block", "slime_block"), Map.entry("minecraft:hay_block", "grass"),
            Map.entry("minecraft:cobweb", "cobweb"), Map.entry("minecraft:red_bed", "wood"), Map.entry("minecraft:farmland", "gravel"), Map.entry("minecraft:dirt", "gravel"), Map.entry("minecraft:sweet_berry_bush", "sweet_berry_bush"));

    /** Where there is powder snow in it, after a "|": it stops some alone. */
    private static String snow(double[] in) {
        StringBuilder b = new StringBuilder();
        for (int x = net.minecraft.util.Mth.floor(in[0]); x <= net.minecraft.util.Mth.floor(in[3]); x++) for (int y = net.minecraft.util.Mth.floor(in[1]); y <= net.minecraft.util.Mth.floor(in[4]); y++) {
            for (int z = net.minecraft.util.Mth.floor(in[2]); z <= net.minecraft.util.Mth.floor(in[5]); z++) {
                if (BLOCKS.getOrDefault(x + " " + y + " " + z, "").equals("minecraft:powder_snow")) b.append(b.isEmpty() ? "|" : " ").append(x).append(' ').append(y).append(' ').append(z);
            }
        }
        return b.toString();
    }

    private static String boxes(String[] w, boolean one) {
        double[] in = new double[6];
        for (int i = 0; i < 6; i++) in[i] = Double.parseDouble(w[1 + i]);
        net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(in[0], in[1], in[2], in[3], in[4], in[5]);
        StringBuilder b = new StringBuilder();
        for (int x = net.minecraft.util.Mth.floor(in[0]) - 1; x <= net.minecraft.util.Mth.floor(in[3]) + 1; x++) for (int y = net.minecraft.util.Mth.floor(in[1]) - 1; y <= net.minecraft.util.Mth.floor(in[4]) + 1; y++) {
            for (int z = net.minecraft.util.Mth.floor(in[2]) - 1; z <= net.minecraft.util.Mth.floor(in[5]) + 1; z++) {
                String there = BLOCKS.getOrDefault(x + " " + y + " " + z, "minecraft:air");
                if (there.equals("minecraft:air")) continue;
                String shape = ask("shape " + x + " " + y + " " + z + " collision " + there);
                if (shape == null || shape.isEmpty()) continue;
                for (String part : shape.split(";")) {
                    String[] v = part.split(" ");
                    double[] d = new double[6];
                    for (int i = 0; i < 6; i++) d[i] = Double.parseDouble(v[i]) + (i % 3 == 0 ? x : i % 3 == 1 ? y : z);
                    if (!box.intersects(d[0], d[1], d[2], d[3], d[4], d[5])) continue;
                    for (double e : d) b.append(b.isEmpty() ? "" : " ").append(e);
                    if (one) return b.toString();
                }
            }
        }
        return one ? b.toString() : b + snow(in);
    }

    /** How deep in water or lava one's box is, from its feet. */
    private static String fluids(String[] w) {
        double[] box = new double[6];
        for (int i = 0; i < 6; i++) box[i] = Double.parseDouble(w[1 + i]);
        Map<String, Double> deep = new java.util.TreeMap<>();
        for (int x = net.minecraft.util.Mth.floor(box[0]); x < net.minecraft.util.Mth.ceil(box[3]); x++) for (int y = net.minecraft.util.Mth.floor(box[1]); y < net.minecraft.util.Mth.ceil(box[4]); y++) {
            for (int z = net.minecraft.util.Mth.floor(box[2]); z < net.minecraft.util.Mth.ceil(box[5]); z++) {
                String kind = wet(x + " " + y + " " + z);
                if (kind == null) continue;
                double top = y + (kind.equals(wet(x + " " + (y + 1) + " " + z)) ? 1.0F : 8.0F / 9.0F);
                if (top >= box[1]) deep.merge(kind, top - box[1], Math::max);
            }
        }
        StringBuilder b = new StringBuilder();
        deep.forEach((kind, how) -> b.append(b.isEmpty() ? "" : ";").append(kind).append(' ').append(how));
        return b.toString();
    }

    /** Which fluid is there: a bubble column is water. */
    private static String wet(String at) {
        String kind = id(BLOCKS.getOrDefault(at, "minecraft:air"));
        return kind.equals("minecraft:bubble_column") ? "minecraft:water" : kind.equals("minecraft:water") || kind.equals("minecraft:lava") ? kind : null;
    }

    /** The entities a mod added (OwnEntityProbe), by number: what Horizon's world keeps of each. */
    private static final Map<Integer, Row> ROWS = new LinkedHashMap<>();
    private static int last = 100;

    /** Those that live: how wide and high, and where their eyes are. */
    private static final Map<String, float[]> LIVE = Map.of("horizonprobe:pet", new float[] {0.9F, 1.4F, 1.3F}, "horizonprobe:beast", new float[] {0.9F, 1.4F, 1.3F}, "horizonprobe:tamed", new float[] {0.6F, 0.85F, 0.85F * 0.85F},
            "horizonprobe:foe", new float[] {0.6F, 1.95F, 1.74F});

    private static final class Row {
        int id = ++last;
        String kind;
        long most;
        long least;
        /** x y z yaw pitch and its motion. */
        double[] at = new double[8];
        double health = 20;
        /** Its last blow: how strong, and at which of its own ticks: for ten of them only a stronger one harms it, by what it has more. */
        float blow;
        int struck = -1000;
        final Map<String, Double> attributes = new HashMap<>(Map.of("minecraft:max_health", 20.0, "minecraft:movement_speed", 0.7, "minecraft:follow_range", 16.0, "minecraft:burning_time", 1.0,
                "minecraft:knockback_resistance", 0.0, "minecraft:gravity", 0.08, "minecraft:step_height", 0.6, "minecraft:safe_fall_distance", 3.0));

        Row() {
            attributes.putAll(Map.of("minecraft:fall_damage_multiplier", 1.0, "minecraft:water_movement_efficiency", 0.0, "minecraft:movement_efficiency", 0.0, "minecraft:scale", 1.0));
        }

        final Map<String, String> numbers = new HashMap<>();
        int fire = -1;
        int air = 300;
        boolean stands;

        private boolean lives() {
            return LIVE.containsKey(kind);
        }

        private double[] box() {
            float[] size = LIVE.getOrDefault(kind, new float[] {0.25F, 0.25F, 0.2125F});
            // As its Java says it is now: a young one is smaller (the package's entity_size).
            net.minecraft.world.entity.Entity its = LIVE.containsKey(kind) ? net.minecraft.world.entity.HorizonEntities.known(id) : null;
            if (its != null) size = new float[] {its.getBbWidth(), its.getBbHeight(), its.getEyeHeight()};
            double half = size[0] / 2, high = size[1];
            return new double[] {at[0] - half, at[1], at[2] - half, at[0] + half, at[1] + high, at[2] + half};
        }

        String line() {
            StringBuilder b = new StringBuilder().append(id).append(' ').append(kind).append(' ').append(most).append(' ').append(least).append(!lives() ? " _A" : health > 0 ? " _LMA" : " _LM");
            for (int i = 0; i < 3; i++) b.append(' ').append(Double.doubleToRawLongBits(at[i]));
            for (double v : box()) b.append(' ').append(Double.doubleToRawLongBits(v));
            return b.toString();
        }

        String more() {
            StringBuilder b = new StringBuilder();
            for (int i = 5; i < 8; i++) b.append(Double.doubleToRawLongBits(at[i])).append(' ');
            for (float v : new float[] {(float) at[3], (float) at[4], 0, 0, LIVE.getOrDefault(kind, new float[] {0.25F, 0.25F, 0.2125F})[2]}) b.append(Float.floatToRawIntBits(v)).append(' ');
            return b.append(fire) + " " + air + " 300 0 " + Float.floatToRawIntBits((float) health) + " " + Float.floatToRawIntBits(attributes.get("minecraft:max_health").floatValue()) + " 0 neutral";
        }
    }

    private static String entities(String question, String[] w, Row row) {
        switch (w[0]) {
            // One of the game's, as a command summons it: its own number, its saved data's UUID.
            case "summon":
                java.util.regex.Matcher who = java.util.regex.Pattern.compile("UUID:\\[I;(-?\\d+),(-?\\d+),(-?\\d+),(-?\\d+)\\]").matcher(question);
                if (!who.find()) return "false";
                Row summoned = new Row();
                summoned.kind = w[1];
                summoned.most = Long.parseLong(who.group(1)) << 32 | Long.parseLong(who.group(2)) & 0xFFFFFFFFL;
                summoned.least = Long.parseLong(who.group(3)) << 32 | Long.parseLong(who.group(4)) & 0xFFFFFFFFL;
                for (int i = 0; i < 3; i++) summoned.at[i] = Double.parseDouble(w[2 + i]);
                ROWS.put(summoned.id, summoned);
                return "true";
            case "addown":
                Row made = new Row();
                made.kind = w[1];
                made.most = Long.parseLong(w[2]);
                made.least = Long.parseLong(w[3]);
                for (int i = 0; i < 8; i++) made.at[i] = Double.parseDouble(w[4 + i]);
                ROWS.put(made.id, made);
                return Integer.toString(made.id);
            case "entitiesin":
                StringBuilder b = new StringBuilder();
                for (Row r : ROWS.values()) {
                    double[] box = r.box();
                    boolean meets = true;
                    for (int i = 0; i < 3; i++) meets &= box[i] < Double.parseDouble(w[4 + i]) && box[i + 3] > Double.parseDouble(w[1 + i]);
                    if (meets) b.append(r.line()).append('\n');
                }
                return b.toString();
            case "moveown":
                for (int i = 0; i < 8; i++) row.at[i] = Double.parseDouble(w[2 + i]);
                return "true";
            case "number":
                return row.numbers.getOrDefault(w[2], "0");
            case "setnumber":
                row.numbers.put(w[2], w[3]);
                return "true";
            case "fire":
                row.fire = Integer.parseInt(w[2]);
                return "true";
            case "teleport":
                for (int i = 0; i < 3; i++) row.at[i] = Double.parseDouble(w[2 + i]);
                return "true";
            case "puppet":
                return "true";
            case "follow":
                for (int i = 0; i < 5; i++) row.at[i] = Double.parseDouble(w[2 + i]);
                for (int i = 0; i < 3; i++) row.at[5 + i] = Double.parseDouble(w[9 + i]);
                row.stands = w[8].equals("true");
                pushes(row);
                return "true";
            case "motion":
                for (int i = 0; i < 3; i++) row.at[5 + i] = Double.parseDouble(w[2 + i]);
                return "true";
            case "air":
                row.air = Integer.parseInt(w[2]);
                return "true";
            case "effects":
                return "";
            case "entityevent":
            case "swing":
            case "settarget":
            case "aggressive":
            case "lefthand":
            case "noai":
                return "true";
            case "allied":
            case "leashed":
                return "false";
            case "entityname":
                return "0 [" + row.kind + "]";
            case "size":
            case "setbaby":
                return "true";
            case "lefthanded":
                return "false";
            case "hurt":
                return String.valueOf(harmed(row, w));
            case "discard":
                ROWS.remove(row.id);
                return "true";
            case "attribute":
            case "attributebase":
                Double value = row.attributes.get(w[2]);
                return value == null ? null : Long.toString(Double.doubleToRawLongBits(value));
            case "setattributebase":
                row.attributes.put(w[2], Double.longBitsToDouble(Long.parseLong(w[3])));
                return "true";
            case "health":
                row.health = Float.intBitsToFloat(Integer.parseInt(w[2]));
                return "true";
            case "ridden":
            case "riders":
            case "rider":
            case "nogoals":
            case "navmalus":
            case "navfloat":
            case "lookat":
            case "jump":
                return "";
            case "target":
            case "ownsaved":
                return "-";
            case "climbing":
            case "floats":
                return "false";
            default:
                throw new IllegalStateException("the probe's world: " + question);
        }
    }

    /** What a line meets first among the blocks put there, by their shapes ("shape"). */
    private static String clip(String[] w) {
        net.minecraft.world.phys.Vec3 from = new net.minecraft.world.phys.Vec3(Double.parseDouble(w[1]), Double.parseDouble(w[2]), Double.parseDouble(w[3]));
        net.minecraft.world.phys.Vec3 to = new net.minecraft.world.phys.Vec3(Double.parseDouble(w[4]), Double.parseDouble(w[5]), Double.parseDouble(w[6]));
        net.minecraft.world.phys.BlockHitResult nearest = null;
        for (Map.Entry<String, String> e : BLOCKS.entrySet()) {
            if (e.getValue().equals("minecraft:air")) continue;
            String[] at = e.getKey().split(" ");
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(Integer.parseInt(at[0]), Integer.parseInt(at[1]), Integer.parseInt(at[2]));
            net.minecraft.world.phys.BlockHitResult hit = net.minecraft.world.level.block.HorizonGameBlocks.state(e.getValue()).getCollisionShape(null, pos).clip(from, to, pos);
            if (hit != null && (nearest == null || hit.getLocation().distanceToSqr(from) < nearest.getLocation().distanceToSqr(from))) nearest = hit;
        }
        if (nearest == null) return "-";
        net.minecraft.world.phys.Vec3 there = nearest.getLocation();
        return nearest.getBlockPos().getX() + " " + nearest.getBlockPos().getY() + " " + nearest.getBlockPos().getZ() + " " + nearest.getDirection().getSerializedName() + " " + Double.doubleToRawLongBits(there.x) + " "
                + Double.doubleToRawLongBits(there.y) + " " + Double.doubleToRawLongBits(there.z) + " " + nearest.isInside();
    }

    private static String id(String state) {
        return state.contains("[") ? state.substring(0, state.indexOf('[')) : state;
    }

    private static String value(String state, String property) {
        for (String pair : state.substring(state.indexOf('[') + 1, state.length() - 1).split(",")) if (pair.startsWith(property + "=")) return pair.substring(property.length() + 1);
        throw new IllegalStateException(state + " has no " + property);
    }

    private static final java.util.Set<String> DARK = java.util.Set.of("minecraft:stone", "minecraft:grass_block", "minecraft:dirt", "minecraft:magma_block", "minecraft:oak_log", "minecraft:soul_sand",
            "minecraft:sand", "minecraft:oak_planks", "minecraft:white_wool", "minecraft:amethyst_block", "minecraft:hay_block", "minecraft:mud", "minecraft:clay", "minecraft:podzol", "minecraft:moss_block");

    /** How much of the sky's light comes there: all of it in the open, a little less under what lets it through, one less at each step from there under what doesn't. */
    private static int sky(int x, int y, int z) {
        String here = BLOCKS.getOrDefault(x + " " + y + " " + z, "minecraft:air");
        if (DARK.contains(id(here))) return 0;
        java.util.Map<String, Integer> steps = new java.util.HashMap<>();
        java.util.ArrayDeque<int[]> next = new java.util.ArrayDeque<>();
        next.add(new int[] {x, y, z});
        steps.put(x + " " + y + " " + z, 0);
        int most = 0;
        while (!next.isEmpty()) {
            int[] at = next.poll();
            int far = steps.get(at[0] + " " + at[1] + " " + at[2]);
            if (15 - far <= most) continue;
            most = Math.max(most, open(at[0], at[1], at[2]) - far);
            for (int[] by : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                String key = (at[0] + by[0]) + " " + (at[1] + by[1]) + " " + (at[2] + by[2]);
                if (far > 14 || steps.containsKey(key) || DARK.contains(id(BLOCKS.getOrDefault(key, "minecraft:air")))) continue;
                steps.put(key, far + 1);
                next.add(new int[] {at[0] + by[0], at[1] + by[1], at[2] + by[2]});
            }
        }
        return most;
    }

    /** What comes straight down there. */
    private static int open(int x, int y, int z) {
        int light = 15;
        for (int up = y; up < y + 9; up++) {
            String there = id(BLOCKS.getOrDefault(x + " " + up + " " + z, "minecraft:air"));
            if (DARK.contains(there)) return 0;
            if (!there.equals("minecraft:air") && !there.startsWith("horizonprobe:")) light = 14;
        }
        return light;
    }

    /** Where some blocks are in the chunks of a box, as the package finds them (entities.rs, blocks_of). */
    private static String blocksOf(String[] w) {
        int[] box = {Integer.parseInt(w[1]), Integer.parseInt(w[2]), Integer.parseInt(w[3]), Integer.parseInt(w[4])};
        java.util.Set<String> ids = java.util.Set.of(w[5].split(","));
        java.util.List<int[]> all = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, String> e : BLOCKS.entrySet()) {
            if (!ids.contains(id(e.getValue()))) continue;
            int[] at = java.util.Arrays.stream(e.getKey().split(" ")).mapToInt(Integer::parseInt).toArray();
            if (at[0] >> 4 >= box[0] && at[0] >> 4 <= box[2] && at[2] >> 4 >= box[1] && at[2] >> 4 <= box[3]) all.add(at);
        }
        all.sort(java.util.Comparator.<int[]>comparingInt(a -> a[2] >> 4).thenComparingInt(a -> a[0] >> 4).thenComparingInt(a -> a[1] >> 4).thenComparingInt(a -> a[1]).thenComparingInt(a -> a[2]).thenComparingInt(a -> a[0]));
        return all.stream().map(a -> a[0] + " " + a[1] + " " + a[2]).collect(java.util.stream.Collectors.joining(" "));
    }
}
