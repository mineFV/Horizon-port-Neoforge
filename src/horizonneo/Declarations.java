package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Declarations for the blocks horizon-port-pack's carry left out because no vanilla template has their
 * state properties. Horizon takes a block that declares state properties of its own beside its template's
 * (docs/mods.md), so such a block is declared on a plain template that has none, with every value the facts
 * give: its properties and default state, hardness, resistance, friction, tool need, map colour, sounds,
 * light by state, shapes by state, occlusion, random ticks, and its item's stack size and rarity.
 *
 * Only what the facts say is written, and only a block a plain template can stand for: one with its speed and jump factors. What the game's class above it does (a crop's growth, what holds to a wall)
 * is then the stand-ins' to do, with what the mod's own class does (blocks.rs, SdkPack.does), not the template's. What the template can't
 * carry (its own code, a value that differs between states where Horizon takes one, a shape of more than 16
 * boxes) is said for each block, never made up. A block that can't be declared stays left out, with why.
 */
final class Declarations {
    private Declarations() {}

    static final String BLOCK = "net.minecraft.world.level.block.Block", BEHAVIOUR = "net.minecraft.world.level.block.state.BlockBehaviour";
    /** What a block with a block entity is most often made on: all it adds to `Block` is what its block entity does, and that is the mod's own Java here. */
    static final String BASE_ENTITY = "net.minecraft.world.level.block.BaseEntityBlock";
    static final List<List<Double>> CUBE = List.of(List.of(0.0, 0.0, 0.0, 1.0, 1.0, 1.0));

    /**
     * What was made. declared: the blocks declared, `namespace:name`. items: the items of another name that put one of them. notes: for each, what its declaration
     * doesn't reproduce. left: the blocks still not declared, each with why.
     */
    record Made(List<String> declared, List<String> items, Map<String, List<String>> notes, Map<String, String> left) {}

    /** Declares each of `blocks` (`namespace:name`) in the carried folder from the facts; `classes`: the jar's, which say how one is drawn (shown). */
    static Made declare(Map<String, Object> facts, Path carried, Collection<String> blocks, Map<String, ClassData> classes) throws IOException {
        Map<String, Object> all = Json.object(facts.get("blocks")), items = Json.object(facts.get("items"));
        List<String> plain = plainTemplates(all);
        List<String> declared = new ArrayList<>();
        Map<String, List<String>> notes = new TreeMap<>();
        Map<String, String> left = new TreeMap<>();
        for (String id : blocks) {
            Map<String, Object> b = Json.object(all.get(id));
            if (b.isEmpty()) {
                left.put(id, "not in the facts");
                continue;
            }
            List<String> why = new ArrayList<>();
            Map<String, Object> file = block(id, b, all, items, plain, classes, why);
            if (file == null) {
                left.put(id, String.join("; ", why));
                continue;
            }
            int colon = id.indexOf(':');
            Path to = carried.resolve("data").resolve(id.substring(0, colon)).resolve("horizon/block").resolve(id.substring(colon + 1) + ".json");
            Files.createDirectories(to.getParent());
            Files.writeString(to, Json.write(file), StandardCharsets.UTF_8);
            declared.add(id);
            if (!why.isEmpty()) notes.put(id, why);
        }
        List<String> puts = new ArrayList<>();
        for (Map.Entry<String, Object> e : new TreeMap<>(items).entrySet()) {
            Map<String, Object> item = Json.object(e.getValue());
            if (e.getKey().equals(item.get("block")) || !declared.contains(String.valueOf(item.get("block"))) || !e.getKey().contains(":")) continue;
            int colon = e.getKey().indexOf(':');
            Path to = carried.resolve("data").resolve(e.getKey().substring(0, colon)).resolve("horizon/item").resolve(e.getKey().substring(colon + 1) + ".json");
            if (Files.exists(to)) continue;
            Map<String, Object> file = new LinkedHashMap<>();
            file.put("template", "minecraft:stick");
            file.put("place_block", item.get("block"));
            Map<String, Object> components = components(item);
            if (!components.isEmpty()) file.put("components", components);
            Files.createDirectories(to.getParent());
            Files.writeString(to, Json.write(file), StandardCharsets.UTF_8);
            puts.add(e.getKey());
        }
        return new Made(declared, puts, notes, left);
    }

