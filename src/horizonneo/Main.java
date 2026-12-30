package horizonneo;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** horizon-port-neoforge: turns a NeoForge mod into a native mod for Horizon. */
public final class Main {
    /** Exit codes. */
    static final int DONE = 0, FAILED = 1, USAGE = 2;

    /** The command line was wrong. */
    static final class Usage extends Exception {
        private static final long serialVersionUID = 1L;

        Usage(String message) {
            super(message);
        }
    }

    private Main() {}

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /** Runs one command and returns its exit code. It never exits the JVM itself, so tests can call it. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            return command(args, out, err);
        } catch (Usage e) {
            err.println("horizon-port-neoforge: " + e.getMessage() + " (see --help)");
            return USAGE;
        } catch (IOException | ModsToml.Invalid e) {
            err.println("horizon-port-neoforge: " + e.getMessage());
            return FAILED;
        }
    }

    private static int command(String[] args, PrintStream out, PrintStream err) throws Usage, IOException, ModsToml.Invalid {
        if (args.length == 0) {
            err.print(HELP);
            return USAGE;
        }
        switch (args[0]) {
            case "-h", "--help", "help" -> {
                out.print(HELP);
                return DONE;
            }
            case "metadata" -> {
                return metadata(Line.read(args, Set.of(), Set.of("--json")), out);
            }
            case "analyze" -> {
                return analyze(Line.read(args, Set.of("--out", "--neoforge-jar"), Set.of()), out);
            }
            case "port" -> {
                return port(Line.read(args, Set.of("--out", "--neoforge-jar", "--horizon-src", "--horizon-tools", "--facts", "--server"), Set.of("--allow-approximate", "--refuse-when-run")), out);
            }
            case "translate" -> {
                return translate(Line.read(args, Set.of("--out", "--server", "--bridge", "--blockers-for"), Set.of("--blockers", "--refuse-when-run", "--sdk-bridge")), out, err);
            }
            case "standins" -> {
                Line line = Line.read(args, Set.of("--server", "--horizon-src", "--python", "--client"), Set.of());
                if (!line.plain().isEmpty()) throw new Usage("`standins` takes no file, only --server");
                if (!line.has("--server")) throw new Usage("`standins` needs --server <a NeoForge server folder, made by NeoForge's installer>");
                Path server = Path.of(line.options().get("--server"));
                if (!Files.isDirectory(server.resolve("libraries"))) throw new Usage(server + " isn't a NeoForge server: it has no libraries/ folder");
                Path client = line.has("--client") ? Path.of(line.options().get("--client")) : null;
                if (client != null && !Files.isDirectory(client.resolve("net/neoforged/neoforge"))) throw new Usage(client + " isn't a launcher's libraries folder with NeoForge in it");
                return StandIns.run(server, line.has("--horizon-src") ? Path.of(line.options().get("--horizon-src")) : null, line.options().get("--python"), client, out, err);
            }
            case "dump" -> {
                return dump(Line.read(args, Set.of("--server", "--horizon-src", "--out", "--python"), Set.of()), out, err);
            }
            case "join" -> {
                Line line = Line.read(args, Set.of("--out"), Set.of());
                if (line.plain().size() < 2) throw new Usage("`join` takes the mods' jars, the package's own first: two at least");
                if (!line.has("--out")) throw new Usage("`join` needs --out <the jar to write>");
                List<ModJar> jars = new ArrayList<>();
                for (String one : line.plain()) jars.add(ModJar.open(Path.of(one)));
                return Join.run(jars, Path.of(line.options().get("--out")), out);
            }
            case "pack" -> {
                return pack(Line.read(args, Set.of("--sdk", "--out"), Set.of()), out);
            }
            default -> throw new Usage("unknown command `" + args[0] + "`");
        }
    }

    // ---- translate ----

    private static int translate(Line line, PrintStream out, PrintStream err) throws Usage, IOException, ModsToml.Invalid {
        Path path = line.only("mod jar");
        ModJar jar = ModJar.open(path);
        NeoForgeFrontend frontend = frontend(jar);
        String id = frontend.info().id();
        Path dir = line.options().containsKey("--out") ? Path.of(line.options().get("--out")) : Path.of("out", id.replaceAll("[^A-Za-z0-9_-]", "_") + "-translated");
        List<Path> jars = List.of();
        String serverArg = line.options().get("--server");
        if (serverArg != null) {
            Path server = Path.of(serverArg);
            if (!Files.isDirectory(server.resolve("libraries"))) throw new Usage(server + " isn't a NeoForge server: it has no libraries/ folder");
            jars = Dump.classpath(server);
        }
        try (OpenLibraries.Index open = OpenLibraries.Index.open(jar, jars)) {
            Map<String, ClassData> outside = open.outside();
            String read = jars.isEmpty() ? "no --server: the supertypes of the game's classes aren't known"
                    : "the supertypes of " + outside.size() + " classes of the game, NeoForge and their libraries, from " + jars.size() + " jars in " + serverArg;
            Map<String, ClassData> model = new java.util.TreeMap<>(Library.classes());
            Map<String, String> leftOut = Library.checkStandIns(model, outside);
            model.keySet().removeAll(leftOut.keySet());
            long standIns = model.keySet().stream().filter(Library::standIn).count();
            StringBuilder game = new StringBuilder(outside.isEmpty()
                    ? "Stand-ins for the game: " + standIns + " classes, not checked against the game's (no --server)."
                    : "Stand-ins for the game: " + standIns + " classes, checked against the game's.");
            for (var e : leftOut.entrySet()) game.append("\n- left out: ").append(e.getKey().replace('/', '.')).append(": ").append(e.getValue());
            JarRust.Result r = JarRust.translate(jar, model, outside, open, line.has("--refuse-when-run"), line.options().containsKey("--bridge"));
            java.nio.file.Files.createDirectories(dir);
            java.nio.file.Files.writeString(dir.resolve("translated.rs"), r.rust(), java.nio.charset.StandardCharsets.UTF_8);
            java.nio.file.Files.writeString(dir.resolve("translation.md"), JarRust.report(r).replaceFirst("\n\n", "\n\nRead: " + java.util.regex.Matcher.quoteReplacement(read) + ".\n\n" + java.util.regex.Matcher.quoteReplacement(game.toString()) + "\n\n"),
                    java.nio.charset.StandardCharsets.UTF_8);
            out.println("Read: " + read + ".");
            out.println(game);
            out.println(jar.path().getFileName() + ": " + r.translated().size() + " of " + r.methods() + " methods translated from their bytecode, by this tool's own translator");
            if (line.has("--refuse-when-run")) {
                int places = r.at().values().stream().mapToInt(Map::size).sum();
                out.println("  refusing when run: " + r.whole().size() + " methods written all the same, refusing when called; " + places + " instructions in " + r.at().size()
                        + " translated methods (translation.md lists them)");
                long made = r.calls().values().stream().filter(by -> !by.isEmpty()).count();
                out.println("  refusing when run: " + r.calls().size() + (r.calls().size() == 1 ? " virtual call" : " virtual calls") + " on some classes (" + made
                        + " made by the mod's own code; translation.md lists them)");
            }
            int shown = 0;
            for (var e : r.reasons().entrySet()) {
                if (shown++ == 8) break;
                out.println("  not translated: " + e.getValue() + ", " + e.getKey());
            }
            if (line.has("--blockers")) {
                java.nio.file.Files.writeString(dir.resolve("blockers.md"), Blockers.report(JarRust.classes(jar), model, outside, JarRust.carried(jar), r.translated(), r.why()), java.nio.charset.StandardCharsets.UTF_8);
                out.println("Written: " + dir.resolve("blockers.md") + ", what keeps the mod's methods out, piece by piece (an estimate).");
            }
            if (line.has("--blockers-for")) {
                List<String> names = List.of(line.options().get("--blockers-for").split(","));
                java.nio.file.Files.writeString(dir.resolve("blockers-for.md"), Blockers.forMethods(JarRust.classes(jar), model, outside, JarRust.carried(jar), r.translated(), r.why(), names),
                        java.nio.charset.StandardCharsets.UTF_8);
                out.println("Written: " + dir.resolve("blockers-for.md") + ", what keeps the methods named out, piece by piece (an estimate).");
            }
            if (line.has("--bridge")) {
                List<String> missing = new ArrayList<>();
                Map<String, String> functions = BridgeRust.functions(r, missing);
                if (functions == null) {
                    out.println("problem: no bridge: the translation lacks " + String.join(", ", missing));
                } else {
                    String nbt = line.has("--sdk-bridge") ? BridgeRust.SDK_NBT : BridgeRust.GAME_NBT;
                    java.nio.file.Files.writeString(dir.resolve("bridge.rs"), BridgeRust.module(line.options().get("--bridge"), frontend.info(), functions, Map.of(), false, nbt),
                            java.nio.charset.StandardCharsets.UTF_8);
                    out.println("Written: " + dir.resolve("bridge.rs") + ", Horizon's side of the bridge, which reaches the translation as " + line.options().get("--bridge")
                            + (line.has("--sdk-bridge") ? ", for an SDK package (its NBT from mod_api)." : "."));
                }
            }
            out.println("Written: " + dir.resolve("translated.rs") + " and " + dir.resolve("translation.md") + ". Nothing was compiled or run.");
            return DONE;
        }
    }

    // ---- dump ----

    private static int dump(Line line, PrintStream out, PrintStream err) throws Usage, IOException, ModsToml.Invalid {
        Path path = line.only("mod jar");
        String server = line.options().get("--server"), file = line.options().get("--out"), horizonSrc = line.options().get("--horizon-src");
        if (server == null) throw new Usage("`dump` needs --server <a NeoForge server folder, made by NeoForge's installer>");
        if (horizonSrc == null) throw new Usage("`dump` needs --horizon-src <Horizon's source folder, which holds its NeoForge oracle>");
        ModJar jar = ModJar.open(path);
        return Dump.run(jar, frontend(jar), new Dump.Options(Path.of(server), Path.of(horizonSrc), file == null ? null : Path.of(file), line.options().get("--python")), out, err);
    }

    // ---- pack ----

    private static int pack(Line line, PrintStream out) throws Usage, IOException {
        Path bundle = line.only("bundle folder");
        String sdk = line.options().get("--sdk"), dir = line.options().get("--out");
        if (sdk == null) throw new Usage("`pack` needs --sdk <the SDK of the build of Horizon you play, native/sdk/<commit>/ in its launcher's folder>");
        return SdkPack.run(bundle, new SdkPack.Options(Path.of(sdk), dir == null ? null : Path.of(dir)), out);
    }

    // ---- port ----

    private static int port(Line line, PrintStream out) throws Usage, IOException, ModsToml.Invalid {
        ModJar jar = ModJar.open(line.only("mod jar"));
        NeoForgeFrontend frontend = frontend(jar);
        if (line.has("--facts") && !java.nio.file.Files.isRegularFile(Path.of(line.options().get("--facts")))) {
            throw new Usage("--facts names " + line.options().get("--facts") + ", which isn't a file (`dump` writes it)");
        }
        Path server = path(line, "--server");
        if (server != null && !java.nio.file.Files.isDirectory(server.resolve("libraries"))) throw new Usage(server + " isn't a NeoForge server: it has no libraries/ folder");
        return Port.run(jar, frontend, facts(line), new Port.Options(path(line, "--horizon-src"), path(line, "--out"), line.options().get("--horizon-tools"),
                line.has("--allow-approximate"), path(line, "--facts"), server, line.has("--refuse-when-run")), out);
    }

    /** The path an option gives, or null. */
    private static Path path(Line line, String option) {
        return line.has(option) ? Path.of(line.options().get(option)) : null;
    }

