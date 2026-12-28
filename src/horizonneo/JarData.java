package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * What the bridge gives the stand-ins of a mod's data files that the facts don't have (Machines.given): how many recipe
 * files a server with the mod alone reads, which decides the order of its recipes (HorizonRecipes), the tags of the
 * mod's own registries, which no world of Horizon's answers for (HorizonTags), and its data maps' files, whose types its
 * Java registers and reads (HorizonDataMaps). The mods a jar carries inside it (META-INF/jarjar) aren't looked into.
 */
final class JarData {
    private JarData() {}

    /** The recipe files of a NeoForge server without a mod: 1.21.1's, of which NeoForge 21.1.266 replaces 190 and adds none (counted in its jars, 2026-12-22). */
    static final int GAME_RECIPES = 1290;

    /** The most a tag's file may unpack to. */
    private static final int MAX_TAG = 1 << 20;

    /**
     * How many recipe files (data/NAMESPACE/recipe/) a server with that jar alone reads, each id once: the game's and
     * NeoForge's counted in the server's own jars when one is given, else GAME_RECIPES of them, and the jar's.
     */
    static int recipeFiles(Path jar, Path server) throws IOException {
        Set<String> game = new TreeSet<>();
        if (server != null) {
            Path libraries = server.resolve("libraries");
            if (Files.isDirectory(libraries)) {
                try (Stream<Path> s = Files.walk(libraries)) {
                    // The game's resources are in its -extra jar, NeoForge's in its universal one.
                    for (Path p : s.filter(p -> p.getFileName().toString().matches("server-.*-extra\\.jar|neoforge-.*-universal\\.jar")).toList()) recipes(p, game);
                }
            }
        }
        Set<String> own = new TreeSet<>();
        recipes(jar, own);
        if (game.isEmpty()) return GAME_RECIPES + (int) own.stream().filter(n -> !n.startsWith("data/minecraft/")).count();
        game.addAll(own);
        return game.size();
    }

    private static void recipes(Path jar, Set<String> into) throws IOException {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                String name = entries.nextElement().getName();
                if (name.matches("data/[^/]+/recipe/.+\\.json")) into.add(name);
            }
        }
    }

    /** Registries of the game's that neither its own data files nor NeoForge's give a tag (counted in 1.21.1's and 21.1.266's jars, 2026-12-25): the mod's are all there are. */
    static final List<String> UNTAGGED = List.of("attribute", "block_entity_type", "data_component_type", "mob_effect");

    /**
     * The tags the jar's files give the registries of those namespaces (data/NAMESPACE/tags/REGISTRY'S NAMESPACE/ITS
     * NAME/) and those of UNTAGGED, each there even without one, by registry then tag: what each holds, in its files' order, a tag in it ("#a:b") replaced by what that one
     * holds, each once. A registry one of whose files isn't of that plain form (another file it refers to missing, values
     * it removes) is left out: its tags aren't known, and asking them says so.
     */
    static Map<String, Map<String, List<String>>> ownTags(Path jar, Collection<String> namespaces) throws IOException {
        Map<String, Map<String, List<Object>>> files = new TreeMap<>();
        Set<String> unknown = new TreeSet<>();
        for (String registry : UNTAGGED) files.put(registry, new TreeMap<>());
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String[] parts = e.getName().split("/", 5);
                if (parts.length != 5 || !parts[0].equals("data") || !parts[2].equals("tags") || !parts[4].endsWith(".json")) continue;
                int slash = parts[4].indexOf('/');
                boolean own = namespaces.contains(parts[3]) && slash > 0;
                if (!own && !UNTAGGED.contains(parts[3])) continue;
                String registry = own ? parts[3] + ":" + parts[4].substring(0, slash) : parts[3];
                String tag = parts[1] + ":" + parts[4].substring(own ? slash + 1 : 0, parts[4].length() - 5);
                Map<String, Object> file;
                try {
                    file = Json.object(Json.parse(new String(ModJar.read(zip, e, MAX_TAG), StandardCharsets.UTF_8)));
                } catch (Json.Invalid invalid) {
                    file = Map.of("unreadable", true);
                }
                if (!Set.of("values", "replace").containsAll(file.keySet())) unknown.add(registry);
                files.computeIfAbsent(registry, r -> new TreeMap<>()).put(tag, Json.array(file.get("values")));
            }
        }
        Map<String, Map<String, List<String>>> out = new TreeMap<>();
        for (Map.Entry<String, Map<String, List<Object>>> registry : files.entrySet()) {
            Map<String, List<String>> tags = new TreeMap<>();
            boolean known = !unknown.contains(registry.getKey());
            for (String tag : registry.getValue().keySet()) {
                Set<String> members = new LinkedHashSet<>();
                known &= members(tag, registry.getValue(), members, new LinkedHashSet<>());
                tags.put(tag, List.copyOf(members));
            }
            if (known) out.put(registry.getKey(), tags);
        }
        return out;
    }

    /**
     * The jar's data maps' files (data/NAMESPACE/data_maps/PATH.json), by "NAMESPACE:PATH" in that order: each its JSON on
     * one line, as the Java is to read it, or nothing for a file the game can't read either (it takes no comment, no comma
     * before a closing bracket, nothing after the value: observed). NeoForge's own types' files (data/neoforge/) aren't
     * among them: what they give is in the facts (the furnace fuels) or isn't modelled.
     */
    static Map<String, String> dataMaps(Path jar) throws IOException {
        Map<String, String> files = new TreeMap<>();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String[] parts = e.getName().split("/", 4);
                if (parts.length != 4 || !parts[0].equals("data") || !parts[2].equals("data_maps") || parts[1].equals("neoforge") || !parts[3].endsWith(".json")) continue;
                files.put(parts[1] + ":" + parts[3].substring(0, parts[3].length() - 5), line(new String(ModJar.read(zip, e, MAX_TAG), StandardCharsets.UTF_8)));
            }
        }
        return files;
    }

    /** A JSON text on one line, its words unchanged; nothing when it isn't JSON to the letter. */
    static String line(String text) {
        if (text.startsWith("\uFEFF")) text = text.substring(1);
        try {
            Json.parse(text);
        } catch (Json.Invalid e) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        boolean quoted = false, comma = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                out.append(c);
                if (c == '\\') out.append(text.charAt(++i));
                else if (c == '"') quoted = false;
                continue;
            }
            if (c == '\n' || c == '\r' || c == '\t' || c == ' ') {
                if (c == ' ') out.append(c);
                continue;
            }
            // What Json.parse lets through: a comment, and a comma before a closing bracket.
            if (c == '/' || comma && (c == '}' || c == ']')) return "";
            comma = c == ',';
            quoted = c == '"';
            out.append(c);
        }
        return out.toString().strip();
    }

    /** What a tag holds, put in `into`; false when that isn't known: an entry of another form, a tag without a file, one within itself. */
    private static boolean members(String tag, Map<String, List<Object>> files, Set<String> into, Set<String> open) {
        List<Object> values = files.get(tag);
        if (values == null || !open.add(tag)) return false;
        for (Object value : values) {
            // An entry that isn't required is an object: {"id": ..., "required": false}.
            String id = value instanceof String s ? s : Json.text(Json.object(value), "id");
            if (id == null) return false;
            if (!id.startsWith("#")) into.add(id.indexOf(':') < 0 ? "minecraft:" + id : id);
            else if (!members(id.substring(1), files, into, open)) return false;
        }
        open.remove(tag);
        return true;
    }
}
