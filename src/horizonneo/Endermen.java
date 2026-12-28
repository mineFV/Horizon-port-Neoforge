package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The mod's blocks an enderman puts none on: those it adds to NeoForge's tag for it, which NeoForge's endermen ask. Horizon's know no tag of NeoForge's, but say what they are about to put on what
 * (its `entity_place`).
 */
final class Endermen {
    private Endermen() {}

    /** The file, in the bundle's sdk/, that `port` writes: what the jar's file of the tag holds. */
    static final String FILE = "endermen.json";
    private static final String TAG = "data/neoforge/tags/block/enderman_place_on_blacklist.json";
    /** The most it may unpack to. */
    private static final int MOST = 1 << 20;

    /** Writes sdk/endermen.json; nothing for a jar that adds nothing to the tag. */
    static void write(Path folder, Path jar) throws IOException {
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            ZipEntry e = zip.getEntry(TAG);
            if (e == null) return;
            Object values = Json.object(Json.parse(new String(ModJar.read(zip, e, MOST), StandardCharsets.UTF_8))).get("values");
            Files.writeString(folder.resolve(FILE), Json.write(new TreeMap<>(Map.of("schema", 1, "blocks", Json.array(values)))) + "\n", StandardCharsets.UTF_8);
        } catch (Json.Invalid invalid) {
            // The game reads none of it either.
        }
    }

    /** The package's own of them; a tag among them is said in `notes`. */
    static Set<String> read(Path folder, Set<String> owned, List<String> notes) throws IOException {
        Set<String> blocks = new TreeSet<>();
        Path file = folder.resolve(FILE);
        if (!Files.isRegularFile(file)) return blocks;
        try {
            for (Object v : Json.array(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("blocks"))) {
                String id = ServerTags.id(v);
                if (id == null || id.startsWith("#")) notes.add("an enderman may put a block on those of " + v + ", which NeoForge's don't: a tag in the one for it isn't read");
                else if (owned.contains(id.substring(0, id.indexOf(':')))) blocks.add(id);
            }
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
        return blocks;
    }

    /** `types.rs`: them. */
    static String table(Set<String> blocks) {
        StringBuilder b = new StringBuilder("/// The mod's blocks an enderman puts none on (lib.rs, entity_place): what it adds to NeoForge's tag for it.\npub const BARE: &[&str] = &[\n");
        for (String block : blocks) b.append("    ").append(Machines.rust(block)).append(",\n");
        return b.append("];\n").toString();
    }
}
