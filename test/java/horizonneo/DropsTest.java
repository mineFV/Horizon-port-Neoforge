package horizonneo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/** What a broken block's item takes of its block entity (Drops), read in made-up loot tables, and what the package writes of them. */
final class DropsTest {
    /** A table of one pool with one entry: the item, with these functions. */
    private static Object table(String item, String functions) throws Exception {
        return Json.parse("{\"type\": \"minecraft:block\", \"pools\": [{\"rolls\": 1, \"entries\": [{\"type\": \"minecraft:item\", \"name\": \"" + item + "\", \"functions\": ["
                + functions + "]}]}]}");
    }

    /** The same in Minecraft 26.3's form: the entry's `modifier`, as written. */
    private static Object newer(String item, String modifier) throws Exception {
        return Json.parse("{\"pools\": [{\"entries\": [{\"type\": \"minecraft:item\", \"modifier\": " + modifier + ", \"name\": \"" + item + "\"}]}]}");
    }

    /** One of its functions, copying of the block entity. */
    private static String modifier(String kind, String more) {
        return "{\"type\": \"minecraft:" + kind + "\", \"source\": \"block_entity\"" + more + "}";
    }

    private static String copy(String more) {
        return "{\"function\": \"minecraft:copy_components\", \"source\": \"block_entity\"" + more + "}";
    }

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("drops");
        String named = "{\"function\": \"minecraft:copy_name\", \"source\": \"block_entity\"}";
        Map<String, Object> tables = new TreeMap<>(Map.of(
                "m:cube", table("m:cube", named + ", " + copy(", \"include\": [\"m:energy\", \"m:config\"]")),
                "m:all", table("m:other", copy("")),
                "m:plain", table("m:plain", ""),
                "m:sometimes", table("m:sometimes", copy(", \"include\": [\"m:energy\"], \"conditions\": [{\"condition\": \"minecraft:survives_explosion\"}]") + ", "
                        + copy(", \"exclude\": [\"m:energy\"]") + ", {\"function\": \"minecraft:copy_name\", \"source\": \"this\"}"),
                "m:short", Json.parse("{\"pools\": [{\"entries\": [{\"type\": \"alternatives\", \"children\": [{\"type\": \"item\", \"name\": \"stone\", \"functions\": ["
                        + "{\"function\": \"copy_components\", \"source\": \"block_entity\", \"include\": [\"lore\"]}]}, {\"type\": \"item\", \"name\": \"dirt\"}]}]}]}"),
                // Minecraft 26.3's form, as horizon-port-pack's carry writes it: a list, one alone, one on a condition.
                "m:new", newer("m:new", "[" + modifier("copy_name", "") + ", " + modifier("copy_components", ", \"include\": [\"m:energy\"]") + "]"),
                "m:one", newer("m:one", modifier("copy_components", ", \"include\": [\"m:energy\"]")),
                "m:maybe", newer("m:maybe", modifier("copy_components", ", \"include\": [\"m:energy\"], \"condition\": \"m:rare\""))));
        // Loot functions of the mod's own, in either form: as 1.21.1's codecs read them, each on a line; one on a condition isn't done.
        String stamp = "{\"function\": \"m:stamp\", \"word\": \"a\\nb\", \"at\": [1, {\"to\": 2}]}";
        tables.put("m:own", table("m:own", stamp + ", " + named + ", {\"function\": \"m:contents\"}, {\"function\": \"m:contents\", \"conditions\": []}"));
        tables.put("m:mine", newer("m:mine", "{\"type\": \"m:contents\", \"kept\": true}"));
        List<SdkRust.Type> types = List.of(new SdkRust.Type("m:cube", List.of("m:cube", "m:lost"), List.of("m:cube")),
                new SdkRust.Type("m:tile", List.of("m:all", "m:plain", "m:sometimes", "m:short", "m:new", "m:one", "m:maybe", "m:own", "m:mine"), List.of()));
        List<Drops.Drop> drops = Drops.of(types, tables);
        c.same("each block whose table copies something whatever the break is, in the types' order", List.of(
                new Drops.Drop("m:cube", "m:cube", "m:cube", "name,m:energy,m:config"),
                new Drops.Drop("m:all", "m:tile", "m:other", "*"),
                new Drops.Drop("m:short", "m:tile", "minecraft:stone", "minecraft:lore"),
                new Drops.Drop("m:new", "m:tile", "m:new", "name,m:energy"),
                new Drops.Drop("m:one", "m:tile", "m:one", "m:energy"),
                new Drops.Drop("m:own", "m:tile", "m:own", "name\n{\"function\": \"m:stamp\",\"word\": \"a\\nb\",\"at\": [1,{\"to\": 2}]}\n{\"function\": \"m:contents\"}"),
                new Drops.Drop("m:mine", "m:tile", "m:mine", "\n{\"function\": \"m:contents\",\"kept\": true}")), drops);
        c.same("how many a drop has done, and a table has", "2 3 1 1 0", Drops.own(drops.get(5)) + " " + Drops.own(tables.get("m:own")) + " " + Drops.own(drops.get(6)) + " " + Drops.own(tables.get("m:mine")) + " "
                + Drops.own(tables.get("m:cube")));
        c.same("a block's loot table", "data/m/loot_table/blocks/a/b.json", Drops.file("m:a/b"));
        String written = SdkRust.types(types, List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), SdkPack.ItemLooks.NONE, List.of(), List.of(), drops);
        c.yes("in types.rs", written.contains("pub const DROPS: &[(&str, &str, &str, &str)] = &[\n    (\"m:cube\", \"m:cube\", \"m:cube\", \"name,m:energy,m:config\"),\n"
                + "    (\"m:all\", \"m:tile\", \"m:other\", \"*\"),\n") && written.contains("    (\"m:mine\", \"m:tile\", \"m:mine\", \"\\n{\\\"function\\\": \\\"m:contents\\\",\\\"kept\\\": true}\"),\n"));

        // A table that names nothing of the mod's but loot functions is written without them; one with an entry or a
        // condition of the mod's stays out.
        Set<String> functions = new TreeSet<>();
        Object chest = table("m:chest", named + ", {\"function\": \"m:contents\"}");
        c.same("without the mod's functions, the rest as it was", Json.write(table("m:chest", named)), Json.write(Drops.withoutModFunctions(chest, functions)));
        c.same("which they were", Set.of("m:contents"), functions);
        Set<String> more = new TreeSet<>();
        String mods = "{\"type\": \"m:contents\"}";
        c.same("in 26.3's form, in a list", Json.write(newer("m:chest", "[" + modifier("copy_name", "") + "]")),
                Json.write(Drops.withoutModFunctions(newer("m:chest", "[" + modifier("copy_name", "") + ", " + mods + "]"), more)));
        c.same("and alone: the entry has none left", Json.write(Json.parse("{\"pools\": [{\"entries\": [{\"type\": \"minecraft:item\", \"name\": \"m:chest\"}]}]}")),
                Json.write(Drops.withoutModFunctions(newer("m:chest", mods), more)));
        c.same("which they were too", Set.of("m:contents"), more);
        Path dir = Files.createTempDirectory("drops");
        try {
            Map<String, Path> files = new TreeMap<>();
            files.put("data/m/loot_table/blocks/chest.json", Files.writeString(dir.resolve("chest.json"), Json.write(chest)));
            files.put("data/m/loot_table/blocks/cube.json", Files.writeString(dir.resolve("cube.json"), Json.write(tables.get("m:cube"))));
            files.put("data/m/loot_table/blocks/odd.json", Files.writeString(dir.resolve("odd.json"),
                    Json.write(table("m:odd", "{\"function\": \"m:contents\", \"conditions\": []}, {\"function\": \"minecraft:copy_name\", \"conditions\": [{\"condition\": \"m:rare\"}]}"))));
            SdkPack.Filtered kept = SdkPack.filter(files, Set.of("m"), Map.of());
            c.same("kept as it is", Set.of("data/m/loot_table/blocks/cube.json"), kept.kept().keySet());
            c.same("written without the mod's functions", Set.of("data/m/loot_table/blocks/chest.json"), kept.rewritten().keySet());
            String why = "loot tables written without m:contents, which only the mod registers: what they drop lacks what it does";
            c.same("and said", Map.of(why, List.of("data/m/loot_table/blocks/chest.json")), kept.lacking());
            c.same("left out", Map.of("loot tables naming m:rare, which only the mod registers", List.of("data/m/loot_table/blocks/odd.json")), kept.leftOut());
            String readme = SdkPack.readme("m", kept, List.of(), List.of());
            c.yes("README.md says so", readme.contains("\n1 file of " + why + ".\n  - `data/m/loot_table/blocks/chest.json`\n"));
            List<Drops.Drop> carried = SdkPack.drops(List.of(new SdkRust.Type("m:chest", List.of("m:chest"), List.of()), new SdkRust.Type("m:cube", List.of("m:cube", "m:odd"), List.of("m:cube"))), kept);
            c.same("the drops of the tables the package carries, written ones too", List.of(
                    new Drops.Drop("m:chest", "m:chest", "m:chest", "name\n{\"function\": \"m:contents\"}"), new Drops.Drop("m:cube", "m:cube", "m:cube", "name,m:energy,m:config")), carried);
            c.same("one whose functions its Java does lacks nothing", Map.of(), kept.done(carried).lacking());
            c.same("one of a block without a block entity does", kept.lacking(), kept.done(carried.subList(1, 2)).lacking());
        } finally {
            Port.delete(dir);
        }
        System.exit(c.done());
    }
}
