package horizonneo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** A mod's features in an SDK package (Worldgen): kept where their types are the game's, Mekanism's own with their config's numbers, left out else. */
final class WorldgenTest {
    private WorldgenTest() {}

    /** A config file as NeoForge writes one, for a tin with two veins and the salt. */
    private static final String WORLD = """
            enableRegeneration = false

            #Generation Settings for Tin ore.
            [tin]
            	shouldGenerate = true

            	[tin.small]
            		shouldGenerate = true
            		# Range: 1 ~ 256
            		perChunk = 14
            		maxVeinSize = 4
            		discardChanceOnAirExposure = 0.0
            		#Allowed Values: TRAPEZOID, UNIFORM
            		shape = "TRAPEZOID"
            		plateau = 3

            		[tin.small.minInclusive]
            			type = "ABOVE_BOTTOM"
            			value = -20

            		[tin.small.maxInclusive]
            			type = "BELOW_TOP"
            			value = 94

            	[tin.large]
            		shouldGenerate = true
            		perChunk = 12
            		maxVeinSize = 9
            		discardChanceOnAirExposure = 0.25
            		shape = "UNIFORM"
            		plateau = 0

            		[tin.large.minInclusive]
            			type = "ABSOLUTE"
            			value = -32

            		[tin.large.maxInclusive]
            			type = "ABSOLUTE"
            			value = 72

            [lead]
            	shouldGenerate = false

            	[lead.normal]
            		shouldGenerate = true

            [salt]
            	shouldGenerate = true
            	perChunk = 2
            	minRadius = 2
            	maxRadius = 3
            	halfHeight = 1
            """;

    private static String placed(String feature, String type, int index, boolean again) {
        String ore = "\"ore_type\":{\"type\":\"" + type + "\",\"index\":" + index + "}";
        return "{\"feature\":\"m:" + feature + "\",\"placement\":[{\"type\":\"mekanism:disableable\"," + ore + ",\"retro_gen\":" + again + "},{\"type\":\"minecraft:count\",\"count\":{\"type\":\"mekanism:configurable_constant\"," + ore
                + "}},{\"type\":\"minecraft:in_square\"},{\"type\":\"minecraft:height_range\",\"height\":{\"type\":\"mekanism:configurable\"," + ore + "}},{\"type\":\"minecraft:biome\"}]}";
    }

