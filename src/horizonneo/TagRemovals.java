package horizonneo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * What a mod's file takes out of a tag (`remove`, NeoForge's, which Horizon's loader doesn't read), done with what it does read: the member is left out of the tags it came in by (a suit's chest
 * piece out of `minecraft:chest_armor`, which `minecraft:enchantable/chest_armor` holds), and named by itself in the others that had it by them (`c:armors`). Every tag but those holds of the mod's
 * what NeoForge's does; those lack it.
 */
final class TagRemovals {
    private TagRemovals() {}

    /** A tag: what the package puts in it, what the game has in it (nothing where the package's file replaces it), what is taken out of it. */
    static final class Tag {
        final List<Object> own = new ArrayList<>();
        final List<String> games = new ArrayList<>();
        final Set<String> removed = new TreeSet<>();
        boolean changed;

        private boolean direct(String id) {
            return games.contains(id) || own.stream().anyMatch(v -> id.equals(ServerTags.id(v)));
        }

        private List<String> nested() {
            List<String> all = new ArrayList<>();
            for (String v : games) if (v.startsWith("#")) all.add(v.substring(1));
            for (Object v : own) if (ServerTags.id(v) instanceof String id && id.startsWith("#")) all.add(id.substring(1));
            return all;
        }
    }

    /** Does it in one registry's tags. What each tag lacks for it is put in `lost`; the tags whose removals couldn't be done, one of them the game's own to hold, are given. */
    static Set<String> apply(Map<String, Tag> tags, Map<String, Set<String>> lost) {
        Set<String> undone = new TreeSet<>(), all = new TreeSet<>();
        for (Tag t : tags.values()) all.addAll(t.removed);
        for (String id : all) {
            Map<String, Boolean> wanted = new HashMap<>(), had = new HashMap<>();
            for (String tag : tags.keySet()) {
                holds(tags, tag, id, true, wanted);
                holds(tags, tag, id, false, had);
            }
            // The tags that mustn't hold it, with all those in them.
            Set<String> without = new TreeSet<>();
            for (String tag : tags.keySet()) if (had.get(tag) && !wanted.get(tag)) within(tags, tag, without);
            if (id.startsWith("#") || without.stream().anyMatch(tag -> tags.get(tag).games.contains(id))) {
                for (Map.Entry<String, Tag> t : tags.entrySet()) if (t.getValue().removed.contains(id)) undone.add(t.getKey());
                continue;
            }
            Map<String, Boolean> now = new HashMap<>();
            for (String tag : without) {
                Tag t = tags.get(tag);
                if (t.own.removeIf(v -> id.equals(ServerTags.id(v)))) t.changed = true;
                if (wanted.get(tag)) lost.computeIfAbsent(tag, k -> new TreeSet<>()).add(id);
            }
            for (String tag : tags.keySet()) {
                Tag t = tags.get(tag);
                if (without.contains(tag) || !wanted.get(tag) || t.direct(id) || t.nested().stream().anyMatch(in -> !without.contains(in) && wanted.getOrDefault(in, false))) continue;
                t.own.add(id);
                t.changed = true;
            }
        }
        return undone;
    }

    /** Whether a tag holds it, by itself or by another in it; `less`: once each has taken out what it takes out. */
    private static boolean holds(Map<String, Tag> tags, String tag, String id, boolean less, Map<String, Boolean> known) {
        Boolean before = known.get(tag);
        if (before != null) return before;
        // One that holds itself gives nothing more.
        known.put(tag, false);
        Tag t = tags.get(tag);
        boolean holds = t != null && t.direct(id);
        if (t != null && !holds) for (String in : t.nested()) if (holds(tags, in, id, less, known)) holds = true;
        if (less && t != null && t.removed.contains(id)) holds = false;
        known.put(tag, holds);
        return holds;
    }

    private static void within(Map<String, Tag> tags, String tag, Set<String> into) {
        if (!tags.containsKey(tag) || !into.add(tag)) return;
        for (String in : tags.get(tag).nested()) within(tags, in, into);
    }

    /** What is said of them, by tag. */
    static String told(Map<String, Set<String>> lost) {
        StringBuilder b = new StringBuilder();
        lost.forEach((tag, ids) -> b.append(b.isEmpty() ? "" : "; ").append(tag).append(" without ").append(String.join(", ", ids)));
        return b.toString();
    }

    static Map<String, Object> file(Map<String, Object> as, Tag tag) {
        Map<String, Object> out = new LinkedHashMap<>(as);
        out.remove("remove");
        out.put("values", tag.own);
        return out;
    }

    static Map<String, Tag> none() {
        return new TreeMap<>();
    }
}
