package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** The blocks an enderman puts none on (Endermen): the mod's of NeoForge's tag, from its jar to the package's table. */
final class EndermenTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("endermen"), jar = folder.resolve("m.jar");
        List<String> notes = new ArrayList<>();
        yes("none without the file", Endermen.read(folder, Set.of("m"), notes).isEmpty());
        try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(jar))) {
            out.putNextEntry(new ZipEntry("data/neoforge/tags/block/enderman_place_on_blacklist.json"));
            out.write("{\"values\": [\"m:wall\", {\"id\": \"m:glass\", \"required\": false}, \"other:wall\", \"#m:walls\"]}".getBytes(StandardCharsets.UTF_8));
        }
        Endermen.write(folder, jar);
        Set<String> blocks = Endermen.read(folder, Set.of("m"), notes);
        yes("the mod's own", blocks.equals(Set.of("m:wall", "m:glass")));
        yes("a tag among them said", notes.size() == 1 && notes.get(0).contains("#m:walls"));
        yes("the table", Endermen.table(blocks).contains("pub const BARE: &[&str] = &[\n    \"m:glass\",\n    \"m:wall\",\n];"));
        // Nothing is left behind.
        try (java.util.stream.Stream<Path> all = Files.walk(folder)) {
            for (Path one : all.sorted(java.util.Comparator.reverseOrder()).toList()) Files.delete(one);
        }
        System.exit(failed > 0 ? 1 : 0);
    }

    private static void yes(String what, boolean ok) {
        System.out.println((ok ? "  ok: " : "  FAIL: ") + what);
        if (!ok) failed++;
    }
}