    /** What an item's stack has otherwise than any other's. */
    private static Map<String, Object> components(Map<String, Object> item) {
        Map<String, Object> components = new LinkedHashMap<>();
        long stack = (long) number(item.get("max_stack_size"));
        if (stack != 64) components.put("minecraft:max_stack_size", stack);
        if (!"common".equals(item.get("rarity"))) components.put("minecraft:rarity", item.get("rarity"));
        return components;
    }

    /** The vanilla blocks of `Block` itself with no state property, by id: what a block of its own can stand on. */
    static List<String> plainTemplates(Map<String, Object> all) {
        List<String> out = new ArrayList<>();
        for (Map.Entry<String, Object> e : new TreeMap<>(all).entrySet()) {
            if (!e.getKey().startsWith("minecraft:") || e.getKey().endsWith("air")) continue;
            Map<String, Object> b = Json.object(e.getValue());
            if (vanillaClass(b).equals(BLOCK) && Json.object(b.get("properties")).isEmpty() && Json.object(b.get("states")).size() == 1) out.add(e.getKey());
        }
        return out;
    }

    /** The first vanilla class in a block's class chain: what a template has to be. */
    static String vanillaClass(Map<String, Object> b) {
        for (Object c : Json.array(b.get("class"))) {
            if (String.valueOf(c).startsWith("net.minecraft.")) return String.valueOf(c);
        }
        return "";
    }

