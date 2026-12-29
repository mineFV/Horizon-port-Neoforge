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
import java.util.TreeSet;

/**
 * How the mod's items look, in the item definitions Horizon draws them from, where Minecraft 1.21.1 and NeoForge have a way Minecraft 26.3 hasn't:
 * <ul>
 * <li>a model's `overrides`, by numbers the mod's code gives of a stack (ItemProperties): a node of the package's own (`<mod>:overrides`, lib.rs, item_model_update),
 * which asks the mod's Java for them and takes the last override they are enough for;
 * <li>`builtin/entity`, drawn by the mod's own renderer of items (IClientItemExtensions.getCustomRenderer): a special model of the package's own (`<mod>:drawn`), its pieces made
 * of what that renderer draws, as the packs are read (a model loader of the package's own, of the same name), and put where it draws them for each stack;
 * <li>NeoForge's `separate_transforms`: its `base`, and another model for each perspective that is an ItemDisplayContext's name: NeoForge 21.1 passes the others by (observed:
 * essais' explore Separate);
 * <li>a model through any other loader of the mod's own (IGeometryLoader): a node of the package's own (`<mod>:made`) whose models are special ones, one for each way it is shown, held and
 * used: the faces its Java makes for each stack (HorizonItemLooks.made), given as they are;
 * <li>Mekanism's `mekanism:robit` (RobitModel, RobitBakedModel, read with javap in Mekanism 10.7.19): its elements, in the first picture of the skin the stack names
 * (`mekanism:robit_skin`), the default one without.
 * </ul>
 * The models written anew stay as they were for the mod's Java, which reads its own (ModelBakery): under `models/horizon_port/original/`.
 */
final class ItemModels {
    private ItemModels() {}

    /** The files, by their path in the package, and what was done, said once each. */
    record Made(Map<String, byte[]> files, List<String> notes, String fluidItem) {}

    static final String ROBIT = "mekanism:robit", SEPARATE = "neoforge:separate_transforms";
    /** In how many heights a fluid is drawn in an item. */
    static final int HEIGHTS = 32;
    /** The display contexts, by the names a model file gives them. */
    private static final Set<String> CONTEXTS = Set.of("none", "thirdperson_lefthand", "thirdperson_righthand", "firstperson_lefthand", "firstperson_righthand", "head", "gui", "ground", "fixed");

