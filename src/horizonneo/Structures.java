package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The mod's structures: Horizon reads a mod's structures, their sets, their pools, their lists of processors and their templates as the game does (its docs/mods.md), where their types are the
 * game's. One that names a type only the mod registers is left out, and what needs it with it.
 */
final class Structures {
    private Structures() {}

    /** The files kept as they are; those left out, each with why. */
    record Carried(Set<String> kept, Map<String, String> leftOut) {}

    private static final Pattern FILE = Pattern.compile("data/([a-z0-9_.-]+)/worldgen/(structure|structure_set|template_pool|processor_list)/(.+)\\.json"),
            TEMPLATE = Pattern.compile("data/([a-z0-9_.-]+)/structure/(.+)\\.nbt");
    /** The keys that name a type, in any of them. */
    private static final Set<String> KINDS = Set.of("type", "element_type", "processor_type", "predicate_type");
    /** What a key names, by its kind of file. */
    private static final Map<String, String> NEEDS = Map.of("start_pool", "template_pool", "fallback", "template_pool", "processors", "processor_list", "location", "template", "structure", "structure");
    private static final Map<String, String> PLURAL = Map.of("structure", "structures", "structure_set", "sets of structures", "template_pool", "pools of structures", "processor_list", "lists of processors", "template", "templates");

    static Carried of(Map<String, Path> resources, Set<String> owned) throws IOException {
        Map<String, Object> read = new TreeMap<>();
        Map<String, String> files = new TreeMap<>(), leftOut = new TreeMap<>(), kinds = new TreeMap<>();
        for (Map.Entry<String, Path> e : resources.entrySet()) {
            Matcher m = TEMPLATE.matcher(e.getKey());
            if (m.matches() && owned.contains(m.group(1))) files.put("template " + m.group(1) + ":" + m.group(2), e.getKey());
            m = FILE.matcher(e.getKey());
            if (!m.matches() || !owned.contains(m.group(1))) continue;
            kinds.put(e.getKey(), m.group(2));
            try {
                Object json = Json.parse(Files.readString(e.getValue(), StandardCharsets.UTF_8));
                String theirs = SdkPack.modType(json, KINDS);
                if (theirs != null) {
                    leftOut.put(e.getKey(), PLURAL.get(m.group(2)) + " naming " + theirs + ", which only the mod registers");
                    continue;
                }
                // The game refuses a whole world's data for one it can't read.
                if (m.group(2).equals("structure") && !(json instanceof Map<?, ?> of && of.get("type") instanceof String)) {
                    leftOut.put(e.getKey(), "structures that name no type");
                    continue;
                }
                read.put(e.getKey(), json);
                files.put(m.group(2) + " " + m.group(1) + ":" + m.group(3), e.getKey());
            } catch (Json.Invalid why) {
                leftOut.put(e.getKey(), "files that aren't JSON: " + why.getMessage());
            }
        }
        // One without what it is made of, until none is left.
        for (boolean again = true; again;) {
            again = false;
            for (String file : List.copyOf(read.keySet())) {
                String lacks = lacks(read.get(file), files.keySet(), owned);
                if (lacks == null) continue;
                leftOut.put(file, PLURAL.get(kinds.get(file)) + " made of what is left out or isn't there (" + lacks + ")");
                read.remove(file);
                files.values().remove(file);
                again = true;
            }
        }
        Set<String> kept = new TreeSet<>(read.keySet());
        files.forEach((what, file) -> {
            if (what.startsWith("template ")) kept.add(file);
        });
        return new Carried(kept, leftOut);
    }

    /** The first thing of the mod's own it names that isn't kept; null when there is none. */
    private static String lacks(Object json, Set<String> there, Set<String> owned) {
        if (json instanceof List<?> all) {
            for (Object one : all) {
                String lacks = lacks(one, there, owned);
                if (lacks != null) return lacks;
            }
        } else if (json instanceof Map<?, ?> m) {
            for (Map.Entry<?, ?> e : m.entrySet()) {
                String kind = NEEDS.get(String.valueOf(e.getKey()));
                if (kind != null && e.getValue() instanceof String id && id.indexOf(':') > 0 && owned.contains(id.substring(0, id.indexOf(':'))) && !there.contains(kind + " " + id)) return id;
                String lacks = lacks(e.getValue(), there, owned);
                if (lacks != null) return lacks;
            }
        }
        return null;
    }
}