    /** The declaration of one block, or null with why in `why`. */
    private static Map<String, Object> block(String id, Map<String, Object> b, Map<String, Object> all, Map<String, Object> items,
                                             List<String> plain, Map<String, ClassData> jar, List<String> why) {
        List<Object> classes = Json.array(b.get("class"));
        Map<String, Object> states = Json.object(b.get("states"));
        Map<String, List<String>> properties = new TreeMap<>();
        for (Map.Entry<String, Object> p : Json.object(b.get("properties")).entrySet()) {
            List<String> values = new ArrayList<>();
            for (Object v : Json.array(p.getValue())) values.add(String.valueOf(v));
            properties.put(p.getKey(), values);
        }
        Map<String, Object> def = Json.object(states.get(String.valueOf(b.get("default"))));
        if (states.isEmpty() || def.isEmpty()) {
            why.add("the facts have no default state for it");
            return null;
        }
        double speed = number(b.get("speed_factor")), jump = number(b.get("jump_factor"));
        String sounds = sounds(def.get("sound"), all);
        String template = null;
        for (String t : plain) {
            Map<String, Object> tb = Json.object(all.get(t));
            if (number(tb.get("speed_factor")) != speed || number(tb.get("jump_factor")) != jump) continue;
            if (template == null) template = t;
            if (sounds != null && sounds.equals(t)) {
                template = t;
                break;
            }
        }
        if (template == null) {
            why.add("no plain vanilla block has its speed and jump factors (" + speed + ", " + jump + ")");
            return null;
        }

        Map<String, Object> file = new LinkedHashMap<>();
        file.put("template", template);
        why.add("declared by this tool on " + template + (properties.isEmpty() ? "" : ", with state properties of its own ("
                + String.join(", ", properties.keySet()) + ")") + ": horizon-port-pack's carry had left it out");
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("hardness", same(states, "hardness", def, why, "hardness"));
        props.put("explosion_resistance", number(b.get("explosion_resistance")));
        props.put("friction", number(b.get("friction")));
        props.put("requires_tool", same(states, "requires_tool", def, why, "tool need"));
        props.put("map_color", same(states, "map_color_id", def, why, "map colour"));
        if (sounds != null) props.put("sounds", sounds);
        else why.add("sounds: no vanilla block has its sound events (" + soundName(def.get("sound")) + "), so the template's are kept");
        if (!uniform(states, "sound")) why.add("sounds differ between its states; the default state's are used");

        Set<Object> ticks = values(states, "random_ticks");
        if (ticks.equals(Set.of(true))) props.put("random_ticks", true);
        else if (ticks.size() > 1) {
            Map<String, Object> by = byOneProperty(states, "random_ticks", properties);
            if (by != null) props.put("random_ticks", by);
            else why.add("random ticks differ between its states in a way one property doesn't say");
        }
        Set<Object> occlude = values(states, "can_occlude");
        if (occlude.equals(Set.of(false))) props.put("occludes", false);
        else if (occlude.size() > 1) why.add("it occludes in some states and not others; Horizon takes one answer, so it occludes as the template does");
        else if (hollow(states, true)) {
            // A declared block occludes as its template does, whatever shape it declares (Horizon's docs/mods.md,
            // "render_shape"), and the plain templates are full cubes: the faces beside it were hidden, the floor
            // under a frame not drawn and the ground below seen through its gaps (Mekanism's energy cube: seen in the
            // game, 2026-12-17). Occluding nothing, the faces beside it are drawn; those its shape would hide whole are
            // behind it.
            props.put("occludes", false);
            why.add("its shape doesn't fill the cube in any state: it occludes nothing, so the faces beside it are drawn; light passes it "
                    + "as Horizon lets it pass a block that occludes nothing (dampened by 1 on this template)");
        } else if (hollow(states, false)) {
            why.add("its shape fills the cube in some states and not others; Horizon takes one answer, so it occludes as the template does");
        }
        file.put("properties", props);
        String shown = shown(jar, String.valueOf(classes.get(0)).replace('.', '/'), vanillaClass(b).equals(BASE_ENTITY) ? "INVISIBLE" : "MODEL", why);
        if (!shown.equals("MODEL")) props.put("render_shape", shown);

        if (!properties.isEmpty()) {
            Map<String, Object> declared = new LinkedHashMap<>();
            for (Map.Entry<String, List<String>> p : properties.entrySet()) {
                boolean bool = p.getValue().size() == 2 && new LinkedHashSet<>(p.getValue()).equals(Set.of("true", "false"));
                declared.put(p.getKey(), bool ? Map.of("type", "boolean") : Map.of("type", "enum", "values", p.getValue()));
            }
            file.put("state_properties", declared);
            Map<String, Object> defaults = new LinkedHashMap<>();
            for (String part : String.valueOf(b.get("default")).split(",")) {
                int eq = part.indexOf('=');
                if (eq > 0) defaults.put(part.substring(0, eq), part.substring(eq + 1));
            }
            file.put("default_state", defaults);
        }

        Set<Object> light = values(states, "emission");
        if (light.size() == 1) {
            props.put("light", ((Number) light.iterator().next()).intValue());
        } else {
            file.put("state_light", table(states, properties, String.valueOf(b.get("default")), s -> ((Number) s.get("emission")).intValue()));
        }

        String defaultState = String.valueOf(b.get("default"));
        Map<List<List<Double>>, List<List<Double>>> fewer = new java.util.HashMap<>();
        Map<String, Object> outline = shapes(states, properties, defaultState, "outline", fewer, why), collision = shapes(states, properties, defaultState, "collision", fewer, why);
        if (outline != null) file.put("shapes", outline);
        // One that is a full cube too, or Horizon would take the outline for it.
        if (collision == null && outline != null) collision = Map.of("default", CUBE);
        if (collision != null && !(outline != null ? collision.equals(outline) : sameShapes(states, "collision", "outline"))) file.put("collision_shapes", collision);

        Map<String, Object> item = Json.object(items.get(String.valueOf(b.get("item"))));
        if (!id.equals(b.get("item")) || item.isEmpty()) {
            file.put("item", false);
            if (!"minecraft:air".equals(b.get("item"))) why.add("its item is " + b.get("item") + ", not one of the same id: declared without an item");
        } else {
            Map<String, Object> components = components(item);
            if (!components.isEmpty()) file.put("components", components);
            List<String> own = new ArrayList<>();
            for (String c : Json.object(item.get("components")).keySet()) if (!c.startsWith("minecraft:")) own.add(c);
            if (!own.isEmpty()) why.add("its item's components of the mod's own (" + String.join(", ", own) + "): the package's code registers them");
        }
        if (classes.size() > 2) why.add("class " + classes.get(0) + " (behaviour beyond " + BLOCK + "): the package's code has it");
        return file;
    }

    private static final String RENDER_SHAPE = "net/minecraft/world/level/block/RenderShape";

