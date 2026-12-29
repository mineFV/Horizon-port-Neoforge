package horizonneo;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** An item its mod draws itself (ItemModels): a special model of the package's, its pictures named where Horizon's atlas has them whole. */
final class ItemModelsTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("itemmodels");
        Map<String, Path> content = new TreeMap<>();
        for (String[] file : new String[][] {{"items/pack.json", "{\"model\": {\"type\": \"minecraft:model\", \"model\": \"m:item/pack\"}}"},
                {"items/plain.json", "{\"model\": {\"type\": \"minecraft:model\", \"model\": \"m:item/plain\"}}"},
                {"items/bow.json", "{\"model\": {\"type\": \"minecraft:model\", \"model\": \"m:item/bow\"}}"},
                {"models/item/bow.json", "{\"parent\": \"m:item/any_bow\"}"}, {"models/item/any_bow.json", "{\"loader\": \"m:pieces\", \"gui_light\": \"front\", \"of\": 3}"},
                {"items/tank.json", "{\"model\": {\"type\": \"minecraft:model\", \"model\": \"m:item/tank\"}}"}, {"models/item/tank.json", "{\"loader\": \"other:pieces\"}"},
                {"models/item/pack.json", "{\"parent\": \"builtin/entity\", \"display\": {\"gui\": {\"scale\": [0.5, 0.5, 0.5]}}}"}, {"models/item/plain.json", "{\"textures\": {\"layer0\": \"m:item/plain\"}}"}}) {
            content.put("assets/m/" + file[0], put(folder, file[0], file[1].getBytes(StandardCharsets.UTF_8)));
        }
        content.put("assets/m/render/pack.png", put(folder, "render/pack.png", picture(8, 4)));
        content.put("assets/m/render/box.png", put(folder, "render/box.png", picture(8, 8)));
        WorldTextures.Read world = WorldTextures.of(content, Set.of("m"), false);
        Map<String, byte[]> made = new TreeMap<>();
        for (Map.Entry<String, Path> e : world.files().entrySet()) made.put(e.getKey(), Files.readAllBytes(e.getValue()));
        Map<String, Double> squared = WorldTextures.squared(world, made);
        ItemModels.Made items = ItemModels.of("m", content, content, made, world, squared.keySet(), Set.of(), Set.of("m"));
        String item = text(items, "items/pack.json"), own = text(items, "models/horizon_port/item/pack.json");
        check("drawn by the package, shown as its model says", item.contains("\"minecraft:special\"") && item.contains("\"m:drawn\"") && item.contains("\"base\":\"m:item/pack\""));
        check("its model names no parent any more", !text(items, "models/item/pack.json").contains("parent") && text(items, "models/item/pack.json").contains("\"gui\""));
        check("the whole of a picture wider than high, of which the atlas has the first square alone",
                squared.equals(Map.of("m:block/horizon_port/render/pack", 0.5)) && own.contains("\"m:render/pack\":\"m:block/horizon_port/render/pack_square\"")
                        && made.containsKey("assets/m/textures/block/horizon_port/render/pack_square.png"));
        check("a square one as it is", own.contains("\"m:render/box\":\"m:block/horizon_port/render/box\""));
        String bow = text(items, "items/bow.json");
        check("one read by a loader of the mod's own: its Java makes its faces, in each way it is shown and as it is used",
                bow.contains("\"type\":\"m:made\"") && bow.contains("\"gui\":{\"base\":\"m:horizon_port/made/bow\",\"model\":{\"display\":\"gui\",\"item\":\"m:bow\",\"type\":\"m:made\"},\"type\":\"minecraft:special\"}")
                        && bow.contains("\"firstperson_righthand_used\":") && bow.contains("\"display\":\"firstperson_righthand\",\"item\":\"m:bow\",\"type\":\"m:used\""));
        check("its files as they are where it makes none, and how it is lit", bow.contains("\"plain\":{\"type\":\"minecraft:model\",\"model\":\"m:item/bow\"}")
                && text(items, "models/horizon_port/made/bow.json").equals("{\"gui_light\":\"front\"}"));
        check("the mod's Java still reads its own", text(items, "models/horizon_port/original/item/bow.json").contains("any_bow"));
        check("one read by another's loader is left alone", !items.files().containsKey("assets/m/items/tank.json"));
        check("an item with a model of its own is left alone", !items.files().containsKey("assets/m/items/plain.json"));
        if (failed > 0) throw new AssertionError(failed + " of the item models' checks failed");
        System.out.println("ItemModelsTest: ok");
    }

    private static byte[] picture(int width, int height) throws Exception {
        java.io.ByteArrayOutputStream png = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB), "png", png);
        return png.toByteArray();
    }

    private static Path put(Path folder, String file, byte[] bytes) throws Exception {
        Path at = folder.resolve(file);
        Files.createDirectories(at.getParent());
        return Files.write(at, bytes);
    }

    private static String text(ItemModels.Made made, String file) {
        byte[] bytes = made.files().get("assets/m/" + file);
        return bytes == null ? "" : new String(bytes, StandardCharsets.UTF_8).replaceAll("\\s+", "");
    }

    private static void check(String what, boolean ok) {
        if (ok) return;
        failed++;
        System.out.println("  FAILED: " + what);
    }
}
