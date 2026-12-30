package horizonneo;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * `port`: a NeoForge mod's jar to all that a package for Horizon is made of (`pack --sdk` makes it), in one folder:
 *
 * - `content/` and `<id>.hmod`: its data and assets, carried over by Horizon's own tools (`Content`);
 * - `sdk/`: its Java translated to Rust from its bytecode (`JarRust`), Horizon's side of the bridge to it (`BridgeRust`), and
 *   what `dump` read of the mod in NeoForge that the package declares;
 * - `report/` and PORTING.md: what became of each part of the mod, and what is left out.
 *
 * Nothing is decompiled, and nothing of the mod is compiled or run.
 */
final class Port {
    private Port() {}

    /** horizonSrc: Horizon's source, in which its content tools are looked for; tools: the folder that holds them (either may be null). out: null when
     * not given. approximate: also pack content whose declarations are guesses. facts: what `dump` read of the mod, with its machines file beside it, or null: the
     * content is then carried over by guess, and none of the code. server: a NeoForge server's folder, whose libraries the translation reads for the game's
     * supertypes (as translate --server), or null; refuseWhenRun: what can't be translated refuses when it runs (translate --refuse-when-run). */
    record Options(Path horizonSrc, Path out, String tools, boolean approximate, Path facts, Path server, boolean refuseWhenRun) {}

    /** What came of the mod. java, machines: null without the machines file, which the code needs. */
    record Outcome(Content.Result content, JarRust.Result java, Machines.Made machines) {}

    static int run(ModJar jar, NeoForgeFrontend frontend, BusFacts facts, Options o, PrintStream out) throws IOException {
        ModInfo info = frontend.info();
        if (o.horizonSrc() != null && !Files.isDirectory(o.horizonSrc())) throw new IOException("--horizon-src: " + o.horizonSrc() + " isn't Horizon's source folder");
        HorizonTools tools = HorizonTools.locate(o.tools(), o.horizonSrc());
        Path target = o.out() != null ? o.out() : Path.of("out", info.id().replaceAll("[^A-Za-z0-9_-]", "_") + "-horizon");
        if (Files.exists(target) && (!Files.isDirectory(target) || !empty(target))) {
            throw new IOException(target + " is already there: a bundle someone has worked on isn't written over. Remove it, or name another folder with --out");
        }
        Analysis analysis = Analyzer.analyze(jar, frontend, facts);
        // Said now, not after minutes of translation: without its content there is no package.
        if (tools == null && analysis.census().assets() + analysis.census().data() > 0) {
            throw new IOException("Horizon's two content tools aren't there" + (o.horizonSrc() == null ? "" : " (in " + o.horizonSrc().resolve("target") + ")") + ": " + HorizonTools.HOW
                    + ", then --horizon-src <that source>, or name their folder with --horizon-tools");
        }

        Path work = Files.createTempDirectory("horizon-port-neoforge-");
        try {
            Path bundle = Files.createDirectory(work.resolve("bundle"));
            Map<String, Object> machines = machines(o.facts(), jar, o.server());
            List<Path> serverJars = o.server() == null ? List.of() : Dump.classpath(o.server());
            JarRust.Result java;
            Machines.Made made;
            Path sdk = bundle.resolve(Machines.SDK_FOLDER);
            try (OpenLibraries.Index open = OpenLibraries.Index.open(jar, serverJars)) {
                java = machines == null ? null : translation(jar, o, open);
                made = java == null ? null : Machines.write(sdk, info, machines, java);
                if (made != null && made.bridgeProblem() == null) declare(sdk, jar, o, machines, java);
                if (java != null && !java.libraries().isEmpty()) open.copyLicences(java.libraries(), bundle.resolve("licenses"));
            }
            Outcome outcome = new Outcome(Content.carry(jar, analysis, tools, Files.createDirectory(work.resolve("content")), bundle, o.approximate(), o.facts()), java, made);
            // Its items whose own code draws their bar or their tooltip's lines, its blocks that do something of their own: the Java is asked for them. By what the content declares.
            Path content = bundle.resolve(outcome.content().folder() == null ? Content.FOLDER : outcome.content().folder());
            if (made != null && made.bridgeProblem() == null) SdkPack.writeItemLooks(sdk, o.facts(), JarRust.classes(jar), content);
            Path reports = bundle.resolve("report");
            Report report = new Report(jar, frontend, analysis, outcome);
            report.write(reports);
            if (java != null) Files.writeString(reports.resolve("translation.md"), JarRust.report(java), StandardCharsets.UTF_8);
            if (made != null) Files.writeString(reports.resolve("machines.md"), Machines.report(machines, made), StandardCharsets.UTF_8);
            Files.writeString(bundle.resolve(Porting.FILE), Porting.text(jar, frontend, analysis, outcome, report.unsent()), StandardCharsets.UTF_8);
            deliver(bundle, target);

            out.println(info.name() + " " + info.version() + ", a NeoForge mod: bundle written to " + target);
            for (String line : Porting.summary(frontend, o, outcome)) out.println("  " + line);
            out.println("Start with " + target.resolve(Porting.FILE));
        } finally {
            delete(work);
        }
        out.println("Nothing was compiled or run.");
        return Main.DONE;
    }

