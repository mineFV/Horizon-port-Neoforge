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
 * every side is inactive: the frame and the six sides' unlit LEDs. Here its model is the frame, and each side's pieces are models of their own, drawn by
 * its block entity from what the mod's Java says of its model data (lib.rs, looks.rs). Its item (RenderEnergyCubeItem) draws that block
 * model with the side states its stored configuration gives, then the energy core: ItemModels.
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

    static final String ENERGY_CUBE = "mekanism:energy_cube";

    /** Each model loader known, with the groups of elements it draws whatever its block entity says; the energy cube's sides are drawn by it (Sided). */
    static final Map<String, List<String>> STATIC = Map.of(
            ENERGY_CUBE, List.of("frame"));

    /** The groups of a known loader's model that aren't elements of Minecraft's: they go, the static ones as `elements`. */
    static final Map<String, List<String>> GROUPS = Map.of(
            ENERGY_CUBE, List.of("frame", "bottomLEDs", "topLEDs", "frontLEDs", "backLEDs", "rightLEDs", "leftLEDs",
                    "bottomPort", "topPort", "frontPort", "backPort", "rightPort", "leftPort"));

    /** Mekanism's RelativeSide, in its order, as the loader's groups name them. */
    static final List<String> RELATIVE = List.of("front", "left", "right", "back", "top", "bottom");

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
     * block's model now), and whether its model data is the diversion transporter's; the folder of its glass' pieces, named the same way, null for one without any.
     */
    record Transmitter(String block, String parts, boolean diversion, String glass) {}

    /**
     * A block drawn through the energy cube's loader, its sides by its block entity: the folder of their models (`<parts>/<side>_leds`, `_leds_lit`, `_port`, `_port_lit`), and how its
     * blockstate turns its model for each `facing`, about x then y in degrees.
     */
    record Sided(String block, String parts, Map<String, int[]> turns) {}

    /** The files rewritten, by their path in the package, and what was done, said once each; the transmitters drawn by their block entity; the blocks whose sides are. */
    record Rewritten(Map<String, byte[]> files, List<String> notes, List<Transmitter> transmitters, List<Layered> layered, List<Sided> sided, List<Tinted> tinted) {}

    /**
     * A block with a block entity some of whose faces take a colour (a `tintindex`): the mod's Java gives it (RegisterColorHandlersEvent.Block: Mekanism's fluid tanks' by their tier, its QIO
     * blocks' by their frequency), and Horizon asks a block's colour where no Java can be asked. So its block entity draws those faces, in the colour its data has (HorizonBridge.save), and its
     * blockstate names a model without them. For each of the blockstate's variants.
     */
    record Tinted(String block, List<Faces> faces) {}

    /**
     * The faces of one variant, by its key ("facing=north,active=true"): their model, null for none; the one in its place when its model is a data-based one (DATA_BASED) and the block entity's
     * data has that model's property, null for another; how the blockstate turns them, about x then y in degrees.
     */
    record Faces(String key, String model, String other, int x, int y) {}

    /** `types.rs`'s table of those, and an item the mod's own renderer draws the fluid of (ItemModels), for how high it does. */
    static String table(List<Sided> sided, List<Tinted> tinted, String fluidItem) {
        StringBuilder b = new StringBuilder();
        b.append("/// The blocks whose coloured faces are drawn by their block entity (Models.Tinted): for each variant of their blockstate, by its key, the model of those faces, the one\n");
        b.append("/// drawn when its data has its data-based model's property, and how the blockstate turns them, about x then y in degrees.\n");
        b.append("#[allow(clippy::type_complexity)]\npub const TINTED: &[(&str, &[(&str, &str, &str, i32, i32)])] = &[\n");
        for (Tinted t : tinted) {
            b.append("    (").append(Machines.rust(t.block())).append(", &[");
            String between = "";
            for (Faces f : t.faces()) {
                b.append(between).append("(").append(Machines.rust(f.key())).append(", ").append(Machines.rust(f.model() == null ? "" : f.model())).append(", ")
                        .append(Machines.rust(f.other() == null ? "" : f.other())).append(", ").append(f.x()).append(", ").append(f.y()).append(")");
                between = ", ";
            }
            b.append("]),\n");
        }
        b.append("];\n\n");
        b.append("/// The blocks whose sides are drawn by their block entity's data (Models.Sided): each with the folder of its sides' models, and how its\n");
        b.append("/// blockstate turns its model, about x then y in degrees, for each `facing`.\n");
        b.append("#[allow(clippy::type_complexity)]\npub const SIDED: &[(&str, &str, &[(&str, i32, i32)])] = &[\n");
        for (Sided d : sided) {
            b.append("    (").append(Machines.rust(d.block())).append(", ").append(Machines.rust(d.parts())).append(", &[");
            String between = "";
            for (Map.Entry<String, int[]> t : d.turns().entrySet()) {
                b.append(between).append("(").append(Machines.rust(t.getKey())).append(", ").append(t.getValue()[0]).append(", ").append(t.getValue()[1]).append(")");
                between = ", ";
            }
            b.append("]),\n");
        }
        b.append("];\n\n/// An item whose fluid the mod's own renderer of items draws (ItemModels).\n");
        b.append("pub const FLUID_ITEM: Option<&str> = ").append(fluidItem == null ? "None" : "Some(" + Machines.rust(fluidItem) + ")").append(";\n");
        return b.toString();
    }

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

    /**
     * The models of `content` (assets/<namespace>/models/...) drawn through a known loader, rewritten, and the items drawn from them; those of the blocks that have a block entity
     * (`entities`) without their coloured faces.
     */
    static Rewritten rewrite(Map<String, Path> content, Set<String> entities) throws IOException {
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
                    + String.join(", ", dataBased) + "); the models drawn with it are drawn by its block entity where the tool can tell their faces apart (Tinted)");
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
                        + ") with " + l.sprite() + ", the lid closed, wherever the mod's own renderer, translated, doesn't (src/draws.rs)");
            }
        }
        List<Sided> sided = sided(content, models, rewritten, files, notes);
        Set<String> already = new TreeSet<>();
        for (Transmitter t : transmitters) already.add(t.block());
        for (Layered l : layered) already.add(l.block());
        for (Sided s : sided) already.add(s.block());
        return new Rewritten(files, notes, transmitters, layered, sided, tinted(content, models, entities, already, files, notes));
    }

    /** A model as its parents leave it: its elements, its textures, its render type; `known`: every parent is the content's or the game's, none drawn through a loader. */
    private record Whole(String id, List<Object> elements, Map<String, Object> textures, String renderType, boolean known) {}

    private static Whole whole(String model, Map<String, Map<String, Object>> models) {
        List<Object> elements = null;
        Map<String, Object> textures = new TreeMap<>();
        String render = null, id = model;
        boolean known = true;
        for (int depth = 0; id != null && depth < 32; depth++) {
            Map<String, Object> m = models.get(id);
            // The game's own: no element of theirs is coloured but the plants', and the child's elements hide them.
            if (m == null) break;
            if (Json.text(m, "loader") != null) known = false;
            Json.object(m.get("textures")).forEach(textures::putIfAbsent);
            if (elements == null && m.get("elements") instanceof List<?> all && !all.isEmpty()) elements = Json.array(all);
            if (render == null) render = Json.text(m, "render_type");
            String parent = Json.text(m, "parent");
            id = parent == null || parent.contains(":") ? parent : "minecraft:" + parent;
        }
        return new Whole(model, elements == null ? List.of() : elements, textures, render, known);
    }

    /** What a face's texture stands for, through the names it goes by. */
    private static String texture(Object face, Map<String, Object> textures) {
        String name = Json.text(Json.object(face), "texture");
        for (int i = 0; name != null && name.startsWith("#") && i < 32; i++) name = textures.get(name.substring(1)) instanceof String next ? next : null;
        return String.valueOf(name);
    }

    private static boolean coloured(Object face) {
        return Json.object(face).get("tintindex") instanceof Number n && n.intValue() >= 0;
    }

    /** An element with those of its faces alone; null when it has none. */
    private static Map<String, Object> with(Map<String, Object> element, java.util.function.Predicate<String> sides) {
        Map<String, Object> faces = new LinkedHashMap<>();
        Json.object(element.get("faces")).forEach((side, face) -> {
            if (sides.test(side)) faces.put(side, face);
        });
        if (faces.isEmpty()) return null;
        Map<String, Object> out = new LinkedHashMap<>(element);
        out.put("faces", faces);
        return out;
    }

    /** A model's elements that way, over it for its textures; null when there are none. */
    private static Map<String, Object> only(Whole of, java.util.function.BiPredicate<Integer, String> sides) {
        List<Object> elements = new ArrayList<>();
        for (int i = 0; i < of.elements().size(); i++) {
            int n = i;
            Map<String, Object> kept = with(Json.object(of.elements().get(i)), side -> sides.test(n, side));
            if (kept != null) elements.add(kept);
        }
        if (elements.isEmpty()) return null;
        Map<String, Object> m = elements(of.id(), elements);
        if (of.renderType() != null) m.put("render_type", of.renderType());
        return m;
    }

    /** The blocks whose coloured faces their block entity draws (Tinted). */
    private static List<Tinted> tinted(Map<String, Path> content, Map<String, Map<String, Object>> models, Set<String> entities, Set<String> already, Map<String, byte[]> files,
            List<String> notes) throws IOException {
        List<Tinted> drawn = new ArrayList<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String block = blockstateId(e.getKey());
            if (block == null || !entities.contains(block) || already.contains(block) || !(read(e.getValue()) instanceof Map<?, ?> state) || !(state.get("variants") instanceof Map<?, ?> variants)) continue;
            List<Faces> faces = new ArrayList<>();
            Map<String, byte[]> made = new TreeMap<>();
            Map<String, Object> now = new LinkedHashMap<>();
            boolean whole = true, any = false;
            for (Map.Entry<?, ?> v : variants.entrySet()) {
                if (!(v.getValue() instanceof Map<?, ?> m) || !(m.get("model") instanceof String name)) {
                    whole = false;
                    break;
                }
                String key = String.valueOf(v.getKey()), id = name.contains(":") ? name : "minecraft:" + name;
                // A data-based model: the one drawn without data, and the one of its property.
                Map<String, Object> based = models.get(id);
                String second = null;
                if (based != null && DATA_BASED.equals(Json.text(based, "loader"))) {
                    List<String> others = based.keySet().stream().filter(k -> !Set.of("loader", "no_data", "parent", "textures", "display").contains(k)).toList();
                    if (others.size() == 1 && based.get(others.get(0)) instanceof String one) second = one;
                    if (Json.text(based, "no_data") != null) id = Json.text(based, "no_data");
                }
                Whole one = whole(id, models), other = second == null ? null : whole(second, models);
                if (!one.known() || other != null && (!other.known() || other.elements().size() != one.elements().size())) {
                    whole = false;
                    break;
                }
                // Drawn by the block entity: the coloured faces, and those that aren't the same in the other model.
                java.util.function.BiPredicate<Integer, String> its = (n, side) -> {
                    Map<String, Object> a = Json.object(one.elements().get(n)), b = other == null ? a : Json.object(other.elements().get(n));
                    Object f = Json.object(a.get("faces")).get(side), g = Json.object(b.get("faces")).get(side);
                    return f != null && coloured(f) || g != null && coloured(g)
                            || other != null && (!java.util.Objects.equals(f, g) || !java.util.Objects.equals(a.get("neoforge_data"), b.get("neoforge_data")) || f != null && !texture(f, one.textures()).equals(texture(g, other.textures())));
                };
                Map<String, Object> piece = only(one, its), instead = other == null ? null : only(other, its), rest = only(one, its.negate());
                if (piece == null) {
                    faces.add(new Faces(key, null, null, 0, 0));
                    now.put(key, m);
                    continue;
                }
                if (rest == null) {
                    whole = false;
                    break;
                }
                any = true;
                String parts = parts(id);
                made.put(modelFile(parts + "/plain"), bytes(rest));
                made.put(modelFile(parts + "/coloured"), bytes(piece));
                if (instead != null) made.put(modelFile(parts + "/coloured_with"), bytes(instead));
                faces.add(new Faces(key, parts + "/coloured", instead == null ? null : parts + "/coloured_with", degrees(m.get("x")), degrees(m.get("y"))));
                Map<String, Object> variant = new LinkedHashMap<>(Json.object(m));
                variant.put("model", parts + "/plain");
                now.put(key, variant);
            }
            if (!whole || !any) continue;
            files.putAll(made);
            Map<String, Object> out = new LinkedHashMap<>(Json.object(state));
            out.put("variants", now);
            files.put(e.getKey(), bytes(out));
            drawn.add(new Tinted(block, faces));
        }
        if (!drawn.isEmpty()) notes.add(drawn.size() + " block" + (drawn.size() == 1 ? "" : "s") + " whose coloured faces are drawn by their block entity, in the colour the mod's Java gives ("
                + String.join(", ", drawn.stream().map(Tinted::block).toList()) + ")");
        return drawn;
    }

    /** The energy cube loader's blocks (ENERGY_CUBE): each side's pieces written as models of their own, over the block's model for their textures. */
    private static List<Sided> sided(Map<String, Path> content, Map<String, Map<String, Object>> models, Map<String, String> rewritten, Map<String, byte[]> files, List<String> notes) throws IOException {
        List<Sided> drawn = new ArrayList<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String block = blockstateId(e.getKey());
            if (block == null || !(read(e.getValue()) instanceof Map<?, ?> state) || !(state.get("variants") instanceof Map<?, ?> variants)) continue;
            String model = null;
            Map<String, int[]> turns = new TreeMap<>();
            boolean one = !variants.isEmpty();
            for (Map.Entry<?, ?> v : variants.entrySet()) {
                String key = String.valueOf(v.getKey());
                if (!(v.getValue() instanceof Map<?, ?> m) || !(m.get("model") instanceof String name) || model != null && !model.equals(name) || !key.isEmpty() && !key.startsWith("facing=") || key.contains(",")) {
                    one = false;
                    break;
                }
                model = name;
                turns.put(key.substring(key.indexOf('=') + 1), new int[] {degrees(m.get("x")), degrees(m.get("y"))});
            }
            if (!one || !reaches(model, rewritten, models)) continue;
            Map<String, Object> groups = null;
            Map<String, Object> textures = new TreeMap<>();
            String id = model.contains(":") ? model : "minecraft:" + model;
            for (int depth = 0; id != null && models.containsKey(id) && depth < 32; depth++) {
                Map<String, Object> m = models.get(id);
                Json.object(m.get("textures")).forEach(textures::putIfAbsent);
                if (groups == null && ENERGY_CUBE.equals(Json.text(m, "loader"))) groups = m;
                String parent = Json.text(m, "parent");
                id = parent == null || parent.contains(":") ? parent : "minecraft:" + parent;
            }
            if (groups == null) continue;
            String parts = parts(model.contains(":") ? model : "minecraft:" + model);
            for (String side : RELATIVE) {
                List<Object> leds = Json.array(groups.get(side + "LEDs")), port = Json.array(groups.get(side + "Port"));
                files.put(modelFile(parts + "/" + side + "_leds"), bytes(elements(model, leds)));
                files.put(modelFile(parts + "/" + side + "_leds_lit"), bytes(elements(model, lit(leds, textures, true))));
                files.put(modelFile(parts + "/" + side + "_port"), bytes(elements(model, port)));
                files.put(modelFile(parts + "/" + side + "_port_lit"), bytes(elements(model, lit(port, textures, false))));
            }
            drawn.add(new Sided(block, parts, turns));
        }
        if (!drawn.isEmpty()) notes.add(drawn.size() + " block" + (drawn.size() == 1 ? "" : "s") + " whose sides are drawn by their block entity, as the side configuration the server sends has them ("
                + String.join(", ", drawn.stream().map(Sided::block).toList()) + ")");
        return drawn;
    }

    private static int degrees(Object n) {
        return n instanceof Number d ? d.intValue() : 0;
    }

    private static Map<String, Object> elements(String model, List<Object> elements) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("parent", model);
        m.put("elements", elements);
        return m;
    }

    /**
     * Elements as EnergyCubeBakedModel has them where energy goes out: LEDs (`leds`) two texels to the left in their texture and full bright (LED_TRANSFORMS); of a port, the faces
     * whose texture's path has "led" in it alone full bright (QuadTransformation.filtered_fullbright).
     */
    private static List<Object> lit(List<Object> elements, Map<String, Object> textures, boolean leds) {
        List<Object> out = new ArrayList<>();
        for (Object o : elements) {
            Map<String, Object> element = Json.object(o), bright = new LinkedHashMap<>(), dark = new LinkedHashMap<>();
            for (Map.Entry<String, Object> f : Json.object(element.get("faces")).entrySet()) {
                Map<String, Object> face = new LinkedHashMap<>(Json.object(f.getValue()));
                String texture = String.valueOf(face.get("texture"));
                for (int depth = 0; texture.startsWith("#") && depth < 8; depth++) texture = String.valueOf(textures.get(texture.substring(1)));
                if (leds && face.get("uv") instanceof List<?> uv && uv.size() == 4 && uv.get(0) instanceof Number u0 && uv.get(2) instanceof Number u1) {
                    face.put("uv", List.of(u0.doubleValue() - 2.0, uv.get(1), u1.doubleValue() - 2.0, uv.get(3)));
                }
                (leds || texture.substring(texture.indexOf(':') + 1).contains("led") ? bright : dark).put(f.getKey(), face);
            }
            for (Map<String, Object> faces : List.of(dark, bright)) {
                if (faces.isEmpty()) continue;
                Map<String, Object> part = new LinkedHashMap<>(element);
                part.put("faces", faces);
                if (faces == bright) part.put("light_emission", 15);
                out.add(part);
            }
        }
        return out;
    }

    /**
     * The transmitter loader's models (TRANSMITTER): each written as the OBJ it wraps, through NeoForge's obj loader,
     * cut out, showing the six centre faces (what the loader draws without data: the items). Each
     * block whose blockstate names one such model, unturned, for every state is drawn by its block entity: its pieces
     * written as models of their own, its blockstate naming the empty one (its particle texture kept). Its `glass`, the same objects with another material library, is a model for each piece too.
     */
    private static List<Transmitter> transmitters(Map<String, Path> content, Map<String, Map<String, Object>> models, Map<String, String> fileOf,
            Map<String, byte[]> files, List<String> notes) throws IOException {
        Map<String, String> loaders = new TreeMap<>(), glasses = new TreeMap<>();
        for (Map.Entry<String, Map<String, Object>> e : models.entrySet()) {
            if (!TRANSMITTER.equals(Json.text(e.getValue(), "loader"))) continue;
            Map<String, Object> out = new LinkedHashMap<>(e.getValue());
            out.put("loader", "neoforge:obj");
            if (out.remove("glass") instanceof Map<?, ?> glass) {
                Map<String, Object> own = new LinkedHashMap<>(Json.object(glass)), textures = new TreeMap<>();
                Json.object(out.get("textures")).forEach((name, texture) -> {
                    if (name.contains("glass") && !name.endsWith("_opaque")) textures.put(name, texture);
                });
                if (textures.get("side_glass") != null) textures.put("particle", "#side_glass");
                own.put("loader", "neoforge:obj");
                own.put("render_type", "minecraft:translucent");
                own.put("textures", textures);
                String folder = parts(e.getKey()) + "/glass";
                Path obj = content.get(assetFile(Json.text(own, "model"))), library = content.get(assetFile(Json.text(own, "mtl_override")));
                Obj.Elements elements = obj == null || library == null ? null : Obj.elements(Files.readString(obj), Files.readString(library), Boolean.TRUE.equals(own.get("flip_v")));
                if (elements != null && elements.left() > 0) notes.add(e.getKey() + ": " + elements.left() + " slanted faces of its glass left out");
                for (boolean opaque : new boolean[] {false, true}) {
                    Map<String, String> over = opaque ? opaque(Json.object(out.get("textures")), textures.keySet()) : Map.of();
                    String into = folder + (opaque ? OPAQUE : "");
                    for (String side : SIDES) {
                        for (String type : CONNECTIONS) files.put(modelFile(piece(into, side, type)), bytes(glass(own, elements, over, side + type)));
                        files.put(modelFile(into + "/" + side + "_none_side"), bytes(glass(own, elements, with(over, "center_glass_" + side, "#side_glass"), side + "NONE")));
                    }
                }
                glasses.put(e.getKey(), folder);
            }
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
            boolean both = names(model, "side_opaque", models) && names(model, "center_opaque", models);
            for (boolean opaque : new boolean[] {false, true}) {
                Map<String, String> over = new TreeMap<>();
                if (opaque && both) {
                    over.put("side", "#side_opaque");
                    for (String side : SIDES) over.put("center_" + side, "#center_opaque");
                }
                String into = parts + (opaque ? OPAQUE : "");
                for (String side : SIDES) {
                    for (String type : CONNECTIONS) files.put(modelFile(piece(into, side, type)), bytes(piece(model, over, side + type)));
                    files.put(modelFile(into + "/" + side + "_none_side"), bytes(piece(model, with(over, "center_" + side, opaque && both ? "#side_opaque" : "#side"), side + "NONE")));
                }
            }
            files.put(modelFile(parts + "/empty"), bytes(piece(model, Map.of(), null)));
            Map<String, Object> out = new LinkedHashMap<>(Json.object(state));
            Map<String, Object> variants = new LinkedHashMap<>(Json.object(out.get("variants")));
            for (String key : variants.keySet()) variants.put(key, Map.of("model", parts + "/empty"));
            out.put("variants", variants);
            files.put(e.getKey(), bytes(out));
            drawn.add(new Transmitter(block, parts, DIVERSION.contains(block), first(model, glasses, models)));
        }
        notes.add(loaders.size() + " model" + (loaders.size() == 1 ? "" : "s") + " drawn through " + TRANSMITTER + " (" + String.join(", ", loaders.keySet())
                + "), written as the OBJ it wraps, through NeoForge's obj loader, showing what the loader draws without data (an item: the centre); "
                + drawn.size() + " block" + (drawn.size() == 1 ? "" : "s") + " drawn by their block entity, a model for each piece, as the connections the server sends give them"
                + " (lib.rs), a painted one's glass over it; what a transmitter carries is the mod's own renderer's to draw (src/draws.rs); each piece twice, the second with the"
                + " textures of Mekanism's client setting opaqueTransmitters");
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

    /** The folder, in that of a transmitter's pieces, of the same with the textures nothing shows through (Mekanism's client setting opaqueTransmitters; TransmitterModelConfiguration.adjustTextureName). */
    private static final String OPAQUE = "/opaque";

    /** The glass' textures there: every one of a side the side's, the others the centre's. */
    private static Map<String, String> opaque(Map<String, Object> textures, java.util.Collection<String> names) {
        Map<String, String> over = new TreeMap<>();
        for (String name : names) {
            Object own = textures.get(name.startsWith("side") ? "side_glass_opaque" : "center_glass_opaque");
            if (own instanceof String texture && !name.equals("particle")) over.put(name, texture);
        }
        return over;
    }

    private static Map<String, String> with(Map<String, String> over, String name, String texture) {
        Map<String, String> all = new TreeMap<>(over);
        all.put(name, texture);
        return all;
    }

    /** Whether a model, or one it is made from, gives that texture. */
    private static boolean names(String model, String texture, Map<String, Map<String, Object>> models) {
        String id = model;
        for (int depth = 0; id != null && depth < 32; depth++) {
            Map<String, Object> m = models.get(id.contains(":") ? id : "minecraft:" + id);
            if (m == null) return false;
            if (Json.object(m.get("textures")).containsKey(texture)) return true;
            id = Json.text(m, "parent");
        }
        return false;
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

    /** The file of the pack an id names, whole ("m:models/a.obj": assets/m/models/a.obj); "" for none. */
    private static String assetFile(String id) {
        return id == null ? "" : "assets/" + (id.contains(":") ? id.replaceFirst(":", "/") : "minecraft/" + id);
    }

    /** The same piece of a transmitter's glass, whole in itself: as elements, whose faces take the colour the OBJ's materials say (Obj); as the OBJ, untinted, when it isn't there to read. */
    private static Map<String, Object> glass(Map<String, Object> glass, Obj.Elements elements, Map<String, String> textures, String shown) {
        Map<String, Object> all = new TreeMap<>(Json.object(glass.get("textures")));
        all.putAll(textures);
        if (elements != null) {
            Map<String, Object> plain = new LinkedHashMap<>();
            plain.put("textures", all);
            plain.put("render_type", glass.get("render_type"));
            plain.put("elements", elements.of().getOrDefault(shown, List.of()));
            return plain;
        }
        Map<String, Object> m = new LinkedHashMap<>(glass);
        m.put("textures", all);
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
        return first(model, rewritten, models) != null;
    }

    /** What `of` has for the first of a model and those it comes from that it names; null for none. */
    private static String first(String model, Map<String, String> of, Map<String, Map<String, Object>> models) {
        String id = model;
        for (int depth = 0; id != null && depth < 32; depth++) {
            if (!id.contains(":")) id = "minecraft:" + id;
            if (of.containsKey(id)) return of.get(id);
            Map<String, Object> m = models.get(id);
            id = m == null ? null : Json.text(m, "parent");
        }
        return null;
    }

    private static Object read(Path file) throws IOException {
        try {
            return Json.parse(Files.readString(file, StandardCharsets.UTF_8));
        } catch (Json.Invalid e) {
            return null;
        }
    }
}
