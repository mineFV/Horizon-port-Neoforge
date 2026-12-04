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
 * A mod's block models drawn through a model loader of its own, which Horizon doesn't have ("unknown loader ...; only
 * its elements are drawn", and such a model has none): for the loaders this tool knows, the model is written with the
 * elements the loader draws when the block entity gives it no data, as plain elements, and an item drawn by the mod's
 * own renderer (`builtin/entity`) from its block's model gets that model.
 *
 * Known: Mekanism's `mekanism:energy_cube` (EnergyCubeModelLoader and EnergyCubeBakedModel, read with javap in
 * Mekanism 10.7.19): the loader reads the groups `frame` and, for each relative side, `<side>LEDs` and `<side>Port`;
 * the baked model draws the frame, and for each side its LEDs unlit when the side is inactive, its port too when it is
 * active, its LEDs lit (another part of their texture, full bright) when energy goes out there. Without model data
 * every side is inactive: the frame and the six sides' unlit LEDs. Its item (RenderEnergyCubeItem) draws that block
 * model with the side states its stored configuration gives, then the energy core: here, the model without data.
 */
final class Models {
    private Models() {}

    /** Each model loader known, with the groups of elements it draws when the block entity gives no data. */
    static final Map<String, List<String>> STATIC = Map.of(
            "mekanism:energy_cube", List.of("frame", "bottomLEDs", "topLEDs", "frontLEDs", "backLEDs", "rightLEDs", "leftLEDs"));

    /** The groups of a known loader's model that aren't elements of Minecraft's: they go, the static ones as `elements`. */
    static final Map<String, List<String>> GROUPS = Map.of(
            "mekanism:energy_cube", List.of("frame", "bottomLEDs", "topLEDs", "frontLEDs", "backLEDs", "rightLEDs", "leftLEDs",
                    "bottomPort", "topPort", "frontPort", "backPort", "rightPort", "leftPort"));

    /** The files rewritten, by their path in the package, and what was done, said once each. */
    record Rewritten(Map<String, byte[]> files, List<String> notes) {}

    /** The models of `content` (assets/<namespace>/models/...) drawn through a known loader, rewritten, and the items drawn from them. */
    static Rewritten rewrite(Map<String, Path> content) throws IOException {
        Map<String, String> fileOf = new TreeMap<>();
        Map<String, Map<String, Object>> models = new TreeMap<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String id = modelId(e.getKey());
            if (id == null) continue;
            if (read(e.getValue()) instanceof Map<?, ?> m) {
                models.put(id, Json.object(m));
                fileOf.put(id, e.getKey());
            }
        }
        Map<String, byte[]> files = new TreeMap<>();
        List<String> notes = new ArrayList<>();
        // The models with a known loader, written with their static elements.
        Map<String, String> rewritten = new TreeMap<>();
        for (Map.Entry<String, Map<String, Object>> e : models.entrySet()) {
            String loader = Json.text(e.getValue(), "loader");
            if (loader == null || !STATIC.containsKey(loader)) continue;
            Map<String, Object> out = new LinkedHashMap<>(e.getValue());
            List<Object> elements = new ArrayList<>(Json.array(out.get("elements")));
            for (String group : STATIC.get(loader)) elements.addAll(Json.array(out.get(group)));
            out.remove("loader");
            for (String group : GROUPS.get(loader)) out.remove(group);
            out.put("elements", elements);
            files.put(fileOf.get(e.getKey()), (Json.write(out) + "\n").getBytes(StandardCharsets.UTF_8));
            rewritten.put(e.getKey(), loader);
        }
        if (!rewritten.isEmpty()) {
            notes.add(rewritten.size() + " model" + (rewritten.size() == 1 ? "" : "s") + " drawn through " + String.join(", ", new java.util.TreeSet<>(rewritten.values()))
                    + ", written with the elements its loader draws without the block entity's data (" + String.join(", ", rewritten.keySet()) + ")");
        }
        // The items the mod draws itself from such a block model: given that model.
        List<String> items = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> e : models.entrySet()) {
            String id = e.getKey();
            int slash = id.indexOf(":item/");
            if (slash < 0 || !"builtin/entity".equals(Json.text(e.getValue(), "parent"))) continue;
            String item = id.substring(0, slash) + ":" + id.substring(slash + ":item/".length());
            String block = blockModel(content, item);
            if (block == null || !reaches(block, rewritten, models)) continue;
            Map<String, Object> out = new LinkedHashMap<>(e.getValue());
            out.put("parent", block);
            files.put(fileOf.get(id), (Json.write(out) + "\n").getBytes(StandardCharsets.UTF_8));
            items.add(item);
        }
        if (!items.isEmpty()) {
            notes.add(items.size() + " item" + (items.size() == 1 ? "" : "s") + " the mod draws itself from its block's model given that model (" + String.join(", ", items)
                    + "); what its renderer adds (the side configuration's ports and LEDs, an energy core) isn't drawn");
        }
        return new Rewritten(files, notes);
    }

    /** `assets/<ns>/models/<path>.json` as the model id `<ns>:<path>`; null for another file. */
    static String modelId(String file) {
        String[] parts = file.split("/", 4);
        if (parts.length != 4 || !parts[0].equals("assets") || !parts[2].equals("models") || !parts[3].endsWith(".json")) return null;
        return parts[1] + ":" + parts[3].substring(0, parts[3].length() - ".json".length());
    }

    /** The model of the first variant (or multipart entry) of the item's block's blockstate; null when there is none. */
    static String blockModel(Map<String, Path> content, String item) throws IOException {
        int colon = item.indexOf(':');
        Path file = content.get("assets/" + item.substring(0, colon) + "/blockstates/" + item.substring(colon + 1) + ".json");
        if (file == null || !(read(file) instanceof Map<?, ?> state)) return null;
        Object first = null;
        if (state.get("variants") instanceof Map<?, ?> variants && !variants.isEmpty()) first = variants.values().iterator().next();
        else if (state.get("multipart") instanceof List<?> parts && !parts.isEmpty() && parts.get(0) instanceof Map<?, ?> part) first = part.get("apply");
        if (first instanceof List<?> list) first = list.isEmpty() ? null : list.get(0);
        return first instanceof Map<?, ?> m && m.get("model") instanceof String model ? model : null;
    }

    /** Whether the model, or one of its parents, is one rewritten here. */
    private static boolean reaches(String model, Map<String, String> rewritten, Map<String, Map<String, Object>> models) {
        String id = model;
        for (int depth = 0; id != null && depth < 32; depth++) {
            if (!id.contains(":")) id = "minecraft:" + id;
            if (rewritten.containsKey(id)) return true;
            Map<String, Object> m = models.get(id);
            id = m == null ? null : Json.text(m, "parent");
        }
        return false;
    }

    private static Object read(Path file) throws IOException {
        try {
            return Json.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (Json.Invalid e) {
            return null;
        }
    }
}