    /** `squared`: the pictures wider than high (WorldTextures.squared); `fluids`: the still pictures of the fluids an item may hold; `whole`: the content before what Horizon has no use for was left out (the Robits' skins, a registry of the mod's own). */
    static Made of(String mod, Map<String, Path> content, Map<String, Path> whole, Map<String, byte[]> made, WorldTextures.Read world, Set<String> squared, Set<String> fluids, Set<String> owned)
            throws IOException {
        Map<String, byte[]> files = new TreeMap<>();
        List<String> overridden = new ArrayList<>(), drawn = new ArrayList<>(), separate = new ArrayList<>(), robits = new ArrayList<>(), byLoader = new ArrayList<>();
        pictured(content, made, world, files);
        Map<String, Object> pictures = new TreeMap<>();
        world.pictures().forEach((name, sprite) -> {
            if (name.contains(":render/")) pictures.put(name, squared.contains(sprite) ? sprite + WorldTextures.SQUARE : sprite);
        });
        for (Map.Entry<String, Path> e : content.entrySet()) {
            String[] parts = e.getKey().split("/", 4);
            if (parts.length != 4 || !parts[0].equals("assets") || !parts[2].equals("items") || !parts[3].endsWith(".json") || !owned.contains(parts[1])) continue;
            String path = parts[3].substring(0, parts[3].length() - ".json".length()), id = parts[1] + ":" + path;
            Map<String, Object> definition = json(e.getKey(), content, made, files);
            Map<String, Object> node = definition == null ? Map.of() : Json.object(definition.get("model"));
            String model = "minecraft:model".equals(Json.text(node, "type")) ? Json.text(node, "model") : null;
            Map<String, Object> read = model == null ? null : json(Models.modelFile(model), content, made, files);
            if (read == null) continue;
            String loader = Json.text(read, "loader");
            Map<String, Object> to = null;
            String builtin = builtin(model, content, made);
            if (builtin != null) {
                // Only how it is shown is taken of it: the one it comes from names no parent Horizon has any more.
                Map<String, Object> base = new LinkedHashMap<>(json(Models.modelFile(builtin), content, made, files));
                base.remove("parent");
                files.put(Models.modelFile(builtin), bytes(base));
                String own = parts[1] + ":horizon_port/item/" + path;
                Map<String, Object> piece = new LinkedHashMap<>();
                piece.put("loader", mod + ":drawn");
                piece.put("item", id);
                piece.put("textures", pictures);
                files.put(Models.modelFile(own), bytes(piece));
                Map<String, Object> special = new LinkedHashMap<>();
                special.put("type", mod + ":drawn");
                special.put("item", id);
                special.put("model", own);
                String block = Models.blockModel(content, id);
                if (block != null) special.put("block", block);
                to = new LinkedHashMap<>();
                to.put("type", "minecraft:special");
                to.put("base", model);
                to.put("model", special);
                drawn.add(id);
            } else if (SEPARATE.equals(loader)) {
                original(model, content, files);
                Map<String, Object> cases = new TreeMap<>();
                for (Map.Entry<String, Object> p : Json.object(read.get("perspectives")).entrySet()) if (CONTEXTS.contains(p.getKey())) cases.put(p.getKey(), p.getValue());
                files.put(Models.modelFile(model), bytes(Json.object(read.get("base"))));
                if (!cases.isEmpty()) {
                    List<Object> list = new ArrayList<>();
                    for (Map.Entry<String, Object> c : cases.entrySet()) {
                        String own = parts[1] + ":horizon_port/item/" + path + "/" + c.getKey();
                        files.put(Models.modelFile(own), bytes(Json.object(c.getValue())));
                        list.add(new TreeMap<>(Map.of("when", c.getKey(), "model", plain(own))));
                    }
                    to = new LinkedHashMap<>();
                    to.put("type", "minecraft:select");
                    to.put("property", "minecraft:display_context");
                    to.put("cases", list);
                    to.put("fallback", plain(model));
                }
                separate.add(id);
            } else if (ROBIT.equals(loader)) {
                to = robit(mod, id, model, content, whole, made, world, files);
                if (to == null) continue;
                robits.add(id);
            } else if (ownLoader(model, content, made, files, owned) != null) {
                original(model, content, files);
                to = byLoader(mod, id, parts[1] + ":horizon_port/made/" + path, model, content, made, files);
                byLoader.add(id);
            } else if (read.get("overrides") instanceof List<?> list && !list.isEmpty()) {
                List<Object> when = new ArrayList<>();
                Map<String, Object> models = new LinkedHashMap<>();
                models.put("base", plain(model));
                for (Object o : list) {
                    Map<String, Object> one = Json.object(o);
                    models.put(String.valueOf(when.size()), plain(Json.text(one, "model")));
                    when.add(new TreeMap<>(Json.object(one.get("predicate"))));
                }
                to = new LinkedHashMap<>();
                to.put("type", mod + ":overrides");
                to.put("item", id);
                to.put("when", when);
                to.put("models", models);
                overridden.add(id);
            }
            if (to == null) continue;
            Map<String, Object> out = new LinkedHashMap<>(definition);
            out.put("model", to);
            files.put(e.getKey(), bytes(out));
        }
        List<String> notes = new ArrayList<>();
        // A fluid in an item, drawn by the mod's renderer as a box of its sprite: a model for each sprite and height, what it draws of water in it.
        String item = drawn.stream().filter(d -> d.endsWith("fluid_tank")).findFirst().orElse(null);
        if (!drawn.isEmpty()) {
            int sprites = 0;
            for (Map.Entry<String, String> p : world.pictures().entrySet()) {
                if (item == null || !fluids.contains(p.getKey())) continue;
                sprites++;
                for (int k = 1; k <= HEIGHTS; k++) {
                    Map<String, Object> piece = new LinkedHashMap<>();
                    piece.put("loader", mod + ":drawn");
                    piece.put("item", item);
                    piece.put("height", k);
                    piece.put("textures", Map.of("fluid", p.getValue()));
                    files.put(Models.modelFile(fluidModel(mod, p.getValue(), k)), bytes(piece));
                }
            }
            notes.add(drawn.size() + " item" + (drawn.size() == 1 ? "" : "s") + " drawn by the mod's own renderer of items (" + String.join(", ", drawn) + "): the pieces it draws made models as the packs are read,"
                    + " put where it draws them for each stack (lib.rs)" + (sprites == 0 ? "" : "; a fluid in one, in " + HEIGHTS + " heights of " + sprites + " sprites") + "; what turns by itself doesn't");
        }
        if (!overridden.isEmpty()) notes.add(overridden.size() + " item" + (overridden.size() == 1 ? "" : "s") + " whose model changes by numbers the mod's code gives (" + String.join(", ", overridden) + "), asked of it for each stack");
        if (!byLoader.isEmpty()) notes.add(byLoader.size() + " item" + (byLoader.size() == 1 ? "" : "s") + " whose model the mod's own loader makes (" + String.join(", ", byLoader) + "): its Java makes their faces for each stack (lib.rs)");
        if (!separate.isEmpty()) notes.add(String.join(", ", separate) + ": the model NeoForge's separate_transforms is made of");
        if (!robits.isEmpty()) notes.add(String.join(", ", robits) + ": the elements of " + ROBIT + ", in its skin's first picture");
        return new Made(files, notes, item);
    }

