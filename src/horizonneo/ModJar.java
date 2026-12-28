package horizonneo;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;

/**
 * A mod's jar, as far as its metadata goes: which loaders' it holds, the NeoForge one's text, the manifest's
 * version, and the names of its licence files. No class is read here.
 *
 * modsToml is null without a META-INF/neoforge.mods.toml; jarVersion is null without an
 * Implementation-Version in the manifest.
 */
record ModJar(Path path, boolean neoforge, boolean fabric, boolean legacyForge, String modsToml, String jarVersion,
              List<String> manifestMixins, List<String> licenceFiles) {

    /** Fabric's metadata file, and the one Forge and NeoForge before 20.5 use. */
    static final String FABRIC = "fabric.mod.json", LEGACY_FORGE = "META-INF/mods.toml";

    /** The most a metadata entry may unpack to: a zip's sizes are its own claim. */
    static final int MAX_TEXT = 1 << 20;

    ModJar {
        manifestMixins = List.copyOf(manifestMixins);
        licenceFiles = List.copyOf(licenceFiles);
    }

    /** The jar's file name, for messages. */
    String name() {
        return path.getFileName().toString();
    }

    static ModJar open(Path path) throws IOException {
        if (!Files.isRegularFile(path)) throw new IOException(path + " isn't a file");
        try (ZipFile zip = new ZipFile(path.toFile())) {
            String modsToml = null, jarVersion = null;
            ZipEntry toml = zip.getEntry(ModsToml.PATH);
            if (toml != null) modsToml = new String(read(zip, toml, MAX_TEXT), StandardCharsets.UTF_8);
            ZipEntry manifest = zip.getEntry("META-INF/MANIFEST.MF");
            List<String> manifestMixins = new ArrayList<>();
            if (manifest != null) {
                java.util.jar.Attributes main = new Manifest(new ByteArrayInputStream(read(zip, manifest, MAX_TEXT))).getMainAttributes();
                jarVersion = main.getValue("Implementation-Version");
                // The older way to name Mixin configs: a comma-separated list in the manifest.
                String configs = main.getValue("MixinConfigs");
                if (configs != null) {
                    for (String one : configs.split(",")) if (!one.isBlank()) manifestMixins.add(one.strip());
                }
            }
            List<String> licences = new ArrayList<>();
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                if (!e.isDirectory() && licenceLike(e.getName())) licences.add(e.getName());
            }
            return new ModJar(path, toml != null, zip.getEntry(FABRIC) != null, zip.getEntry(LEGACY_FORGE) != null,
                    modsToml, jarVersion, manifestMixins, licences);
        } catch (ZipException e) {
            throw new IOException(path.getFileName() + " isn't a jar (a zip file): " + e.getMessage());
        }
    }

    /** The kinds of files that are never a licence's text, whatever their name. */
    private static final Set<String> NOT_TEXT = Set.of("CLASS", "JAVA", "KT", "JSON", "JSON5", "MCMETA", "PNG", "JPG", "GIF", "OGG", "WAV", "NBT", "TOML", "PROPERTIES", "LANG",
            "JS", "XML", "YML", "YAML", "JAR", "ZIP", "OBJ", "MTL", "GLSL", "FSH", "VSH");

    /**
     * Whether an entry's name says it is a licence: LICENSE, LICENCE, COPYING or UNLICENSE as a word of its own
     * (`LICENSE.txt`, `COPYING.LESSER`, `fastutil-LICENSE-2.0`), anywhere in the jar, on a file of text.
     */
    static boolean licenceLike(String entry) {
        if (entry.startsWith("/") || entry.contains("..") || entry.contains("\\")) return false;
        String base = entry.substring(entry.lastIndexOf('/') + 1).toUpperCase(Locale.ROOT);
        if (NOT_TEXT.contains(base.substring(base.lastIndexOf('.') + 1))) return false;
        for (String word : base.split("[^A-Z]+")) {
            if (word.matches("(?:UN)?LICEN[CS]ES?|COPYING")) return true;
        }
        return false;
    }

    /** All of an entry, refused when it unpacks to more than `cap` bytes. */
    static byte[] read(ZipFile zip, ZipEntry entry, int cap) throws IOException {
        try (InputStream in = zip.getInputStream(entry)) {
            byte[] bytes = in.readNBytes(cap + 1);
            if (bytes.length > cap) throw new IOException(entry.getName() + " unpacks to more than " + (cap >> 20) + " MiB: refused");
            return bytes;
        }
    }
}