    /** How a block is drawn: as the game's class above it is (a BaseEntityBlock by its block entity alone), unless its class or one of the jar's above it says otherwise, as the one constant it answers (getRenderShape). */
    private static String shown(Map<String, ClassData> jar, String cls, String games, List<String> why) {
        for (ClassData c = jar.get(cls); c != null; c = c.superName == null ? null : jar.get(c.superName)) {
            for (ClassData.Method m : c.methods) {
                if (!m.name().equals("getRenderShape") || !m.descriptor().endsWith(")L" + RENDER_SHAPE + ";") || m.body() == null) continue;
                try {
                    List<Bytecode.Insn> code = Bytecode.decode(m.body().code());
                    if (code.size() == 2 && code.get(0).name().equals("getstatic") && code.get(1).name().equals("areturn")) {
                        String[] field = c.pool.member(code.get(0).index());
                        if (field[0].equals(RENDER_SHAPE)) return field[1];
                    }
                } catch (Bytecode.Invalid e) {
                    // Said below, as for one that chooses.
                }
                why.add("how it is drawn is for its class to say (getRenderShape), which isn't one answer: drawn as its model");
                return "MODEL";
            }
        }
        return games;
    }

    // ---- values by state ----

    /** A value the same in every state: the default state's, and said when it isn't. */
    private static Object same(Map<String, Object> states, String key, Map<String, Object> def, List<String> why, String what) {
        if (!uniform(states, key)) why.add(what + " differs between its states; the default state's is used");
        Object v = def.get(key);
        return v instanceof Number n && !(v instanceof Double) ? n.longValue() : v;
    }

    private static boolean uniform(Map<String, Object> states, String key) {
        return values(states, key).size() <= 1;
    }

    private static Set<Object> values(Map<String, Object> states, String key) {
        Set<Object> out = new LinkedHashSet<>();
        for (Object s : states.values()) out.add(Json.object(s).get(key));
        return out;
    }

    /** A state's values of `properties` (sorted by name), as a table key: `v1,v2`. */
    private static String key(String state, Collection<String> properties) {
        Map<String, String> v = new HashMap<>();
        for (String part : state.split(",")) {
            int eq = part.indexOf('=');
            if (eq > 0) v.put(part.substring(0, eq), part.substring(eq + 1));
        }
        List<String> out = new ArrayList<>();
        for (String p : properties) out.add(v.get(p));
        return String.join(",", out);
    }

