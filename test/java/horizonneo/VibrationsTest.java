package horizonneo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The mod's own game events, told as the game's of the same frequency (Vibrations): those alone that the same beings hear. */
final class VibrationsTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("vibrations");
        Map<String, Object> files = new TreeMap<>();
        List<String> notes = new ArrayList<>();
        yes("none without a data map", Vibrations.of(files, Set.of("m"), notes).isEmpty());
        files.put(Vibrations.FREQUENCIES, Json.parse("{\"values\": {\"m:hum\": {\"frequency\": 4}, \"m:thump\": {\"value\": {\"frequency\": 10}, \"replace\": true}, "
                + "\"m:shy\": {\"frequency\": 3}, \"m:silent\": {\"frequency\": 2}, \"other:hum\": {\"frequency\": 5}, \"m:loud\": {\"frequency\": 16}}}"));
        files.put("data/minecraft/tags/game_event/vibrations.json", Json.parse("{\"values\": [\"m:hum\", {\"id\": \"m:thump\", \"required\": false}, \"m:shy\", \"other:hum\", \"m:loud\"]}"));
        files.put("data/minecraft/tags/game_event/warden_can_listen.json", Json.parse("{\"values\": [\"m:hum\", \"m:thump\", \"m:loud\", \"other:hum\"]}"));
        Map<String, String> events = Vibrations.of(files, Set.of("m"), notes);
        yes("by its frequency", events.equals(Map.of("m:hum", "minecraft:resonate_4", "m:thump", "minecraft:resonate_10")));
        yes("one the wardens don't hear is said, and one the game has no frequency for", notes.size() == 2 && notes.get(0).contains("m:shy") && notes.get(1).contains("m:loud"));
        yes("the table", Vibrations.table(events).contains("pub const EVENTS: &[(&str, &str)] = &[\n    (\"m:hum\", \"minecraft:resonate_4\"),\n"));
        // Read in the jar by `port`, from its file by `pack`.
        Path jar = folder.resolve("m.jar");
        try (java.util.zip.ZipOutputStream out = new java.util.zip.ZipOutputStream(Files.newOutputStream(jar))) {
            for (Map.Entry<String, Object> e : files.entrySet()) {
                out.putNextEntry(new java.util.zip.ZipEntry(e.getKey()));
                out.write(Json.write(e.getValue()).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
        }
        yes("no file of them, none", Vibrations.read(folder, Set.of("m"), notes).isEmpty());
        Vibrations.write(folder, jar);
        yes("the same by the file port writes", Vibrations.read(folder, Set.of("m"), new ArrayList<>()).equals(events));
        System.exit(failed > 0 ? 1 : 0);
    }

    private static void yes(String what, boolean ok) {
        System.out.println((ok ? "  ok: " : "  FAIL: ") + what);
        if (!ok) failed++;
    }
}