    /** What is known of each event's bus: NeoForge's documentation, or its own jars when they are given. */
    private static BusFacts facts(Line line) throws IOException {
        String neoforge = line.options().get("--neoforge-jar");
        if (neoforge == null) return BusFacts.documented();
        List<Path> jars = new ArrayList<>();
        for (String one : neoforge.split(java.io.File.pathSeparator)) if (!one.isBlank()) jars.add(Path.of(one));
        return BusFacts.fromJars(jars);
    }

    // ---- analyze ----

    private static int analyze(Line line, PrintStream out) throws Usage, IOException, ModsToml.Invalid {
        Path path = line.only("mod jar");
        ModJar jar = ModJar.open(path);
        String outDir = line.options().get("--out");
        NeoForgeFrontend frontend = frontend(jar);
        Analysis analysis = Analyzer.analyze(jar, frontend, facts(line));
        // The mod's id comes from the jar: only its plain characters go into a folder's name.
        Path dir = outDir != null ? Path.of(outDir) : Path.of("out", frontend.info().id().replaceAll("[^A-Za-z0-9_-]", "_"));
        Report report = new Report(jar, frontend, analysis, null);
        report.write(dir);
        out.println(report.summary());
        out.println("Report: " + dir.resolve("report.md"));
        return DONE;
    }

