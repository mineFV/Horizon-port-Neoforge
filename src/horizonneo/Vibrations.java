package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The mod's own game events that sculk hears: NeoForge has each in its registry, its frequency in a data map. Horizon's registry has the game's alone, and one it doesn't know isn't told to anybody.
 * The game has one for each frequency, by which amethyst passes on what a sensor heard (minecraft:resonate_1 to 15), which whoever hears any hears: it is told in the place of the mod's.
 */
final class Vibrations {
    private Vibrations() {}

    static final String FREQUENCIES = "data/neoforge/data_maps/game_event/vibration_frequencies.json";
    private static final String TAGS = "data/minecraft/tags/game_event/";
    /** The most one of them may unpack to. */
    private static final int MOST = 1 << 20;

    /** The file, in the bundle's sdk/, that `port` writes: what the jar says of them, whole. */
    static final String FILE = "vibrations.json";

    /** Writes sdk/vibrations.json: the jar's data map and its tags of game events, each file by its name; nothing for a jar without the map. */
    static void write(Path folder, Path jar) throws IOException {
        Map<String, Object> files = new TreeMap<>();
        try (ZipFile zip = new ZipFile(jar.toFile())) {
            for (ZipEntry e : java.util.Collections.list(zip.entries())) {
                if (!e.getName().equals(FREQUENCIES) && !(e.getName().startsWith(TAGS) && e.getName().endsWith(".json"))) continue;
                try {
                    files.put(e.getName(), Json.parse(new String(ModJar.read(zip, e, MOST), StandardCharsets.UTF_8)));
                } catch (Json.Invalid invalid) {
                    // The game reads none of it either.
                }
            }
        }
        if (!files.containsKey(FREQUENCIES)) return;
        Files.writeString(folder.resolve(FILE), Json.write(new TreeMap<>(Map.of("schema", 1, "files", files))) + "\n", StandardCharsets.UTF_8);
    }

    /** Each of the mod's events that is heard, by what `port` wrote. */
    static Map<String, String> read(Path folder, Set<String> owned, List<String> notes) throws IOException {
        Path file = folder.resolve(FILE);
        if (!Files.isRegularFile(file)) return Map.of();
        try {
            return of(Json.object(Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8))).get("files")), owned, notes);
        } catch (Json.Invalid e) {
            throw new IOException(file + " can't be read: " + e.getMessage());
        }
    }

    /** Each of the mod's events that is heard, with the game's told in its place; what of the others is said in `notes`. */
    static Map<String, String> of(Map<String, Object> files, Set<String> owned, List<String> notes) {
        Map<String, String> events = new TreeMap<>();
        if (!(Json.object(files.get(FREQUENCIES)).get("values") instanceof Map<?, ?> values)) return events;
        Set<String> heard = tagged(files, "vibrations"), warden = tagged(files, "warden_can_listen"), others = new TreeSet<>();
        for (String tag : List.of("ignore_vibrations_sneaking", "allay_can_listen", "shrieker_can_listen")) others.addAll(tagged(files, tag));
        for (Map.Entry<?, ?> e : values.entrySet()) {
            String event = String.valueOf(e.getKey());
            Object given = e.getValue() instanceof Map<?, ?> m && m.get("value") instanceof Map<?, ?> inner ? inner : e.getValue();
            if (event.indexOf(':') < 0 || !owned.contains(event.substring(0, event.indexOf(':')))) continue;
            // In no tag, nobody hears it in NeoForge either.
            if (!heard.contains(event) && !warden.contains(event) && !others.contains(event)) continue;
            int frequency = given instanceof Map<?, ?> m && m.get("frequency") instanceof Number n ? n.intValue() : 0;
            if (frequency < 1 || frequency > 15 || !heard.contains(event) || !warden.contains(event) || others.contains(event)) {
                notes.add("the game event " + event + " isn't told: the game has none of its frequency that the same beings hear");
                continue;
            }
            events.put(event, "minecraft:resonate_" + frequency);
        }
        return events;
    }

    private static Set<String> tagged(Map<String, Object> files, String tag) {
        Set<String> all = new TreeSet<>();
        if (!(Json.object(files.get(TAGS + tag + ".json")).get("values") instanceof Collection<?> values)) return all;
        for (Object v : values) {
            Object id = v instanceof Map<?, ?> m ? m.get("id") : v;
            if (id instanceof String s) all.add(s);
        }
        return all;
    }

    /** `types.rs`: them. */
    static String table(Map<String, String> events) {
        StringBuilder b = new StringBuilder("/// The mod's own game events that sculk hears, and the game's of the same frequency, told in their place (lib.rs, \"gameevent\").\npub const EVENTS: &[(&str, &str)] = &[\n");
        events.forEach((event, told) -> b.append("    (").append(Machines.rust(event)).append(", ").append(Machines.rust(told)).append("),\n"));
        return b.append("];\n").toString();
    }
}
