package horizonneo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/** The game's pictures that changed name since 1.21.1: found where they are now, in a screen's code as in a model. */
final class MovedTest {
    private MovedTest() {}

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("the game's pictures that moved");
        for (String piece : new String[] {"helmet", "chestplate", "leggings", "boots", "shield"}) {
            c.same("the empty slot of an armour bar: " + piece, "gui/sprites/container/slot/" + piece, Moved.picture("item/empty_armor_slot_" + piece));
        }
        c.same("a beam's", "entity/beacon/beacon_beam", Moved.picture("entity/beacon_beam"));
        c.same("one that is where it was", "block/stone", Moved.picture("block/stone"));
        c.same("one drawn anew, which has no other name", "entity/bed/red", Moved.picture("entity/bed/red"));

        // The table a package searches by halves: in order, each name once.
        String[] lines = Moved.rust().split("\n");
        String before = "";
        int count = 0;
        boolean ordered = true;
        for (String line : lines) {
            if (!line.startsWith("    (\"")) continue;
            String name = line.split("\"")[1];
            ordered &= before.compareTo(name) < 0;
            before = name;
            count++;
        }
        c.yes("in order, " + count + " of them", ordered && count > 150);

        Path folder = Files.createTempDirectory("moved-test");
        try {
            Map<String, Path> resources = new TreeMap<>();
            Map<String, byte[]> made = new TreeMap<>();
            Path model = folder.resolve("chain.json"), plain = folder.resolve("plain.json"), slot = folder.resolve("slot.json");
            Files.writeString(model, "{\"parent\":\"block/cube\",\"textures\":{\"all\":\"block/quartz_pillar\",\"end\":\"minecraft:block/stone\",\"side\":\"#all\",\"own\":\"m:block/quartz_pillar\"}}");
            Files.writeString(plain, "{\"parent\":\"block/cube\",\"textures\":{\"all\":\"minecraft:block/stone\"}}");
            Files.writeString(slot, "{\"textures\":{\"layer0\":\"item/empty_slot_axe\"}}");
            resources.put("assets/m/models/block/pillar.json", model);
            resources.put("assets/m/models/block/plain.json", plain);
            resources.put("assets/m/models/item/slot.json", slot);
            made.put("assets/m/models/item/made.json", "{\"textures\":{\"layer0\":\"minecraft:item/broken_elytra\"}}".getBytes(StandardCharsets.UTF_8));
            Moved.models(resources, made);
            Map<String, Object> written = Json.object(Json.parse(new String(made.get("assets/m/models/block/pillar.json"), StandardCharsets.UTF_8)));
            c.same("a model's picture named where it is, the rest as it was", Map.of("all", "minecraft:block/quartz_pillar_side", "end", "minecraft:block/stone", "side", "#all", "own", "m:block/quartz_pillar"), written.get("textures"));
            c.same("its parent kept", "block/cube", written.get("parent"));
            c.yes("a model that names none isn't written again", !made.containsKey("assets/m/models/block/plain.json"));
            c.yes("nor one whose picture is an interface's now, which a model can't show", !made.containsKey("assets/m/models/item/slot.json"));
            c.yes("one written by the tool as well", new String(made.get("assets/m/models/item/made.json"), StandardCharsets.UTF_8).contains("minecraft:item/elytra_broken"));
        } finally {
            for (String name : new String[] {"chain.json", "plain.json", "slot.json"}) Files.deleteIfExists(folder.resolve(name));
            Files.deleteIfExists(folder);
        }
        System.exit(c.done());
    }
}
