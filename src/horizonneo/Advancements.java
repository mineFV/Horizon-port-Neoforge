package horizonneo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A mod's advancements (data/&lt;namespace&gt;/advancement/) as Horizon takes them: the files of 26.3's data packs, their criteria's triggers the game's or the mod's own, which its Java fires
 * (game/'s HorizonCriteria). What differs from 1.21.1's: a tab's background is a texture's id, no longer its file's path (Horizon's advancements screen draws the sprite of that name); an
 * `enter_block` criterion names its block as `blocks` (Horizon's docs/modpacks.md), a `recipe_unlocked` one its recipe as `recipes`; what an entity must be is one condition, no longer a list, which
 * names its kind as `type`, and the entity's as `minecraft:entity_type` (26.3's own files: adventure/summon_iron_golem.json, story/root.json). A server refuses to start on an advancement whose
 * criteria of the game's it can't read: one that asks for what isn't known here is left out. A trigger of the game's that a mod may fire itself is taken from nobody by Horizon (`trigger_criterion` refuses
 * minecraft:...): such a criterion is written twice, the second naming horizon_port:..., which the mod's Java fires, and either does.
 */
final class Advancements {
    private Advancements() {}

    /** The game's triggers that a mod's Java fires as horizon_port:... (their stand-ins). */
    private static final Set<String> FIRED = Set.of("consume_item", "shot_crossbow", "summoned_entity", "using_item");

    /** Why an advancement isn't taken; null when it is. */
    static String refused(Object json, Set<String> owned) {
        if (!(json instanceof Map<?, ?> a) || !(a.get("criteria") instanceof Map<?, ?> criteria)) return "advancements without criteria";
        if (a.containsKey("neoforge:conditions")) return "advancements under NeoForge's conditions, which Horizon doesn't read on them yet";
        for (Object one : criteria.values()) {
            String trigger = one instanceof Map<?, ?> c && c.get("trigger") instanceof String t ? full(t) : null;
            if (trigger == null) return "advancements with a criterion that names no trigger";
            String namespace = trigger.substring(0, trigger.indexOf(':'));
            if (!namespace.equals("minecraft") && !owned.contains(namespace)) return "advancements of " + trigger + ", another mod's trigger";
            Map<?, ?> conditions = ((Map<?, ?>) one).get("conditions") instanceof Map<?, ?> c ? c : Map.of();
            if (own(trigger, conditions, owned)) continue;
            if (namespace.equals("minecraft") ? !KNOWN.containsKey(trigger.substring(10)) || conditions(trigger.substring(10), conditions) == null : conditions.containsKey("player") && entity(conditions.get("player")) == null) {
                return "advancements of " + trigger + " with conditions whose form in Minecraft 26.3 isn't known here";
            }
        }
        return null;
    }

    /**
     * Whether a criterion on what a player holds asks what a predicate of the mod's own says (ItemSubPredicate, by its Type's id): Horizon can't, and the mod's Java does, each time their
     * inventory isn't as it was (HorizonCriteria.inventory).
     */
    private static boolean own(String trigger, Map<?, ?> conditions, Set<String> owned) {
        if (!trigger.equals("minecraft:inventory_changed") || !Set.of("items").equals(conditions.keySet()) || !(conditions.get("items") instanceof List<?> all) || all.isEmpty()) return false;
        for (Object asked : all) {
            if (!(asked instanceof Map<?, ?> m) || !Set.of("predicates").equals(m.keySet()) || !(m.get("predicates") instanceof Map<?, ?> each) || each.isEmpty()) return false;
            for (Object id : each.keySet()) if (!owned.contains(((String) id).substring(0, Math.max(0, ((String) id).indexOf(':'))))) return false;
        }
        return true;
    }

    /** The game's triggers whose conditions are known in both versions: the keys of each that name items, then those that name an entity; what else it has is as it was. */
    private static final Map<String, List<Set<String>>> KNOWN = Map.of(
            "impossible", List.of(Set.of(), Set.of()),
            "tick", List.of(Set.of(), Set.of()),
            "inventory_changed", List.of(Set.of("items"), Set.of()),
            "consume_item", List.of(Set.of("item"), Set.of()),
            "using_item", List.of(Set.of("item"), Set.of()),
            "shot_crossbow", List.of(Set.of("item"), Set.of()),
            "summoned_entity", List.of(Set.of(), Set.of("entity")),
            "enter_block", List.of(Set.of(), Set.of()),
            "recipe_unlocked", List.of(Set.of(), Set.of()));

