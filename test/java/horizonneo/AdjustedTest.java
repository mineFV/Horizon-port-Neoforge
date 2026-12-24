package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** What the package changes of the content's blocks for what their own code says (Adjusted). */
public final class AdjustedTest {
    private AdjustedTest() {}

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("adjusted blocks");
        String cable = "{\"template\": \"minecraft:andesite\", \"properties\": {\"hardness\": 1.0}, \"state_properties\": {\"fluid_logged\": {\"type\": \"enum\", \"values\": [\"empty\", \"water\", \"lava\"]}}, "
                + "\"default_state\": {\"fluid_logged\": \"empty\"}, \"state_light\": {\"properties\": [\"fluid_logged\"], \"values\": {\"lava\": 15}, \"default\": 0}}";
        String machine = "{\"template\": \"minecraft:andesite\", \"properties\": {\"sounds\": \"minecraft:iron_block\"}, \"state_properties\": {\"active\": {\"type\": \"boolean\"}, "
                + "\"fluid_logged\": {\"type\": \"enum\", \"values\": [\"empty\", \"water\", \"lava\"]}}, \"default_state\": {\"active\": \"false\", \"fluid_logged\": \"empty\"}, "
                + "\"state_light\": {\"properties\": [\"active\", \"fluid_logged\"], \"values\": {\"true,empty\": 8, \"true,water\": 8, \"true,lava\": 15, \"false,lava\": 15}, \"default\": 0}}";
        String glass = "{\"template\": \"minecraft:glowstone\"}", plain = "{\"template\": \"minecraft:stone\"}";
        Map<String, byte[]> made = new TreeMap<>();
        Map.of("cable", cable, "machine", machine, "glass", glass, "plain", plain).forEach((name, text) -> made.put("data/m/horizon/block/" + name + ".json", text.getBytes(StandardCharsets.UTF_8)));
        List<String> logged = new ArrayList<>();
        Map<String, byte[]> out = Adjusted.files(Map.of("m:glass", SdkPack.SKIPS, "m:machine", SdkPack.SHINES, "m:plain", 1), Map.<String, Path>of(), made, logged);
        c.same("those changed", List.of("data/m/horizon/block/cable.json", "data/m/horizon/block/glass.json", "data/m/horizon/block/machine.json"), List.copyOf(out.keySet()));
        c.same("those that hold water", List.of("m:cable", "m:machine"), logged.stream().sorted().toList());
        Map<String, Object> one = read(out, "cable");
        c.same("on the block that holds water, by its own property", "minecraft:heavy_core", one.get("template"));
        c.same("none of its own left", null, one.get("state_properties"));
        c.same("nor a default of it", null, one.get("default_state"));
        c.same("its light, as it is for one that holds nothing", Map.of("default", 0L), Json.object(one.get("state_light")));
        c.same("its sounds, those of the template it had", "minecraft:andesite", Json.object(one.get("properties")).get("sounds"));
        Map<String, Object> two = read(out, "machine");
        c.same("another property stays", java.util.Set.of("active"), Json.object(two.get("state_properties")).keySet());
        c.same("its light by that one", Map.of("true", 8L), Json.object(Json.object(two.get("state_light")).get("values")));
        c.same("its own sounds kept", "minecraft:iron_block", Json.object(two.get("properties")).get("sounds"));
        c.same("a light its code answers for", true, Json.object(two.get("properties")).get("dynamic_light"));
        c.same("one whose faces aren't drawn beside its like is glass", "minecraft:glass", read(out, "glass").get("template"));
        System.exit(c.done());
    }

    private static Map<String, Object> read(Map<String, byte[]> files, String name) throws Exception {
        return Json.object(Json.parse(new String(files.get("data/m/horizon/block/" + name + ".json"), StandardCharsets.UTF_8)));
    }
}