    /**
     * A table by every property: the most common value as default (the default state's, when it is one of the
     * most common), the others by state.
     */
    private static Map<String, Object> table(Map<String, Object> states, Map<String, List<String>> properties, String defaultState,
                                             java.util.function.Function<Map<String, Object>, Object> value) {
        Map<Object, Integer> counts = new LinkedHashMap<>();
        for (Object s : states.values()) counts.merge(value.apply(Json.object(s)), 1, Integer::sum);
        int most = counts.values().stream().max(Integer::compare).orElseThrow();
        Object mine = value.apply(Json.object(states.get(defaultState)));
        Object common = counts.get(mine) == most ? mine : counts.entrySet().stream().filter(e -> e.getValue() == most).findFirst().orElseThrow().getKey();
        Map<String, Object> values = new TreeMap<>();
        for (Map.Entry<String, Object> s : states.entrySet()) {
            Object v = value.apply(Json.object(s.getValue()));
            if (!v.equals(common)) values.put(key(s.getKey(), properties.keySet()), v);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        if (!values.isEmpty()) {
            out.put("properties", new ArrayList<>(properties.keySet()));
            out.put("values", values);
        }
        out.put("default", common);
        return out;
    }

    /** `{property, values}`: the states that tick, when one property alone says which. */
    private static Map<String, Object> byOneProperty(Map<String, Object> states, String key, Map<String, List<String>> properties) {
        for (String p : properties.keySet()) {
            Map<String, Set<Object>> by = new TreeMap<>();
            for (Map.Entry<String, Object> s : states.entrySet()) by.computeIfAbsent(key(s.getKey(), List.of(p)), k -> new LinkedHashSet<>()).add(Json.object(s.getValue()).get(key));
            if (by.values().stream().allMatch(v -> v.size() == 1)) {
                List<String> yes = new ArrayList<>();
                by.forEach((v, t) -> { if (t.contains(true)) yes.add(v); });
                return Map.of("property", p, "values", yes);
            }
        }
        return null;
    }

    /**
     * The blocks the carry declared like one of the game's, which its class and its states are those of, given the shapes the facts have of them where those are others (a door that slides, a platform in
     * a plank's place): the carry says so, and leaves the game's. Which ones.
     */
    static java.util.Set<String> reshape(Map<String, Object> facts, Path carried, Collection<String> own) throws IOException {
        Map<String, Object> all = Json.object(facts.get("blocks"));
        java.util.Set<String> out = new java.util.TreeSet<>();
        for (Map.Entry<String, Object> e : new TreeMap<>(all).entrySet()) {
            String id = e.getKey();
            int colon = id.indexOf(':');
            Path at = carried.resolve("data").resolve(id.substring(0, colon)).resolve("horizon/block").resolve(id.substring(colon + 1) + ".json");
            if (own.contains(id) || !Files.isRegularFile(at)) continue;
            Map<String, Object> file;
            try {
                file = new LinkedHashMap<>(Json.object(Json.parse(Files.readString(at, StandardCharsets.UTF_8))));
            } catch (Json.Invalid wrong) {
                throw new IOException(at + " isn't JSON: " + wrong.getMessage());
            }
            Map<String, Object> b = Json.object(e.getValue()), states = Json.object(b.get("states")), like = ordered(Json.object(Json.object(all.get(String.valueOf(file.get("template")))).get("states")));
            if (like.isEmpty() || states.isEmpty() || file.containsKey("shapes") || file.containsKey("collision_shapes")) continue;
            Map<String, Object> mine = ordered(states);
            if (!like.keySet().containsAll(mine.keySet())) continue;
            boolean outline = differ(mine, like, "outline"), collision = differ(mine, like, "collision");
            if (!outline && !collision) continue;
            Map<String, List<String>> properties = new LinkedHashMap<>();
            Json.object(b.get("properties")).forEach((name, values) -> properties.put(name, Json.array(values).stream().map(String::valueOf).toList()));
            Map<List<List<Double>>, List<List<Double>>> fewer = new java.util.HashMap<>();
            String first = String.valueOf(b.get("default"));
            if (outline) file.put("shapes", java.util.Objects.requireNonNullElse(shapes(states, properties, first, "outline", fewer, new ArrayList<>()), Map.of("default", CUBE)));
            // A declared outline would be its collision too.
            if (collision || outline && !sameShapes(states, "collision", "outline")) {
                file.put("collision_shapes", java.util.Objects.requireNonNullElse(shapes(states, properties, first, "collision", fewer, new ArrayList<>()), Map.of("default", CUBE)));
            }
            Files.writeString(at, Json.write(file), StandardCharsets.UTF_8);
            out.add(id);
        }
        return out;
    }

    /** A block's states by their values in the names' order, whatever order the facts give them in. */
    private static Map<String, Object> ordered(Map<String, Object> states) {
        Map<String, Object> out = new TreeMap<>();
        states.forEach((state, facts) -> out.put(java.util.Arrays.stream(state.split(",")).sorted().collect(java.util.stream.Collectors.joining(",")), facts));
        return out;
    }

    private static boolean differ(Map<String, Object> states, Map<String, Object> like, String shape) {
        return states.entrySet().stream().anyMatch(s -> !boxes(Json.array(Json.object(s.getValue()).get(shape))).equals(boxes(Json.array(Json.object(like.get(s.getKey())).get(shape)))));
    }

    /** How many boxes Horizon takes for a shape. */
    private static final int BOXES = 16;

    /** A shape table, or null when every state is a full cube (the template's). A shape of more boxes than Horizon takes is said with fewer (Boxes; `fewer`: those already so). */
    private static Map<String, Object> shapes(Map<String, Object> states, Map<String, List<String>> properties, String defaultState, String key, Map<List<List<Double>>, List<List<Double>>> fewer,
            List<String> why) {
        int most = 0;
        double apart = 0;
        boolean cube = true;
        for (Object s : states.values()) {
            List<Object> boxes = Json.array(Json.object(s).get(key));
            most = Math.max(most, boxes.size());
            if (!boxes(boxes).equals(CUBE)) cube = false;
        }
        if (cube) return null;
        for (Object s : most > BOXES ? states.values() : List.of()) {
            List<List<Double>> whole = boxes(Json.array(Json.object(s).get(key)));
            if (whole.size() <= BOXES) continue;
            List<double[]> given = whole.stream().map(b -> b.stream().mapToDouble(d -> d).toArray()).toList();
            List<List<Double>> less = fewer.computeIfAbsent(whole, w -> Boxes.fewer(given, BOXES).stream().map(b -> java.util.Arrays.stream(b).boxed().toList()).toList());
            apart = Math.max(apart, Boxes.apart(given, less.stream().map(b -> b.stream().mapToDouble(d -> d).toArray()).toList()));
        }
        if (most > BOXES) {
            why.add(key + ": up to " + most + " boxes in a state, and Horizon takes " + BOXES + ": said in as many, which differs from it by " + String.format(java.util.Locale.ROOT, "%.1f", 100 * apart)
                    + " % of its volume at most");
        }
        return table(states, properties, defaultState, s -> {
            List<List<Double>> whole = boxes(Json.array(s.get(key)));
            return fewer.getOrDefault(whole, whole);
        });
    }

    /**
     * Whether the outline's boxes together don't fill the cube, in every state (all) or in some: each cell between the
     * boxes' planes is looked at by its centre.
     */
    static boolean hollow(Map<String, Object> states, boolean all) {
        for (Object s : states.values()) {
            boolean hollow = !fills(boxes(Json.array(Json.object(s).get("outline"))));
            if (hollow != all) return !all;
        }
        return all && !states.isEmpty();
    }

    private static boolean fills(List<List<Double>> boxes) {
        List<List<Double>> planes = new ArrayList<>();
        for (int axis = 0; axis < 3; axis++) {
            java.util.TreeSet<Double> at = new java.util.TreeSet<>(List.of(0.0, 1.0));
            for (List<Double> b : boxes) {
                at.add(Math.min(1, Math.max(0, b.get(axis))));
                at.add(Math.min(1, Math.max(0, b.get(axis + 3))));
            }
            planes.add(new ArrayList<>(at));
        }
        for (int i = 0; i + 1 < planes.get(0).size(); i++) {
            double x = (planes.get(0).get(i) + planes.get(0).get(i + 1)) / 2;
            for (int j = 0; j + 1 < planes.get(1).size(); j++) {
                double y = (planes.get(1).get(j) + planes.get(1).get(j + 1)) / 2;
                for (int k = 0; k + 1 < planes.get(2).size(); k++) {
                    double z = (planes.get(2).get(k) + planes.get(2).get(k + 1)) / 2;
                    boolean in = false;
                    for (List<Double> b : boxes) {
                        if (x > b.get(0) && x < b.get(3) && y > b.get(1) && y < b.get(4) && z > b.get(2) && z < b.get(5)) {
                            in = true;
                            break;
                        }
                    }
                    if (!in) return false;
                }
            }
        }
        return true;
    }

    private static boolean sameShapes(Map<String, Object> states, String a, String b) {
        for (Object s : states.values()) if (!boxes(Json.array(Json.object(s).get(a))).equals(boxes(Json.array(Json.object(s).get(b))))) return false;
        return true;
    }

    private static List<List<Double>> boxes(List<Object> raw) {
        List<List<Double>> out = new ArrayList<>();
        for (Object box : raw) {
            List<Double> b = new ArrayList<>();
            for (Object d : Json.array(box)) b.add(number(d));
            out.add(b);
        }
        return out;
    }

    // ---- sounds ----

    /** The first vanilla block (by id, not air) whose default state has exactly these sound events, volume and pitch. */
    static String sounds(Object sound, Map<String, Object> all) {
        if (!(sound instanceof Map<?, ?>)) return null;
        for (Map.Entry<String, Object> e : new TreeMap<>(all).entrySet()) {
            if (!e.getKey().startsWith("minecraft:") || e.getKey().endsWith("air")) continue;
            Map<String, Object> b = Json.object(e.getValue());
            Object theirs = Json.object(Json.object(b.get("states")).get(String.valueOf(b.get("default")))).get("sound");
            if (sound.equals(theirs)) return e.getKey();
        }
        return null;
    }

    private static String soundName(Object sound) {
        return String.valueOf(Json.object(sound).get("break"));
    }

    private static double number(Object o) {
        return o instanceof Number n ? n.doubleValue() : Double.NaN;
    }
}
