package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The tags a mod finds in a NeoForge server that no file of its own gives: NeoForge's convention tags (`c:ingots`, whose
 * iron ingot is NeoForge's to name, the mod adding its own), and those of the mod's Minecraft that the game Horizon
 * follows has dropped (`minecraft:tall_flowers`, in 1.21.1 and not in 26.3). `port --server` writes them from the server's
 * jars (sdk/tags.json); `pack --sdk` puts them in the package, where Horizon takes what a mod adds to both namespaces.
 *
 * The order counts (the item a tag's recipe shows, the one a machine makes): a tag's files are read the game's first,
 * then the mods', then NeoForge's, a tag in it replaced by what that one holds. Of the 1236 tags of a server with
 * Mekanism alone, 1226 are so to the last member, the ten others being those Mekanism takes members out of (`remove`,
 * which Horizon's loader doesn't read: `pack --sdk` names them) (2026-12-22, essais' explore TagOrders).
 */
final class ServerTags {
    private ServerTags() {}

    /** The file, in the bundle's sdk/, that `port` writes. */
    static final String FILE = "tags.json";

    /** The registries whose tags are carried: those Horizon keeps tags of that a mod's files name, by their folder in tags/. */
    private static final List<String> REGISTRIES = List.of("block", "enchantment", "entity_type", "fluid", "item", "worldgen/biome");

    /** The most a tag's file may unpack to. */
    private static final int MAX_TAG = 1 << 20;

    /** The ids Minecraft changed since 1.21.1 (horizon-port-pack's RENAMED_IDS, carry.rs at a21f8a3). */
    private static final Map<String, String> RENAMED = Map.of("minecraft:chain", "minecraft:iron_chain");

    /** A file's text, those ids in it as they are now. */
    static String renamed(String text) {
        for (Map.Entry<String, String> e : RENAMED.entrySet()) text = text.replace("\"" + e.getKey() + "\"", "\"" + e.getValue() + "\"");
        return text;
    }

    /** One jar's tags: by registry then id, each file's JSON; and the files of a form this doesn't read. */
    private record Tags(Map<String, Map<String, Map<String, Object>>> tags, Set<String> unread) {}

    private static Tags read(Path jar, String namespace) throws IOException {
        Tags out = new Tags(new TreeMap<>(), new TreeSet<>());
        String prefix = "data/" + namespace + "/tags/";
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                String registry = registry(name, prefix);
                if (registry == null) continue;
                String id = namespace + ":" + name.substring(prefix.length() + registry.length() + 1, name.length() - ".json".length());
                try {
                    Map<String, Object> file = Json.object(Json.parse(new String(ModJar.read(zip, e, MAX_TAG), StandardCharsets.UTF_8)));
                    out.tags().computeIfAbsent(registry, r -> new TreeMap<>()).put(id, file);
                } catch (Json.Invalid invalid) {
                    out.unread().add(name);
                }
            }
        }
        return out;
    }

    /** The registry a tag's file is of, one of those carried; else null. */
    private static String registry(String name, String prefix) {
        if (!name.startsWith(prefix) || !name.endsWith(".json")) return null;
        for (String r : REGISTRIES) if (name.startsWith(r + "/", prefix.length())) return r;
        return null;
    }

    /** The jars of a server that hold the game's data and NeoForge's: null for one that isn't there. */
    private record Server(Path game, Path loader) {}

    private static Server jars(Path server) throws IOException {
        Path game = null, loader = null, libraries = server.resolve("libraries");
        if (Files.isDirectory(libraries)) {
            try (Stream<Path> s = Files.walk(libraries)) {
                for (Path p : s.sorted().toList()) {
                    String name = p.getFileName().toString();
                    if (name.matches("server-.*-extra\\.jar")) game = p;
                    else if (name.matches("neoforge-.*-universal\\.jar")) loader = p;
                }
            }
        }
        return new Server(game, loader);
    }

    /**
     * Writes sdk/tags.json: NeoForge's convention tags with their entries (`loader`), those of them the mod's jar has a
     * file of too (`mod`), and the game's tags with theirs (`game`: `pack --sdk` keeps those the game dropped since). A file
     * of another form than values alone is left out, its tag not carried. An optional entry naming a tag nothing there
     * defines (NeoForge's `#forge:` ones, for mods of before) is left out. Nothing without the server's two jars.
     */
    static void write(Path folder, Path jar, Path server) throws IOException {
        Server jars = jars(server);
        if (jars.game() == null || jars.loader() == null) return;
        Tags game = read(jars.game(), "minecraft"), loader = read(jars.loader(), "c"), mod = read(jar, "c");
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("loader", entries(loader, Set.of(loader, mod)));
        Map<String, Object> own = new TreeMap<>();
        mod.tags().forEach((registry, tags) -> {
            List<Object> both = new ArrayList<>();
            for (String tag : tags.keySet()) if (loader.tags().getOrDefault(registry, Map.of()).containsKey(tag)) both.add(tag);
            if (!both.isEmpty()) own.put(registry, both);
        });
        root.put("mod", own);
        root.put("game", entries(game, Set.of(game)));
        Files.writeString(folder.resolve(FILE), Json.write(root), StandardCharsets.UTF_8);
    }

    private static Map<String, Object> entries(Tags files, Set<Tags> defining) {
        Map<String, Object> out = new TreeMap<>();
        files.tags().forEach((registry, tags) -> {
            Map<String, Object> kept = new TreeMap<>();
            tags.forEach((tag, file) -> {
                if (!Set.of("values").equals(file.keySet())) return;
                List<Object> values = new ArrayList<>();
                for (Object value : Json.array(file.get("values"))) {
                    String id = id(value);
                    if (id == null) return;
                    boolean optional = !(value instanceof String);
                    if (optional && id.startsWith("#") && !id.startsWith("#minecraft:")
                            && defining.stream().noneMatch(f -> f.tags().getOrDefault(registry, Map.of()).containsKey(id.substring(1)))) continue;
                    values.add(optional ? optionalEntry(id) : id);
                }
                kept.put(tag, values);
            });
            if (!kept.isEmpty()) out.put(registry, kept);
        });
        return out;
    }

    /** An entry's id, whole ("#" before a tag's) and as the game Horizon follows names it; null for an entry of another form. */
    static String id(Object value) {
        String text = value instanceof String s ? s : value instanceof Map<?, ?> ? Json.text(Json.object(value), "id") : null;
        if (text == null) return null;
        String mark = text.startsWith("#") ? "#" : "", id = text.substring(mark.length());
        if (id.indexOf(':') < 0) id = "minecraft:" + id;
        return mark + (mark.isEmpty() ? RENAMED.getOrDefault(id, id) : id);
    }

    private static Map<String, Object> optionalEntry(String id) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("id", id);
        out.put("required", false);
        return out;
    }

    /**
     * A tag's file with each entry one that may not be there: a tag that names something Horizon knows nothing of isn't loaded at all, the game's own members with it. Such are what the game has no more
     * (1.21.1's one boat, the flowing water 26.4 has no more by itself), and what of the mod's only its Java knows (an entity that doesn't live, a component's type). Null when nothing changes.
     */
    static String optional(String file) throws Json.Invalid {
        Map<String, Object> tag = new LinkedHashMap<>(Json.object(Json.parse(file)));
        List<Object> values = Json.array(tag.get("values"));
        if (values.stream().noneMatch(String.class::isInstance)) return null;
        tag.put("values", values.stream().map(v -> v instanceof String s ? (Object) optionalEntry(s) : v).toList());
        return Json.write(tag);
    }

    /**
     * What the package carries of them: files (each its text), how many are the loader's, the tags the game dropped, and
     * the files of the mod's that take members out of a tag; missing: why some aren't there, or null.
     */
    record Carried(Map<String, String> files, int loader, List<String> dropped, List<String> removing, Map<String, Set<String>> lost, String missing) {}

    /**
     * The tags the package adds to the content's: each of NeoForge's, after the entries the mod's own file of it has (the
     * carry's file of one the mod has none of, its members as `dump` listed them, gives way), and each of the game's
     * that the jar of the game Horizon follows has no file of, before those the mod's own file adds.
     */
    static Carried carried(Path folder, Map<String, Path> content, Path gameJar) throws IOException {
        Map<String, String> files = new TreeMap<>();
        List<String> dropped = new ArrayList<>(), removing = new ArrayList<>();
        for (Map.Entry<String, Path> e : content.entrySet()) {
            if (e.getKey().matches("data/[^/]+/tags/.+\\.json") && parse(e.getValue()).containsKey("remove")) removing.add(e.getKey());
        }
        Path file = folder.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return new Carried(files, 0, dropped, removing, Map.of(), "the bundle has no " + Machines.SDK_FOLDER + "/" + FILE + " (`port` writes it with --server): NeoForge's convention tags hold what the mod "
                    + "puts in them alone, and a tag the game dropped since the mod's Minecraft holds nothing");
        }
        Map<String, Object> root = parse(file);
        int[] loader = {0};
        Map<String, Object> mod = Json.object(root.get("mod"));
        for (Map.Entry<String, Object> registry : Json.object(root.get("loader")).entrySet()) {
            Set<Object> own = new HashSet<>(Json.array(mod.get(registry.getKey())));
            for (Map.Entry<String, Object> tag : Json.object(registry.getValue()).entrySet()) {
                String path = path(registry.getKey(), tag.getKey());
                Path mods = own.contains(tag.getKey()) ? content.get(path) : null;
                files.put(path, text(mods == null ? Map.of() : parse(mods), mods == null ? List.of() : Json.array(parse(mods).get("values")), Json.array(tag.getValue())));
                loader[0]++;
            }
        }
        String missing = null;
        Map<String, Set<String>> lost = new TreeMap<>();
        if (gameJar == null || !Files.isRegularFile(gameJar)) {
            // Written in the package too, which goes to others: where in the launcher's folder, not whose that folder is.
            Path within = gameJar == null || gameJar.getNameCount() < 4 ? null : gameJar.subpath(gameJar.getNameCount() - 4, gameJar.getNameCount());
            missing = "the game's own jar isn't beside that SDK" + (within == null ? "" : " (" + within + " in the launcher's folder)") + ": which tags it dropped since the mod's Minecraft isn't known, and none is carried";
        } else {
            Tags now = read(gameJar, "minecraft");
            for (Map.Entry<String, Object> registry : Json.object(root.get("game")).entrySet()) {
                for (Map.Entry<String, Object> tag : Json.object(registry.getValue()).entrySet()) {
                    String path = path(registry.getKey(), tag.getKey());
                    if (now.tags().getOrDefault(registry.getKey(), Map.of()).containsKey(tag.getKey()) || now.unread().contains(path)) continue;
                    Path mods = content.get(path);
                    files.put(path, text(mods == null ? Map.of() : parse(mods), Json.array(tag.getValue()), mods == null ? List.of() : Json.array(parse(mods).get("values"))));
                    dropped.add(tag.getKey() + " (" + registry.getKey() + ")");
                }
            }
            removing.retainAll(without(content, files, now, lost));
        }
        return new Carried(files, loader[0], dropped, removing, lost, missing);
    }

    /** What the mod's files take out of the tags is out of them (TagRemovals), the files changed for it put in `files`. The files whose removals couldn't be done. */
    private static Set<String> without(Map<String, Path> content, Map<String, String> files, Tags game, Map<String, Set<String>> lost) throws IOException {
        Map<String, Map<String, Object>> package_ = new TreeMap<>();
        for (Map.Entry<String, Path> e : content.entrySet()) if (e.getKey().matches("data/[^/]+/tags/.+\\.json")) package_.put(e.getKey(), parse(e.getValue()));
        try {
            for (Map.Entry<String, String> e : files.entrySet()) {
                Map<String, Object> removed = package_.get(e.getKey());
                Map<String, Object> made = new LinkedHashMap<>(Json.object(Json.parse(e.getValue())));
                if (removed != null && removed.containsKey("remove")) made.put("remove", removed.get("remove"));
                package_.put(e.getKey(), made);
            }
        } catch (Json.Invalid e) {
            throw new IOException("a tag written here can't be read: " + e.getMessage());
        }
        Set<String> undone = new TreeSet<>();
        for (String registry : REGISTRIES) {
            Map<String, TagRemovals.Tag> tags = TagRemovals.none();
            Map<String, String> paths = new TreeMap<>();
            game.tags().getOrDefault(registry, Map.of()).forEach((tag, file) -> {
                TagRemovals.Tag t = tags.computeIfAbsent(tag, k -> new TagRemovals.Tag());
                for (Object v : Json.array(file.get("values"))) if (id(v) != null) t.games.add(id(v));
            });
            package_.forEach((path, file) -> {
                String namespace = path.split("/")[1], prefix = "data/" + namespace + "/tags/";
                if (!registry.equals(registry(path, prefix))) return;
                String tag = namespace + ":" + path.substring(prefix.length() + registry.length() + 1, path.length() - ".json".length());
                TagRemovals.Tag t = tags.computeIfAbsent(tag, k -> new TagRemovals.Tag());
                if (Boolean.TRUE.equals(file.get("replace"))) t.games.clear();
                t.own.addAll(Json.array(file.get("values")));
                for (Object v : Json.array(file.get("remove"))) if (id(v) != null) t.removed.add(id(v));
                paths.put(tag, path);
            });
            if (tags.values().stream().allMatch(t -> t.removed.isEmpty())) continue;
            for (String tag : TagRemovals.apply(tags, lost)) undone.add(paths.get(tag));
            for (Map.Entry<String, TagRemovals.Tag> e : tags.entrySet()) {
                String path = paths.getOrDefault(e.getKey(), path(registry, e.getKey()));
                if (e.getValue().changed || !e.getValue().removed.isEmpty() && !undone.contains(path)) files.put(path, Json.write(TagRemovals.file(package_.getOrDefault(path, Map.of()), e.getValue())));
            }
        }
        return undone;
    }

    private static String path(String registry, String tag) {
        int colon = tag.indexOf(':');
        return "data/" + tag.substring(0, colon) + "/tags/" + registry + "/" + tag.substring(colon + 1) + ".json";
    }

    /** The mod's own file of a tag (what it says beside its values kept), with these values in place of its own: each once, the first kept. */
    private static String text(Map<String, Object> own, List<Object> first, List<Object> then) {
        Map<String, Object> values = new LinkedHashMap<>();
        for (List<Object> some : List.of(first, then)) for (Object v : some) values.putIfAbsent(String.valueOf(id(v)), v);
        Map<String, Object> out = new LinkedHashMap<>(own);
        out.put("values", new ArrayList<>(values.values()));
        return Json.write(out);
    }

    private static Map<String, Object> parse(Path file) throws IOException {
        try {
            return Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    /**
     * The jar of the game an SDK is for, where the launcher that keeps the SDK keeps it (`minecraft/versions/VERSION/VERSION.jar`
     * beside `native/sdk/COMMIT/`), whether it is there or not; null for a folder that isn't so placed.
     */
    static Path gameJar(Path sdk, String game) {
        Path folder = sdk.toAbsolutePath().normalize();
        for (int up = 0; up < 3 && folder != null; up++) folder = folder.getParent();
        return folder == null || game == null ? null : folder.resolve("minecraft").resolve("versions").resolve(game).resolve(game + ".jar");
    }
}