    /**
     * What the package declares of the mod besides its code, each in a file of `sdk/` for `pack --sdk`: from the facts and the machines file `dump` wrote,
     * the server's jars, and the mod's own.
     */
    private static void declare(Path sdk, ModJar jar, Options o, Map<String, Object> machines, JarRust.Result java) throws IOException {
        // Open libraries translated with the mod, for the package's README.md.
        if (java != null && !java.libraries().isEmpty()) SdkPack.writeLibraries(sdk, java.libraries());
        // Its recipe serializers, registered with the bridge's code.
        SdkPack.writeRecipeTypes(sdk, o.facts());
        // Its blocks' items, whose placing gives their block entity the stack's components.
        SdkPack.writeBlockItems(sdk, o.facts());
        // What of its items a template can't say: what burns, elytras.
        ItemContent.write(sdk, o.facts(), machines, JarRust.classes(jar));
        // Its creative tabs, as NeoForge built them.
        SdkPack.writeCreativeTabs(sdk, machines);
        // Its own entity types.
        Entities.write(sdk, machines);
        // Its own fluids, with NeoForge's pictures that go with them (the server's jars).
        Fluids.write(sdk, machines, o.server());
        // Its data component types, registered with Horizon.
        SdkPack.writeComponentTypes(sdk, machines);
        // What its jar says in NeoForge's own namespace, that NeoForge itself acts by: the content carries none of it.
        Vibrations.write(sdk, jar.path());
        Endermen.write(sdk, jar.path());
        // The tags the mod finds in a server that its files don't give: NeoForge's, and the game's of then (the server's jars).
        if (o.server() != null) ServerTags.write(sdk, jar.path(), o.server());
        // Its machines' menus, as NeoForge made them for a player using each.
        Menus.write(sdk, machines);
        // Its config files with their defaults: what its features' numbers are read in.
        Worldgen.write(sdk, machines);
    }

    /**
     * This tool's translation of the jar for the bridge: with the server's libraries read (the game's supertypes, the
     * stand-ins checked against its classes, and reached open libraries translated on demand, as translate --server
     * does) when the options give a server, and carried jars translated on demand.
     */
    static JarRust.Result translation(ModJar jar, Options o) throws IOException {
        List<Path> serverJars = o.server() == null ? List.of() : Dump.classpath(o.server());
        try (OpenLibraries.Index open = OpenLibraries.Index.open(jar, serverJars)) {
            return translation(jar, o, open);
        }
    }

    private static JarRust.Result translation(ModJar jar, Options o, OpenLibraries.Index open) throws IOException {
        if (o.server() == null && !o.refuseWhenRun() && open.hasNoOpen()) return JarRust.translate(JarRust.classes(jar), Library.classes(), Map.of());
        Map<String, ClassData> outside = open.outside();
        Map<String, ClassData> model = new java.util.TreeMap<>(Library.classes());
        model.keySet().removeAll(Library.checkStandIns(model, outside).keySet());
        return JarRust.translate(jar, model, outside, open, o.refuseWhenRun(), true);
    }

