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

    static String ask(String question) {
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
                if (id(w[1]).equals("minecraft:light")) info = info.substring(0, info.lastIndexOf(' ') + 1) + value(w[1], "level");
                if (id(w[1]).equals("minecraft:furnace")) info = info.substring(0, info.lastIndexOf(' ') + 1) + (value(w[1], "lit").equals("true") ? "13" : "0");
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
