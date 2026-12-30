package horizonneo;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * Which libraries outside the mod jar and the model may be translated from their own bytecode, on the user's machine:
 * open-source libraries shipped with a NeoForge server (by package, with each one's licence), and every jar the mod
 * carries itself under {@code META-INF/jarjar/} (recursively, picking the highest version per {@code group:artifact} as
 * listed in {@code META-INF/jarjar/metadata.json}). Classes of the game, NeoForge and FML are never open, wherever they
 * appear.
 *
 * <p>Kept simple for jarjar resolution: Maven version ranges ({@code version.range}) and special qualifier aliases
 * ({@code sp}, {@code ga}, {@code final}) aren't interpreted, version comparison isn't done across carried jars vs the
 * server's libraries (carried jars win over server open packages, while the model always wins over both), and
 * multi-release entries under {@code META-INF/versions/} aren't read.
 *
 * <p>All jar reading is on demand: {@link Index} records only class locations from zip central directories and parses
 * bytecode only when a class is actually queried.
 */
final class OpenLibraries {
    private OpenLibraries() {}

    /** System property used by tests alone to add extra open packages: comma-separated {@code pkg=licence} entries. */
    static final String EXTRA_PROPERTY = "horizonneo.open.packages";

    /** Open library packages (internal-name prefixes) and their licences. */
    static final Map<String, String> PACKAGES = new TreeMap<>(Map.ofEntries(
            Map.entry("it/unimi/dsi/fastutil/", "Apache-2.0"),
            Map.entry("org/joml/", "MIT"),
            Map.entry("com/google/common/", "Apache-2.0"),
            Map.entry("com/google/gson/", "Apache-2.0"),
            Map.entry("com/google/thirdparty/", "Apache-2.0"),
            Map.entry("org/apache/commons/", "Apache-2.0"),
            Map.entry("org/apache/logging/", "Apache-2.0"),
            Map.entry("com/mojang/brigadier/", "MIT"),
            Map.entry("com/mojang/datafixers/", "MIT"),
            Map.entry("com/mojang/serialization/", "MIT"),
            Map.entry("io/netty/", "Apache-2.0"),
            Map.entry("org/objectweb/asm/", "BSD-3-Clause"),
            Map.entry("org/slf4j/", "MIT")));

    /** Packages of the game, NeoForge and FML: never translated from bytecode, wherever they live. */
    static final List<String> FORBIDDEN = List.of(
            "net/minecraft/",
            "com/mojang/blaze3d/",
            "com/mojang/math/",
            "com/mojang/authlib/",
            "net/neoforged/",
            "cpw/mods/");

    private static final int MAX_NESTED_JAR = 64 << 20;
    private static final int MAX_DEPTH = 8;

    /** Summary of one translated open library, for {@code sdk/libraries.json} and {@code SdkPack.readme}. */
    record Summary(String jar, String licence) {}

    /** Statistics for one translated open library jar, for {@code translation.md}. */
    record Translated(String jar, String licence, int classes, int methods, int refusing, Map<String, Integer> reasons) {
        Summary summary() {
            return new Summary(jar, licence);
        }
    }

    /** Whether {@code internalName} belongs to the game, NeoForge or FML and must never be translated. */
    static boolean forbidden(String internalName) {
        if (internalName == null) return true;
        for (String prefix : FORBIDDEN) if (internalName.startsWith(prefix)) return true;
        return false;
    }

    /**
     * The licence of {@code internalName} if its package is open, or null if it isn't in an open package (or is
     * forbidden or part of Java's library).
     */
    static String packageLicence(String internalName) {
        if (internalName == null || forbidden(internalName) || Library.library(internalName)) return null;
        for (Map.Entry<String, String> e : PACKAGES.entrySet()) {
            if (internalName.startsWith(e.getKey())) return e.getValue();
        }
        String extra = System.getProperty(EXTRA_PROPERTY);
        if (extra != null && !extra.isBlank()) {
            for (String item : extra.split(",")) {
                String trimmed = item.strip();
                if (trimmed.isEmpty()) continue;
                int eq = trimmed.indexOf('=');
                String pkg = (eq < 0 ? trimmed : trimmed.substring(0, eq)).strip().replace('.', '/');
                String lic = eq < 0 ? "MIT" : trimmed.substring(eq + 1).strip();
                if (!pkg.endsWith("/")) pkg += "/";
                if (internalName.startsWith(pkg)) return lic.isEmpty() ? "MIT" : lic;
            }
        }
        return null;
    }

    static boolean isOpenPackage(String internalName) {
        return packageLicence(internalName) != null;
    }

    /**
     * Whether a jar entry is a licence or notice file to copy into {@code licenses/<jar>/}: {@code LICENSE*},
     * {@code NOTICE*}, {@code META-INF/LICENSE*}, {@code META-INF/NOTICE*}, case-insensitive.
     */
    static boolean licenceEntry(String entry) {
        if (entry == null || entry.startsWith("/") || entry.contains("..") || entry.contains("\\")) return false;
        String upper = entry.toUpperCase(Locale.ROOT);
        String rest = upper.startsWith("META-INF/") ? upper.substring("META-INF/".length()) : upper;
        if (rest.contains("/")) return false;
        return rest.startsWith("LICENSE") || rest.startsWith("NOTICE");
    }

    // ---- jarjar version comparison ----

    /** Compares two artifact version strings: higher version > lower version; release > pre-release qualifier. */
    static int compareVersion(String a, String b) {
        String va = a == null ? "" : a.strip(), vb = b == null ? "" : b.strip();
        if (va.equals(vb)) return 0;
        if (va.isEmpty()) return -1;
        if (vb.isEmpty()) return 1;
        int da = va.indexOf('-'), db = vb.indexOf('-');
        String ma = da < 0 ? va : va.substring(0, da), mb = db < 0 ? vb : vb.substring(0, db);
        String qa = da < 0 ? "" : va.substring(da + 1), qb = db < 0 ? "" : vb.substring(db + 1);
        int main = compareSegments(ma.split("\\."), mb.split("\\."), true);
        if (main != 0) return main;
        if (qa.isEmpty() && qb.isEmpty()) return 0;
        // A release without qualifier is newer than a pre-release (-alpha, -beta, -SNAPSHOT...).
        if (qa.isEmpty()) return 1;
        if (qb.isEmpty()) return -1;
        return compareSegments(qa.split("[.-]"), qb.split("[.-]"), false);
    }

    private static int compareSegments(String[] a, String[] b, boolean zeroPad) {
        int n = Math.max(a.length, b.length);
        for (int i = 0; i < n; i++) {
            String sa = i < a.length ? a[i] : (zeroPad ? "0" : "");
            String sb = i < b.length ? b[i] : (zeroPad ? "0" : "");
            if (sa.equals(sb)) continue;
            if (sa.isEmpty()) return -1;
            if (sb.isEmpty()) return 1;
            boolean na = digits(sa), nb = digits(sb);
            int cmp = na && nb ? new BigInteger(sa).compareTo(new BigInteger(sb))
                    : na ? 1 : nb ? -1 : sa.compareToIgnoreCase(sb);
            if (cmp != 0) return cmp;
        }
        return 0;
    }

    private static boolean digits(String s) {
        if (s.isEmpty()) return false;
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
        return true;
    }

    // ---- carried jars (META-INF/jarjar/) ----

    private record Meta(String key, String version) {}

    private record RawCandidate(String key, String version, String fileName, byte[] bytes) {}

    private record CarriedJar(String key, String version, String fileName, String licence,
            Map<String, byte[]> openClasses, Set<String> allClasses, Map<String, List<String>> services,
            Map<String, byte[]> licenceFiles) {}

    /** All class names in carried jars (including nested ones), for {@code JavaWorld.carried}. */
    static Set<String> carriedClassNames(ModJar jar) throws IOException {
        Set<String> out = new TreeSet<>();
        for (CarriedJar c : loadCarried(jar)) out.addAll(c.allClasses());
        return out;
    }

    private static List<CarriedJar> loadCarried(ModJar jar) throws IOException {
        if (jar == null) return List.of();
        Map<String, RawCandidate> winners = resolveCarried(jar);
        if (winners.isEmpty()) return List.of();
        List<CarriedJar> out = new ArrayList<>();
        for (RawCandidate c : winners.values()) out.add(parseCarried(c));
        return out;
    }

    /**
     * Collects all jars under {@code META-INF/jarjar/} starting from the mod jar and recursively inside winning carried
     * jars, keeping the highest version per {@code group:artifact}. If expanding a nested jar upgrades an already
     * expanded artifact, resolution restarts with the higher version winning so stale children from the lower version
     * are dropped.
     */
    private static Map<String, RawCandidate> resolveCarried(ModJar jar) throws IOException {
        List<RawCandidate> roots = readNestedFromZipFile(jar.path());
        if (roots.isEmpty()) return Map.of();
        Map<String, RawCandidate> floors = new TreeMap<>();
        Map<String, RawCandidate> winners = new TreeMap<>();
        Set<String> expanded = new HashSet<>();
        Map<String, Integer> depth = new HashMap<>();
        for (RawCandidate r : roots) {
            takeIfHigher(floors, r);
            if (takeIfHigher(winners, r)) depth.put(r.key(), 1);
        }
        for (int pass = 0; pass < MAX_DEPTH + 2; pass++) {
            boolean upgradedExpanded = false;
            boolean changed = false;
            for (String key : List.copyOf(winners.keySet())) {
                if (!expanded.add(key)) continue;
                int d = depth.getOrDefault(key, 1);
                if (d >= MAX_DEPTH) continue;
                RawCandidate current = winners.get(key);
                List<RawCandidate> children = readNestedFromBytes(current.bytes());
                for (RawCandidate child : children) {
                    takeIfHigher(floors, child);
                    RawCandidate best = floors.get(child.key());
                    boolean hadExpanded = expanded.contains(best.key());
                    if (takeIfHigher(winners, best)) {
                        depth.put(best.key(), d + 1);
                        changed = true;
                        if (hadExpanded) upgradedExpanded = true;
                    }
                }
            }
            if (upgradedExpanded) {
                // Re-expand from roots using the highest known version per key so stale children of superseded jars drop.
                winners = new TreeMap<>();
                expanded.clear();
                depth.clear();
                for (RawCandidate r : roots) {
                    RawCandidate best = floors.get(r.key());
                    if (takeIfHigher(winners, best)) depth.put(best.key(), 1);
                }
                continue;
            }
            if (!changed) break;
        }
        return winners;
    }

    private static boolean takeIfHigher(Map<String, RawCandidate> winners, RawCandidate candidate) {
        RawCandidate existing = winners.get(candidate.key());
        if (existing == null || compareVersion(candidate.version(), existing.version()) > 0) {
            winners.put(candidate.key(), candidate);
            return true;
        }
        return false;
    }

    private static Map<String, Meta> parseMetadata(byte[] jsonBytes) {
        Map<String, Meta> out = new HashMap<>();
        if (jsonBytes == null) return out;
        try {
            Object parsed = Json.parse(new String(jsonBytes, StandardCharsets.UTF_8));
            for (Object item : Json.array(Json.object(parsed).get("jars"))) {
                Map<String, Object> m = Json.object(item);
                String path = normalizeJarPath(Json.text(m, "path"));
                if (path == null || path.isEmpty()) continue;
                Map<String, Object> id = Json.object(m.get("identifier"));
                String group = Json.text(id, "group"), artifact = Json.text(id, "artifact");
                String key = group != null && artifact != null ? group + ":" + artifact : baseName(path);
                Map<String, Object> ver = Json.object(m.get("version"));
                String version = Json.text(ver, "artifactVersion");
                out.put(path, new Meta(key, version == null ? "" : version));
            }
        } catch (Json.Invalid | RuntimeException ignored) {
            // Malformed jarjar metadata falls back to file names.
        }
        return out;
    }

    private static String normalizeJarPath(String path) {
        if (path == null) return null;
        String p = path.replace('\\', '/');
        while (p.startsWith("./") || p.startsWith("/")) p = p.startsWith("./") ? p.substring(2) : p.substring(1);
        return p;
    }

    private static String baseName(String path) {
        int slash = path.lastIndexOf('/');
        return slash < 0 ? path : path.substring(slash + 1);
    }

    private static List<RawCandidate> readNestedFromZipFile(Path jarPath) throws IOException {
        List<RawCandidate> out = new ArrayList<>();
        try (ZipFile zip = new ZipFile(jarPath.toFile())) {
            ZipEntry metaEntry = zip.getEntry("META-INF/jarjar/metadata.json");
            Map<String, Meta> meta = metaEntry == null ? Map.of() : parseMetadata(ModJar.read(zip, metaEntry, ModJar.MAX_TEXT));
            List<ZipEntry> jarEntries = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (!e.isDirectory() && e.getName().startsWith("META-INF/jarjar/") && e.getName().endsWith(".jar")) jarEntries.add(e);
            }
            jarEntries.sort((a, b) -> a.getName().compareTo(b.getName()));
            for (ZipEntry e : jarEntries) {
                String norm = normalizeJarPath(e.getName());
                String fileName = baseName(norm);
                Meta m = meta.getOrDefault(norm, new Meta(fileName, ""));
                out.add(new RawCandidate(m.key(), m.version(), fileName, ModJar.read(zip, e, MAX_NESTED_JAR)));
            }
        }
        return out;
    }

    private static List<RawCandidate> readNestedFromBytes(byte[] jarBytes) throws IOException {
        byte[] metaBytes = null;
        Map<String, byte[]> jars = new TreeMap<>();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(jarBytes))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                if (e.isDirectory()) continue;
                String name = normalizeJarPath(e.getName());
                if ("META-INF/jarjar/metadata.json".equals(name)) {
                    metaBytes = readBounded(in, ModJar.MAX_TEXT, name);
                } else if (name.startsWith("META-INF/jarjar/") && name.endsWith(".jar")) {
                    jars.put(name, readBounded(in, MAX_NESTED_JAR, name));
                }
            }
        }
        if (jars.isEmpty()) return List.of();
        Map<String, Meta> meta = parseMetadata(metaBytes);
        List<RawCandidate> out = new ArrayList<>();
        for (Map.Entry<String, byte[]> e : jars.entrySet()) {
            String fileName = baseName(e.getKey());
            Meta m = meta.getOrDefault(e.getKey(), new Meta(fileName, ""));
            out.add(new RawCandidate(m.key(), m.version(), fileName, e.getValue()));
        }
        return out;
    }

    private static CarriedJar parseCarried(RawCandidate c) throws IOException {
        Map<String, byte[]> openClasses = new HashMap<>();
        Set<String> allClasses = new TreeSet<>();
        Map<String, List<String>> services = new TreeMap<>();
        Map<String, byte[]> licenceFiles = new TreeMap<>();
        Set<String> packageLicences = new TreeSet<>();
        String tomlLicense = null, manifestLicense = null;
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(c.bytes()))) {
            for (ZipEntry e; (e = in.getNextEntry()) != null; ) {
                if (e.isDirectory()) continue;
                String name = e.getName();
                if (name.endsWith(".class") && !name.startsWith("META-INF/") && !name.endsWith("module-info.class")) {
                    String internal = name.substring(0, name.length() - ".class".length());
                    allClasses.add(internal);
                    if (!forbidden(internal) && !Library.library(internal)) {
                        openClasses.putIfAbsent(internal, readBounded(in, Analyzer.MAX_CLASS, name));
                        String pkgLic = packageLicence(internal);
                        if (pkgLic != null) packageLicences.add(pkgLic);
                    }
                } else if (name.startsWith("META-INF/services/") && name.length() > "META-INF/services/".length()) {
                    String file = name.substring("META-INF/services/".length());
                    if (!file.contains("/")) {
                        String service = file.replace('.', '/');
                        String text = new String(readBounded(in, Analyzer.MAX_CLASS, name), StandardCharsets.UTF_8);
                        List<String> providers = services.computeIfAbsent(service, k -> new ArrayList<>());
                        for (String line : text.split("\n")) {
                            int hash = line.indexOf('#');
                            String p = (hash >= 0 ? line.substring(0, hash) : line).trim().replace('.', '/');
                            if (!p.isEmpty() && !providers.contains(p)) providers.add(p);
                        }
                    }
                } else if (licenceEntry(name)) {
                    licenceFiles.putIfAbsent(name, readBounded(in, ModJar.MAX_TEXT, name));
                } else if (name.equals(ModsToml.PATH)) {
                    try {
                        String text = new String(readBounded(in, ModJar.MAX_TEXT, name), StandardCharsets.UTF_8);
                        tomlLicense = ModsToml.read(text, null).declaredLicense();
                    } catch (ModsToml.Invalid | RuntimeException ignored) {
                        // A carried jar's toml may be incomplete.
                    }
                } else if (name.equals("META-INF/MANIFEST.MF")) {
                    try {
                        Manifest mf = new Manifest(new ByteArrayInputStream(readBounded(in, ModJar.MAX_TEXT, name)));
                        String bl = mf.getMainAttributes().getValue("Bundle-License");
                        if (bl != null && !bl.isBlank()) manifestLicense = bl.strip();
                    } catch (IOException | RuntimeException ignored) {
                        // Ignore unreadable manifests.
                    }
                }
            }
        }
        String licence = !packageLicences.isEmpty() ? String.join(", ", packageLicences)
                : tomlLicense != null && !tomlLicense.isBlank() ? tomlLicense
                : manifestLicense != null ? manifestLicense
                : "carried by the mod";
        return new CarriedJar(c.key(), c.version(), c.fileName(), licence, openClasses, allClasses, services, licenceFiles);
    }

    private static byte[] readBounded(ZipInputStream in, int cap, String name) throws IOException {
        byte[] bytes = in.readNBytes(cap + 1);
        if (bytes.length > cap) throw new IOException(name + " unpacks to more than " + (cap >> 20) + " MiB: refused");
        return bytes;
    }

    // ---- lazy index over server jars + carried jars ----

    private record ServerEntry(Path jar, String entry) {}

    /**
     * Lazy index over a NeoForge server's classpath jars and the mod's carried jars. Only zip central directories are
     * scanned up front; class files are decompressed and parsed strictly on demand and cached.
     */
    static final class Index implements AutoCloseable {
        static final Index EMPTY = new Index(Map.of(), Map.of(), Map.of(), Set.of(), Map.of(), false);

        private final Map<String, ServerEntry> serverEntries;
        private final Map<String, CarriedJar> carriedByClass;
        private final Map<String, CarriedJar> carriedByFile;
        private final Set<String> carriedNames;
        private final Map<String, List<String>> carriedServices;
        private final boolean hasAnyOpenServer;
        private final Map<Path, ZipFile> openZips = new HashMap<>();
        private final Map<String, Optional<ClassData>> serverCache = new HashMap<>();
        private final Map<String, Optional<ClassData>> carriedCache = new HashMap<>();
        private final Map<String, ClassData> outsideView;

        private Index(Map<String, ServerEntry> serverEntries, Map<String, CarriedJar> carriedByClass,
                Map<String, CarriedJar> carriedByFile, Set<String> carriedNames,
                Map<String, List<String>> carriedServices, boolean hasAnyOpenServer) {
            this.serverEntries = serverEntries;
            this.carriedByClass = carriedByClass;
            this.carriedByFile = carriedByFile;
            this.carriedNames = carriedNames;
            this.carriedServices = carriedServices;
            this.hasAnyOpenServer = hasAnyOpenServer;
            this.outsideView = serverEntries.isEmpty() ? Map.of() : new OutsideMap(this);
        }

        static Index open(ModJar jar, List<Path> serverJars) throws IOException {
            List<CarriedJar> carried = loadCarried(jar);
            if (carried.isEmpty() && serverJars.isEmpty()) return EMPTY;
            Map<String, ServerEntry> serverEntries = new HashMap<>();
            boolean hasAnyOpenServer = false;
            for (Path p : serverJars) {
                try (ZipFile zip = new ZipFile(p.toFile())) {
                    for (Enumeration<? extends ZipEntry> e = zip.entries(); e.hasMoreElements(); ) {
                        ZipEntry entry = e.nextElement();
                        String name = entry.getName();
                        if (entry.isDirectory() || !name.endsWith(".class") || name.startsWith("META-INF/") || name.endsWith("module-info.class")) continue;
                        String internal = name.substring(0, name.length() - ".class".length());
                        if (serverEntries.putIfAbsent(internal, new ServerEntry(p, name)) == null && !hasAnyOpenServer && isOpenPackage(internal)) {
                            hasAnyOpenServer = true;
                        }
                    }
                }
            }
            Map<String, CarriedJar> carriedByClass = new HashMap<>();
            Map<String, CarriedJar> carriedByFile = new TreeMap<>();
            Set<String> carriedNames = new TreeSet<>();
            Map<String, List<String>> carriedServices = new TreeMap<>();
            for (CarriedJar c : carried) {
                carriedByFile.putIfAbsent(c.fileName(), c);
                carriedNames.addAll(c.allClasses());
                for (String cls : c.openClasses().keySet()) carriedByClass.putIfAbsent(cls, c);
                c.services().forEach((service, providers) -> {
                    List<String> target = carriedServices.computeIfAbsent(service, k -> new ArrayList<>());
                    for (String p : providers) if (!target.contains(p)) target.add(p);
                });
            }
            return new Index(serverEntries, carriedByClass, carriedByFile, carriedNames, carriedServices, hasAnyOpenServer);
        }

        /** Whether there are no open library classes available at all (neither carried jars nor open server packages). */
        boolean hasNoOpen() {
            return carriedByClass.isEmpty() && !hasAnyOpenServer;
        }

        /** Lazy {@code outside} map over all classes in the server jars (parses a class only when {@code get} asks). */
        Map<String, ClassData> outside() {
            return outsideView;
        }

        /** All class names in carried jars (for {@code JavaWorld.carried}). */
        Set<String> carriedNames() {
            return carriedNames;
        }

        /** Services listed by carried jars under {@code META-INF/services/}. */
        Map<String, List<String>> services() {
            return carriedServices;
        }

        /** Whether {@code internalName} belongs to a winning carried jar (and isn't forbidden). */
        boolean isCarriedOpen(String internalName) {
            return carriedByClass.containsKey(internalName);
        }

        /** Whether {@code internalName} is available as an open library class (carried jar or open server package). */
        boolean hasOpen(String internalName) {
            if (internalName == null || forbidden(internalName) || Library.library(internalName)) return false;
            return carriedByClass.containsKey(internalName) || (isOpenPackage(internalName) && serverEntries.containsKey(internalName));
        }

        /** Parses and returns the open library class on demand; null if not open or unreadable. */
        ClassData openClass(String internalName) {
            if (!hasOpen(internalName)) return null;
            if (carriedByClass.containsKey(internalName)) {
                return carriedCache.computeIfAbsent(internalName, k -> {
                    byte[] bytes = carriedByClass.get(k).openClasses().get(k);
                    if (bytes == null) return Optional.empty();
                    try {
                        return Optional.of(ClassData.parse(bytes));
                    } catch (IOException | RuntimeException e) {
                        return Optional.empty();
                    }
                }).orElse(null);
            }
            return serverClass(internalName);
        }

        /** Parses and returns any class from the server jars on demand; null if absent or unreadable. */
        ClassData serverClass(String internalName) {
            if (!serverEntries.containsKey(internalName)) return null;
            return serverCache.computeIfAbsent(internalName, k -> {
                ServerEntry se = serverEntries.get(k);
                if (se == null) return Optional.empty();
                try {
                    ZipFile zip = openZips.get(se.jar());
                    if (zip == null) {
                        zip = new ZipFile(se.jar().toFile());
                        openZips.put(se.jar(), zip);
                    }
                    ZipEntry entry = zip.getEntry(se.entry());
                    if (entry == null) return Optional.empty();
                    return Optional.of(ClassData.parse(ModJar.read(zip, entry, Analyzer.MAX_CLASS)));
                } catch (IOException | RuntimeException e) {
                    return Optional.empty();
                }
            }).orElse(null);
        }

        /** The jar file name from which an open class came, or null. */
        String jarOf(String internalName) {
            CarriedJar c = carriedByClass.get(internalName);
            if (c != null) return c.fileName();
            if (isOpenPackage(internalName)) {
                ServerEntry se = serverEntries.get(internalName);
                if (se != null) return se.jar().getFileName().toString();
            }
            return null;
        }

        /** The licence of an open class, or null. */
        String licenceOf(String internalName) {
            CarriedJar c = carriedByClass.get(internalName);
            if (c != null) return c.licence();
            return packageLicence(internalName);
        }

        /** Copies the licence files of each translated library jar into {@code dest/<jar's name>/}. */
        void copyLicences(List<Translated> libraries, Path dest) throws IOException {
            if (libraries.isEmpty()) return;
            Map<String, Path> serverJarsByName = new HashMap<>();
            for (ServerEntry se : serverEntries.values()) serverJarsByName.putIfAbsent(se.jar().getFileName().toString(), se.jar());
            for (Translated lib : libraries) {
                Map<String, byte[]> files = new TreeMap<>();
                CarriedJar carried = carriedByFile.get(lib.jar());
                if (carried != null) {
                    files.putAll(carried.licenceFiles());
                } else {
                    Path jarPath = serverJarsByName.get(lib.jar());
                    if (jarPath != null) {
                        try (ZipFile zip = new ZipFile(jarPath.toFile())) {
                            for (Enumeration<? extends ZipEntry> e = zip.entries(); e.hasMoreElements(); ) {
                                ZipEntry entry = e.nextElement();
                                if (!entry.isDirectory() && licenceEntry(entry.getName())) {
                                    files.putIfAbsent(entry.getName(), ModJar.read(zip, entry, ModJar.MAX_TEXT));
                                }
                            }
                        }
                    }
                }
                if (files.isEmpty()) continue;
                Path dir = dest.resolve(lib.jar());
                for (Map.Entry<String, byte[]> f : files.entrySet()) {
                    Path out = dir.resolve(f.getKey()).normalize();
                    if (!out.startsWith(dir.normalize())) continue;
                    Files.createDirectories(out.getParent());
                    Files.write(out, f.getValue());
                }
            }
        }

        @Override
        public void close() throws IOException {
            IOException first = null;
            for (ZipFile zip : openZips.values()) {
                try {
                    zip.close();
                } catch (IOException e) {
                    if (first == null) first = e;
                }
            }
            openZips.clear();
            if (first != null) throw first;
        }
    }

    /** Lazy {@code Map<String, ClassData>} backed by {@link Index#serverEntries}: parses only entries asked for. */
    private static final class OutsideMap extends AbstractMap<String, ClassData> {
        private final Index index;

        OutsideMap(Index index) {
            this.index = index;
        }

        @Override
        public int size() {
            return index.serverEntries.size();
        }

        @Override
        public boolean isEmpty() {
            return index.serverEntries.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return key instanceof String s && index.serverEntries.containsKey(s);
        }

        @Override
        public ClassData get(Object key) {
            return key instanceof String s ? index.serverClass(s) : null;
        }

        @Override
        public Set<String> keySet() {
            return index.serverEntries.keySet();
        }

        @Override
        public Set<Entry<String, ClassData>> entrySet() {
            Map<String, ClassData> all = new LinkedHashMap<>();
            for (String k : index.serverEntries.keySet()) {
                ClassData c = index.serverClass(k);
                if (c != null) all.put(k, c);
            }
            return all.entrySet();
        }
    }
}
