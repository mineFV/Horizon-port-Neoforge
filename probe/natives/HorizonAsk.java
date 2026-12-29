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
    private static final Map<String, String> HARMS = Map.of("generic", "{\"message_id\":\"generic\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0}",
            "arrow", "{\"message_id\":\"arrow\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.1}",
            "in_fire", "{\"message_id\":\"inFire\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.1,\"effects\":\"burning\"}",
            "fall", "{\"message_id\":\"fall\",\"scaling\":\"when_caused_by_living_non_player\",\"exhaustion\":0.0,\"death_message_type\":\"fall_variants\"}",
            "bad_respawn_point", "{\"message_id\":\"badRespawnPoint\",\"scaling\":\"always\",\"exhaustion\":0.1,\"death_message_type\":\"intentional_game_design\"}");
    private static final java.util.Set<String> TAGGED = java.util.Set.of("in_fire is_fire", "arrow is_projectile", "generic bypasses_shield", "fall bypasses_shield");

    /** The enchantments EnchantProbe asks, what the game's data say of them by the items it asks of. */
    private static final Map<String, String> ENCHANTS = Map.of(
            "sharpness", enchant("sharpness", "\"minecraft:diamond_sword\",\"minecraft:diamond_axe\"", "\"minecraft:diamond_sword\"", 10, 5, 1, 11, 21, 11, 1, "mainhand", "", "{}"),
            "looting", enchant("looting", "\"minecraft:diamond_sword\"", null, 2, 3, 15, 9, 65, 9, 4, "mainhand", "", "{}"),
            "mending", enchant("mending", "\"minecraft:diamond_sword\"", null, 2, 1, 25, 25, 75, 25, 4, "any", "", "{}"),
            "silk_touch", enchant("silk_touch", "\"minecraft:diamond_axe\",\"minecraft:diamond_pickaxe\"", null, 1, 1, 15, 0, 65, 0, 8, "mainhand", "\"minecraft:fortune\",\"minecraft:silk_touch\"", "{}"),
            "fortune", enchant("fortune", "\"minecraft:diamond_axe\",\"minecraft:diamond_pickaxe\"", null, 2, 3, 15, 9, 65, 9, 4, "mainhand", "\"minecraft:fortune\",\"minecraft:silk_touch\"", "{}"),
            "binding_curse", enchant("binding_curse", "\"minecraft:iron_helmet\"", null, 1, 1, 25, 0, 50, 0, 8, "armor", "", "{\"minecraft:prevent_armor_change\":{}}"),
            "flame", enchant("flame", "\"minecraft:bow\"", null, 2, 1, 20, 0, 50, 0, 4, "mainhand", "", "{}"));

    private static String enchant(String name, String on, String first, int weight, int most, int min, int minPer, int max, int maxPer, int anvil, String slot, String without, String effects) {
        return "{\"description\":{\"translate\":\"enchantment.minecraft." + name + "\"},\"supported_items\":[" + on + "]" + (first == null ? "" : ",\"primary_items\":[" + first + "]") + ",\"weight\":" + weight + ",\"max_level\":" + most
                + ",\"min_cost\":{\"base\":" + min + ",\"per_level_above_first\":" + minPer + "},\"max_cost\":{\"base\":" + max + ",\"per_level_above_first\":" + maxPer + "},\"anvil_cost\":" + anvil + ",\"slots\":[\"" + slot + "\"]"
                + (without.isEmpty() ? "" : ",\"exclusive_set\":[" + without + "]") + ",\"effects\":" + effects + "}";
    }

    public static net.minecraft.nbt.Tag tag(String question) {
        return null;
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
        if (question.startsWith("resource minecraft:enchantment/")) return ENCHANTS.containsKey(question.substring(31, question.length() - 5)) ? "=" + ENCHANTS.get(question.substring(31, question.length() - 5)) : "-";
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
        // A player the probe made, at the world's corner, and those of a level with no one in it (InventoryProbe, AttachmentProbe): with no world open too.
        if (question.equals("players")) return "";
        if (question.startsWith("entity ") && !question.startsWith("entity p")) {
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
        if (row != null || w[0].equals("addown") || w[0].equals("entitiesin")) return entities(question, w, row);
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
                return "true";
            case "set":
                String now = BLOCKS.getOrDefault(at, "minecraft:air");
                String then = now.replace(w[4] + "=" + value(now, w[4]), w[4] + "=" + w[5]);
                BLOCKS.put(at, then);
                return String.valueOf(!then.equals(now));
            case "removeblock":
            case "destroyblock":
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
                if (java.util.Set.of("minecraft:stone", "minecraft:furnace", "minecraft:glowstone", "minecraft:bedrock", "minecraft:oak_log", "minecraft:barrier").contains(what)) return "0 0 0 1 1 1";
                if (what.equals("minecraft:chest")) return "0.0625 0 0.0625 0.9375 0.875 0.9375";
                if (what.equals("minecraft:oak_stairs")) return "0 0 0 1 0.5 1";
                if (what.equals("minecraft:repeater")) return "0 0 0 1 0.125 1";
                return what.equals("minecraft:snow") && !value(w[5], "layers").equals("1") ? "0 0 0 1 " + (Integer.parseInt(value(w[5], "layers")) - 1) / 8.0 + " 1" : "";
            case "clip":
                return "-";
            case "isloaded":
                return "true";
            case "food":
                return FOODS.getOrDefault(w[1], "-");
            default:
                return null;
        }
    }

    /** The entities a mod added (OwnEntityProbe), by number: what Horizon's world keeps of each. */
    private static final Map<Integer, Row> ROWS = new LinkedHashMap<>();
    private static int last = 100;

    private static final class Row {
        int id = ++last;
        String kind;
        long most;
        long least;
        /** x y z yaw pitch and its motion. */
        double[] at = new double[8];
        double health = 20;
        final Map<String, Double> attributes = new HashMap<>(Map.of("minecraft:max_health", 20.0, "minecraft:movement_speed", 0.7, "minecraft:follow_range", 16.0));

        private boolean lives() {
            return kind.equals("horizonprobe:pet");
        }

        private double[] box() {
            double half = (lives() ? 0.9F : 0.25F) / 2, high = lives() ? 1.4F : 0.25F;
            return new double[] {at[0] - half, at[1], at[2] - half, at[0] + half, at[1] + high, at[2] + half};
        }

        String line() {
            StringBuilder b = new StringBuilder().append(id).append(' ').append(kind).append(' ').append(most).append(' ').append(least).append(lives() ? " _LMA" : " _A");
            for (int i = 0; i < 3; i++) b.append(' ').append(Double.doubleToRawLongBits(at[i]));
            for (double v : box()) b.append(' ').append(Double.doubleToRawLongBits(v));
            return b.toString();
        }

        String more() {
            StringBuilder b = new StringBuilder();
            for (int i = 5; i < 8; i++) b.append(Double.doubleToRawLongBits(at[i])).append(' ');
            for (float v : new float[] {(float) at[3], (float) at[4], 0, 0, lives() ? 1.3F : 0.2125F}) b.append(Float.floatToRawIntBits(v)).append(' ');
            return b + "-1 300 300 0 " + Float.floatToRawIntBits((float) health) + " " + Float.floatToRawIntBits(attributes.get("minecraft:max_health").floatValue()) + " 0 neutral";
        }
    }

    private static String entities(String question, String[] w, Row row) {
        switch (w[0]) {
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
            case "teleport":
                for (int i = 0; i < 3; i++) row.at[i] = Double.parseDouble(w[2 + i]);
                return "true";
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

    private static String id(String state) {
        return state.contains("[") ? state.substring(0, state.indexOf('[')) : state;
    }

    private static String value(String state, String property) {
        for (String pair : state.substring(state.indexOf('[') + 1, state.length() - 1).split(",")) if (pair.startsWith(property + "=")) return pair.substring(property.length() + 1);
        throw new IllegalStateException(state + " has no " + property);
    }
}