    public static void main(String[] args) throws IOException {
        Checks c = new Checks("features");
        Path dir = Files.createTempDirectory("worldgen-test");
        try {
            String targets = "\"targets\":[{\"state\":{\"id\":\"m:tin_ore\"},\"target\":{\"predicate_type\":\"minecraft:tag_match\",\"tag\":\"minecraft:stone_ore_replaceables\"}}]";
            Map<String, String> files = new TreeMap<>();
            files.put("data/m/worldgen/configured_feature/plain.json", "{\"type\":\"minecraft:ore\",\"size\":5,\"discard_chance_on_air_exposure\":0.0," + targets + "}");
            files.put("data/m/worldgen/configured_feature/odd.json", "{\"type\":\"m:tower\"}");
            files.put("data/m/worldgen/configured_feature/tin_large.json", "{\"type\":\"mekanism:ore\",\"ore_type\":{\"type\":\"tin\",\"index\":1}," + targets + "}");
            files.put("data/m/worldgen/configured_feature/tin_small.json", "{\"type\":\"mekanism:ore\",\"ore_type\":{\"type\":\"tin\",\"index\":0}," + targets + "}");
            files.put("data/m/worldgen/configured_feature/lead.json", "{\"type\":\"mekanism:ore_retrogen\",\"ore_type\":{\"type\":\"lead\",\"index\":0}," + targets + "}");
            files.put("data/m/worldgen/configured_feature/salt.json", "{\"type\":\"mekanism:disk\",\"radius\":{\"type\":\"mekanism:configurable_uniform\"},\"state_provider\":{\"fallback\":{\"id\":\"m:salt\"},\"rules\":[]},"
                    + "\"target\":{\"type\":\"minecraft:matching_blocks\",\"blocks\":[\"minecraft:dirt\"]}}");
            files.put("data/m/worldgen/placed_feature/plain.json", "{\"feature\":\"m:plain\",\"placement\":[]}");
            files.put("data/m/worldgen/placed_feature/odd.json", "{\"feature\":\"m:odd\",\"placement\":[]}");
            files.put("data/m/worldgen/placed_feature/tin_small.json", placed("tin_small", "tin", 0, false));
            files.put("data/m/worldgen/placed_feature/tin_large.json", placed("tin_large", "tin", 1, false));
            files.put("data/m/worldgen/placed_feature/tin_again.json", placed("tin_small", "tin", 0, true));
            files.put("data/m/worldgen/placed_feature/off.json", placed("tin_small", "lead", 0, false));
            files.put("data/m/worldgen/placed_feature/salt.json", "{\"feature\":\"m:salt\",\"placement\":[{\"type\":\"mekanism:disableable\",\"retro_gen\":false},{\"type\":\"minecraft:count\",\"count\":{\"type\":\"mekanism:configurable_constant\"}}]}");
            files.put("data/m/neoforge/biome_modifier/tin.json", "{\"type\":\"neoforge:add_features\",\"biomes\":\"#m:here\",\"features\":[\"m:tin_small\",\"m:tin_large\",\"m:odd\"],\"step\":\"underground_ores\"}");
            files.put("data/m/neoforge/biome_modifier/odd.json", "{\"type\":\"neoforge:add_features\",\"biomes\":\"#m:here\",\"features\":\"m:odd\",\"step\":\"underground_ores\"}");
            files.put("data/m/neoforge/biome_modifier/own.json", "{\"type\":\"m:fog\"}");
            files.put("data/m/neoforge/biome_modifier/none.json", "{\"type\":\"neoforge:none\"}");
            files.put("data/m/worldgen/structure/hut.json", "{\"type\":\"minecraft:jigsaw\"}");
            Map<String, Path> resources = new TreeMap<>();
            for (Map.Entry<String, String> e : files.entrySet()) {
                Path f = dir.resolve(e.getKey());
                Files.createDirectories(f.getParent());
                Files.writeString(f, e.getValue());
                resources.put(e.getKey(), f);
            }
            Worldgen.write(dir, Map.of("configs", Map.of("Mekanism/world.toml", Map.of("type", "server", "text", WORLD), "m/client.toml", Map.of("type", "client", "unread", "none"))));
            Map<String, String> configs = Worldgen.configs(dir.resolve(Worldgen.CONFIGS));
            c.same("the config files with their defaults, those the server read", Set.of("Mekanism/world.toml"), configs.keySet());
            c.same("none without the file", Map.of(), Worldgen.configs(dir.resolve("nothing.json")));

            Worldgen.Carried all = Worldgen.of(resources, Set.of("m"), configs);
            c.same("kept: those of the game's types, Mekanism's with the game's counterpart, the modifiers that add one, a feature where 26.3 reads it", List.of("neoforge/biome_modifier/none", "neoforge/biome_modifier/tin",
                    "worldgen/feature/plain", "worldgen/feature/salt", "worldgen/feature/tin_large", "worldgen/feature/tin_small", "worldgen/placed_feature/plain",
                    "worldgen/placed_feature/salt", "worldgen/placed_feature/tin_large", "worldgen/placed_feature/tin_small"),
                    all.files().keySet().stream().map(f -> f.substring("data/m/".length(), f.length() - ".json".length())).toList());
            c.same("an ore, its vein's size and the chance of one beside air, by its place in the config", "{\"type\":\"minecraft:ore\",\"size\":9,\"discard_chance_on_air_exposure\":0.25," + targets + "}",
                    flat(all, "worldgen/feature/tin_large"));
            c.same("its count and its heights, evenly", "{\"feature\":\"m:tin_large\",\"placement\":[{\"type\":\"minecraft:count\",\"count\":12},{\"type\":\"minecraft:in_square\"},{\"type\":\"minecraft:height_range\",\"height\":"
                    + "{\"type\":\"minecraft:uniform\",\"min_inclusive\":{\"absolute\":-32},\"max_inclusive\":{\"absolute\":72}}},{\"type\":\"minecraft:biome\"}]}", flat(all, "worldgen/placed_feature/tin_large"));
            c.yes("or as a trapezoid, from the world's bottom and top", flat(all, "worldgen/placed_feature/tin_small").contains("{\"type\":\"minecraft:trapezoid\",\"min_inclusive\":{\"above_bottom\":-20},\"max_inclusive\":{\"below_top\":94},\"plateau\":3}"));
            c.yes("a disk's radius and half height", flat(all, "worldgen/feature/salt").contains("\"radius\":{\"type\":\"minecraft:uniform\",\"min_inclusive\":2,\"max_inclusive\":3}")
                    && flat(all, "worldgen/feature/salt").contains("\"half_height\":1") && flat(all, "worldgen/feature/salt").contains("\"type\":\"minecraft:disk\""));
            c.yes("its blocks' provider named, as Minecraft 26.3 names each", flat(all, "worldgen/feature/salt").contains("\"state_provider\":{\"type\":\"minecraft:rule_based\",\"fallback\":{\"id\":\"m:salt\"}"));
            c.same("tuff replaced where 1.21.1's tag held it", "{predicate_type=minecraft:any_of, rules=[{predicate_type=minecraft:tag_match, tag=minecraft:deepslate_ore_replaceables}, block_match minecraft:tuff]}",
                    String.valueOf(Worldgen.replaceables(new java.util.LinkedHashMap<>(new TreeMap<>(Map.of("predicate_type", "minecraft:tag_match", "tag", "minecraft:deepslate_ore_replaceables")))))
                            .replaceAll("\\{(predicate_type=minecraft:block_match, block=minecraft:tuff|block=minecraft:tuff, predicate_type=minecraft:block_match)}", "block_match minecraft:tuff"));
            c.yes("a modifier without the feature left out", flat(all, "neoforge/biome_modifier/tin").contains("\"features\":[\"m:tin_small\",\"m:tin_large\"]"));
            c.yes("left out, with why: a type of the mod's", String.valueOf(all.leftOut().get("data/m/worldgen/configured_feature/odd.json")).contains("m:tower, which only the mod registers"));
            c.same("what places it", "placed features of a feature left out", all.leftOut().get("data/m/worldgen/placed_feature/odd.json"));
            c.same("and the modifier that adds it alone", "biome modifiers whose features are all left out", all.leftOut().get("data/m/neoforge/biome_modifier/odd.json"));
            c.yes("one the config turns off, and those of chunks generated before", String.valueOf(all.leftOut().get("data/m/worldgen/placed_feature/off.json")).contains("turns off by default")
                    && String.valueOf(all.leftOut().get("data/m/worldgen/placed_feature/tin_again.json")).contains("chunks generated before"));
            c.yes("a modifier of the mod's own type", String.valueOf(all.leftOut().get("data/m/neoforge/biome_modifier/own.json")).contains("the type m:fog"));
            c.yes("what the config's numbers are, said", all.notes().size() == 1 && all.notes().get(0).contains("Mekanism/world.toml"));
            c.yes("without the config: left out, with why", String.valueOf(Worldgen.of(resources, Set.of("m"), Map.of()).leftOut().get("data/m/worldgen/configured_feature/tin_small.json")).contains("the facts don't have it"));

            SdkPack.Filtered packed = SdkPack.filter(resources, Set.of("m"), Map.of(), configs);
            c.yes("the package writes them, and has a structure of a type of the game's as it is (Structures)", packed.rewritten().containsKey("data/m/worldgen/placed_feature/tin_small.json")
                    && packed.kept().containsKey("data/m/worldgen/structure/hut.json") && !packed.kept().containsKey("data/m/worldgen/configured_feature/plain.json")
                    && packed.rewritten().containsKey("data/m/worldgen/feature/plain.json") && !packed.rewritten().containsKey("data/m/worldgen/configured_feature/plain.json"));
        } finally {
            Checks.delete(dir);
        }
        System.exit(c.done());
    }

    private static String flat(Worldgen.Carried all, String file) {
        return String.valueOf(all.files().get("data/m/" + file + ".json")).replaceAll("\\s*\\n\\s*", "").replace("\": ", "\":").replace(", \"", ",\"").replace(", {", ",{");
    }
}
