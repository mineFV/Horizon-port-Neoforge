package net.minecraft.tags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/**
 * Not the game's: which values each tag holds, in the tag's order. In a game of Horizon's, the tags of its items,
 * blocks and fluids are asked of its world, whose data packs make them (HorizonWorld.tag), each once until the data is
 * read again; one of the mod's that Horizon's registry hasn't (its fluids, which its package doesn't declare yet) stays
 * in those its files put it in, after the rest. Where no world answers (and for the mod's own registries), as `dump`
 * read them or the mod's files give them (HorizonRegistries.known: "tags_item", "tags_block", "tags_fluid", "tags_" and
 * the id of one of the mod's registries, "namespaces"): the facts list every tag that holds one of the mod's values,
 * with those of its members, and the "c" tags and the mod's own whole, so a mod's value's tags are known, and whether a
 * value is in such a tag; fluids' tags and those of the mod's registries are given whole. What isn't known says so.
 *
 * When they change, as the game has it (observed in a server, essais' explore Unbound and CounterData): until the first
 * data is read, while the mod loads and in the first reload listeners too, no tag holds anything (unbound); while data
 * is read again, each holds what it held (reading); then what the new data puts in it (bound), just before
 * TagsUpdatedEvent.
 */
public final class HorizonTags {
    private HorizonTags() {}

    private static final Map<String, Map<String, Set<String>>> TAGS = new HashMap<>();
    private static final Set<String> WHOLE = new HashSet<>();
    private static final Set<String> OURS = new HashSet<>();
    /** What Horizon's world answered, by registry and tag; none for a tag it couldn't tell. */
    private static final Map<String, Map<String, Set<String>>> LIVE = new HashMap<>();
    /** The world is asked: its data was read once. */
    private static boolean live;
    /** No data is read yet: no tag holds anything. */
    private static boolean unbound;
    /** The data is being read again: what the world would answer now is what comes, not what the tags still hold. */
    private static boolean reading;
    private static int version;

    /** A registry's tags ("tag=member,member;...", the members in the tag's order), and whether they are given whole. Not the game's API. */
    public static synchronized void given(String registry, String text, boolean whole) {
        Map<String, Set<String>> tags = new TreeMap<>();
        for (String entry : text.split(";")) {
            int eq = entry.indexOf('=');
            if (eq <= 0) continue;
            Set<String> members = new LinkedHashSet<>();
            for (String m : entry.substring(eq + 1).split(",")) if (!m.isEmpty()) members.add(m);
            tags.put(entry.substring(0, eq), members);
        }
        TAGS.put(registry, tags);
        if (whole) WHOLE.add(registry);
        version++;
    }

    /** The mod's namespaces ("a,b"). Not the game's API. */
    public static synchronized void namespaces(String text) {
        for (String n : text.split(",")) if (!n.isEmpty()) OURS.add(n);
        version++;
    }

    /** The bridge's: the mod loads (true: no tag holds anything yet), then has (those given, until data is read). Not the game's API. */
    public static synchronized void unbound(boolean loading) {
        unbound = loading;
        version++;
    }

    /** The bridge's: data is being read: until it is (bound), no tag holds anything the first time, each what it held after. Not the game's API. */
    public static synchronized void reading() {
        if (live) reading = true;
        else unbound(true);
    }

    /** The bridge's: the data is read: what each tag holds is asked of Horizon's world from now on. Not the game's API. */
    public static synchronized void bound() {
        live = true;
        unbound = false;
        reading = false;
        LIVE.clear();
        ASKED.clear();
        version++;
    }

    /** Another number each time what the tags hold may have changed. */
    public static synchronized int version() {
        return version;
    }

    private static String registry(ResourceLocation r) {
        return r.getNamespace().equals("minecraft") ? r.getPath() : r.toString();
    }