    /**
     * The machines file beside the facts, read, each ticking block given the method its ticker runs (`tick`, from
     * the jar: Tickers), with what the bridge gives the stand-ins from the facts and the jar's data (Machines.given;
     * server: a NeoForge server's folder, or null); null without facts or without one.
     */
    static Map<String, Object> machines(Path facts, ModJar jar, Path server) throws IOException {
        Map<String, Object> machines = machines(facts);
        if (machines == null) return null;
        Map<String, String> ticks = Tickers.all(machines, JarRust.classes(jar));
        Map<String, Object> blocks = Json.object(machines.get("blocks"));
        ticks.forEach((id, tick) -> Json.object(blocks.get(id)).put("tick", tick));
        // The game's item ids, from the facts: the bridge gives them to the stand-ins (ItemStack.parse).
        Object read;
        try {
            read = Json.parse(Files.readString(facts, StandardCharsets.UTF_8));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " isn't JSON: " + e.getMessage());
        }
        if (read instanceof Map<?, ?> f && f.get("vanilla_items") instanceof List<?> items) machines.put("vanilla_items", items);
        // Its tags (those holding one of the mod's values, and the "c" ones) and its namespaces: the bridge gives them too.
        if (read instanceof Map<?, ?> f && f.get("tags") instanceof Map<?, ?> tags) machines.put("tags", tags);
        if (read instanceof Map<?, ?> f && f.get("namespaces") instanceof List<?> namespaces) {
            machines.put("namespaces", namespaces);
            // Those of the mod's own registries (Mekanism's chemicals), from its files: the facts have the game's alone.
            List<String> own = new ArrayList<>();
            for (Object o : namespaces) if (o instanceof String s) own.add(s);
            machines.put("own_tags", JarData.ownTags(jar.path(), own));
        }
        // How many recipe files the mod's server reads: its recipes' order depends on it.
        machines.put("recipe_files", JarData.recipeFiles(jar.path(), server));
        // Its data maps' files, which its Java reads itself (HorizonDataMaps).
        machines.put("data_maps", JarData.dataMaps(jar.path()));
        // Every block's id (the facts read every registered block): the game's registry of blocks.
        if (read instanceof Map<?, ?> f && f.get("blocks") instanceof Map<?, ?> factBlocks) {
            machines.put("block_ids", new ArrayList<>(factBlocks.keySet()));
            // The game's that may be waterlogged: what a bucket takes from and a fluid goes into, whatever their states (HorizonGameBlocks).
            List<String> waterlogged = new ArrayList<>();
            factBlocks.forEach((id, block) -> {
                if (id instanceof String s && s.startsWith("minecraft:") && Json.object(Json.object(block).get("properties")).containsKey("waterlogged")) waterlogged.add(s);
            });
            machines.put("waterlogged", waterlogged);
        }
        return machines;
    }

    /** The machines file beside the facts, read; null without facts or without one. */
    static Map<String, Object> machines(Path facts) throws IOException {
        if (facts == null) return null;
        Path file = Dump.machinesFile(facts);
        return Files.isRegularFile(file) ? Machines.read(file) : null;
    }

    // ---- files ----

    /** The finished bundle to where it was asked for; copied when it can't simply be moved there. */
    private static void deliver(Path bundle, Path target) throws IOException {
        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.deleteIfExists(target);
        try {
            Files.move(bundle, target);
            return;
        } catch (IOException acrossDisks) {
            // The temporary folder is often on another disk: copy instead.
        }
        for (Path from : walk(bundle)) {
            Path to = target.resolve(bundle.relativize(from).toString());
            if (Files.isDirectory(from)) Files.createDirectories(to);
            else Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static boolean empty(Path dir) throws IOException {
        try (Stream<Path> s = Files.list(dir)) {
            return s.findAny().isEmpty();
        }
    }

    private static List<Path> walk(Path dir) throws IOException {
        try (Stream<Path> s = Files.walk(dir)) {
            return s.sorted().toList();
        }
    }

    /** Deletes a folder and all in it. What can't be deleted is left; the caller looks. */
    static void delete(Path dir) {
        if (!Files.exists(dir)) return;
        try (Stream<Path> s = Files.walk(dir)) {
            for (Path p : s.sorted(Comparator.reverseOrder()).toList()) {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException e) {
                    // Kept going: as much as can be deleted is.
                }
            }
        } catch (IOException e) {
            // The caller sees that the folder is still there.
        }
    }
}
