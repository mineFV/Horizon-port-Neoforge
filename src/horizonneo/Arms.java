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
 * The shape of a mod's transmitters (Mekanism's pipes and cables), arms and all. In NeoForge their block gives it from their block entity's connections; Horizon has a block's shape by its state alone. So
 * the content's states have one property more, which says which sides have an arm; the package sets it as the connections change (SdkRust, tick), and the mod's Java never sees it
 * (without_arms). An arm goes from the middle to its face, as wide as the middle is (Mekanism's BlockSmallTransmitter and BlockLargeTransmitter, SIDES); one that pushes or pulls has the shape
 * of a plain one here, its end a pixel wider in Mekanism.
 */
final class Arms {
    private Arms() {}

    static final String PROPERTY = "horizon_arms";
    /** Direction's order: down, up, north, south, west, east. */
    private static final String SIDES = "dunswe";

    /** The property's values, by the sides' bits. */
    static List<String> values() {
        List<String> all = new ArrayList<>();
        for (int bits = 0; bits < 64; bits++) {
            StringBuilder arms = new StringBuilder();
            for (int side = 0; side < 6; side++) if ((bits >> side & 1) != 0) arms.append(SIDES.charAt(side));
            all.add(bits == 0 ? "none" : arms.toString());
        }
        return all;
    }

    /** The transmitters' block files with their arms, by their path; those already `made` are taken from there. */
    static Map<String, byte[]> files(List<String> blocks, Map<String, Path> resources, Map<String, byte[]> made, List<String> without) throws IOException {
        Map<String, byte[]> out = new TreeMap<>();
        for (String block : blocks) {
            int colon = block.indexOf(':');
            String file = "data/" + block.substring(0, colon) + "/horizon/block/" + block.substring(colon + 1) + ".json";
            byte[] text = made.containsKey(file) ? made.get(file) : resources.containsKey(file) ? Files.readAllBytes(resources.get(file)) : null;
            Object with = null;
            try {
                if (text != null) with = armed(Json.object(Json.parse(new String(text, StandardCharsets.UTF_8))));
            } catch (Json.Invalid e) {
                throw new IOException(file + " can't be read: " + e.getMessage());
            }
            if (with == null) without.add(block);
            else out.put(file, (Json.write(with) + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return out;
    }

    /** A block's file with its arms; null when its shape isn't one box in the middle. */
    static Map<String, Object> armed(Map<String, Object> file) {
        if (!(file.get("shapes") instanceof Map<?, ?> shapes) || shapes.size() != 1 || !(shapes.get("default") instanceof List<?> boxes) || boxes.size() != 1 || file.containsKey("collision_shapes")) return null;
        double[] middle = new double[6];
        for (int i = 0; i < 6; i++) middle[i] = ((Number) ((List<?>) boxes.get(0)).get(i)).doubleValue();
        for (int i = 0; i < 3; i++) if (middle[i] <= 0 || middle[i + 3] >= 1) return null;
        Map<String, Object> values = new LinkedHashMap<>();
        List<String> names = values();
        for (int bits = 0; bits < 64; bits++) {
            List<Object> all = new ArrayList<>();
            all.add(boxes.get(0));
            for (int side = 0; side < 6; side++) {
                if ((bits >> side & 1) == 0) continue;
                // The axis: y, z, x, two sides each, the lower first.
                int axis = new int[] {1, 2, 0}[side / 2];
                double[] arm = middle.clone();
                if (side % 2 == 0) {
                    arm[axis] = 0;
                    arm[axis + 3] = middle[axis];
                } else {
                    arm[axis] = middle[axis + 3];
                    arm[axis + 3] = 1;
                }
                List<Object> box = new ArrayList<>();
                for (double v : arm) box.add(v);
                all.add(box);
            }
            values.put(names.get(bits), all);
        }
        Map<String, Object> out = new LinkedHashMap<>(file);
        Map<String, Object> properties = new LinkedHashMap<>(file.get("state_properties") instanceof Map<?, ?> p ? Json.object(p) : Map.of());
        properties.put(PROPERTY, new TreeMap<>(Map.of("type", "enum", "values", names)));
        out.put("state_properties", properties);
        Map<String, Object> defaults = new LinkedHashMap<>(file.get("default_state") instanceof Map<?, ?> d ? Json.object(d) : Map.of());
        defaults.put(PROPERTY, "none");
        out.put("default_state", defaults);
        Map<String, Object> by = new LinkedHashMap<>();
        by.put("property", PROPERTY);
        by.put("values", values);
        out.put("shapes", by);
        return out;
    }
}