    /** The model of a fluid drawn in an item, of that sprite and height (lib.rs names it so too). */
    static String fluidModel(String mod, String sprite, int height) {
        return mod + ":horizon_port/fluid/" + sprite.replace(':', '/') + "/" + height;
    }

    /**
     * The mod's own models and OBJ materials that name a picture put again elsewhere for Horizon's atlas (WorldTextures): given it there. The original of a model through a loader of
     * the mod's, which its Java reads, is kept.
     */
    private static void pictured(Map<String, Path> content, Map<String, byte[]> made, WorldTextures.Read world, Map<String, byte[]> files) throws IOException {
        for (Map.Entry<String, Path> e : content.entrySet()) {
            boolean material = e.getKey().endsWith(".mtl");
            if (!e.getKey().startsWith("assets/") || !e.getKey().contains("/models/") || !material && !e.getKey().endsWith(".json")) continue;
            if (material) {
                StringBuilder out = new StringBuilder();
                boolean changed = false;
                for (String line : Files.readString(e.getValue(), StandardCharsets.UTF_8).split("\n", -1)) {
                    String[] w = line.trim().split(" +");
                    String moved = w.length == 2 && w[0].equals("map_Kd") ? moved(w[1], world) : null;
                    if (moved != null) changed = true;
                    out.append(moved == null ? line : "map_Kd " + moved).append('\n');
                }
                if (changed) files.put(e.getKey(), out.substring(0, out.length() - 1).getBytes(StandardCharsets.UTF_8));
                continue;
            }
            Map<String, Object> model = json(e.getKey(), content, made, files);
            if (model == null || !(model.get("textures") instanceof Map<?, ?> named)) continue;
            Map<String, Object> textures = new LinkedHashMap<>(Json.object(named));
            boolean changed = false;
            for (Map.Entry<String, Object> t : textures.entrySet()) {
                String moved = t.getValue() instanceof String name ? moved(name, world) : null;
                if (moved == null) continue;
                t.setValue(moved);
                changed = true;
            }
            if (!changed) continue;
            original(Models.modelId(e.getKey()), content, files);
            Map<String, Object> out = new LinkedHashMap<>(model);
            out.put("textures", textures);
            files.put(e.getKey(), bytes(out));
        }
    }

    private static String moved(String name, WorldTextures.Read world) {
        String sprite = world.pictures().get(name.contains(":") ? name : "minecraft:" + name);
        return sprite == null || sprite.equals(name) ? null : sprite;
    }

    /** The model `model` comes from whose parent is `builtin/entity`, itself or above it; null when none is. */
    private static String builtin(String model, Map<String, Path> content, Map<String, byte[]> made) throws IOException {
        for (int depth = 0; model != null && depth < 32; depth++) {
            Map<String, Object> read = json(Models.modelFile(model.contains(":") ? model : "minecraft:" + model), content, made, Map.of());
            String parent = read == null ? null : Json.text(read, "parent");
            if (parent != null && (parent.equals("builtin/entity") || parent.equals("minecraft:builtin/entity"))) return model;
            model = parent;
        }
        return null;
    }

    /** The loader of the mod's own the model `model` is read by, its own or one it comes from names; null for none. */
    private static String ownLoader(String model, Map<String, Path> content, Map<String, byte[]> made, Map<String, byte[]> files, Set<String> owned) throws IOException {
        for (int depth = 0; model != null && depth < 32; depth++) {
            Map<String, Object> read = json(Models.modelFile(model.contains(":") ? model : "minecraft:" + model), content, made, files);
            if (read == null) return null;
            String loader = Json.text(read, "loader");
            if (loader != null) return loader.contains(":") && owned.contains(loader.substring(0, loader.indexOf(':'))) ? loader : null;
            model = Json.text(read, "parent");
        }
        return null;
    }

