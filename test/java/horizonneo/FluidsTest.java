package horizonneo;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.imageio.ImageIO;

/** The buckets of the mod's fluids (Fluids.of): the fluid's picture where NeoForge's shape of it is; one of the game's own named, never copied. */
final class FluidsTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("fluids"), pictures = Files.createDirectories(folder.resolve("fluids"));
        // A shape of two pixels in one line and one in the next, of four by four.
        BufferedImage mask = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB), own = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        for (int[] p : new int[][] {{1, 1}, {2, 1}, {2, 2}}) mask.setRGB(p[0], p[1], -1);
        for (int i = 0; i < 16; i++) own.setRGB(i % 4, i / 4, 0xFF808080);
        ImageIO.write(mask, "png", pictures.resolve("item-mask-bucket_fluid.png").toFile());
        Map<String, Path> content = new TreeMap<>();
        for (String name : new String[] {"brine", "heavy"}) {
            Path model = folder.resolve(name + ".json");
            content.put("assets/m/models/item/" + name + "_bucket.json", Files.writeString(model, "{\"loader\": \"neoforge:fluid_container\", \"parent\": \"neoforge:item/bucket\", \"fluid\": \"m:" + name + "\"}"));
        }
        Path still = folder.resolve("still.png");
        ImageIO.write(own, "png", still.toFile());
        content.put("assets/m/textures/block/brine.png", still);
        Map<String, Object> types = new TreeMap<>();
        types.put("m:brine", Json.parse("{\"bucket\": \"m:brine_bucket\", \"can_drown\": true, \"fields\": {\"stillTexture\": \"m:block/brine\", \"flowingTexture\": \"m:block/brine\", \"color\": -256}}"));
        types.put("m:heavy", Json.parse("{\"bucket\": \"m:heavy_bucket\", \"fields\": {\"stillTexture\": \"minecraft:block/water_still\", \"flowingTexture\": \"minecraft:block/water_flow\", \"color\": -15916969}}"));
        Fluids.Made made = Fluids.of(new Fluids.Read(types, pictures), content, Map.of(), new WorldTextures.Read(Map.of(), Map.of()), Set.of("m"));
        yes("both drawn", made.notes().stream().anyMatch(n -> n.contains("2 buckets drawn with the fluid in it")));
        yes("the mod's own picture cut to the shape", made.files().containsKey("assets/m/textures/item/horizon_port/brine_bucket_fluid.png"));
        yes("the game's not copied", made.files().keySet().stream().noneMatch(f -> f.contains("heavy") && f.endsWith(".png")));
        String shape = text(made, "assets/m/models/item/horizon_port/heavy_bucket_fluid.json"), item = text(made, "assets/m/items/heavy_bucket.json");
        yes("a box for each line of the shape, named by the game's picture", shape.contains("\"fluid\":\"minecraft:block/water_still\"") && shape.contains("\"from\":[4,8,7.498]") && shape.contains("\"to\":[12,12,8.502]")
                && shape.contains("\"from\":[8,4,7.498]") && shape.contains("\"uv\":[4,4,12,8]") && shape.contains("\"uv\":[12,4,4,8]"));
        yes("over the game's bucket, in the fluid's colour", item.contains("\"minecraft:composite\"") && item.contains("\"minecraft:item/bucket\"") && item.contains("\"value\":-15916969"));
        yes("those one drowns in", made.table().contains("pub const DROWNS: &[&str] = &[\"m:brine\"];\n"));
        System.exit(failed > 0 ? 1 : 0);
    }

    private static String text(Fluids.Made made, String file) {
        return made.files().containsKey(file) ? new String(made.files().get(file), StandardCharsets.UTF_8).replaceAll("\\s+", "").replaceAll("(\\d)\\.0\\b", "$1") : "";
    }

    private static void yes(String what, boolean ok) {
        System.out.println((ok ? "  ok: " : "  FAIL: ") + what);
        if (!ok) failed++;
    }
}
