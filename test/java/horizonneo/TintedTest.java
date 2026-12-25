package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The coloured faces of a block with a block entity (Models.Tinted): taken out of its model, for its block entity to draw in the colour the mod's Java gives. */
final class TintedTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("tinted");
        Map<String, Path> content = new TreeMap<>();
        String element = "{\"from\": [0, 0, 0], \"to\": [16, 16, 16], \"faces\": {\"up\": {\"texture\": \"#top\"}, \"north\": {\"texture\": \"#led\", \"tintindex\": 1}}}";
        String plain = "{\"from\": [2, 2, 2], \"to\": [3, 3, 3], \"faces\": {\"up\": {\"texture\": \"#top\"}}}";
        for (String[] file : new String[][] {
                {"models/block/tank_base.json", "{\"render_type\": \"minecraft:cutout\", \"textures\": {\"top\": \"m:block/top\"}, \"elements\": [" + element + ", " + plain + "]}"},
                {"models/block/tank.json", "{\"parent\": \"m:block/tank_base\", \"textures\": {\"led\": \"m:block/led\"}}"},
                {"blockstates/tank.json", "{\"variants\": {\"facing=north\": {\"model\": \"m:block/tank\"}, \"facing=east\": {\"model\": \"m:block/tank\", \"x\": 90, \"y\": 180}, \"facing=up\": {\"model\": \"m:block/dull\"}}}"},
                {"blockstates/decor.json", "{\"variants\": {\"\": {\"model\": \"m:block/tank\"}}}"},
                {"models/block/dull.json", "{\"textures\": {\"top\": \"m:block/top\"}, \"elements\": [" + plain + "]}"},
                {"blockstates/dull.json", "{\"variants\": {\"\": {\"model\": \"m:block/dull\"}}}"},
                {"models/block/loaded.json", "{\"loader\": \"x:other\", \"elements\": [" + element + "]}"},
                {"blockstates/loaded.json", "{\"variants\": {\"\": {\"model\": \"m:block/loaded\"}}}"},
                {"models/block/lamp.json", "{\"loader\": \"mekanism:data_based\", \"no_data\": \"m:block/lamp_off\", \"emitting\": \"m:block/lamp_on\"}"},
                {"models/block/lamp_off.json", "{\"parent\": \"m:block/dull\", \"textures\": {\"core\": \"m:block/off\"}, \"elements\": [" + plain + ", " + plain.replace("#top", "#core") + "]}"},
                {"models/block/lamp_on.json", "{\"parent\": \"m:block/dull\", \"textures\": {\"core\": \"m:block/on\"}, \"elements\": [" + plain + ", " + plain.replace("#top", "#core") + "]}"},
                {"blockstates/lamp.json", "{\"variants\": {\"\": {\"model\": \"m:block/lamp\"}}}"}}) {
            Path at = folder.resolve("assets/m/" + file[0]);
            Files.createDirectories(at.getParent());
            content.put("assets/m/" + file[0], Files.writeString(at, file[1]));
        }
        Models.Rewritten made = Models.rewrite(content, Set.of("m:tank", "m:dull", "m:loaded", "m:lamp"));
        Map<String, List<Models.Faces>> of = new TreeMap<>();
        for (Models.Tinted t : made.tinted()) of.put(t.block(), t.faces());
        check("a block with coloured faces and one whose model its data changes, no other", of.keySet().equals(Set.of("m:tank", "m:lamp")));
        check("each variant's faces, turned as it turns its model; none for a model without any", new java.util.HashSet<>(of.get("m:tank")).equals(Set.of(
                new Models.Faces("facing=north", "m:horizon_port/block/tank/coloured", null, 0, 0), new Models.Faces("facing=east", "m:horizon_port/block/tank/coloured", null, 90, 180),
                new Models.Faces("facing=up", null, null, 0, 0))));
        String coloured = text(made, "models/horizon_port/block/tank/coloured.json"), rest = text(made, "models/horizon_port/block/tank/plain.json");
        check("the coloured face alone, over its model, drawn as it is", coloured.contains("\"parent\":\"m:block/tank\"") && coloured.contains("tintindex") && !coloured.contains("\"up\"") && coloured.contains("minecraft:cutout"));
        check("the others without it", !rest.contains("tintindex") && !rest.contains("\"north\"") && rest.contains("\"up\"") && rest.contains("minecraft:cutout"));
        String state = text(made, "blockstates/tank.json");
        check("the blockstate names the model without them, turned as it was", state.contains("m:horizon_port/block/tank/plain") && state.contains("\"y\":180") && state.contains("m:block/dull"));
        check("the block's own model stays: its item is drawn from it", !made.files().containsKey("assets/m/models/block/tank.json"));
        check("one without a block entity keeps its faces", !made.files().containsKey("assets/m/blockstates/decor.json"));
        check("a lamp's faces that change with its data, both ways", of.get("m:lamp").equals(List.of(new Models.Faces("", "m:horizon_port/block/lamp_off/coloured", "m:horizon_port/block/lamp_off/coloured_with", 0, 0)))
                && text(made, "models/horizon_port/block/lamp_off/coloured_with.json").contains("\"parent\":\"m:block/lamp_on\"")
                && !text(made, "models/horizon_port/block/lamp_off/coloured.json").contains("#top"));
        String table = Models.table(made.sided(), made.tinted(), null);
        check("told the package", table.contains("(\"m:lamp\", &[(\"\", \"m:horizon_port/block/lamp_off/coloured\", \"m:horizon_port/block/lamp_off/coloured_with\", 0, 0)]),"));
        if (failed > 0) throw new AssertionError(failed + " of the coloured faces' checks failed");
        System.out.println("TintedTest: ok");
    }

    private static String text(Models.Rewritten made, String file) {
        byte[] bytes = made.files().get("assets/m/" + file);
        return bytes == null ? "" : new String(bytes, StandardCharsets.UTF_8).replace(" ", "").replace("\n", "");
    }

    private static void check(String what, boolean ok) {
        if (ok) return;
        failed++;
        System.out.println("FAIL: " + what);
    }
}