    /**
     * The node of such an item (looks.rs, made): the model it is drawn as in each way it is shown, and while it is used there, its faces asked of the mod's Java; `plain`: as Horizon reads its
     * files, where the Java makes none. `base` says how it is lit alone: the Java places it where it is shown.
     */
    private static Map<String, Object> byLoader(String mod, String item, String base, String model, Map<String, Path> content, Map<String, byte[]> made, Map<String, byte[]> files) throws IOException {
        String light = null;
        String from = model;
        for (int depth = 0; from != null && light == null && depth < 32; depth++) {
            Map<String, Object> read = json(Models.modelFile(from.contains(":") ? from : "minecraft:" + from), content, made, files);
            light = read == null ? null : Json.text(read, "gui_light");
            from = read == null ? null : Json.text(read, "parent");
        }
        Map<String, Object> lit = new TreeMap<>();
        lit.put("gui_light", light == null ? "side" : light);
        files.put(Models.modelFile(base), bytes(lit));
        Map<String, Object> models = new TreeMap<>();
        models.put("plain", plain(model));
        for (String shown : CONTEXTS) {
            for (String how : List.of("made", "used")) {
                Map<String, Object> special = new TreeMap<>(Map.of("type", mod + ":" + how, "item", item, "display", shown));
                models.put(how.equals("made") ? shown : shown + "_used", new TreeMap<>(Map.of("type", "minecraft:special", "base", base, "model", special)));
            }
        }
        Map<String, Object> to = new LinkedHashMap<>();
        to.put("type", mod + ":made");
        to.put("item", item);
        to.put("models", models);
        return to;
    }

    /** The Robit's item: a model for each skin the data has, its elements in the skin's first picture; the skin's own model where it names one. */
    private static Map<String, Object> robit(String mod, String item, String model, Map<String, Path> content, Map<String, Path> whole, Map<String, byte[]> made, WorldTextures.Read world,
            Map<String, byte[]> files) throws IOException {
        List<Object> when = new ArrayList<>();
        Map<String, Object> models = new LinkedHashMap<>();
        for (Map.Entry<String, Path> e : whole.entrySet()) {
            String[] parts = e.getKey().split("/", 5);
            if (parts.length != 5 || !parts[0].equals("data") || !parts[3].equals("robit_skin") || !parts[4].endsWith(".json")) continue;
            Map<String, Object> skin = json(e.getKey(), whole, made, files);
            List<Object> textures = skin == null ? List.of() : Json.array(skin.get("textures"));
            if (textures.isEmpty()) continue;
            String name = parts[4].substring(0, parts[4].length() - ".json".length()), id = parts[1] + ":" + name;
            String from = Json.text(skin, "custom_model") == null ? model : Json.text(skin, "custom_model"), own = item.replace(":", ":horizon_port/item/") + "/" + name;
            Map<String, Object> shape = json(Models.modelFile(from), content, made, files);
            if (shape == null) continue;
            original(from, content, files);
            String picture = String.valueOf(textures.get(0));
            Map<String, Object> out = new LinkedHashMap<>();
            Map<String, Object> read = shape;
            // The display of a custom model is its parent's, the Robit's.
            for (int depth = 0; read != null && depth < 8; depth++) {
                for (String key : List.of("elements", "display")) if (read.containsKey(key)) out.putIfAbsent(key, read.get(key));
                read = Json.text(read, "parent") == null ? null : json(Models.modelFile(Json.text(read, "parent")), content, made, files);
            }
            out.put("textures", new TreeMap<>(Map.of("robit", world.pictures().getOrDefault(picture, picture), "particle", world.pictures().getOrDefault(picture, picture))));
            files.put(Models.modelFile(own), bytes(out));
            if (name.equals(item.substring(item.indexOf(':') + 1))) {
                models.put("base", plain(own));
                continue;
            }
            models.put(String.valueOf(when.size()), plain(own));
            when.add(new TreeMap<>(Map.of("component", "mekanism:robit_skin", "is", id)));
        }
        if (!models.containsKey("base")) return null;
        Map<String, Object> to = new LinkedHashMap<>();
        to.put("type", mod + ":overrides");
        to.put("item", item);
        to.put("when", when);
        to.put("models", models);
        return to;
    }

    /** A model as the mod's jar has it, kept for its Java. */
    private static void original(String model, Map<String, Path> content, Map<String, byte[]> files) throws IOException {
        Path file = content.get(Models.modelFile(model));
        int colon = model.indexOf(':');
        if (file != null) files.putIfAbsent(Models.modelFile(model.substring(0, colon) + ":horizon_port/original/" + model.substring(colon + 1)), Files.readAllBytes(file));
    }

    private static Map<String, Object> plain(String model) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("type", "minecraft:model");
        node.put("model", model);
        return node;
    }

    private static Map<String, Object> json(String file, Map<String, Path> content, Map<String, byte[]> made, Map<String, byte[]> files) throws IOException {
        byte[] bytes = files.containsKey(file) ? files.get(file) : made.get(file);
        if (bytes == null && content.containsKey(file)) bytes = Files.readAllBytes(content.get(file));
        if (bytes == null) return null;
        try {
            return Json.parse(new String(bytes, StandardCharsets.UTF_8)) instanceof Map<?, ?> m ? Json.object(m) : null;
        } catch (Json.Invalid e) {
            return null;
        }
    }

    private static byte[] bytes(Map<String, Object> json) {
        return (Json.write(json) + "\n").getBytes(StandardCharsets.UTF_8);
    }
}
