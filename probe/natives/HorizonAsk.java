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
    private static final Map<String, String> RULES = new HashMap<>();
    public static final StringBuilder HEARD = new StringBuilder();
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

    public static String ask(String question) {
        if (question.startsWith("resource minecraft:damage_type/")) return "=" + HARMS.get(question.substring(31, question.length() - 5));
        if (question.startsWith("resource minecraft:enchantment/")) return ENCHANTS.containsKey(question.substring(31, question.length() - 5)) ? "=" + ENCHANTS.get(question.substring(31, question.length() - 5)) : "-";
        if (question.startsWith("resource ")) return "-";
        if (question.startsWith("intag damage_type ")) return String.valueOf(TAGGED.contains(question.substring(18).replace("minecraft:", "")));
        // A player the probe made, at the world's corner, and those of a level with no one in it (InventoryProbe, AttachmentProbe): with no world open too.
        if (question.equals("players")) return "";
        if (question.startsWith("entity ")) {
            if (!question.startsWith("entity p")) return "-";
            java.util.UUID who = java.util.UUID.fromString(question.substring(8));
            return "7 minecraft:player " + who.getMostSignificantBits() + " " + who.getLeastSignificantBits() + " _PLA" + " 0".repeat(9);
        }
        if (question.startsWith("entitymore ")) return "0 ".repeat(8) + "-1 300 300 0 " + Float.floatToRawIntBits(20) + " " + Float.floatToRawIntBits(20) + " 0 player";
        if (known == null) return null;
        String[] w = question.split(" ");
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
            case "food":
                return FOODS.getOrDefault(w[1], "-");
            case "gamerule":
                return RULES.get(w[1]);
            default:
                return null;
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
