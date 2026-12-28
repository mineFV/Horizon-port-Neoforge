package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** The shape of the blocks that fill the other cells of a mod's larger ones (Cells), of made-up block files. */
final class CellsTest {
    public static void main(String[] args) throws Exception {
        Checks c = new Checks("cells");
        Path dir = Files.createTempDirectory("cells");
        try {
            Map<String, Path> files = new TreeMap<>();
            // Two cells high, whatever it says; one that reaches north or south of itself, as it faces; one that stands out by a pixel; one of the template's shape.
            put(files, dir, "tall", "{\"template\": \"stone\", \"state_properties\": {\"on\": {\"type\": \"boolean\"}}, \"shapes\": {\"properties\": [\"on\"], \"values\": {\"true\": [[0, 0, 0, 1, 2, 1]]}, \"default\": [[0, 0, 0, 1, 2, 1]]}}");
            put(files, dir, "long", "{\"template\": \"stone\", \"state_properties\": {\"on\": {\"type\": \"boolean\"}, \"facing\": {\"type\": \"enum\", \"values\": [\"north\", \"south\"]}}, \"shapes\": {\"properties\": [\"on\", \"facing\"],"
                    + " \"values\": {\"true,north\": [[0, 0, -1, 1, 0.5, 1]], \"false,north\": [[0, 0, -1, 1, 0.5, 1]]}, \"default\": [[0, 0, 0, 1, 0.5, 1.75]]}}");
            put(files, dir, "sorter", "{\"template\": \"stone\", \"shapes\": {\"default\": [[-0.0625, 0, 0, 1.0625, 1, 1]]}}");
            put(files, dir, "plain", "{\"template\": \"stone\"}");
            put(files, dir, "filler", "{\"template\": \"stone\", \"properties\": {\"occludes\": false}, \"shapes\": {\"default\": []}}");
            // No shape, and no block entity that could belong to another's.
            put(files, dir, "mist", "{\"template\": \"stone\", \"shapes\": {\"default\": []}}");
            Cells.Made made = Cells.of(files, Map.of(), Set.of("m:filler", "m:tall", "m:long"));
            c.same("the one that fills", List.of("m:filler"), made.fillers());
            c.same("each other cell, by what its shape depends on", List.of(
                    new Cells.Cell("m:long", "facing=north", 0, 0, -1, "c1"), new Cells.Cell("m:long", "facing=south", 0, 0, 1, "c2"), new Cells.Cell("m:tall", "", 0, 1, 0, "c3")), made.cells());
            String filler = "data/m/horizon/block/filler.json";
            c.same("its file alone written", Set.of(filler), made.files().keySet());
            Map<String, Object> file = Json.object(Json.parse(new String(made.files().get(filler), StandardCharsets.UTF_8)));
            c.same("with one property more", "{\n  \"horizon_cell\": {\n    \"type\": \"enum\",\n    \"values\": [\n      \"none\",\n      \"c1\",\n      \"c2\",\n      \"c3\"\n    ]\n  }\n}",
                    sorted(file.get("state_properties")).strip());
            c.same("none unless said", "none", Json.object(file.get("default_state")).get(Cells.PROPERTY));
            Map<String, Object> shapes = Json.object(file.get("shapes")), values = Json.object(shapes.get("values"));
            c.same("by it", Cells.PROPERTY, shapes.get("property"));
            c.yes("the whole as it stands from there", box(values, "none").isEmpty() && box(values, "c1").equals(List.of(0.0, 0.0, 0.0, 1.0, 0.5, 2.0)) && box(values, "c2").equals(List.of(0.0, 0.0, -1.0, 1.0, 0.5, 0.75))
                    && box(values, "c3").equals(List.of(0.0, -1.0, 0.0, 1.0, 1.0, 1.0)));
            c.yes("what else it says kept", Boolean.FALSE.equals(Json.object(file.get("properties")).get("occludes")));
            c.yes("for the package's code", made.table().contains("pub const FILLERS: &[&str] = &[\"m:filler\"];\n") && made.table().contains("    (\"m:long\", \"facing=north\", [0, 0, -1], \"c1\"),\n"));
            files.remove(filler);
            c.same("nothing to fill with, nothing written", Map.of(), Cells.of(files, Map.of(), Set.of("m:tall")).files());
        } finally {
            Port.delete(dir);
        }
        System.exit(c.done());
    }

    private static List<Double> box(Map<String, Object> values, String name) {
        List<Object> boxes = Json.array(values.get(name));
        return boxes.isEmpty() ? List.of() : Json.array(boxes.get(0)).stream().map(d -> ((Number) d).doubleValue()).toList();
    }

    private static String sorted(Object json) {
        Map<String, Object> out = new TreeMap<>();
        Json.object(json).forEach((k, v) -> out.put(k, new TreeMap<>(Json.object(v))));
        return Json.write(out);
    }

    private static void put(Map<String, Path> files, Path dir, String name, String json) throws Exception {
        files.put("data/m/horizon/block/" + name + ".json", Files.writeString(dir.resolve(name + ".json"), json));
    }
}
