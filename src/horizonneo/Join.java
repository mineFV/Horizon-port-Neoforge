package horizonneo;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

/**
 * `join`: several mods put in one jar, as NeoForge lets a jar hold several (its neoforge.mods.toml lists each), for one package to hold them all: a mod with the libraries it needs, whose classes it
 * calls; small mods that then carry the library model once. The first is the package's own: its id, name, version and picture. What each says of itself stays its own; a file two of them have under one
 * name is put together where the game would (tags, languages, services), and refused where it can't be told which is meant.
 */
final class Join {
    private Join() {}

    /** Entries of a jar's metadata written anew here, or that no longer hold once the jar isn't what it was (signatures). */
    private static boolean own(String name) {
        return name.equals(ModsToml.PATH) || name.equals("META-INF/MANIFEST.MF") || name.equals("META-INF/jarjar/metadata.json")
                || name.startsWith("META-INF/") && name.indexOf('/', 9) < 0 && name.matches(".*\\.(SF|RSA|DSA|EC)");
    }

    static int run(List<ModJar> jars, Path to, PrintStream out) throws IOException, ModsToml.Invalid {
        if (Files.exists(to)) throw new IOException(to + " is already there: it isn't written over");
        Map<String, byte[]> files = new TreeMap<>();
        Map<String, String> from = new TreeMap<>();
        Map<String, Object> toml = new LinkedHashMap<>();
        List<Object> mods = new ArrayList<>(), mixins = new ArrayList<>(), transformers = new ArrayList<>(), carried = new ArrayList<>();
        Map<String, Object> dependencies = new LinkedHashMap<>();
        Set<String> licences = new LinkedHashSet<>(), ids = new LinkedHashSet<>(), manifestMixins = new LinkedHashSet<>();
        List<String> notes = new ArrayList<>();
        String version = null;
        for (ModJar jar : jars) {
            if (jar.modsToml() == null) throw new IOException(jar.name() + " isn't a NeoForge mod: it has no " + ModsToml.PATH);
            ModsToml read = ModsToml.read(jar.modsToml(), jar.jarVersion());
            for (ModsToml.Mod m : read.mods()) if (!ids.add(m.modId())) throw new IOException(m.modId() + " is given twice (" + jar.name() + ")");
            String id = read.mods().get(0).modId();
            if (version == null) version = jar.jarVersion() == null ? read.mods().get(0).version() : jar.jarVersion();
            licences.add(read.declaredLicense() == null ? "not declared (" + id + ")" : read.declaredLicense());
            manifestMixins.addAll(jar.manifestMixins());
            Map<String, Object> root;
            try {
                root = Toml.parse(jar.modsToml()).root();
            } catch (Toml.Problem e) {
                throw new IOException(jar.name() + ", " + ModsToml.PATH + ", " + e.getMessage());
            }
            for (String one : List.of("modLoader", "loaderVersion")) if (root.get(one) != null) toml.putIfAbsent(one, root.get(one));
            // Each with what its own jar fills in (its version).
            int i = 0;
            for (Map<String, Object> m : Toml.tables(root.get("mods"))) {
                Map<String, Object> mod = new LinkedHashMap<>(m);
                mod.put("version", read.mods().get(i).version());
                mod.put("displayName", read.mods().get(i).displayName());
                mod.put("description", read.mods().get(i++).description());
                mods.add(mod);
            }
            dependencies.putAll(Toml.table(root.get("dependencies")));
            for (Map.Entry<String, Object> e : root.entrySet()) if (e.getKey().equals("modproperties")) toml.merge(e.getKey(), e.getValue(), Join::both);
            mixins.addAll(Toml.tables(root.get("mixins")));
            // Its access transformers under a name of their own: the file NeoForge reads when none is named has the same in every jar.
            List<String> named = read.accessTransformers().isEmpty() ? List.of("META-INF/accesstransformer.cfg") : read.accessTransformers();
            try (ZipFile zip = new ZipFile(jar.path().toFile())) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry e = entries.nextElement();
                    String name = e.getName();
                    if (e.isDirectory()) continue;
                    if (name.equals("META-INF/jarjar/metadata.json")) carried.addAll(carried(ModJar.read(zip, e, ModJar.MAX_TEXT), jar));
                    if (own(name)) continue;
                    byte[] bytes = zip.getInputStream(e).readAllBytes();
                    if (named.contains(name)) {
                        name = "META-INF/accesstransformer-" + id + "-" + named.indexOf(name) + ".cfg";
                        transformers.add(new LinkedHashMap<>(Map.of("file", name)));
                    }
                    // What says something of one jar alone, at its root: the first's stays there, the others' go under their own name.
                    if (files.containsKey(name) && !Arrays.equals(files.get(name), bytes) && (name.indexOf('/') < 0 || jar.licenceFiles().contains(name))) name = "META-INF/joined/" + id + "/" + name;
                    byte[] before = files.get(name);
                    if (before != null && !Arrays.equals(before, bytes)) bytes = together(name, before, bytes, from.get(name), jar.name(), notes);
                    files.put(name, bytes);
                    from.putIfAbsent(name, jar.name());
                }
            }
        }
        toml.put("license", String.join("; ", licences));
        toml.put("mods", mods);
        if (!mixins.isEmpty()) toml.put("mixins", mixins);
        if (!transformers.isEmpty()) toml.put("accessTransformers", transformers);
        if (!dependencies.isEmpty()) toml.put("dependencies", dependencies);
        files.put(ModsToml.PATH, Toml.write(toml).getBytes(StandardCharsets.UTF_8));
        if (!carried.isEmpty()) files.put("META-INF/jarjar/metadata.json", Json.write(new LinkedHashMap<>(Map.of("jars", carried))).getBytes(StandardCharsets.UTF_8));
        write(files, manifest(version, manifestMixins), to);
        out.println("Joined " + String.join(", ", ids) + " in " + to + ": " + files.size() + " files, " + files.keySet().stream().filter(n -> n.endsWith(".class")).count() + " classes.");
        for (String note : notes) out.println("  note: " + note);
        out.println("Each mod's licence stays its own (" + String.join("; ", licences) + "): what they allow of a jar that holds them all is yours to check before you share it.");
        return Main.DONE;
    }

    /**
     * The jar of each mod a jar holds, for what takes one mod's at a time: its own metadata, the files under its own namespace; those under any other go with the first, no class with any. The jar itself
     * when it holds one.
     */
    static List<ModJar> apart(ModJar jar, Path dir) throws IOException {
        Map<String, Object> root;
        try {
            root = jar.modsToml() == null ? Map.of() : Toml.parse(jar.modsToml()).root();
        } catch (Toml.Problem e) {
            throw new IOException(jar.name() + ", " + ModsToml.PATH + ", " + e.getMessage());
        }
        List<Map<String, Object>> mods = Toml.tables(root.get("mods"));
        if (mods.size() < 2) return List.of(jar);
        List<ModJar> out = new ArrayList<>();
        for (Map<String, Object> mod : mods) {
            String id = Toml.text(mod, "modId");
            Map<String, byte[]> files = new TreeMap<>();
            try (ZipFile zip = new ZipFile(jar.path().toFile())) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry e = entries.nextElement();
                    String[] parts = e.getName().split("/", 3);
                    if (e.isDirectory() || own(e.getName()) || e.getName().endsWith(".class")) continue;
                    boolean content = parts.length == 3 && (parts[0].equals("assets") || parts[0].equals("data"));
                    boolean others = content && mods.stream().anyMatch(m -> m != mod && parts[1].equals(Toml.text(m, "modId")));
                    if (!others && (out.isEmpty() || content && parts[1].equals(id))) files.put(e.getName(), zip.getInputStream(e).readAllBytes());
                }
            }
            Map<String, Object> toml = new LinkedHashMap<>(root);
            toml.keySet().removeAll(Set.of("dependencies", "mixins", "accessTransformers"));
            toml.put("mods", List.of(mod));
            files.put(ModsToml.PATH, Toml.write(toml).getBytes(StandardCharsets.UTF_8));
            Path to = dir.resolve(id + ".jar");
            write(files, manifest(jar.jarVersion(), Set.of()), to);
            out.add(ModJar.open(to));
        }
        return out;
    }

    private static List<Object> carried(byte[] metadata, ModJar jar) throws IOException {
        try {
            return new ArrayList<>(Json.array(Json.object(Json.parse(new String(metadata, StandardCharsets.UTF_8))).get("jars")));
        } catch (Json.Invalid e) {
            throw new IOException(jar.name() + ", META-INF/jarjar/metadata.json isn't JSON: " + e.getMessage());
        }
    }

    /** A file two jars have under one name, put together as the game reads two packs: tags and languages joined, services listed; the same carried library kept once. Anything else can't be told. */
    private static byte[] together(String name, byte[] a, byte[] b, String of, String and, List<String> notes) throws IOException {
        if (name.startsWith("META-INF/services/")) return (new String(a, StandardCharsets.UTF_8).stripTrailing() + "\n" + new String(b, StandardCharsets.UTF_8)).getBytes(StandardCharsets.UTF_8);
        if (name.startsWith("META-INF/jarjar/")) return a;
        if (name.startsWith("META-INF/maven/") || name.startsWith(".cache/")) return a;
        boolean tag = name.matches("data/[^/]+/tags/.*\\.json"), language = name.matches("assets/[^/]+/lang/[^/]+\\.json"), map = name.matches("data/[^/]+/data_maps/.*\\.json");
        if (tag || language || map) {
            try {
                Map<String, Object> first = Json.object(Json.parse(new String(a, StandardCharsets.UTF_8))), second = Json.object(Json.parse(new String(b, StandardCharsets.UTF_8)));
                return Json.write(both(first, second)).getBytes(StandardCharsets.UTF_8);
            } catch (Json.Invalid e) {
                throw new IOException(name + " (" + of + " and " + and + ") isn't JSON: " + e.getMessage());
            }
        }
        if (name.endsWith(".class")) throw new IOException(name + " is in " + of + " and in " + and + ", and they differ: which one the game would load can't be told");
        notes.add(name + ": that of " + of + " kept, " + and + " has another");
        return a;
    }

    /** Two tables as one: tables joined in turn, lists put end to end without what the first has, anything else the second's, as a later pack's. */
    private static Object both(Object a, Object b) {
        if (a instanceof Map<?, ?> && b instanceof Map<?, ?>) {
            Map<String, Object> out = new LinkedHashMap<>(Json.object(a));
            Json.object(b).forEach((k, v) -> out.merge(k, v, Join::both));
            return out;
        }
        if (a instanceof List<?> x && b instanceof List<?> y) {
            List<Object> out = new ArrayList<>(x);
            for (Object o : y) if (!out.contains(o)) out.add(o);
            return out;
        }
        return b;
    }

    private static byte[] manifest(String version, Set<String> mixins) throws IOException {
        Manifest manifest = new Manifest();
        Attributes main = manifest.getMainAttributes();
        main.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        if (version != null) main.put(Attributes.Name.IMPLEMENTATION_VERSION, version);
        if (!mixins.isEmpty()) main.putValue("MixinConfigs", String.join(",", mixins));
        java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
        manifest.write(bytes);
        return bytes.toByteArray();
    }

    /** The manifest first, as jars have it; every time the same bytes for the same jars. Carried jars stay as they are, for NeoForge to read them in place. */
    private static void write(Map<String, byte[]> files, byte[] manifest, Path to) throws IOException {
        if (to.toAbsolutePath().getParent() != null) Files.createDirectories(to.toAbsolutePath().getParent());
        Map<String, byte[]> all = new LinkedHashMap<>(Collections.singletonMap("META-INF/MANIFEST.MF", manifest));
        all.putAll(files);
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(to))) {
            for (Map.Entry<String, byte[]> e : all.entrySet()) {
                ZipEntry entry = new ZipEntry(e.getKey());
                entry.setTime(315532800000L);
                if (e.getKey().endsWith(".jar")) {
                    entry.setMethod(ZipEntry.STORED);
                    CRC32 crc = new CRC32();
                    crc.update(e.getValue());
                    entry.setCrc(crc.getValue());
                    entry.setSize(e.getValue().length);
                }
                zip.putNextEntry(entry);
                zip.write(e.getValue());
                zip.closeEntry();
            }
        }
    }
}
