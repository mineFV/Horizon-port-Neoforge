package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** The items' declarations as NeoForge has them (ItemContent): what burns, what one flies with. */
final class ItemContentTest {
    private static int failed;

    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("item-content");
        Path said = folder.resolve(ItemContent.FILE);
        Files.writeString(said, "{\"schema\":1,\"fuels\":{\"minecraft:coal_block\":16000,\"m:charcoal\":1600},\"elytras\":[\"m:wings\"],\"gliders\":[\"m:suit\"]}");
        Map<String, Path> content = new TreeMap<>();
        for (String[] item : List.of(new String[] {"wings", "minecraft:flint"}, new String[] {"suit", "minecraft:flint"}, new String[] {"charcoal", "minecraft:flint"}, new String[] {"plain", "minecraft:stick"},
                new String[] {"block", "minecraft:coal_block"}, new String[] {"as_it_is", "minecraft:flint"})) {
            Path file = folder.resolve(item[0] + ".json");
            Files.writeString(file, "{\"template\":\"" + item[1] + "\"}");
            content.put("data/m/horizon/item/" + item[0] + ".json", file);
        }
        Path seeds = Files.writeString(folder.resolve("seeds.json"), "{\"template\":\"minecraft:stick\",\"place_block\":\"m:flax\"}");
        content.put("data/m/horizon/item/seeds.json", seeds);
        Map<String, byte[]> out = ItemContent.rewrite(said, content);
        check("the block an item of another name puts, as the current Horizon names it", text(out, "seeds").contains("\"block\":\"m:flax\"") && !text(out, "seeds").contains("place_block"));
        check("an elytra is worn and flown with", text(out, "wings").contains("\"minecraft:glider\"") && text(out, "wings").contains("\"slot\":\"chest\""));
        check("what says itself whether one flies with it is a glider, no more", text(out, "suit").contains("\"minecraft:glider\"") && !text(out, "suit").contains("equippable"));
        check("a fuel burns as long as in NeoForge", text(out, "charcoal").contains("1600"));
        check("one made from a fuel that isn't one doesn't burn", text(out, "block").contains("\"burn_time\":0"));
        check("one made from a stick is made from what doesn't burn", text(out, "plain").contains(ItemContent.PLAIN));
        check("any other is left as it is", !out.containsKey("data/m/horizon/item/as_it_is.json"));
        // A file of an older `port`'s names no glider.
        Files.writeString(said, "{\"schema\":1,\"fuels\":{},\"elytras\":[]}");
        check("nothing said, nothing written", !ItemContent.rewrite(said, content).containsKey("data/m/horizon/item/suit.json"));
        if (failed > 0) throw new AssertionError(failed + " of the items' checks failed");
        System.out.println("ItemContentTest: ok");
    }

    private static String text(Map<String, byte[]> out, String item) {
        byte[] file = out.get("data/m/horizon/item/" + item + ".json");
        return file == null ? "" : new String(file, StandardCharsets.UTF_8).replace(" ", "").replace("\n", "");
    }

    private static void check(String what, boolean ok) {
        if (ok) return;
        failed++;
        System.out.println("FAIL: " + what);
    }
}