    /** What a tag holds in Horizon's world; null when it can't tell (no world, a registry whose tags aren't asked). */
    private static Set<String> live(String registry, String tag) {
        if (!live || !(registry.equals("item") || registry.equals("block") || registry.equals("fluid"))) return null;
        Map<String, Set<String>> known = LIVE.computeIfAbsent(registry, r -> new HashMap<>());
        Set<String> members = known.get(tag);
        if (members != null) return members;
        if (reading) {
            throw new IllegalStateException("what the tag " + tag + " held before the data was read again isn't known: nothing had asked it (horizon-port-neoforge)");
        }
        String answer = net.minecraft.world.level.HorizonWorld.tag(registry, tag);
        if (answer == null) return null;
        members = new LinkedHashSet<>();
        for (String m : answer.split(",")) if (!m.isEmpty()) members.add(m);
        Set<String> files = TAGS.containsKey(registry) ? TAGS.get(registry).get(tag) : null;
        if (files != null) {
            for (String m : files) {
                if (members.contains(m) || !OURS.contains(m.substring(0, Math.max(m.indexOf(':'), 0)))) continue;
                if ("false".equals(net.minecraft.world.level.HorizonWorld.registered(registry, m))) members.add(m);
            }
        }
        known.put(tag, members);
        return members;
    }

    private static Map<String, Set<String>> given(String registry) {
        Map<String, Set<String>> tags = TAGS.get(registry);
        if (tags == null) throw new IllegalStateException("the tags of " + registry + " weren't given (horizon-port-neoforge)");
        return tags;
    }

    /** The ids of what a tag holds, in its order; none for a tag there isn't. One given in part only says so. */
    public static synchronized List<String> members(TagKey<?> tag) {
        if (unbound) return List.of();
        String registry = registry(tag.registry().location()), id = tag.location().toString();
        Set<String> members = live(registry, id);
        if (members == null) {
            members = given(registry).get(id);
            if (!WHOLE.contains(registry) && !tag.location().getNamespace().equals("c") && !OURS.contains(tag.location().getNamespace())) {
                throw new IllegalStateException("what the tag " + tag.location() + " holds isn't known: the game's own tags aren't all given (horizon-port-neoforge)");
            }
        }
        return members == null ? List.of() : List.copyOf(members);
    }

    /** What was asked of the tags of the other registries of the game's ("registry id tag"), until the data is read again. */
    private static final Map<String, Boolean> ASKED = new HashMap<>();

    /** Whether the value of a key is in a tag. */
    public static synchronized boolean is(ResourceKey<?> key, TagKey<?> tag) {
        if (unbound) return false;
        String registry = registry(key.registry());
        String member = key.location().toString();
        Set<String> live = live(registry, tag.location().toString());
        if (live != null) return live.contains(member);
        if (!TAGS.containsKey(registry) && registry.indexOf(':') < 0) {
            // Damage types', entity types': one by one, as Horizon gives them.
            String asked = registry + " " + member + " " + tag.location();
            Boolean known = ASKED.get(asked);
            if (known == null) {
                String answer = net.minecraft.world.level.HorizonWorld.inTag(registry, member, tag.location().toString());
                if (answer != null) ASKED.put(asked, known = answer.equals("true"));
            }
            if (known != null) return known;
        }
        Set<String> members = given(registry).get(tag.location().toString());
        if (members != null && members.contains(member)) return true;
        if (WHOLE.contains(registry) || OURS.contains(key.location().getNamespace()) || tag.location().getNamespace().equals("c")
                || OURS.contains(tag.location().getNamespace())) return false;
        throw new IllegalStateException("whether " + member + " is in " + tag.location() + " isn't known: the game's own tags aren't all given (horizon-port-neoforge)");
    }

    /** The tags a key's value is in, as given, by their ids' order (the game's order changes from run to run). */
    public static synchronized List<TagKey<?>> tags(ResourceKey<?> key) {
        if (unbound) return List.of();
        String registry = registry(key.registry());
        Map<String, Set<String>> tags = given(registry);
        if (!WHOLE.contains(registry) && !OURS.contains(key.location().getNamespace())) {
            throw new IllegalStateException("the tags of " + key.location() + " aren't known: the game's own tags aren't all given (horizon-port-neoforge)");
        }
        ResourceKey<?> registryKey = ResourceKey.createRegistryKey(key.registry());
        List<TagKey<?>> out = new ArrayList<>();
        String member = key.location().toString();
        for (Map.Entry<String, Set<String>> e : tags.entrySet()) {
            if (e.getValue().contains(member)) out.add(TagKey.create(registryKey, ResourceLocation.parse(e.getKey())));
        }
        return out;
    }
}
