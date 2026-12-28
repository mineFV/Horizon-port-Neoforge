package horizonneo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * What the item of a broken block takes of its block entity: the components and the name the block's loot table copies
 * from it (`minecraft:copy_components` and `minecraft:copy_name`, source `block_entity`), as Mekanism's machines keep
 * their energy, their items and their upgrades. Horizon rolls the table, but a mod's block entity has no components
 * there: its Java does (HorizonBridge.packed), so the package puts them on the drop itself (SdkRust's lib.rs).
 *
 * The tables are read in both forms: Minecraft 1.21.1's (`functions`, a list, each its `function` and `conditions`), and
 * 26.3's, which horizon-port-pack's carry writes (`modifier`, one or a list, each its `type` and `condition`: read in the
 * game's own tables).
 */
final class Drops {
    private Drops() {}

    /**
     * A block's: the type of its block entity, the item its loot table gives, and what that item takes, as
     * HorizonBridge.packed reads it: "name" when the table copies its name, "*" when it copies every component, else the
     * component types it includes, commas between; then, each on a line of its own, the loot functions of the mod's own that
     * the table runs on it, which its Java does (Mekanism's personal chests keep what they hold by one).
     */
    record Drop(String block, String type, String item, String copies) {}

    /** The blocks of these types whose loot table (`tables`: its JSON by the block's id) copies anything of their block entity. */
    static List<Drop> of(List<SdkRust.Type> types, Map<String, Object> tables) {
        List<Drop> out = new ArrayList<>();
        for (SdkRust.Type t : types) {
            for (String block : t.blocks()) {
                Map<String, Set<String>> items = new LinkedHashMap<>();
                copies(tables.get(block), items);
                items.forEach((item, copied) -> {
                    if (!copied.isEmpty()) out.add(new Drop(block, t.id(), item, joined(copied)));
                });
            }
        }
        return out;
    }

    private static String joined(Set<String> copied) {
        List<String> plain = new ArrayList<>();
        StringBuilder own = new StringBuilder();
        for (String c : copied) {
            if (c.startsWith("{")) own.append('\n').append(c);
            else plain.add(c);
        }
        return String.join(",", plain) + own;
    }

    /** How many loot functions of the mod's own a drop has done to it. */
    static int own(Drop drop) {
        return (int) drop.copies().chars().filter(c -> c == '\n').count();
    }

    /** How many a loot table (JSON) has. */
    static int own(Object json) {
        int n = 0;
        if (json instanceof List<?> l) {
            for (Object o : l) n += own(o);
        } else if (json instanceof Map<?, ?> m) {
            for (String key : List.of("functions", "modifier")) for (Object f : functions(m.get(key))) if (f instanceof Map<?, ?> function && ofMod(kind(function))) n++;
            for (Object o : m.values()) n += own(o);
        }
        return n;
    }

    /** The loot table's file of a block in the content, as the game names it when the block says nothing else. */
    static String file(String block) {
        int colon = block.indexOf(':');
        return "data/" + block.substring(0, colon) + "/loot_table/blocks/" + block.substring(colon + 1) + ".json";
    }

    /** Each item entry of a table (JSON), anywhere in it, with what its own functions copy of the block entity, into `out`. */
    private static void copies(Object json, Map<String, Set<String>> out) {
        if (json instanceof List<?> l) {
            for (Object o : l) copies(o, out);
        } else if (json instanceof Map<?, ?> m) {
            if (id(m.get("type")).equals("minecraft:item") && m.get("name") instanceof String item) {
                Set<String> copied = out.computeIfAbsent(id(item), k -> new LinkedHashSet<>());
                for (Object f : functions(m.get("functions"))) if (f instanceof Map<?, ?> function) copied(function, copied);
                for (Object f : functions(m.get("modifier"))) if (f instanceof Map<?, ?> function) copied(function, copied);
            } else {
                for (Object o : m.values()) copies(o, out);
            }
        }
    }

    /** An entry's functions: a list, or one alone. */
    private static List<?> functions(Object value) {
        return value instanceof List<?> l ? l : value == null ? List.of() : List.of(value);
    }

    /** A function's kind, in either form ("" when it names none). */
    private static String kind(Map<?, ?> function) {
        return id(function.containsKey("function") ? function.get("function") : function.get("type"));
    }

    /** Whether a kind of function is none of the game's: only the mod registers it. */
    private static boolean ofMod(String kind) {
        return !kind.isEmpty() && !kind.startsWith("minecraft:");
    }

    /**
     * One function's copies, when it copies from the block entity whatever the break is (no condition of its own); one of the
     * mod's own as its codec reads it, in Minecraft 1.21.1's form and on one line.
     */
    private static void copied(Map<?, ?> function, Set<String> out) {
        if (function.containsKey("conditions") || function.containsKey("condition")) return;
        String kind = kind(function);
        if (ofMod(kind)) {
            Map<String, Object> older = new LinkedHashMap<>(Map.of("function", kind));
            function.forEach((k, v) -> {
                if (!k.equals("function") && (function.containsKey("function") || !k.equals("type"))) older.put((String) k, v);
            });
            StringBuilder line = new StringBuilder();
            for (String l : Json.write(older).split("\n")) line.append(l.strip());
            out.add(line.toString());
            return;
        }
        if (!"block_entity".equals(function.get("source"))) return;
        if (kind.equals("minecraft:copy_name")) {
            out.add("name");
        } else if (kind.equals("minecraft:copy_components") && !function.containsKey("exclude")) {
            if (!function.containsKey("include")) out.add("*");
            else for (Object type : Json.array(function.get("include"))) if (type instanceof String s) out.add(id(s));
        }
    }

    private static String id(Object text) {
        return !(text instanceof String s) ? "" : s.contains(":") ? s : "minecraft:" + s;
    }

    /**
     * A loot table without the functions no one but the mod registers (those whose kind isn't the game's), the table
     * otherwise as it is; the kinds taken out go into `out`. Their entries drop without what they do.
     */
    static Object withoutModFunctions(Object json, Set<String> out) {
        if (json instanceof List<?> l) {
            List<Object> kept = new ArrayList<>();
            for (Object o : l) kept.add(withoutModFunctions(o, out));
            return kept;
        }
        if (!(json instanceof Map<?, ?> m)) return json;
        Map<String, Object> kept = new LinkedHashMap<>();
        m.forEach((k, v) -> {
            if (!k.equals("functions") && !k.equals("modifier")) {
                kept.put((String) k, withoutModFunctions(v, out));
                return;
            }
            List<Object> functions = new ArrayList<>();
            for (Object f : functions(v)) {
                String kind = f instanceof Map<?, ?> function ? kind(function) : "";
                if (ofMod(kind)) out.add(kind);
                else functions.add(withoutModFunctions(f, out));
            }
            if (v instanceof List<?>) kept.put((String) k, functions);
            else if (!functions.isEmpty()) kept.put((String) k, functions.get(0));
        });
        return kept;
    }

    /** The kinds of a set, for a sentence. */
    static String named(Set<String> kinds) {
        return String.join(", ", new TreeSet<>(kinds));
    }
}