    /** A criterion's conditions as 26.3 writes them; null when that isn't known. */
    private static Map<String, Object> conditions(String trigger, Map<?, ?> from) {
        Map<String, Object> to = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : from.entrySet()) {
            String key = (String) e.getKey();
            Object value = e.getValue();
            if (KNOWN.get(trigger).get(0).contains(key)) {
                if (!(value instanceof List<?> all ? all.stream().allMatch(Advancements::items) : items(value))) return null;
            } else if (key.equals("player") || KNOWN.get(trigger).get(1).contains(key)) {
                value = entity(value);
                if (value == null) return null;
            } else if (trigger.equals("enter_block") && key.equals("block") || trigger.equals("recipe_unlocked") && key.equals("recipe")) {
                if (!(value instanceof String)) return null;
                key += "s";
            } else {
                return null;
            }
            to.put(key, value);
        }
        return to;
    }

    /** What an item must be, by its kind and number alone. */
    private static boolean items(Object asked) {
        return asked instanceof Map<?, ?> m && Set.of("items", "count").containsAll(m.keySet());
    }

    /** What an entity must be, by its kind alone: a list of conditions as one. */
    private static Object entity(Object asked) {
        List<Object> all = new ArrayList<>();
        for (Object one : asked instanceof List<?> l ? l : List.of(asked)) {
            if (!(one instanceof Map<?, ?> m) || !Set.of("condition", "entity", "predicate").equals(m.keySet()) || !"minecraft:entity_properties".equals(m.get("condition"))
                    || !(m.get("predicate") instanceof Map<?, ?> p) || !Set.of("type").equals(p.keySet())) return null;
            Map<String, Object> now = new LinkedHashMap<>();
            now.put("type", "minecraft:entity_properties");
            now.put("entity", m.get("entity"));
            now.put("predicate", Map.of("minecraft:entity_type", p.get("type")));
            all.add(now);
        }
        if (all.size() == 1) return all.get(0);
        if (all.isEmpty()) return null;
        Map<String, Object> each = new LinkedHashMap<>();
        each.put("type", "minecraft:all_of");
        each.put("terms", all);
        return each;
    }

    /** The advancement as Horizon takes it: the same object when nothing in it differs. */
    @SuppressWarnings("unchecked")
    static Object written(Object json) {
        Map<String, Object> from = (Map<String, Object>) json;
        Map<String, Object> to = new LinkedHashMap<>(from);
        Map<String, Object> criteria = new LinkedHashMap<>();
        Map<String, String> twice = new LinkedHashMap<>();
        ((Map<String, Object>) from.get("criteria")).forEach((name, value) -> {
            Map<String, Object> criterion = (Map<String, Object>) value;
            String trigger = full((String) criterion.get("trigger")), path = trigger.substring(trigger.indexOf(':') + 1);
            Map<String, Object> asked = criterion.get("conditions") instanceof Map<?, ?> c ? Json.object(c) : Map.of();
            // One the mod's Java tests (own): the predicates of a mod's are its alone, the game's have been refused.
            if (trigger.equals("minecraft:inventory_changed") && asked.get("items") instanceof List<?> all && all.stream().anyMatch(i -> i instanceof Map<?, ?> m && m.containsKey("predicates"))) {
                criteria.put(name, with(criterion, "trigger", "horizon_port:" + path));
                return;
            }
            boolean game = trigger.startsWith("minecraft:");
            Map<String, Object> now = game ? conditions(path, asked) : asked.containsKey("player") ? with(asked, "player", entity(asked.get("player"))) : asked;
            criteria.put(name, asked.equals(now) ? criterion : with(criterion, "conditions", now));
            if (game && FIRED.contains(path)) {
                twice.put(name, name + " (horizon_port)");
                // What the mod's Java tests, as 1.21.1 writes it; Horizon tests who the player is.
                Map<String, Object> own = asked.containsKey("player") ? with(asked, "player", now.get("player")) : asked;
                criteria.put(name + " (horizon_port)", with(asked.isEmpty() ? criterion : with(criterion, "conditions", own), "trigger", "horizon_port:" + path));
            }
        });
        if (!criteria.equals(from.get("criteria"))) to.put("criteria", criteria);
        if (!twice.isEmpty()) {
            List<Object> groups = new ArrayList<>();
            if (from.get("requirements") instanceof List<?> asked) groups.addAll(asked);
            // None written: every criterion.
            else ((Map<String, Object>) from.get("criteria")).keySet().forEach(name -> groups.add(List.of(name)));
            groups.replaceAll(group -> {
                List<Object> either = new ArrayList<>((List<Object>) group);
                twice.forEach((name, second) -> {
                    if (either.contains(name)) either.add(second);
                });
                return either;
            });
            to.put("requirements", groups);
        }
        if (from.get("display") instanceof Map<?, ?> display && display.get("background") instanceof String background) {
            String sprite = background.replaceFirst("^([a-z0-9_.-]+:)?textures/", "$1").replaceFirst("\\.png$", "");
            to.put("display", with((Map<String, Object>) display, "background", sprite));
        }
        return to.equals(from) ? json : to;
    }

    /**
     * The files among these advancements (each its text by its file) that the package gives by itself as the world's data is read (lib.rs, data_pack_files): those with a trigger of the mod's own,
     * and those that hang from one. Since Minecraft 26.4 Horizon passes over a content file that names a trigger it doesn't know ("Unknown minecraft:trigger_type"), and nothing makes a mod's known
     * to it, though its API fires them (trigger_criterion).
     */
    static Set<String> given(Map<String, String> files) throws Json.Invalid {
        Map<String, String> parents = new TreeMap<>();
        Set<String> given = new TreeSet<>();
        for (Map.Entry<String, String> e : files.entrySet()) {
            Map<String, Object> json = Json.object(Json.parse(e.getValue()));
            if (json.get("parent") instanceof String parent) parents.put(e.getKey(), "data/" + full(parent).replaceFirst(":", "/advancement/") + ".json");
            for (Object c : Json.object(json.get("criteria")).values()) if (!full((String) Json.object(c).get("trigger")).startsWith("minecraft:")) given.add(e.getKey());
        }
        boolean more = true;
        while (more) {
            more = false;
            for (Map.Entry<String, String> e : parents.entrySet()) if (given.contains(e.getValue())) more |= given.add(e.getKey());
        }
        return given;
    }

    /** Where a data pack's files are told apart in Horizon's hook: `advancement/<namespace>:<path>` for `data/<namespace>/advancement/<path>.json`. */
    static String key(String file) {
        String[] parts = file.split("/", 4);
        return parts[2] + "/" + parts[1] + ":" + parts[3].substring(0, parts[3].length() - ".json".length());
    }

    private static Map<String, Object> with(Map<String, Object> map, String key, Object value) {
        Map<String, Object> changed = new LinkedHashMap<>(map);
        changed.put(key, value);
        return changed;
    }

    private static String full(String id) {
        return id.indexOf(':') < 0 ? "minecraft:" + id : id;
    }
}
