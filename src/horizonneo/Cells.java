package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The shape of the blocks that fill the other cells of a mod's larger ones: Mekanism's bounding blocks, the upper half of a seismic vibrator or all a digital miner is but its middle. In NeoForge such a block
 * says the shape of the one it belongs to, as it stands from its own cell; Horizon has a block's shape by its state alone, and theirs has none: one aimed through them, and walked through them. So their state has
 * one property more, which says of what they are which cell; the package sets it as they are put there (SdkRust), and the mod's Java never sees it (without_arms).
 */
final class Cells {
    private Cells() {}

    static final String PROPERTY = "horizon_cell";
    static final String NONE = "none";
    /** How far a shape may stand out of its own cell without being in the next: Mekanism's logistical sorter does by a pixel. */
    private static final double OUT = 0.0626;

    /** A larger block, what its state says then ("facing=north", commas between), a cell of it from its own, and the property's value there. */
    record Cell(String block, String when, int x, int y, int z, String value) {}

    record Made(Map<String, byte[]> files, List<String> fillers, List<Cell> cells) {
        /** For types.rs. */
        String table() {
            StringBuilder b = new StringBuilder("/// The mod's blocks that fill the other cells of its larger ones, and what these are: a block, what its state says then, a cell from its own, and the property of the filler's\n"
                    + "/// state by which it has its shape there (Cells.java).\npub const FILLERS: &[&str] = &[");
            for (int i = 0; i < fillers.size(); i++) b.append(i == 0 ? "" : ", ").append(Machines.rust(fillers.get(i)));
            b.append("];\npub const CELLS: &[(&str, &str, [i32; 3], &str)] = &[\n");
            for (Cell c : cells) {
                b.append("    (").append(Machines.rust(c.block())).append(", ").append(Machines.rust(c.when())).append(", [").append(c.x()).append(", ").append(c.y()).append(", ").append(c.z()).append("], ")
                        .append(Machines.rust(c.value())).append("),\n");
            }
            return b.append("];\n").toString();
        }
    }

    /** The block files of the fillers with their shapes: those of the mod's blocks (`entities`: those that have a block entity) that have none in any state. */
    static Made of(Map<String, Path> resources, Map<String, byte[]> made, Set<String> entities) throws IOException {
        Map<String, Map<String, Object>> blocks = new TreeMap<>();
        Set<String> all = new java.util.TreeSet<>(resources.keySet());
        all.addAll(made.keySet());
        for (String file : all) {
            String[] parts = file.split("/", 5);
            if (parts.length != 5 || !parts[0].equals("data") || !parts[2].equals("horizon") || !parts[3].equals("block") || !parts[4].endsWith(".json")) continue;
            String text = made.containsKey(file) ? new String(made.get(file), StandardCharsets.UTF_8) : Files.readString(resources.get(file));
            try {
                blocks.put(parts[1] + ":" + parts[4].substring(0, parts[4].length() - 5), Json.object(Json.parse(text)));
            } catch (Json.Invalid e) {
                throw new IOException(file + " can't be read: " + e.getMessage());
            }
        }
        List<String> fillers = new ArrayList<>();
        blocks.forEach((id, file) -> {
            if (entities.contains(id) && file.get("shapes") instanceof Map<?, ?> s && s.size() == 1 && List.of().equals(s.get("default"))) fillers.add(id);
        });
        if (fillers.isEmpty()) return new Made(Map.of(), List.of(), List.of());
        List<Cell> cells = new ArrayList<>();
        Map<List<List<Double>>, String> shapes = new LinkedHashMap<>();
        blocks.forEach((id, file) -> {
            for (Map.Entry<String, List<List<Double>>> state : byState(file).entrySet()) cells(id, state.getKey(), state.getValue(), shapes, cells);
        });
        if (cells.isEmpty()) return new Made(Map.of(), List.of(), List.of());
        Map<String, byte[]> files = new TreeMap<>();
        for (String filler : fillers) {
            Map<String, Object> file = new LinkedHashMap<>(blocks.get(filler)), values = new LinkedHashMap<>();
            values.put(NONE, List.of());
            shapes.forEach((shape, name) -> values.put(name, shape));
            Map<String, Object> properties = new LinkedHashMap<>(Json.object(file.get("state_properties"))), defaults = new LinkedHashMap<>(Json.object(file.get("default_state")));
            properties.put(PROPERTY, new TreeMap<>(Map.of("type", "enum", "values", new ArrayList<>(values.keySet()))));
            defaults.put(PROPERTY, NONE);
            file.put("state_properties", properties);
            file.put("default_state", defaults);
            Map<String, Object> by = new LinkedHashMap<>();
            by.put("property", PROPERTY);
            by.put("values", values);
            file.put("shapes", by);
            files.put("data/" + filler.substring(0, filler.indexOf(':')) + "/horizon/block/" + filler.substring(filler.indexOf(':') + 1) + ".json", (Json.write(file) + "\n").getBytes(StandardCharsets.UTF_8));
        }
        return new Made(files, fillers, cells);
    }