    // ---- metadata ----

    private static int metadata(Line line, PrintStream out) throws Usage, IOException, ModsToml.Invalid {
        ModJar jar = ModJar.open(line.only("mod jar"));
        NeoForgeFrontend frontend = frontend(jar);
        out.print(line.has("--json") ? Json.write(describe(jar, frontend)) : text(jar, frontend));
        return DONE;
    }

    /** The jar's own words on itself, as NeoForge reads them: what every command that takes a mod begins with. */
    static NeoForgeFrontend frontend(ModJar jar) throws IOException, ModsToml.Invalid {
        if (!jar.neoforge()) throw new IOException(jar.name() + " isn't a NeoForge mod, the only kind this tool ports: " + whatItIs(jar));
        return NeoForgeFrontend.read(jar);
    }

    private static String whatItIs(ModJar jar) {
        if (jar.fabric()) return "it is made for Fabric";
        if (jar.legacyForge()) return "its " + ModJar.LEGACY_FORGE + " is Forge's, or NeoForge's before 20.5";
        return "it has no " + ModsToml.PATH;
    }

    private static String text(ModJar jar, NeoForgeFrontend frontend) {
        ModInfo info = frontend.info();
        ModsToml toml = frontend.toml();
        ModsToml.Mod mod = toml.mods().get(0);
        StringBuilder b = new StringBuilder();
        b.append(info.name()).append(' ').append(info.version()).append(" (`").append(info.id()).append("`), a NeoForge mod: ")
                .append(jar.name()).append('\n');
        row(b, "licence", toml.declaredLicense() == null ? "none declared" : toml.declaredLicense());
        row(b, "licence files", list(jar.licenceFiles()));
        row(b, "authors", mod.authors().isEmpty() ? "none listed" : mod.authors());
        row(b, "description", info.description().isEmpty() ? "none" : info.description().replaceAll("\\s+", " "));
        row(b, "Mixin configs", list(info.mixinConfigs()));
        row(b, "access transformers", list(toml.accessTransformers()));
        for (ModsToml.Dependency d : toml.dependencies()) {
            String side = d.side().equals("BOTH") ? "" : ", " + d.side().toLowerCase(Locale.ROOT) + " only";
            row(b, d.of().equals(info.id()) ? "depends on" : "`" + d.of() + "` depends on",
                    d.modId() + " (" + d.type() + ", " + d.versionRange() + side + ")");
        }
        if (jar.fabric()) row(b, "also", "a " + ModJar.FABRIC + ": the jar is made for Fabric too");
        for (String w : info.warnings()) row(b, "warning", w);
        return b.toString();
    }

