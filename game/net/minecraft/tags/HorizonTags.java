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
        else WHOLE.remove(registry);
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
        // Those of its other registries it gives in the registry's order, not the tag's.
        if (!live || !(registry.equals("item") || registry.equals("block") || registry.equals("fluid") || !TAGS.containsKey(registry) && registry.indexOf(':') < 0)) return null;
        Map<String, Set<String>> known = LIVE.computeIfAbsent(registry, r -> new HashMap<>());
        Set<String> members = known.get(tag);
        if (members != null) return members;
        if (reading) {
            throw new IllegalStateException("what the tag " + tag + " held before the data was read again isn't known: nothing had asked it (horizon-port-neoforge)");
        }
        String answer = net.minecraft.world.level.HorizonWorld.tag(registry, tag);
        // Where no world can be asked: one that none of the data's files is for holds nothing.
        if (answer == null) return namesOf == version && NAMES.get(registry) != null && !NAMES.get(registry).contains(tag) && !TAGS.containsKey(registry) ? Set.of() : null;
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

    /** The version and the number of tags named at which they were last asked ahead. */
    private static int aheadOf = -1;
    private static int aheadWith = -1;

    /**
     * As a server's tick begins: what each tag the mod names holds, of the registries only a world answers for (kinds of damage, of entities, biomes): something of it may be asked where Horizon gives no
     * world. Not the game's API.
     */
    public static synchronized void ahead() {
        java.util.Collection<TagKey<?>> named = TagKey.horizonMade();
        if (!live || unbound || reading || aheadOf == version && aheadWith == named.size()) return;
        // All of the kinds of harm's, whichever the mod names as somebody is first hurt.
        java.util.Set<String> harms = aheadOf == version ? null : named("damage_type");
        if (harms != null) for (String tag : List.copyOf(harms)) live("damage_type", tag);
        // The mod's own of the kinds of entities (which take no harm of its radiation): it may name one for the first time there.
        java.util.Set<String> kinds = aheadOf == version ? null : named("entity_type");
        if (kinds != null) for (String tag : List.copyOf(kinds)) if (OURS.contains(tag.substring(0, Math.max(tag.indexOf(':'), 0)))) live("entity_type", tag);
        if (aheadOf != version) net.minecraft.world.damagesource.HorizonDamageTypes.ahead();
        aheadOf = version;
        aheadWith = named.size();
        for (TagKey<?> tag : List.copyOf(named)) {
            String registry = registry(tag.registry().location());
            if (registry.indexOf(':') < 0 && !TAGS.containsKey(registry)) live(registry, tag.location().toString());
        }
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

    /** The tags of a registry, by their ids: all of the data's where a world answers, else those it was given with. */
    public static synchronized List<ResourceLocation> names(ResourceLocation of) {
        if (unbound) return List.of();
        List<ResourceLocation> out = new ArrayList<>();
        Set<String> all = named(registry(of));
        for (String id : all != null ? all : given(registry(of)).keySet()) out.add(ResourceLocation.parse(id));
        return out;
    }

    /** The registries whose tags are all known by name: the package reads the names of the data's files (lib.rs, TAGGED). */
    private static final Set<String> NAMED = Set.of("item", "block", "fluid", "damage_type", "entity_type", "enchantment", "potion", "attribute", "mob_effect", "block_entity_type");
    /** The ids of all the tags Horizon's data has for one of them (the files its packs have for them); null when no world says. */
    private static final Map<String, java.util.TreeSet<String>> NAMES = new HashMap<>();
    /** The tags each value of such a registry is in, by its id. */
    private static final Map<String, Map<String, List<TagKey<?>>>> OF = new HashMap<>();
    private static int namesOf = -1;

    private static Set<String> named(String registry) {
        if (!live || !NAMED.contains(registry)) return null;
        if (namesOf != version) {
            NAMES.clear();
            OF.clear();
            namesOf = version;
        }
        java.util.TreeSet<String> names = NAMES.get(registry);
        if (names != null) return names;
        String answer = net.minecraft.world.level.HorizonWorld.tagNames(registry);
        if (answer == null) return null;
        names = new java.util.TreeSet<>();
        for (String name : answer.split(",")) if (!name.isEmpty()) names.add(name);
        NAMES.put(registry, names);
        return names;
    }

    /** All a registry's tags turned round, once until the data is read again; null when no world says what tags there are. */
    private static Map<String, List<TagKey<?>>> turned(String registry, ResourceKey<?> registryKey) {
        Set<String> names = named(registry);
        if (names == null) return null;
        Map<String, List<TagKey<?>>> of = OF.get(registry);
        if (of != null) return of;
        of = new HashMap<>();
        for (String name : names) {
            Set<String> members = live(registry, name);
            if (members == null) return null;
            TagKey<?> tag = TagKey.create(cast(registryKey), ResourceLocation.parse(name));
            for (String member : members) of.computeIfAbsent(member, m -> new ArrayList<>()).add(tag);
        }
        OF.put(registry, of);
        return of;
    }

    @SuppressWarnings("unchecked")
    private static ResourceKey<? extends net.minecraft.core.Registry<Object>> cast(ResourceKey<?> registry) {
        return (ResourceKey<? extends net.minecraft.core.Registry<Object>>) registry;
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

    /** The tags a key's value is in, by their ids' order (the game's order changes from run to run): all the data's where a world answers, else as given. */
    public static synchronized List<TagKey<?>> tags(ResourceKey<?> key) {
        if (unbound) return List.of();
        String registry = registry(key.registry());
        Map<String, List<TagKey<?>>> all = turned(registry, ResourceKey.createRegistryKey(key.registry()));
        if (all != null) return List.copyOf(all.getOrDefault(key.location().toString(), List.of()));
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
