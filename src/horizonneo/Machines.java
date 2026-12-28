package horizonneo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The mod's machines, from what NeoForge gave of them in a server (`dump`'s machines file, written by this tool's
 * exporter beside Horizon's oracle): which block has a block entity and of which type, and which tick there.
 *
 * What a machine does is its own Java, translated (JarRust), which Horizon runs through the bridge (BridgeRust). This
 * writes that code for the package (`pack --sdk`), with the block entity types and what the bridge gives the stand-ins of
 * the server's (`given`), and says in `report/machines.md` what isn't carried over.
 *
 * The facts are those of a block placed alone, in its default state, as new: a block entity whose sides depend on
 * its facing or its settings (Mekanism's side configuration) is read as it starts.
 */
final class Machines {
    private Machines() {}

    /**
     * What was written. blocks: those with a block entity. types: their types. ticked: the types the bridge ticks, each
     * with the one block that makes it. notes: by block, what isn't carried over. bridgeProblem: why there is no code
     * for the package, or null.
     */
    record Made(int blocks, int types, Map<String, String> ticked, Map<String, List<String>> notes, String bridgeProblem) {}

    static Map<String, Object> read(Path file) throws IOException {
        Map<String, Object> m;
        try {
            m = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
        } catch (Json.Invalid e) {
            throw new IOException(file + " isn't JSON: " + e.getMessage());
        }
        if (Json.text(m, "failed") != null) throw new IOException(file + ": the machines exporter failed in NeoForge (" + Json.text(m, "failed") + ")");
        return m;
    }

    /**
     * What the bridge gives the stand-ins of the game's ids (HorizonRegistries.known), by registry: its items, from the
     * facts (`vanilla_items`, which Port puts in the machines), and its fluids, component types and items' components,
     * from the machines file (`game_ids`, which a dump since 2026-11-17 writes, its furnace fuels and the items' remainders since 2026-11-18, the block items since 2026-11-19,
     * the entity types whole and in order since 2026-12-08); the blocks that may be waterlogged, from the facts; the blocks' and items' tags and the mod's
     * namespaces from the facts (`tags`, `namespaces`), the fluids' tags from `game_ids`, its own registries' tags and the
     * number of recipe files from the jar (`own_tags`, `recipe_files`: JarData). A registry left out isn't given.
     */
    static Map<String, String> given(Map<String, Object> machines) {
        Map<String, String> out = new LinkedHashMap<>();
        if (machines.get("vanilla_items") instanceof List<?> list) {
            List<String> items = new ArrayList<>();
            for (Object o : list) if (o instanceof String s) items.add(s);
            out.put("item", String.join(",", items));
        }
        Map<String, Object> ids = Json.object(machines.get("game_ids"));
        for (String k : List.of("fluid", "component", "components", "tags_fluid", "furnace_fuels", "remainders", "item_blocks", "block_items", "entity_type")) {
            if (Json.text(ids, k) != null) out.put(k, Json.text(ids, k));
        }
        Map<String, Object> tags = Json.object(machines.get("tags"));
        for (String kind : List.of("block", "item")) if (tags.containsKey(kind)) out.put("tags_" + kind, tags(tags.get(kind)));
        Json.object(machines.get("own_tags")).forEach((registry, own) -> out.put("tags_" + registry, tags(own)));
        if (machines.get("recipe_files") instanceof Integer files) out.put("recipe_files", files.toString());
        Map<String, Object> maps = Json.object(machines.get("data_maps"));
        if (!maps.isEmpty()) {
            StringBuilder lines = new StringBuilder();
            maps.forEach((file, text) -> lines.append(file).append('\n').append(text).append('\n'));
            out.put("data_maps", lines.toString());
        }
        if (machines.get("block_ids") instanceof List<?> blockIds) {
            List<String> blocks = new ArrayList<>();
            for (Object o : blockIds) if (o instanceof String s) blocks.add(s);
            out.put("block", String.join(",", blocks));
        }
        if (machines.get("waterlogged") instanceof List<?> list) {
            List<String> blocks = new ArrayList<>();
            for (Object o : list) if (o instanceof String s) blocks.add(s);
            out.put("waterlogged", String.join(",", blocks));
        }
        if (machines.get("namespaces") instanceof List<?> list) {
            List<String> ns = new ArrayList<>();
            for (Object o : list) if (o instanceof String s) ns.add(s);
            out.put("namespaces", String.join(",", ns));
        }
        return out;
    }

    /** A registry's tags as the stand-ins read them (HorizonTags.given): "tag=member,member;...". */
    private static String tags(Object registry) {
        List<String> entries = new ArrayList<>();
        Json.object(registry).forEach((tag, members) -> {
            List<String> m = new ArrayList<>();
            for (Object o : Json.array(members)) if (o instanceof String s) m.add(s);
            entries.add(tag + "=" + String.join(",", m));
        });
        return String.join(";", entries);
    }

    /** The bundle's folder for the package's code: what `port` writes there, `pack --sdk` makes the package of. */
    static final String SDK_FOLDER = "sdk";

    /** The mod's Java, translated. */
    static final String JAVA = "java.rs";

    /**
     * Writes the package's code into `folder`: the translation (java.rs), Horizon's side of the bridge to it (bridge.rs) and the
     * block entity types (types.json); nothing when the translation lacks what the bridge calls, and why is said. java: this tool's
     * translation of the jar.
     */
    static Made write(Path folder, ModInfo info, Map<String, Object> machines, JarRust.Result java) throws IOException {
        Map<String, Map<String, Object>> blocks = new TreeMap<>();
        Json.object(machines.get("blocks")).forEach((k, v) -> blocks.put(k, Json.object(v)));
        Map<String, List<String>> ticking = new TreeMap<>(), notes = new TreeMap<>();
        blocks.forEach((id, m) -> {
            String type = Json.text(m, "block_entity");
            if (type != null && Boolean.TRUE.equals(m.get("ticks_on_server"))) ticking.computeIfAbsent(type, k -> new ArrayList<>()).add(id);
        });
        // The bridge makes a type's block entity by the block it was made by: one, or which one isn't told by its type alone.
        Map<String, String> ticked = new TreeMap<>();
        ticking.forEach((type, made) -> {
            if (made.size() == 1) ticked.put(type, made.get(0));
            else made.forEach(b -> notes.computeIfAbsent(b, k -> new ArrayList<>()).add("its block entity type is made by " + made.size() + " blocks: which one made it isn't told by the type, so it doesn't tick"));
        });
        int types = Json.object(machines.get("block_entity_types")).size();
        List<String> missing = new ArrayList<>();
        Map<String, String> functions = BridgeRust.functions(java, missing);
        if (functions == null) return new Made(blocks.size(), types, Map.of(), notes, "the translation lacks " + String.join(", ", missing));
        writeSdk(folder, BridgeRust.module("crate::java", info, functions, given(machines), false, BridgeRust.SDK_NBT), sdkTypes(blocks, ticked));
        Files.writeString(folder.resolve(JAVA), java.rust(), StandardCharsets.UTF_8);
        return new Made(blocks.size(), types, ticked, notes, null);
    }

    /** Writes the SDK package's code into `folder`: bridge.rs and types.json. */
    static void writeSdk(Path folder, String bridge, List<SdkRust.Type> types) throws IOException {
        Files.createDirectories(folder);
        Files.writeString(folder.resolve("bridge.rs"), bridge, StandardCharsets.UTF_8);
        List<Object> list = new ArrayList<>();
        for (SdkRust.Type t : types) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.id());
            m.put("blocks", new ArrayList<Object>(t.blocks()));
            m.put("ticker", t.ticker());
            list.add(m);
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("schema", 1);
        root.put("types", list);
        Files.writeString(folder.resolve("types.json"), Json.write(root) + "\n", StandardCharsets.UTF_8);
    }

    /**
     * Each block entity type the machines file gives a block of, with all the blocks that make it, in id order; its
     * ticker is the block the bridge runs it with (`bridged`: it ticks on the server, made by that one block).
     */
    static List<SdkRust.Type> sdkTypes(Map<String, Map<String, Object>> blocks, Map<String, String> bridged) {
        Map<String, List<String>> byType = new TreeMap<>();
        blocks.forEach((id, m) -> {
            String type = Json.text(m, "block_entity");
            if (type != null) byType.computeIfAbsent(type, k -> new ArrayList<>()).add(id);
        });
        List<SdkRust.Type> out = new ArrayList<>();
        byType.forEach((type, made) -> out.add(new SdkRust.Type(type, made, bridged.get(type))));
        return out;
    }

    // ---- words ----

    /** What PORTING.md says of the machines. */
    static List<String> words(Made m) {
        List<String> out = new ArrayList<>();
        out.add("What NeoForge gave of them in a server (`dump`): " + count(m.blocks(), "block") + " with a block entity, of " + count(m.types(), "type") + ", each placed alone and new. "
                + (m.bridgeProblem() == null ? "What they do is the mod's own Java, translated: Horizon ticks " + count(m.ticked().size(), "type") + " of them through it, and loads and saves them as it does. "
                        : "**Their code isn't here**: " + m.bridgeProblem() + ". ")
                + "`report/machines.md` has them block by block, with what isn't carried over.");
        return out;
    }

    /** report/machines.md: by block, what NeoForge gave and what of it isn't in the bundle. */
    static String report(Map<String, Object> machines, Made m) {
        StringBuilder b = new StringBuilder("# The mod's machines\n\nWhat NeoForge gave of each block with a block entity, placed alone and new in a server ")
                .append("(`dump`), and what of it isn't in the bundle. A ticker's method is the mod's lambda its class was made by, when that is certain (`Tickers`).\n\n")
                .append("| Block | Block entity | Ticks | Its ticker runs | Saves (in NeoForge) | Not carried over |\n|---|---|---|---|---|---|\n");
        Map<String, Object> blocks = new TreeMap<>(Json.object(machines.get("blocks")));
        blocks.forEach((id, v) -> {
            Map<String, Object> o = Json.object(v);
            String saved = String.join(", ", Json.array(o.get("saved")).stream().map(String::valueOf).toList());
            List<String> notes = new ArrayList<>(m.notes().getOrDefault(id, List.of()));
            Json.object(o.get("unread")).forEach((k, why) -> notes.add(k + " couldn't be read (" + why + ")"));
            b.append("| `").append(id).append("` | ").append(Json.text(o, "block_entity") == null ? "" : "`" + Json.text(o, "block_entity") + "`").append(" | ")
                    .append(Boolean.TRUE.equals(o.get("ticks_on_server")) ? "yes" : "no").append(" | ")
                    .append(Json.text(o, "tick") == null ? "" : Json.text(o, "tick").replace("|", "\\|")).append(" | ").append(saved).append(" | ")
                    .append(String.join("; ", notes).replace("|", "\\|")).append(" |\n");
        });
        return b.toString();
    }

    private static String count(int n, String one) {
        return n + " " + one + (n == 1 ? "" : "s");
    }

    // ---- small things ----

    static String rust(String text) {
        return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
    }
}