    private static void row(StringBuilder b, String label, String value) {
        b.append("  ").append(label).append(": ").append(value).append('\n');
    }

    private static String list(List<String> items) {
        return items.isEmpty() ? "none" : String.join(", ", items);
    }

    /** The same, for `--json`. */
    private static Map<String, Object> describe(ModJar jar, NeoForgeFrontend frontend) {
        ModInfo info = frontend.info();
        ModsToml toml = frontend.toml();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("jar", jar.name());
        m.put("loader", "neoforge");
        m.put("metadata", ModsToml.PATH);
        m.put("id", info.id());
        m.put("name", info.name());
        m.put("version", info.version());
        m.put("description", info.description());
        m.put("license", toml.declaredLicense());
        m.put("licenseFiles", jar.licenceFiles());
        m.put("authors", toml.mods().get(0).authors());
        List<Object> mixins = new ArrayList<>();
        for (ModsToml.MixinConfig c : toml.mixins()) {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("config", c.config());
            o.put("requiredMods", c.requiredMods());
            mixins.add(o);
        }
        m.put("mixins", mixins);
        m.put("accessTransformers", toml.accessTransformers());
        List<Object> dependencies = new ArrayList<>();
        for (ModsToml.Dependency d : toml.dependencies()) {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("of", d.of());
            o.put("modId", d.modId());
            o.put("type", d.type());
            o.put("versionRange", d.versionRange());
            o.put("ordering", d.ordering());
            o.put("side", d.side());
            o.put("reason", d.reason());
            dependencies.add(o);
        }
        m.put("dependencies", dependencies);
        m.put("otherMods", toml.mods().stream().skip(1).map(ModsToml.Mod::modId).toList());
        m.put("alsoFabric", jar.fabric());
        m.put("warnings", info.warnings());
        return m;
    }

