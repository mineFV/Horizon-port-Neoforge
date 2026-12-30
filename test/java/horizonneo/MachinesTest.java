package horizonneo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** What the package has of the machines, from made-up machines facts: nothing here is a real mod's. */
final class MachinesTest {
    public static void main(String[] args) throws Exception {
        Checks c = new Checks("Machines");
        Map<String, Object> blocks = new LinkedHashMap<>();
        blocks.put("m:press", block("m:press_type", true));
        blocks.put("m:lamp", block("m:lamp_type", false));
        blocks.put("m:small_crate", block("m:crate_type", true));
        blocks.put("m:big_crate", block("m:crate_type", true));
        Map<String, Object> broken = new LinkedHashMap<>(block(null, false));
        broken.put("unread", Map.of("block_entity", "java.lang.IllegalStateException: no level"));
        blocks.put("m:broken", broken);
        Map<String, Object> read = new LinkedHashMap<>();
        read.put("blocks", blocks);
        read.put("block_entity_types", Map.of("m:press_type", List.of("m:press"), "m:lamp_type", List.of("m:lamp"), "m:crate_type", List.of("m:big_crate", "m:small_crate")));

        // A translation that lacks what the bridge calls: nothing is written for the package, and why is said.
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("machines-test-");
        try {
            JarRust.Result nothing = new JarRust.Result(0, Map.of(), Map.of(), "// nothing", Map.of(), Map.of());
            Machines.Made none = Machines.write(dir.resolve("sdk"), info("m"), read, nothing);
            c.yes("no bridge, and why", none.bridgeProblem().startsWith("the translation lacks ") && none.ticked().isEmpty());
            c.yes("nothing written then", !java.nio.file.Files.exists(dir.resolve("sdk")));
            c.yes("said in words", Machines.words(none).get(0).contains("**Their code isn't here**: the translation lacks "));

            // One that has it (its functions named by hand): the translation, the bridge, the types.
            Machines.Made made = Machines.write(dir.resolve("sdk"), info("m"), read, bridged());
            c.same("no problem", null, made.bridgeProblem());
            c.same("the blocks and their types", List.of(5, 3), List.of(made.blocks(), made.types()));
            c.same("the types it ticks, each by the blocks whose block entity does", Map.of("m:press_type", List.of("m:press"), "m:crate_type", List.of("m:big_crate", "m:small_crate")), made.ticked());
            c.yes("nothing of them left aside", made.notes().isEmpty());
            c.same("the translation as it is", "pub fn jexport_mod() {}", java.nio.file.Files.readString(dir.resolve("sdk/java.rs")));
            c.yes("the bridge reaches it", java.nio.file.Files.readString(dir.resolve("sdk/bridge.rs")).contains("use crate::java as j;"));
            Map<String, Object> types = Json.object(Json.parse(java.nio.file.Files.readString(dir.resolve("sdk/types.json"))));
            c.same("each type, its blocks, and which ticks", "[{id=m:crate_type, blocks=[m:big_crate, m:small_crate], ticking=[m:big_crate, m:small_crate]}, {id=m:lamp_type, blocks=[m:lamp], ticking=[]}, {id=m:press_type, blocks=[m:press], ticking=[m:press]}]",
                    types.get("types").toString());
            c.yes("in words", Machines.words(made).get(0).startsWith("What NeoForge gave of them in a server (`dump`): 5 blocks with a block entity, of 3 types, each placed alone and new. What they do is the mod's own Java, translated: Horizon ticks 2 types"));
            String report = Machines.report(read, made);
            c.yes("the report, block by block", report.contains("| `m:press` | `m:press_type` | yes |  | progress |  |\n") && report.contains("| `m:lamp` | `m:lamp_type` | no |  | progress |  |\n"));
            c.yes("what wasn't read is said, with why", report.contains("| `m:broken` |  | no |  | progress | block_entity couldn't be read (java.lang.IllegalStateException: no level) |"));
        } finally {
            Checks.delete(dir);
        }

        c.same("Rust strings are quoted", "\"a\\\"b\"", Machines.rust("a\"b"));
        // The game's ids dump read (the facts' items, the machines file's game_ids) are what the bridge gives the
        // stand-ins before the mod loads; the fluids observed are given when the machines file has none.
        Map<String, Object> machines = new LinkedHashMap<>();
        machines.put("vanilla_items", List.of("minecraft:air", "minecraft:stone"));
        machines.put("game_ids", Map.of("component", "minecraft:damage", "components", "minecraft:stone=max_stack_size:64,other"));
        Map<String, String> given = Machines.given(machines);
        c.same("items from the facts", "minecraft:air,minecraft:stone", given.get("item"));
        c.same("components from the machines file", "minecraft:stone=max_stack_size:64,other", given.get("components"));
        c.same("no fluids there", null, given.get("fluid"));
        Map<String, String> f = new LinkedHashMap<>();
        for (String[] m : BridgeRust.NEEDED) f.put(m[0], "f_" + m[0]);
        String module = BridgeRust.module("super::java", info("m"), f, given, false);
        c.yes("its configs loaded new when Horizon doesn't hand their files over", module.contains("const CONFIG_FILES: bool = false;"));
        c.yes("and read from them when it does", BridgeRust.module("super::java", info("m"), f, given, true).contains("const CONFIG_FILES: bool = true;"));
        c.yes("the bridge gives the items", module.contains("j::f_known(text(\"item\"), text(\"minecraft:air,minecraft:stone\"))"));
        c.yes("and the items' components", module.contains("j::f_known(text(\"components\"), text(\"minecraft:stone=max_stack_size:64,other\"))"));
        c.yes("and the fluids observed", module.contains("j::f_known(text(\"fluid\"), text(" + Machines.rust(BridgeRust.FLUIDS) + "))"));
        c.same("nothing given without the machines file's ids", Map.of(), Machines.given(Map.of()));
        // The facts' tags (those holding the mod's values, and the "c" ones) and namespaces, as Port puts them in.
        Map<String, Object> tagged = new LinkedHashMap<>();
        tagged.put("tags", Map.of("item", new java.util.TreeMap<>(Map.of("c:ingots/osmium", List.of("m:ingot"), "minecraft:beacon_payment_items", List.of("m:ingot")))));
        tagged.put("namespaces", List.of("m"));
        tagged.put("block_ids", List.of("minecraft:air", "m:press"));
        Map<String, String> tags = Machines.given(tagged);
        c.same("the items' tags", "c:ingots/osmium=m:ingot;minecraft:beacon_payment_items=m:ingot", tags.get("tags_item"));
        c.same("no blocks' tags there", null, tags.get("tags_block"));
        c.same("the mod's namespaces", "m", tags.get("namespaces"));
        c.same("the game's blocks that may be waterlogged", "minecraft:oak_stairs,minecraft:chest", Machines.given(Map.of("waterlogged", List.of("minecraft:oak_stairs", "minecraft:chest"))).get("waterlogged"));
        c.same("every block's id", "minecraft:air,m:press", tags.get("block"));
        c.same("the furnace fuels from the machines file", "minecraft:coal=1600;m:pellet=200",
                Machines.given(Map.of("game_ids", Map.of("furnace_fuels", "minecraft:coal=1600;m:pellet=200"))).get("furnace_fuels"));
        Map<String, String> blockItems = Machines.given(Map.of("game_ids", Map.of("item_blocks", "minecraft:redstone=minecraft:redstone_wire",
                "block_items", "minecraft:redstone_wire=minecraft:redstone", "remainders", "minecraft:lava_bucket=minecraft:bucket")));
        c.same("the game's block items from the machines file", "minecraft:redstone=minecraft:redstone_wire", blockItems.get("item_blocks"));
        c.same("and its blocks' items", "minecraft:redstone_wire=minecraft:redstone", blockItems.get("block_items"));
        c.same("and its items' remainders", "minecraft:lava_bucket=minecraft:bucket", blockItems.get("remainders"));
        // The entity types whole and in the registry's order (a dump since 2026-12-08), handed over as they are.
        String types = "minecraft:pig=CREATURE,1,1,0,1,1063675494,1063675494,10,3;m:robot=MISC,1,1,0,1,1058642330,1072064102,10,3";
        c.same("the entity types from the machines file, in their order", types, Machines.given(Map.of("game_ids", Map.of("entity_type", types))).get("entity_type"));
        // The mod's data files (JarData): how many recipe files its server reads, the tags of its own registries.
        java.nio.file.Path made = java.nio.file.Files.createTempFile("jar-data", ".jar");
        try {
            Map<String, String> files = new LinkedHashMap<>();
            files.put("data/m/recipe/press.json", "{}");
            files.put("data/m/recipe/deep/er.json", "{}");
            files.put("data/minecraft/recipe/stick.json", "{}");
            files.put("data/m/recipes/old.json", "{}");
            files.put("data/m/tags/m/gas/light.json", "{\"values\":[\"m:helium\",\"#m:lighter\",{\"id\":\"m:neon\",\"required\":false},\"m:helium\"]}");
            files.put("data/m/tags/m/gas/lighter.json", "{\"replace\":false,\"values\":[\"m:hydrogen\",\"m:neon\"]}");
            files.put("data/c/tags/m/gas/deep/noble.json", "{\"values\":[]}");
            files.put("data/m/tags/m/slurry/dirty.json", "{\"values\":[\"#m:missing\"]}");
            files.put("data/m/tags/m/dye/red.json", "{\"values\":[],\"remove\":[\"m:pink\"]}");
            files.put("data/m/tags/item/ingots.json", "{\"values\":[\"m:ingot\"]}");
            files.put("data/m/tags/data_component_type/kept/all.json", "{\"values\":[\"m:energy\",\"#m:kept/more\"]}");
            files.put("data/m/tags/data_component_type/kept/more.json", "{\"values\":[\"minecraft:damage\"]}");
            files.put("data/m/tags/worldgen/biome/hot.json", "{\"values\":[\"m:lava\"]}");
            // Its data maps: one on several lines, one with a comment (NeoForge's reader takes none), NeoForge's own.
            files.put("data/m/data_maps/item/worth.json", "{\n  \"values\": {\r\n\t\"m:ingot\": 1.50\n  }\n}\n");
            files.put("data/m/data_maps/m/gas/deep/fuel.json", "{\"values\":{\"m:neon\":1}} // none\n");
            files.put("data/neoforge/data_maps/item/furnace_fuels.json", "{\"values\":{\"m:ingot\":{\"burn_time\":100}}}");
            try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(java.nio.file.Files.newOutputStream(made))) {
                for (Map.Entry<String, String> f2 : files.entrySet()) {
                    zip.putNextEntry(new java.util.zip.ZipEntry(f2.getKey()));
                    zip.write(f2.getValue().getBytes(java.nio.charset.StandardCharsets.UTF_8));
                }
            }
            c.same("the recipe files: the game's and the mod's own, one that replaces the game's counted once", JarData.GAME_RECIPES + 2, JarData.recipeFiles(made, null));
            Map<String, Map<String, List<String>>> own = JarData.ownTags(made, List.of("m"));
            c.same("its own registries' tags, a tag in one replaced by its members, each once, and those of the game's registries that have none but the mod's; the registries with what isn't known left out",
                    "{attribute={}, block_entity_type={}, data_component_type={m:kept/all=[m:energy, minecraft:damage], m:kept/more=[minecraft:damage]}, m:gas={c:deep/noble=[], m:light=[m:helium, m:hydrogen, m:neon], m:lighter=[m:hydrogen, m:neon]}, mob_effect={}}", own.toString());
            Map<String, String> data = Machines.given(Map.of("own_tags", own, "recipe_files", 1292));
            c.same("handed over as the stand-ins read them", "c:deep/noble=;m:light=m:helium,m:hydrogen,m:neon;m:lighter=m:hydrogen,m:neon", data.get("tags_m:gas"));
            c.same("with the number of recipe files", "1292", data.get("recipe_files"));
            Map<String, String> maps = JarData.dataMaps(made);
            c.same("the mod's own data maps' files, each on a line, its numbers as written; one the game can't read empty",
                    "{m:item/worth={  \"values\": {\"m:ingot\": 1.50  }}, m:m/gas/deep/fuel=}", maps.toString());
            c.same("handed over two lines each", "m:item/worth\n{  \"values\": {\"m:ingot\": 1.50  }}\nm:m/gas/deep/fuel\n\n", Machines.given(Map.of("data_maps", maps)).get("data_maps"));
            c.same("none handed over when it has none", null, data.get("data_maps"));
            String[][] lines = {{"{\"a\\\\\": \"// \\\" ,]\", \"b\":\n[1,\n2]}", "{\"a\\\\\": \"// \\\" ,]\", \"b\":[1,2]}"}, {"\uFEFF{}", "{}"}, {"{\"a\":[1, ]}", ""}, {"{\"a\":1,\n}", ""}, {"{/* a */}", ""}, {"{} {}", ""},
                {"{\"a\"", ""}, {"{'a':1}", ""}, {"", ""}};
            for (String[] l : lines) c.same("a JSON text to the letter, on one line: " + l[0].replace("\n", "\\n"), l[1], JarData.line(l[0]));
        } finally {
            java.nio.file.Files.delete(made);
        }
        System.exit(c.done());
    }

    /** What is known of a mod by its id alone. */
    static ModInfo info(String id) {
        return new ModInfo(id, id, "0", null, List.of(new ModInfo.Loaded(id, id, "0")), List.of(), List.of());
    }

    /** A translation that has every method the bridge calls. */
    private static JarRust.Result bridged() {
        Map<JarRust.Id, String> functions = new java.util.TreeMap<>();
        for (String[] m : BridgeRust.NEEDED) functions.put(new JarRust.Id(BridgeRust.BRIDGE, m[0], m[1]), "f_" + m[0]);
        return new JarRust.Result(functions.size(), Map.of(), Map.of(), "pub fn jexport_mod() {}", functions, Map.of());
    }

    static Map<String, Object> block(String type, boolean ticks) {
        Map<String, Object> b = new LinkedHashMap<>();
        if (type != null) b.put("block_entity", type);
        b.put("ticks_on_server", ticks);
        b.put("saved", List.of("progress"));
        b.put("unread", Map.of());
        return b;
    }
}
