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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A mod's ores and other features in an SDK package: its configured and placed features, and the biome modifiers that put them in the
 * game's biomes, which Horizon reads as NeoForge does (its docs/mods.md) once every type they name is the game's. A mod's own types stay out,
 * but for those that are the game's with their numbers read in the mod's config, which this tool knows: Mekanism's (10.7.19, read
 * with javap: its ore feature is the game's to the instruction, its disk hands the game's the game's own configuration, its height
 * provider samples as the game's trapezoid or uniform one). They are written with the numbers of the config file NeoForge wrote for the
 * mod (`dump`): a player who changes that file changes nothing here, which is said.
 */
final class Worldgen {
    private Worldgen() {}

    /** The file, in the bundle's sdk/, that `port` writes from the machines file: the mod's config files with their defaults. */
    static final String CONFIGS = "configs.json";

    /** The files the package holds, each its text, those left out, each with why, and what to say of them. */
    record Carried(Map<String, String> files, Map<String, String> leftOut, List<String> notes) {}

    private static final Pattern FILE = Pattern.compile("data/([a-z0-9_.-]+)/(worldgen/(?:configured_feature|feature|placed_feature)|neoforge/biome_modifier)/(.+)\\.json");
    /** The keys that name a kind of thing in these files. */
    private static final Set<String> KINDS = Set.of("type", "predicate_type");
    /** NeoForge's biome modifiers Horizon reads. */
    private static final Set<String> MODIFIERS = Set.of("neoforge:add_features", "neoforge:remove_features", "neoforge:add_spawns", "neoforge:remove_spawns",
            "neoforge:add_spawn_costs", "neoforge:remove_spawn_costs", "neoforge:none");

    /**
     * Where the package has that file: a configured feature in 26.3's folder. 1.21.1's is no longer read in 2b77287, whatever Horizon's
     * documentation says: each placed feature named one it called unknown, and no ore generated (2026-12-23).
     */
    static String place(String file) {
        return is(file) ? file.replace("/worldgen/configured_feature/", "/worldgen/feature/") : file;
    }

    /** Whether that file of the content is one of these. */
    static boolean is(String file) {
        return FILE.matcher(file).matches();
    }

    /** sdk/configs.json: each config file's text, by its path under config/, as the machines file has it (`dump`, since 2026-12-23). */
    static void write(Path folder, Map<String, Object> machines) throws IOException {
        Map<String, Object> out = new TreeMap<>();
        Json.object(machines.get("configs")).forEach((name, file) -> {
            if (Json.object(file).get("text") instanceof String text) out.put(name, text);
        });
        if (!out.isEmpty()) Files.writeString(folder.resolve(CONFIGS), Json.write(out) + "\n", StandardCharsets.UTF_8);
    }

    /** sdk/configs.json; nothing without the file. */
    static Map<String, String> configs(Path file) throws IOException {
        Map<String, String> out = new TreeMap<>();
        if (!Files.isRegularFile(file)) return out;
        try {
            Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).forEach((name, text) -> out.put(name, String.valueOf(text)));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return out;
    }

    /** Why a file can't be written. */
    private static final class Left extends Exception {
        private static final long serialVersionUID = 1L;

        Left(String why) {
            super(why, null, false, false);
        }
    }

