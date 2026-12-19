package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;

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
 *
 * Mekanism's `mekanism:data_based` (DATA_BASED) is written as the model it draws without data.
 *
 * And Mekanism's `mekanism:transmitter` (TransmitterLoader, TransmitterModel, TransmitterBakedModel,
 * TransmitterModelConfiguration and TileEntityTransmitter, read with javap in Mekanism 10.7.19), whose pieces depend on
 * the block entity's connections: see TRANSMITTER. Its model becomes the OBJ it wraps, read by NeoForge's obj loader
 * (which Horizon has), showing what the loader draws without data; each piece it draws with data is a model of its own,
 * which the package's block entity Part draws (lib.rs, block_entity_submit) from the connections the server sends.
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

    /**
     * Mekanism's transmitter loader. It reads an OBJ as NeoForge's obj loader does (`model`, `flip_v`...), and a second
     * one, `glass`, drawn translucent over a painted logistical transporter. The OBJ's objects are named `<side><TYPE>`
     * (TransmitterBakedModel.getPartName): a side by Direction's serialized name, a connection by ConnectionType's name.
     * Without model data (an item) the baked model draws the six `<side>NONE` objects, the centre's faces; with the
     * block entity's (TileEntityTransmitter.updateModelData: each side's Transmitter.getConnectionType), for each side
     * its connection's object, cut out (RenderType.cutout(); items Sheets.cutoutBlockSheet()). A side with no
     * connection whose perpendicular sides connect along one axis alone shows the texture `#side` on its centre face
     * (TransmitterModelConfiguration.getIconStatus and adjustTextureName), turned 270 degrees about the side's axis when
     * the second axis of the pair connects (ROTATE_270); never for a block whose model data is
     * TransmitterModelData.Diversion (DIVERSION).
     */
    static final String TRANSMITTER = "mekanism:transmitter";

    /**
     * Mekanism's `mekanism:data_based` loader (DataBasedModelLoader and DataBasedBakedModel, read with javap in Mekanism
     * 10.7.19): `no_data` names the model drawn without model data, or with none of the properties named by its other keys
     * (the QIO redstone adapter's `emitting`), each of which names the model drawn when the block entity's model data has
     * that property; the baked model draws the chosen one whole (quads, particle, render types). Written as its `no_data`
     * model.
     */
    static final String DATA_BASED = "mekanism:data_based";

    /** The sides, in Direction's order (ordinal: a transmitter's connection bits), by their serialized names. */
    static final List<String> SIDES = List.of("down", "up", "north", "south", "west", "east");

    /** Mekanism's ConnectionType, in its order (ordinal: what a transmitter saves in `connection`), by name. */
    static final List<String> CONNECTIONS = List.of("NORMAL", "PUSH", "PULL", "NONE");

    /** The blocks whose block entity's model data is Mekanism's Diversion data (TileEntityDiversionTransporter.initModelData). */
    static final Set<String> DIVERSION = Set.of("mekanism:diversion_transporter");

    /**
     * A block drawn through the transmitter loader by its block entity: the folder of its pieces' models (`<parts>/<side>_<type>`
     * for the object `<side><TYPE>`, `<parts>/<side>_none_side` with the texture `#side`, and `<parts>/empty`, its
     * block's model now), and whether its model data is the diversion transporter's.
     */
    record Transmitter(String block, String parts, boolean diversion) {}

    /** The files rewritten, by their path in the package, and what was done, said once each; the transmitters drawn by their block entity. */
    record Rewritten(Map<String, byte[]> files, List<String> notes, List<Transmitter> transmitters, List<Layered> layered) {}

    /**
     * A block entity drawn by a renderer of the mod's that draws an entity model layer, its block's own model drawing
     * nothing: the block, the layer (`<ns>:<model>#<layer>`, as Horizon's `bake_layer` names one), the texture its faces
     * take (`<ns>:<path>`, the content's `assets/<ns>/textures/<path>.png`), and its parts in the order the renderer draws
     * them, after turning it about the block's centre by minus its `facing`'s y rotation.
     */
    record Layered(String block, String layer, String sprite, List<String> parts) {}

    /**
     * The mod's renderers of that kind that the tool knows (read with javap in Mekanism 10.7.19): RenderPersonalChest bakes
     * the game's chest layer (`ModelLayers.CHEST`, its parts `bottom`, `lid` and `lock`), turns it about the block's
     * centre by minus its direction's `toYRot`, gives the lid and the lock the x rotation of the lid's openness (none while
     * no player has the chest open), and draws the lid, the lock and the bottom with `RenderType.entityCutout` of
     * `mekanism:textures/block/models/personal_chest.png`; the block's model is `mekanism:block/nothing`.
     */
    static final List<Layered> LAYERED = List.of(new Layered("mekanism:personal_chest", "minecraft:chest#main",
            "mekanism:block/models/personal_chest", List.of("lid", "lock", "bottom")));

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
            notes.add(rewritten.size() + " model" + (rewritten.size() == 1 ? "" : "s") + " drawn through " + String.join(", ", new TreeSet<>(rewritten.values()))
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
        // Mekanism's data-based models: the one drawn without data.
        List<String> dataBased = new ArrayList<>();
        for (Map.Entry<String, Map<String, Object>> e : models.entrySet()) {
            if (!DATA_BASED.equals(Json.text(e.getValue(), "loader")) || Json.text(e.getValue(), "no_data") == null) continue;
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("parent", Json.text(e.getValue(), "no_data"));
            files.put(fileOf.get(e.getKey()), bytes(out));
            dataBased.add(e.getKey());
        }
        if (!dataBased.isEmpty()) {
            notes.add(dataBased.size() + " model" + (dataBased.size() == 1 ? "" : "s") + " drawn through " + DATA_BASED + ", written as the model drawn without the block entity's data ("
                    + String.join(", ", dataBased) + "); the models drawn with it (a QIO redstone adapter emitting a signal: its lit one) aren't");
        }
        List<Transmitter> transmitters = transmitters(content, models, fileOf, files, notes);
        // The renderers drawing an entity model layer: those whose block and texture the content has.
        List<Layered> layered = new ArrayList<>();
        for (Layered l : LAYERED) {
            String[] block = l.block().split(":", 2), sprite = l.sprite().split(":", 2);
            if (content.containsKey("assets/" + block[0] + "/blockstates/" + block[1] + ".json")
                    && content.containsKey("assets/" + sprite[0] + "/textures/" + sprite[1] + ".png")) {
                layered.add(l);
                notes.add(l.block() + " drawn by its block entity as its renderer draws the model layer " + l.layer() + " (" + String.join(", ", l.parts())
                        + ") with " + l.sprite() + ", the lid closed: a lid opening isn't drawn");
            }
        }
        return new Rewritten(files, notes, transmitters, layered);
    }

    /**
     * The transmitter loader's models (TRANSMITTER): each written as the OBJ it wraps, through NeoForge's obj loader,
     * cut out, showing the six centre faces (what the loader draws without data: the items); its `glass` dropped. Each
     * block whose blockstate names one such model, unturned, for every state is drawn by its block entity: its pieces
     * written as models of their own, its blockstate naming the empty one (its particle texture kept).
     */
    private static List<Transmitter> transmitters(Map<String, Path> content, Map<String, Map<String, Object>> models, Map<String, String> fileOf,
            Map<String, byte[]> files, List<String> notes) throws IOException {
        Map<String, String> loaders = new TreeMap<>();
        for (Map.Entry<String, Map<String, Object>> e : models.entrySet()) {
            if (!TRANSMITTER.equals(Json.text(e.getValue(), "loader"))) continue;
            Map<String, Object> out = new LinkedHashMap<>(e.getValue());
            out.put("loader", "neoforge:obj");
            out.remove("glass");
            out.put("render_type", "minecraft:cutout");
            out.put("visibility", visibility(name -> name.endsWith("NONE")));
            files.put(fileOf.get(e.getKey()), bytes(out));
            loaders.put(e.getKey(), TRANSMITTER);
        }
        List<Transmitter> drawn = new ArrayList<>();
        if (loaders.isEmpty()) return drawn;
        List<String> undrawn = new ArrayList<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String block = blockstateId(e.getKey());
            if (block == null || !(read(e.getValue()) instanceof Map<?, ?> state)) continue;
            String model = onlyModel(state);
            if (model == null) {
                if (namesAny(state, loaders, models)) undrawn.add(block);
                continue;
            }
            if (!model.contains(":")) model = "minecraft:" + model;
            if (!reaches(model, loaders, models)) continue;
            String parts = parts(model);
            for (String side : SIDES) {
                for (String type : CONNECTIONS) files.put(modelFile(piece(parts, side, type)), bytes(piece(model, Map.of(), side + type)));
                files.put(modelFile(parts + "/" + side + "_none_side"), bytes(piece(model, Map.of("center_" + side, "#side"), side + "NONE")));
            }
            files.put(modelFile(parts + "/empty"), bytes(piece(model, Map.of(), null)));
            Map<String, Object> out = new LinkedHashMap<>(Json.object(state));
            Map<String, Object> variants = new LinkedHashMap<>(Json.object(out.get("variants")));
            for (String key : variants.keySet()) variants.put(key, Map.of("model", parts + "/empty"));
            out.put("variants", variants);
            files.put(e.getKey(), bytes(out));
            drawn.add(new Transmitter(block, parts, DIVERSION.contains(block)));
        }
        notes.add(loaders.size() + " model" + (loaders.size() == 1 ? "" : "s") + " drawn through " + TRANSMITTER + " (" + String.join(", ", loaders.keySet())
                + "), written as the OBJ it wraps, through NeoForge's obj loader, showing what the loader draws without data (an item: the centre); "
                + drawn.size() + " block" + (drawn.size() == 1 ? "" : "s") + " drawn by their block entity, a model for each piece, as the connections the server sends give them"
                + " (lib.rs); not drawn: a painted logistical transporter's glass, what a transmitter carries (the mod's renderers), the opaque textures of"
                + " Mekanism's client setting opaqueTransmitters (off unless the player turns it on)");
        if (!undrawn.isEmpty()) notes.add(undrawn.size() + " block" + (undrawn.size() == 1 ? "" : "s") + " whose blockstate turns a transmitter's model or names several,"
                + " drawn as the model without data (" + String.join(", ", undrawn) + ")");
        return drawn;
    }

    /**
     * The model of a transmitter's piece, the object `<side><TYPE>` of its OBJ: `<parts>/<side>_<type>`, in lower case as a
     * resource's path is (Horizon refuses a content file named otherwise).
     */
    static String piece(String parts, String side, String type) {
        return parts + "/" + side + "_" + type.toLowerCase(Locale.ROOT);
    }

    /** The folder of a transmitter model's pieces: `<ns>:horizon_port/<path>`. */
    static String parts(String model) {
        int colon = model.indexOf(':');
        return model.substring(0, colon) + ":horizon_port/" + model.substring(colon + 1);
    }

    /**
     * A piece of a transmitter model: the model, these textures over its own, showing the object `shown` alone (none
     * when null), every object named (a model's `visibility` is merged with its parents', the closest winning).
     */
    private static Map<String, Object> piece(String model, Map<String, String> textures, String shown) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("parent", model);
        if (!textures.isEmpty()) m.put("textures", new TreeMap<>(textures));
        m.put("visibility", visibility(name -> name.equals(shown)));
        return m;
    }

    /** A transmitter OBJ's `visibility`: each of its objects, shown when `shown` says so. */
    private static Map<String, Object> visibility(Predicate<String> shown) {
        Map<String, Object> v = new LinkedHashMap<>();
        for (String side : SIDES) for (String type : CONNECTIONS) v.put(side + type, shown.test(side + type));
        return v;
    }

    /**
     * The model every variant of a blockstate names, as it is: null for a multipart, several models, a weighted list, or
     * a variant turned or with anything else than its model (a block entity's draw isn't turned with it).
     */
    static String onlyModel(Map<?, ?> state) {
        if (state.containsKey("multipart") || !(state.get("variants") instanceof Map<?, ?> variants) || variants.isEmpty()) return null;
        String model = null;
        for (Object v : variants.values()) {
            if (!(v instanceof Map<?, ?> m) || m.size() != 1 || !(m.get("model") instanceof String name)) return null;
            if (model != null && !model.equals(name)) return null;
            model = name;
        }
        return model;
    }

    /** Whether some model a blockstate names (its variants' or its multipart's, weighted or not) is one of `rewritten` or reaches one. */
    private static boolean namesAny(Map<?, ?> state, Map<String, String> rewritten, Map<String, Map<String, Object>> models) {
        List<Object> found = new ArrayList<>();
        if (state.get("variants") instanceof Map<?, ?> variants) found.addAll(variants.values());
        if (state.get("multipart") instanceof List<?> parts) for (Object p : parts) if (p instanceof Map<?, ?> m) found.add(m.get("apply"));
        for (Object f : found) {
            for (Object one : f instanceof List<?> list ? list : List.of(f == null ? Map.of() : f)) {
                if (one instanceof Map<?, ?> m && m.get("model") instanceof String model && reaches(model, rewritten, models)) return true;
            }
        }
        return false;
    }

    /** `assets/<ns>/blockstates/<path>.json` as the block `<ns>:<path>`; null for another file. */
    static String blockstateId(String file) {
        String[] parts = file.split("/", 4);
        if (parts.length != 4 || !parts[0].equals("assets") || !parts[2].equals("blockstates") || !parts[3].endsWith(".json")) return null;
        return parts[1] + ":" + parts[3].substring(0, parts[3].length() - ".json".length());
    }

    /** The file of the model `<ns>:<path>`. */
    static String modelFile(String model) {
        int colon = model.indexOf(':');
        return "assets/" + model.substring(0, colon) + "/models/" + model.substring(colon + 1) + ".json";
    }

    private static byte[] bytes(Map<String, Object> model) {
        return (Json.write(model) + "\n").getBytes(StandardCharsets.UTF_8);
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