    /** The cells a shape is in beside its own, each with the shape as it stands from there. */
    private static void cells(String block, String when, List<List<Double>> shape, Map<List<List<Double>>, String> shapes, List<Cell> cells) {
        if (shape.isEmpty()) return;
        int[] from = new int[3], to = new int[3];
        for (int i = 0; i < 3; i++) {
            int axis = i;
            from[i] = (int) Math.floor(shape.stream().mapToDouble(b -> b.get(axis)).min().orElseThrow() + OUT);
            to[i] = (int) Math.ceil(shape.stream().mapToDouble(b -> b.get(axis + 3)).max().orElseThrow() - OUT);
        }
        for (int y = from[1]; y < to[1]; y++) {
            for (int z = from[2]; z < to[2]; z++) {
                for (int x = from[0]; x < to[0]; x++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    double[] by = {x, y, z};
                    List<List<Double>> there = new ArrayList<>();
                    for (List<Double> box : shape) {
                        List<Double> moved = new ArrayList<>();
                        for (int i = 0; i < 6; i++) moved.add(box.get(i) - by[i % 3]);
                        there.add(moved);
                    }
                    cells.add(new Cell(block, when, x, y, z, shapes.computeIfAbsent(there, k -> "c" + (shapes.size() + 1))));
                }
            }
        }
    }

    /** A block's shape by what its state says, of the properties it depends on alone ("" when on none); nothing for one that keeps its template's. */
    static Map<String, List<List<Double>>> byState(Map<String, Object> file) {
        Map<String, List<List<Double>>> out = new LinkedHashMap<>();
        if (!(file.get("shapes") instanceof Map<?, ?> table)) return out;
        List<String> properties = new ArrayList<>();
        if (table.get("property") instanceof String one) properties.add(one);
        for (Object p : Json.array(table.get("properties"))) properties.add((String) p);
        Map<String, Object> values = Json.object(table.get("values"));
        // Every state there is, by those properties.
        List<List<String>> states = new ArrayList<>(List.of(List.of()));
        for (String p : properties) {
            Map<String, Object> declared = Json.object(Json.object(file.get("state_properties")).get(p));
            List<String> can = new ArrayList<>();
            for (Object v : Json.array(declared.get("values"))) can.add(String.valueOf(v));
            // The template's own, or a boolean.
            if (can.isEmpty() && "boolean".equals(declared.get("type"))) can.addAll(List.of("true", "false"));
            if (can.isEmpty()) for (String key : values.keySet()) if (!can.contains(key.split(",", -1)[properties.indexOf(p)])) can.add(key.split(",", -1)[properties.indexOf(p)]);
            List<List<String>> more = new ArrayList<>();
            for (List<String> s : states) {
                for (String v : can) {
                    List<String> with = new ArrayList<>(s);
                    with.add(v);
                    more.add(with);
                }
            }
            states = more;
        }
        Map<List<String>, List<List<Double>>> shapes = new LinkedHashMap<>();
        for (List<String> s : states) shapes.put(s, boxes(values.getOrDefault(String.join(",", s), table.get("default"))));
        List<Integer> depends = new ArrayList<>();
        for (int i = 0; i < properties.size(); i++) {
            int at = i;
            Map<List<String>, List<List<Double>>> without = new LinkedHashMap<>();
            boolean same = shapes.entrySet().stream().allMatch(e -> {
                List<String> others = new ArrayList<>(e.getKey());
                others.remove(at);
                return without.computeIfAbsent(others, k -> e.getValue()).equals(e.getValue());
            });
            if (!same) depends.add(i);
        }
        shapes.forEach((s, shape) -> {
            StringBuilder when = new StringBuilder();
            for (int i : depends) when.append(when.length() == 0 ? "" : ",").append(properties.get(i)).append('=').append(s.get(i));
            out.putIfAbsent(when.toString(), shape);
        });
        return out;
    }

    private static List<List<Double>> boxes(Object raw) {
        List<List<Double>> out = new ArrayList<>();
        for (Object box : Json.array(raw)) {
            List<Double> b = new ArrayList<>();
            for (Object d : Json.array(box)) b.add(((Number) d).doubleValue());
            out.add(b);
        }
        return out;
    }
}