    static Carried of(Map<String, Path> resources, Set<String> owned, Map<String, String> configs) throws IOException {
        Map<String, String> leftOut = new TreeMap<>();
        Map<String, Object> features = new TreeMap<>(), placed = new TreeMap<>(), modifiers = new TreeMap<>();
        Map<String, String> named = new TreeMap<>();
        Mekanism mekanism = new Mekanism(configs);
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            Matcher m = FILE.matcher(e.getKey());
            if (!m.matches() || !owned.contains(m.group(1))) continue;
            boolean modifier = m.group(2).startsWith("neoforge/"), place = m.group(2).endsWith("placed_feature");
            try {
                Object json = replaceables(mekanism.rewritten(Json.parse(Files.readString(e.getValue(), StandardCharsets.UTF_8))));
                if (modifier && !MODIFIERS.contains(String.valueOf(Json.object(json).get("type")))) throw new Left("biome modifiers of the type " + Json.object(json).get("type") + ", which Horizon doesn't read");
                String theirs = modifier ? null : SdkPack.modType(json, KINDS);
                if (theirs != null) throw new Left("features naming " + theirs + ", which only the mod registers");
                (modifier ? modifiers : place ? placed : features).put(e.getKey(), json);
                named.put(e.getKey(), m.group(1) + ":" + m.group(3));
            } catch (Left why) {
                leftOut.put(e.getKey(), why.getMessage());
            } catch (Json.Invalid why) {
                leftOut.put(e.getKey(), "files that aren't JSON: " + why.getMessage());
            }
        }
        // A placed feature without its feature, a modifier without its placed features.
        placed.entrySet().removeIf(e -> {
            Object of = Json.object(e.getValue()).get("feature");
            if (!(of instanceof String id) || !owned.contains(space(id)) || features.keySet().stream().anyMatch(f -> named.get(f).equals(id))) return false;
            leftOut.put(e.getKey(), "placed features of a feature left out");
            return true;
        });
        modifiers.entrySet().removeIf(e -> {
            Map<String, Object> m = Json.object(e.getValue());
            if (!String.valueOf(m.get("type")).equals("neoforge:add_features")) return false;
            List<Object> all = m.get("features") instanceof String one ? List.of(one) : Json.array(m.get("features")), kept = new ArrayList<>();
            for (Object f : all) if (!(f instanceof String id) || !owned.contains(space(id)) || placed.keySet().stream().anyMatch(p -> named.get(p).equals(id))) kept.add(f);
            if (kept.isEmpty()) {
                leftOut.put(e.getKey(), "biome modifiers whose features are all left out");
                return true;
            }
            if (kept.size() < all.size()) e.setValue(with(m, "features", kept));
            return false;
        });
        // What no modifier nor biome of the mod's names is kept too: a command, or another mod, may place it.
        Map<String, String> files = new TreeMap<>();
        for (Map<String, Object> some : List.of(features, placed, modifiers)) some.forEach((file, json) -> files.put(place(file), Json.write(json) + "\n"));
        List<String> notes = new ArrayList<>();
        if (mekanism.used) notes.add("Mekanism's ores and salt generate with the numbers its config has by default (" + Mekanism.CONFIG + "): changing them in that file changes nothing here");
        return new Carried(files, leftOut, notes);
    }

    /**
     * What an ore replaces, as in 1.21.1: `minecraft:deepslate_ore_replaceables` held tuff there (a server's own tag file), which 26.3
     * keeps apart, for the game's ores to be of stone or of deepslate in it by their height.
     */
    static Object replaceables(Object json) {
        if (json instanceof List<?> l) return l.stream().map(Worldgen::replaceables).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        if (!(json instanceof Map<?, ?>)) return json;
        Map<String, Object> m = Json.object(json), out = new LinkedHashMap<>();
        if ("minecraft:tag_match".equals(m.get("predicate_type")) && "minecraft:deepslate_ore_replaceables".equals(m.get("tag"))) {
            out.put("predicate_type", "minecraft:any_of");
            Map<String, Object> tuff = new LinkedHashMap<>();
            tuff.put("predicate_type", "minecraft:block_match");
            tuff.put("block", "minecraft:tuff");
            out.put("rules", List.of(m, tuff));
            return out;
        }
        for (Map.Entry<String, Object> e : m.entrySet()) out.put(e.getKey(), replaceables(e.getValue()));
        return out;
    }

    private static String space(String id) {
        return id.contains(":") ? id.substring(0, id.indexOf(':')) : "minecraft";
    }

    private static Map<String, Object> with(Map<String, Object> m, String key, Object value) {
        Map<String, Object> out = new LinkedHashMap<>(m);
        out.put(key, value);
        return out;
    }

    /** Mekanism's own types, with their numbers from its world.toml: `mekanism:ore`, `mekanism:disk`, `mekanism:configurable` heights and its counts. */
    private static final class Mekanism {
        static final String CONFIG = "Mekanism/world.toml";
        private final Map<String, Object> world;
        boolean used;

        Mekanism(Map<String, String> configs) throws IOException {
            String text = configs.get(CONFIG);
            if (text == null) {
                world = null;
                return;
            }
            try {
                world = Toml.parse(text).root();
            } catch (Toml.Problem e) {
                throw new IOException(CONFIG + ", as NeoForge wrote it, can't be read: " + e.getMessage());
            }
        }

        /** The JSON with each of these types as the game's. */
        Object rewritten(Object json) throws Left {
            if (json instanceof List<?> l) {
                List<Object> out = new ArrayList<>();
                for (Object o : l) {
                    Object made = rewritten(o);
                    if (made != null) out.add(made);
                }
                return out;
            }
            if (!(json instanceof Map<?, ?>)) return json;
            Map<String, Object> m = Json.object(json);
            String type = m.get("type") instanceof String t && t.startsWith("mekanism:") ? t.substring(9) : "";
            switch (type) {
                case "ore" -> {
                    Map<String, Object> vein = vein(m), out = new LinkedHashMap<>();
                    out.put("type", "minecraft:ore");
                    out.put("size", number(vein, "maxVeinSize"));
                    out.put("discard_chance_on_air_exposure", number(vein, "discardChanceOnAirExposure"));
                    out.put("targets", m.get("targets"));
                    return out;
                }
                case "disk" -> {
                    Map<String, Object> out = new LinkedHashMap<>(m), salt = table(numbers(), "salt");
                    out.put("type", "minecraft:disk");
                    out.put("half_height", number(salt, "halfHeight"));
                    out.put("radius", rewritten(m.get("radius")));
                    // A disk's provider is 1.21.1's rule based one, which its codec needn't name; 26.3's names each.
                    if (m.get("state_provider") instanceof Map<?, ?> p && p.containsKey("fallback") && !p.containsKey("type")) {
                        Map<String, Object> provider = ordered("type", "minecraft:rule_based");
                        provider.putAll(Json.object(p));
                        out.put("state_provider", provider);
                    }
                    return out;
                }
                case "configurable_uniform" -> {
                    Map<String, Object> salt = table(numbers(), "salt");
                    return ordered("type", "minecraft:uniform", "min_inclusive", number(salt, "minRadius"), "max_inclusive", number(salt, "maxRadius"));
                }
                case "configurable_constant" -> {
                    return number(m.containsKey("ore_type") ? vein(m) : table(numbers(), "salt"), "perChunk");
                }
                case "configurable" -> {
                    Map<String, Object> vein = vein(m);
                    Object min = anchor(table(vein, "minInclusive")), max = anchor(table(vein, "maxInclusive"));
                    String shape = String.valueOf(vein.get("shape"));
                    if (shape.equals("UNIFORM")) return ordered("type", "minecraft:uniform", "min_inclusive", min, "max_inclusive", max);
                    if (shape.equals("TRAPEZOID")) return ordered("type", "minecraft:trapezoid", "min_inclusive", min, "max_inclusive", max, "plateau", number(vein, "plateau"));
                    throw new Left("features whose height has the shape " + shape);
                }
                case "disableable" -> {
                    // A filter that lets all by, or nothing.
                    if (Boolean.TRUE.equals(m.get("retro_gen"))) throw new Left("Mekanism's features for the chunks generated before it was there, which its config doesn't ask by default");
                    if (!on(m.containsKey("ore_type") ? ore(m) : table(numbers(), "salt")) || m.containsKey("ore_type") && !on(vein(m))) throw new Left("Mekanism's features its config turns off by default");
                    return null;
                }
                case "ore_retrogen" -> throw new Left("Mekanism's features for the chunks generated before it was there, which its config doesn't ask by default");
                default -> {
                    Map<String, Object> out = new LinkedHashMap<>();
                    for (Map.Entry<String, Object> e : m.entrySet()) out.put(e.getKey(), rewritten(e.getValue()));
                    return out;
                }
            }
        }

        private static Map<String, Object> ordered(Object... pairs) {
            Map<String, Object> out = new LinkedHashMap<>();
            for (int i = 0; i < pairs.length; i += 2) out.put((String) pairs[i], pairs[i + 1]);
            return out;
        }

        private Map<String, Object> numbers() throws Left {
            if (world == null) throw new Left("Mekanism's features, whose numbers are in its config: the facts don't have it (`dump`, since 2026-12-23)");
            used = true;
            return world;
        }

        /** The ore's table, and its vein's: the ore_type's index is its place among them, as the config lists them (WorldConfig). */
        private Map<String, Object> ore(Map<String, Object> of) throws Left {
            return table(numbers(), String.valueOf(Json.object(of.get("ore_type")).get("type")));
        }

        private Map<String, Object> vein(Map<String, Object> of) throws Left {
            int index = Json.object(of.get("ore_type")).get("index") instanceof Number n ? n.intValue() : 0;
            List<Map<String, Object>> veins = new ArrayList<>();
            for (Object v : ore(of).values()) if (v instanceof Map<?, ?>) veins.add(Json.object(v));
            if (index < 0 || index >= veins.size()) throw new Left("Mekanism's features of a vein its config doesn't have");
            return veins.get(index);
        }

        private static Map<String, Object> table(Map<String, Object> in, String name) throws Left {
            if (!(in.get(name) instanceof Map<?, ?> t)) throw new Left("Mekanism's features whose config has no " + name);
            return Json.object(t);
        }

        private static Number number(Map<String, Object> in, String name) throws Left {
            if (!(in.get(name) instanceof Number n)) throw new Left("Mekanism's features whose config has no " + name);
            return n;
        }

        private static boolean on(Map<String, Object> table) {
            return Boolean.TRUE.equals(table.get("shouldGenerate"));
        }

        /** The game's vertical anchors, by Mekanism's names (AnchorType: the same sums). */
        private static Object anchor(Map<String, Object> anchor) throws Left {
            String key = switch (String.valueOf(anchor.get("type"))) {
                case "ABSOLUTE" -> "absolute";
                case "ABOVE_BOTTOM" -> "above_bottom";
                case "BELOW_TOP" -> "below_top";
                default -> throw new Left("features whose height starts from " + anchor.get("type"));
            };
            return ordered(key, number(anchor, "value"));
        }
    }
}