    // ---- the command line ----

    /** A command line: the command, what isn't an option, and the options by name ("" for one without a value). */
    private record Line(String command, List<String> plain, Map<String, String> options) {
        static Line read(String[] args, Set<String> valued, Set<String> flags) throws Usage {
            List<String> plain = new ArrayList<>();
            Map<String, String> options = new LinkedHashMap<>();
            for (int i = 1; i < args.length; i++) {
                String a = args[i];
                if (valued.contains(a)) {
                    if (i + 1 >= args.length) throw new Usage(a + " needs a value");
                    options.put(a, args[++i]);
                } else if (flags.contains(a)) {
                    options.put(a, "");
                } else if (a.startsWith("--")) {
                    throw new Usage("`" + args[0] + "` has no option " + a);
                } else {
                    plain.add(a);
                }
            }
            return new Line(args[0], plain, options);
        }

        boolean has(String option) {
            return options.containsKey(option);
        }

        String option(String name, String fallback) {
            return options.getOrDefault(name, fallback);
        }

        /** The one thing the command takes besides options. */
        Path only(String what) throws Usage {
            if (plain.size() != 1) throw new Usage("`" + command + "` takes one " + what);
            return Path.of(plain.get(0));
        }
    }

    static final String HELP = """
            horizon-port-neoforge: NeoForge mods to native mods for Horizon

            To port a mod: `dump` (what NeoForge knows of it), `port` (its Java and its content), then
            `pack` (the package Horizon's launcher builds). scripts/port.sh runs the three, and gets what they need.

              metadata <mod.jar> [--json]
                  What the jar's META-INF/neoforge.mods.toml says: the mod, its licence and
                  authors, its dependencies, its Mixin configs and access transformers.
                  Text, or JSON with --json. Nothing else in the jar is read.

              analyze <mod.jar> [--out DIR] [--neoforge-jar JAR[:JAR...]]
                  What the mod does, read from its class files and resources without decompiling
                  anything: its @Mod classes, its event listeners with the bus and the side of
                  each, what it registers, its configs, its Mixin classes and its access
                  transformers. Writes DIR/report.md and DIR/report.json (default DIR:
                  out/<mod id>). --neoforge-jar: NeoForge's own jars, read for the bus each event
                  is posted on; without them a bus is given only where the mod's code or
                  NeoForge's documentation tells it.

              join <mod.jar> <other.jar>... --out JAR
                  Several mods in one jar, as NeoForge lets a jar hold several: a mod with the
                  libraries it calls, or small mods that then carry the library model once.
                  `dump`, `port` and `pack` take it as any other, and make one package of them
                  all, under the first one's id. A tag, a language or a service two of them have
                  under one name is joined; a class they don't agree on is refused.

              port <mod.jar> [--facts FILE] [--server FOLDER] [--refuse-when-run] [--out DIR]
                   [--horizon-src FOLDER | --horizon-tools DIR] [--allow-approximate] [--neoforge-jar JAR[:JAR...]]
                  All that a package for Horizon is made of (`pack` makes it), written to DIR
                  (default: out/<mod id>-horizon; a folder that is already there isn't written
                  over). sdk/: the mod's Java translated to Rust by this tool's own translator (as
                  `translate`), Horizon's side of the bridge to it, and what the package declares
                  of the mod: block entity types, menus, creative tabs, fluids, entities, tags...
                  content/ and <mod id>.hmod: its data and assets, carried over by Horizon's own
                  horizon-port-pack and packed by its cargo-horizon-mod. report/ and PORTING.md:
                  what became of each part, and what is left out.
                  --facts: what `dump` wrote, its machines file beside it: the code needs both, and
                  each block and item is declared with the mod's own numbers. Without them, only
                  the content is carried over, its blocks and items copying vanilla ones by guess:
                  left as a folder under todo/ to check, or packed as it is with
                  --allow-approximate.
                  --server: the translation reads that NeoForge server's libraries, as translate
                  --server does, translates reached classes of open libraries (fastutil, JOML,
                  Guava, Gson, commons, Brigadier, DataFixerUpper, Netty, ASM, SLF4J...) and jars
                  the mod carries (META-INF/jarjar/) that the model doesn't have, copies their
                  licence files under licenses/<jar>/ (and lists them in the package's README.md),
                  and keeps the server's tags for the package. --refuse-when-run:
                  what can't be translated refuses when it runs, as translate --refuse-when-run.
                  Horizon's two tools: in --horizon-tools, else the HORIZON_TOOLS variable, else
                  where cargo builds them in --horizon-src (cargo build --release
                  -p horizon-port-pack -p cargo-horizon-mod, there). --neoforge-jar: as analyze.
                  Nothing is decompiled, and nothing of the mod is compiled or run.

              translate <mod.jar> [--out DIR] [--server FOLDER] [--bridge PATH [--sdk-bridge]] [--blockers]
                        [--blockers-for CLASS.METHOD,...] [--refuse-when-run]
                  This tool's own translator, from the mod's bytecode to Rust (no decompiling):
                  numbers with Java's exact semantics (wrapping arithmetic, NaN, casts),
                  branches, loops and switches, Math's methods with an exact counterpart
                  (its sin, pow and their kin as StrictMath's: fdlibm's results);
                  objects, fields, static fields and class initializers, arrays,
                  inheritance, interfaces and default methods, lambdas and method
                  references, casts and null, in one uniform object model; exceptions
                  (try/catch/finally, class initializers that throw); Java's library as a
                  model of this tool's own, translated with the mod: texts, boxes, records,
                  enums, Class objects, java.util.function, collections, streams, Optional
                  (lib/README.md says what isn't modelled); the game's classes as stand-ins
                  of this tool's own (game/), each behaviour observed against the game by
                  `standins`. Writes DIR/translated.rs
                  and DIR/translation.md (default: out/<mod id>-translated/), which says
                  why each other method isn't translated. Nothing is compiled or run.
                  --server: a NeoForge server's folder (as for dump): the supertypes of the
                  classes in its libraries (the game's, NeoForge's, theirs) are read, so a
                  question such as "is this class of the mod a List?" can be answered
                  when the class implements one of the game's interfaces. Reached classes of
                  open libraries in those jars (fastutil, JOML, Guava, Gson, commons, Brigadier,
                  DataFixerUpper, Netty, ASM, SLF4J...) and of jars the mod carries in
                  META-INF/jarjar/ (nested jars too, highest version winning) that the model
                  doesn't have are translated on demand from their own bytecode (never classes
                  of the game, NeoForge or FML), and listed in translation.md under
                  "Libraries translated with it". Only the
                  server's classes: the client's stay unknown. A class that is neither
                  the jar's, the server's, one the jar carries nor Java's (another
                  mod's, the client's) isn't there when the mod runs: an instruction
                  naming it throws NoClassDefFoundError when it runs, as the JVM's
                  does, and only then. --bridge: also writes
                  DIR/bridge.rs, Horizon's side of the bridge to the translation (which
                  it reaches as PATH, a Rust path such as super::port_mymod_java): it
                  keeps the mod's block entities and ticks them; with --sdk-bridge, as an
                  SDK package's crate has it, its NBT types from mod_api. --blockers: also writes
                  DIR/blockers.md, an estimate of what keeps the mod's methods out: every
                  reason of each, followed through the methods it calls, and which
                  missing pieces alone would bring the most of them in. --blockers-for:
                  also writes DIR/blockers-for.md: for the methods named (a.b.Class.method,
                  comma-separated, every overload), whether each is translated, and every
                  piece that keeps it out, followed through what it calls (what a machine
                  needs: its constructor, tick, load and save). --refuse-when-run: what
                  can't be translated refuses when it runs, and only then, rather than
                  keeping out every method that needs it: such an instruction throws an
                  UnsupportedOperationException saying why; a method none of whose body
                  can be translated is written all the same, refusing when called; a
                  virtual call that selects no translated method on a class refuses on an
                  object of that class. translation.md lists each.

              standins --server FOLDER [--horizon-src FOLDER [--python PROGRAM]] [--client FOLDER]
                  The translator's stand-ins for the game (game/ in this tool's source) against
                  the game itself: their superclasses, interfaces and methods against the
                  classes in the server's libraries, and their answers against the game's.
                  One program (probe/) is compiled against the server's jars and against the
                  stand-ins, each is run, and what they print must be the same. That runs
                  the game's classes as a library, to observe them: no server is started,
                  no world, no mod; their code isn't read. Exit 1 when they differ.
                  --horizon-src: the probe also runs as a mod in the server, through
                  Horizon's NeoForge oracle as dump runs a mod (the game's registries
                  filled), and its answers there are compared too.
                  --client: the libraries folder of a launcher that installed NeoForge's
                  client of the server's version: the stand-ins of the client's own classes
                  (what a mod's screens are made on) are compared with it the same way, what
                  they draw written down on both sides. The client's classes run as a
                  library: no window, no game started. Without it they aren't checked, and
                  that is said.

              dump <mod.jar> --server FOLDER --horizon-src FOLDER [--out FILE] [--python PROGRAM]
                  The mod's real facts, read in NeoForge itself by Horizon's own oracle
                  (tools/neoforge_oracle.py in Horizon's source, run unchanged): every block
                  of the mod's namespaces with each state's hardness, light, tool need, map
                  colour, sounds, shapes and drops; its items with their components; its
                  recipes and tags; and vanilla's blocks, for templates. Beside the oracle,
                  this tool's machines exporter (compiled against the server's jars) places
                  each block that has a block entity and writes FILE's .machines.json: its
                  type, whether it ticks, its saved keys, its item, energy and fluid
                  handlers through each face, and its menu; without a compiler or the
                  server's jars, the dump goes on without it. --server is a
                  NeoForge server made by NeoForge's installer (--install-server) for the
                  mod's game version: the oracle is given it (a link in Horizon's
                  .local/neoforge-oracle/), so it downloads nothing. Its eula.txt must say
                  eula=true, which is yours to write: this tool never does, and stops
                  without it. This runs the original mod's Java in NeoForge, on this
                  machine. Writes FILE (default: out/<mod id>-facts.json), the format
                  `port --facts` reads, and the oracle's output beside it. Nothing is
                  compiled or run in Horizon.

              pack <bundle-folder> --sdk FOLDER [--out DIR]
                  Makes the package of a bundle `port` wrote: the folder <mod id>/ and the file
                  <mod id>.hmod, in DIR (default: the bundle's sdk/), as Horizon's launcher builds
                  native mods. FOLDER is the SDK of the build of Horizon to pin, as the launcher
                  keeps it (native/sdk/<commit>/, holding sdk.json): [native] names its commit,
                  game and mixins revision, and its content API must be the content's. It holds
                  the content (content/), a Cargo crate on horizon-mod-api, and the code: the
                  translation (sdk/java.rs), Horizon's side of the bridge, and lib.rs, whose
                  Hooks declare each block entity type with a Part that ticks it through the
                  mod's own Java. A type whose id or blocks the package can't claim is left out,
                  with why; Horizon's package rules are checked by reading. It says nothing of
                  what it uses (no uses.json): it builds on that build alone. A ticking machine
                  whose use opens a menu in NeoForge (sdk/menus.json) keeps its item slots in
                  Horizon, in step with its Java, and gets that menu, its slots where NeoForge's
                  menu puts them. NeoForge's convention tags (c:ingots...) and the tags the game
                  dropped since the mod's Minecraft are in it, from sdk/tags.json, as a NeoForge
                  server fills them; which were dropped is read in the game's own jar, where the
                  launcher keeps it beside its SDKs. Its README.md lists what it leaves out.
                  Nothing is compiled and nothing is installed: building native code is yours to
                  start (horizon-launcher native-build).

            Exit codes: 0 done, 1 failed, 2 wrong command line.
            """;
}
