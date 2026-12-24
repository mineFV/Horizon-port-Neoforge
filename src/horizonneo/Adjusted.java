package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What the package changes of the content's blocks for what their own code says of them (SdkPack.BLOCK_USES), besides the transmitters' arms (Arms): one that holds water has it as Horizon's
 * blocks do; one whose faces aren't drawn beside its like is glass; one whose light its block entity gives has a light its code answers for.
 */
final class Adjusted {
    private Adjusted() {}

    /**
     * Mekanism's property for a fluid a block holds, whose values are the fluids it may: Horizon's blocks hold water alone, by the game's property, which says to Horizon what a bucket does with them, how
     * it flows out of them and is drawn; the mod's Java keeps its own (lib.rs, without_arms and ours). Lava, which Horizon has no block hold, isn't held.
     */
    static final String LOGGED = "fluid_logged";
    static final String WATER = "waterlogged";
    /**
     * The game's one plain block that holds water, by that property alone: what a bucket and a flow do of a block, Horizon knows by its template's class (SimpleWaterloggedBlock), not by the property a
     * block declares (seen in the game, 2026-12-24: the bucket poured beside).
     */
    static final String HOLDS_WATER = "minecraft:heavy_core";

    /** The files changed, by their path; those already `made` are taken from there. `logged` gets the blocks that hold water. */
    static Map<String, byte[]> files(Map<String, Integer> uses, Map<String, Path> resources, Map<String, byte[]> made, List<String> logged) throws IOException {
        Map<String, byte[]> out = new TreeMap<>();
        List<String> files = new ArrayList<>(resources.keySet());
        for (String file : made.keySet()) if (!resources.containsKey(file)) files.add(file);
        for (String file : files) {
            String[] parts = file.split("/", 5);
            if (parts.length != 5 || !parts[0].equals("data") || !parts[2].equals("horizon") || !parts[3].equals("block") || !file.endsWith(".json")) continue;
            String id = parts[1] + ":" + parts[4].substring(0, parts[4].length() - 5);
            Map<String, Object> block;
            try {
                block = new LinkedHashMap<>(Json.object(Json.parse(new String(made.containsKey(file) ? made.get(file) : Files.readAllBytes(resources.get(file)), StandardCharsets.UTF_8))));
            } catch (Json.Invalid e) {
                throw new IOException(file + " can't be read: " + e.getMessage());
            }
            int own = uses.getOrDefault(id, 0);
            boolean changed = watered(block);
            if (changed) logged.add(id);
            if ((own & SdkPack.SKIPS) != 0) {
                block.put("template", "minecraft:glass");
                changed = true;
            }
            if ((own & SdkPack.SHINES) != 0) {
                Map<String, Object> properties = new LinkedHashMap<>(block.get("properties") instanceof Map<?, ?> p ? Json.object(p) : Map.of());
                properties.put("dynamic_light", true);
                block.put("properties", properties);
                changed = true;
            }
            if (changed) out.put(file, (Json.write(block) + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return out;
    }

    /** A block that holds a fluid by the mod's property holds water by the game's; false for any other. */
    static boolean watered(Map<String, Object> block) {
        if (!(block.get("state_properties") instanceof Map<?, ?> p) || !(p.get(LOGGED) instanceof Map<?, ?> values) || !(values.get("values") instanceof List<?> all) || !all.contains("water")) return false;
        Map<String, Object> properties = new LinkedHashMap<>(Json.object(p));
        properties.remove(LOGGED);
        if (properties.isEmpty()) block.remove("state_properties");
        else block.put("state_properties", properties);
        Map<String, Object> defaults = new LinkedHashMap<>(block.get("default_state") instanceof Map<?, ?> d ? Json.object(d) : Map.of());
        defaults.remove(LOGGED);
        if (defaults.isEmpty()) block.remove("default_state");
        else block.put("default_state", defaults);
        // Its sounds are said: those of the template it had.
        Map<String, Object> own = new LinkedHashMap<>(block.get("properties") instanceof Map<?, ?> o ? Json.object(o) : Map.of());
        own.putIfAbsent("sounds", block.get("template"));
        block.put("properties", own);
        block.put("template", HOLDS_WATER);
        // The tables by several properties: what is said of one that holds nothing is said of each.
        for (String table : List.of("state_light", "shapes", "collision_shapes")) {
            if (!(block.get(table) instanceof Map<?, ?> t) || !(t.get("properties") instanceof List<?> by) || !by.contains(LOGGED)) continue;
            Map<String, Object> now = without(Json.object(t));
            if (now == null) block.remove(table);
            else block.put(table, now);
        }
        return true;
    }

    /** A table without the property, as it is for one that holds nothing; null when nothing is left to tell states apart by and it has no default. */
    private static Map<String, Object> without(Map<String, Object> table) {
        List<Object> by = new ArrayList<>(Json.array(table.get("properties")));
        int at = by.indexOf(LOGGED);
        by.remove(at);
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<String, Object> e : Json.object(table.get("values")).entrySet()) {
            List<String> key = new ArrayList<>(List.of(e.getKey().split(",", -1)));
            if (!key.remove(at).equals("empty")) continue;
            values.put(String.join(",", key), e.getValue());
        }
        Map<String, Object> out = new LinkedHashMap<>(table);
        out.remove("properties");
        out.remove("values");
        if (!values.isEmpty() && !by.isEmpty()) {
            out.put("properties", by);
            out.put("values", values);
        }
        return out.isEmpty() ? null : out;
    }
}
