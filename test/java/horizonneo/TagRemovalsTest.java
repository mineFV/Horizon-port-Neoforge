package horizonneo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** What a mod takes out of a tag, by what a loader that only adds can do (TagRemovals): out of the tags it came in by, named in the others. */
final class TagRemovalsTest {
    private static int failed;

    private static TagRemovals.Tag tag(List<String> games, List<Object> own, String... removed) {
        TagRemovals.Tag t = new TagRemovals.Tag();
        t.games.addAll(games);
        t.own.addAll(own);
        t.removed.addAll(Set.of(removed));
        return t;
    }

    public static void main(String[] args) {
        Map<String, TagRemovals.Tag> tags = new TreeMap<>();
        tags.put("minecraft:chest_armor", tag(List.of("minecraft:iron_chestplate"), List.of("m:suit", Map.of("id", "m:gown", "required", false), "m:plate")));
        tags.put("minecraft:enchantable/chest_armor", tag(List.of("#minecraft:chest_armor"), List.of(), "m:suit"));
        tags.put("minecraft:enchantable/armor", tag(List.of("#minecraft:enchantable/chest_armor"), List.of()));
        tags.put("minecraft:trimmable_armor", tag(List.of("#minecraft:chest_armor"), List.of(), "m:suit", "m:gown"));
        tags.put("c:armors", tag(List.of(), List.of("#minecraft:chest_armor", "minecraft:elytra")));
        tags.put("c:equipment", tag(List.of(), List.of("#c:armors")));
        tags.put("m:nothing", tag(List.of(), List.of("m:suit"), "minecraft:stone"));
        Map<String, Set<String>> lost = new TreeMap<>();
        yes("all done", TagRemovals.apply(tags, lost).isEmpty());
        yes("out of the tag it came in by", tags.get("minecraft:chest_armor").own.equals(List.of("m:plate")) && lost.equals(Map.of("minecraft:chest_armor", Set.of("m:gown", "m:suit"))));
        yes("named where it is still wanted", tags.get("c:armors").own.equals(List.of("#minecraft:chest_armor", "minecraft:elytra", "m:gown", "m:suit")));
        yes("one taken out of one tag alone stays in the other", tags.get("minecraft:enchantable/chest_armor").own.equals(List.of("m:gown")) && tags.get("minecraft:trimmable_armor").own.isEmpty());
        yes("those that have it by another aren't changed", !tags.get("minecraft:enchantable/armor").changed && !tags.get("c:equipment").changed && !tags.get("m:nothing").changed);
        // The game's own to hold: it can't be taken out.
        tags = new TreeMap<>();
        tags.put("minecraft:wool", tag(List.of("minecraft:white_wool"), List.of()));
        tags.put("minecraft:soft", tag(List.of("#minecraft:wool"), List.of(), "minecraft:white_wool"));
        lost.clear();
        yes("one of the game's own is left, and said", TagRemovals.apply(tags, lost).equals(Set.of("minecraft:soft")) && lost.isEmpty());
        System.exit(failed > 0 ? 1 : 0);
    }

    private static void yes(String what, boolean ok) {
        System.out.println((ok ? "  ok: " : "  FAIL: ") + what);
        if (!ok) failed++;
    }
}
