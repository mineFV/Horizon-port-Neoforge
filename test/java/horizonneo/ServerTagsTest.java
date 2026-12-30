package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/** The tags a server gives a mod beside its own files' (ServerTags), read in made-up jars, and what a package carries of them. */
final class ServerTagsTest {
    private static Path jar(Path file, String... entries) throws IOException {
        Files.createDirectories(file.getParent());
        try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(file))) {
            for (int i = 0; i < entries.length; i += 2) {
                zip.putNextEntry(new ZipEntry(entries[i]));
                zip.write(entries[i + 1].getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return file;
    }

    /** What a tag's file holds, on a line; null without the file. */
    private static String values(ServerTags.Carried carried, String file) throws Exception {
        String text = carried.files().get(file);
        return text == null ? null : text.replaceAll("\\s+", "");
    }

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("the server's tags");
        Path dir = Files.createTempDirectory("tags");
        try {
            Path server = dir.resolve("server"), libraries = server.resolve("libraries");
            Path sdk = Files.createDirectories(dir.resolve("bundle/sdk"));
            Path mod = jar(dir.resolve("mod.jar"),
                    "data/c/tags/item/ingots.json", "{\"values\": [\"#c:ingots/tin\"]}",
                    "data/c/tags/item/ingots/tin.json", "{\"values\": [\"m:tin\"]}",
                    "data/m/tags/item/mine.json", "{\"values\": []}");
            ServerTags.write(sdk, mod, server);
            c.yes("nothing of a server without its jars", !Files.exists(sdk.resolve(ServerTags.FILE)));

            jar(libraries.resolve("net/minecraft/server/1.21.1/server-1.21.1-extra.jar"),
                    "data/minecraft/tags/item/flowers.json", "{\"values\": [\"#minecraft:tall_flowers\", \"poppy\"]}",
                    "data/minecraft/tags/item/tall_flowers.json", "{\"values\": [\"minecraft:lilac\", \"minecraft:chain\"]}",
                    "data/minecraft/tags/block/climbable.json", "{\"values\": [\"minecraft:ladder\"]}",
                    "data/minecraft/tags/cat_variant/moon.json", "{\"values\": []}",
                    "data/other/tags/item/x.json", "{\"values\": []}");
            jar(libraries.resolve("net/neoforged/neoforge/21.1.1/neoforge-21.1.1-universal.jar"),
                    "data/c/tags/item/ingots.json", "{\"values\": [\"#c:ingots/iron\", {\"id\": \"#forge:ingots\", \"required\": false}, {\"id\": \"#c:ingots/tin\", \"required\": false}]}",
                    "data/c/tags/item/ingots/iron.json", "{\"values\": [\"minecraft:iron_ingot\"]}",
                    "data/c/tags/item/chains.json", "{\"values\": [\"minecraft:chain\", {\"id\": \"m:odd\", \"required\": false}]}",
                    "data/c/tags/item/worse.json", "{\"values\": [\"minecraft:stone\"], \"remove\": [\"minecraft:dirt\"]}",
                    "data/c/tags/item/broken.json", "{\"values\": [",
                    "data/c/tags/worldgen/biome/is_overworld.json", "{\"values\": [\"#minecraft:is_overworld\"]}",
                    "data/neoforge/tags/item/fuels.json", "{\"values\": []}");
            ServerTags.write(sdk, mod, server);
            Map<String, Object> written = Json.object(Json.parse(Files.readString(sdk.resolve(ServerTags.FILE), StandardCharsets.UTF_8)));
            c.same("NeoForge's tags, but one of another form and one that can't be read",
                    "{item={c:chains=[minecraft:iron_chain, {id=m:odd, required=false}], c:ingots=[#c:ingots/iron, {id=#c:ingots/tin, required=false}], c:ingots/iron=[minecraft:iron_ingot]}, "
                            + "worldgen/biome={c:is_overworld=[#minecraft:is_overworld]}}", String.valueOf(written.get("loader")));
            c.same("those the mod's jar adds to", "{item=[c:ingots]}", String.valueOf(written.get("mod")));
            c.same("the game's, with the ids of now",
                    "{block={minecraft:climbable=[minecraft:ladder]}, item={minecraft:flowers=[#minecraft:tall_flowers, minecraft:poppy], minecraft:tall_flowers=[minecraft:lilac, minecraft:iron_chain]}}",
                    String.valueOf(written.get("game")));

            // The content as the carry leaves it: the mod's own file, one it made of the members `dump` listed, one that takes members out.
            Map<String, Path> content = new TreeMap<>();
            Path from = Files.createDirectories(dir.resolve("content"));
            Map<String, String> files = Map.of(
                    "data/c/tags/item/ingots.json", "{\"values\": [\"#c:ingots/tin\"]}",
                    "data/c/tags/item/ingots/iron.json", "{\"values\": [\"m:sorted\", \"minecraft:iron_ingot\"]}",
                    "data/minecraft/tags/item/tall_flowers.json", "{\"replace\": false, \"values\": [\"m:reed\", \"minecraft:lilac\"]}",
                    "data/minecraft/tags/item/chest.json", "{\"values\": [\"m:suit\"]}",
                    "data/minecraft/tags/item/armor.json", "{\"values\": [], \"remove\": [\"m:suit\"]}");
            for (Map.Entry<String, String> e : files.entrySet()) {
                Path file = from.resolve(e.getKey());
                Files.createDirectories(file.getParent());
                Files.writeString(file, e.getValue());
                content.put(e.getKey(), file);
            }
            Path launcher = dir.resolve("launcher"), kept = launcher.resolve("native/sdk/0123");
            Path game = ServerTags.gameJar(kept, "26.3");
            c.same("the game's jar, where the launcher keeps it", launcher.resolve("minecraft/versions/26.3/26.3.jar").toAbsolutePath().normalize(), game);
            jar(game, "data/minecraft/tags/item/flowers.json", "{\"values\": []}", "data/minecraft/tags/item/armor.json", "{\"values\": [\"#minecraft:chest\"]}", "data/minecraft/tags/block/climbable.json", "{\"values\": []}");
            ServerTags.Carried carried = ServerTags.carried(sdk, content, game);
            c.same("the mod's entries, then NeoForge's", "{\"values\":[\"#c:ingots/tin\",\"#c:ingots/iron\"]}", values(carried, "data/c/tags/item/ingots.json"));
            c.same("NeoForge's own in place of the members listed", "{\"values\":[\"minecraft:iron_ingot\"]}", values(carried, "data/c/tags/item/ingots/iron.json"));
            c.same("a tag the game has no more, its entries before the mod's", "{\"replace\":false,\"values\":[\"minecraft:lilac\",\"minecraft:iron_chain\",\"m:reed\"]}",
                    values(carried, "data/minecraft/tags/item/tall_flowers.json"));
            c.same("which they are", List.of("minecraft:tall_flowers (item)"), carried.dropped());
            c.same("in a package, each entry one that may not be there", Json.write(Json.parse("{\"replace\":true,\"values\":[{\"id\":\"m:reed\",\"required\":false},{\"id\":\"#c:gems\",\"required\":false},{\"id\":\"m:odd\",\"required\":true}]}")),
                    ServerTags.optional("{\"replace\": true, \"values\": [\"m:reed\", \"#c:gems\", {\"id\": \"m:odd\", \"required\": true}]}"));
            c.same("a file with none to change is left as it is", null, ServerTags.optional("{\"values\": [{\"id\": \"m:odd\", \"required\": false}]}"));
            c.same("the tags the game has are left to it", null, values(carried, "data/minecraft/tags/item/flowers.json"));
            c.same("how many of NeoForge's", 4, carried.loader());
            c.same("what is taken out of a tag is out of the one it came in by", "{\"values\":[]} {\"values\":[]}", values(carried, "data/minecraft/tags/item/armor.json") + " " + values(carried, "data/minecraft/tags/item/chest.json"));
            c.same("which it is in no more", Map.of("minecraft:chest", java.util.Set.of("m:suit")), carried.lost());
            c.yes("no removal is left undone", carried.removing().isEmpty());
            c.same("nothing missing", null, carried.missing());
            ServerTags.Carried without = ServerTags.carried(sdk, content, launcher.resolve("nowhere.jar"));
            c.yes("without the game's jar: none of its tags, and why", without.dropped().isEmpty() && without.loader() == 4 && without.missing().contains("nowhere.jar"));
            ServerTags.Carried nothing = ServerTags.carried(dir.resolve("content"), content, game);
            c.yes("without port's file: nothing, and why", nothing.files().isEmpty() && nothing.missing().contains("--server"));
            String readme = SdkPack.readme("m", new SdkPack.Filtered(content, Map.of(), List.of(), Map.of(), Map.of(), List.of(), Map.of()), List.of(), List.of(), new SdkPack.Kept(List.of(), Map.of(), Map.of()), carried);
            c.yes("said in the package's README", readme.contains("has no more, with what they held: minecraft:tall_flowers (item).") && readme.contains("hold less than in NeoForge: minecraft:chest without m:suit."));
        } finally {
            Checks.delete(dir);
        }
        c.same("an id the game changed, wherever a file names it", "{\"template\":\"minecraft:iron_chain\",\"sounds\":\"minecraft:chain_command_block\"}",
                ServerTags.renamed("{\"template\":\"minecraft:chain\",\"sounds\":\"minecraft:chain_command_block\"}"));
        System.exit(c.done());
    }
}
