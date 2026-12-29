package horizonneo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * `standins`: the translator's stand-ins for the game (game/) against the game itself, in two ways. Their signatures
 * against the real classes of a NeoForge server's jars (`Library.checkStandIns`), and their behaviour: one program
 * (probe/, `GameProbe`) is compiled against the server's jars and against the stand-ins, each is run in a JVM of its
 * own, and what they print must be the same. That runs the game's classes as a library (no server, no world, no mod),
 * to observe what they answer; their code is never read.
 */
final class StandIns {
    private StandIns() {}

    /** The probe's files in this tool's jar; GameProbe's main runs the others. */
    static final List<String> PROBES = List.of("probe/horizonneo/probe/GameProbe.java", "probe/horizonneo/probe/NbtProbe.java",
            "probe/horizonneo/probe/IdProbe.java", "probe/horizonneo/probe/MthProbe.java",
            "probe/horizonneo/probe/VecProbe.java",
            "probe/horizonneo/probe/EquipProbe.java", "probe/horizonneo/probe/InteractionProbe.java", "probe/horizonneo/probe/EitherProbe.java", "probe/horizonneo/probe/MenuSlotProbe.java",
            "probe/horizonneo/probe/StorageProbe.java", "probe/horizonneo/probe/HandlerProbe.java", "probe/horizonneo/probe/ContainerProbe.java", "probe/horizonneo/probe/KindProbe.java", "probe/horizonneo/probe/ConstantProbe.java", "probe/horizonneo/probe/AllConstantsProbe.java", "probe/horizonneo/probe/OwnKindProbe.java", "probe/horizonneo/probe/ValueKindsProbe.java", "probe/horizonneo/probe/LoadingProbe.java", "probe/horizonneo/probe/WiringProbe.java", "probe/horizonneo/probe/ArrowProbe.java", "probe/horizonneo/probe/ShotProbe.java", "probe/horizonneo/probe/BeingProbe.java", "probe/horizonneo/probe/BeingMoreProbe.java", "probe/horizonneo/probe/RegistryProbe.java", "probe/horizonneo/probe/WireProbe.java", "probe/horizonneo/probe/SaysProbe.java", "probe/horizonneo/probe/StreamCodecProbe.java", "probe/horizonneo/probe/TabsProbe.java", "probe/horizonneo/probe/ComponentProbe.java", "probe/horizonneo/probe/CapabilityProbe.java", "probe/horizonneo/probe/GearProbe.java", "probe/horizonneo/probe/ToolProbe.java", "probe/horizonneo/probe/ModFluidProbe.java", "probe/horizonneo/probe/BucketProbe.java", "probe/horizonneo/probe/TextProbe.java", "probe/horizonneo/probe/TextCodecProbe.java", "probe/horizonneo/probe/TagProbe.java", "probe/horizonneo/probe/LogProbe.java", "probe/horizonneo/probe/CodecProbe.java", "probe/horizonneo/probe/CodecRunProbe.java", "probe/horizonneo/probe/JsonProbe.java", "probe/horizonneo/probe/BuiltInProbe.java", "probe/horizonneo/probe/ConfigProbe.java", "probe/horizonneo/probe/ConfigFiles.java", "probe/horizonneo/probe/ColorProbe.java", "probe/horizonneo/probe/ArithProbe.java", "probe/horizonneo/probe/NameProbe.java", "probe/horizonneo/probe/FastutilProbe.java", "probe/horizonneo/probe/FastutilMoreProbe.java", "probe/horizonneo/probe/GuavaProbe.java", "probe/horizonneo/probe/BiMapProbe.java", "probe/horizonneo/probe/BoxProbe.java", "probe/horizonneo/probe/RandomProbe.java", "probe/horizonneo/probe/ShapeProbe.java", "probe/horizonneo/probe/ChunkProbe.java", "probe/horizonneo/probe/FluidTypeProbe.java", "probe/horizonneo/probe/EntityTypeProbe.java", "probe/horizonneo/probe/EntityProbe.java", "probe/horizonneo/probe/EntityKindProbe.java", "probe/horizonneo/probe/MatcherProbe.java", "probe/horizonneo/probe/EnchantProbe.java", "probe/horizonneo/probe/EffectProbe.java", "probe/horizonneo/probe/PlacingProbe.java", "probe/horizonneo/probe/OwnEntityProbe.java", "probe/horizonneo/probe/ShownProbe.java", "probe/horizonneo/probe/FuelProbe.java", "probe/horizonneo/probe/DataMapProbe.java", "probe/horizonneo/probe/BlockItemProbe.java", "probe/horizonneo/probe/RemovalProbe.java", "probe/horizonneo/probe/CompoundCodecProbe.java", "probe/horizonneo/probe/ShapedProbe.java", "probe/horizonneo/probe/InventoryProbe.java", "probe/horizonneo/probe/SavedDataProbe.java", "probe/horizonneo/probe/IntrusiveProbe.java", "probe/horizonneo/probe/AttributeProbe.java", "probe/horizonneo/probe/ArmorProbe.java",
            "probe/horizonneo/probe/ModProbe.java",
            "probe/horizonneo/probe/ItemProbe.java", "probe/horizonneo/probe/AbsentProbe.java", "probe/horizonneo/probe/RegisterProbe.java", "probe/horizonneo/probe/ListProbe.java",
            "probe/horizonneo/probe/IntListProbe.java", "probe/horizonneo/probe/DoubleListProbe.java", "probe/horizonneo/probe/LongListProbe.java",
            "probe/horizonneo/probe/PrimitiveMapsProbe.java", "probe/horizonneo/probe/IntArraySetProbe.java", "probe/horizonneo/probe/ObjectSetsProbe.java", "probe/horizonneo/probe/CustomMapProbe.java", "probe/horizonneo/probe/SortedMapProbe.java", "probe/horizonneo/probe/LightProbe.java", "probe/horizonneo/probe/TicketProbe.java", "probe/horizonneo/probe/CauldronProbe.java", "probe/horizonneo/probe/VirtualsProbe.java", "probe/horizonneo/probe/CommandProbe.java", "probe/horizonneo/probe/PlaceCodecProbe.java", "probe/horizonneo/probe/ToolStateProbe.java", "probe/horizonneo/probe/CraftingProbe.java", "probe/horizonneo/probe/LinkedSetProbe.java", "probe/horizonneo/probe/Object2IntProbe.java", "probe/horizonneo/probe/Object2LongProbe.java",
            "probe/horizonneo/probe/ValueProbe.java", "probe/horizonneo/probe/AbilityProbe.java",
            "probe/horizonneo/probe/OpsProbe.java", "probe/horizonneo/probe/SetupProbe.java", "probe/horizonneo/probe/StackCodecProbe.java",
            "probe/horizonneo/probe/RefusedProbe.java",
            "probe/horizonneo/probe/CubeProbe.java", "probe/horizonneo/probe/TooltipProbe.java",
            "probe/horizonneo/probe/EventProbe.java", "probe/horizonneo/probe/TickProbe.java", "probe/horizonneo/probe/OpenersProbe.java", "probe/horizonneo/probe/AttachmentProbe.java",
            "probe/horizonneo/probe/BiomeProbe.java", "probe/horizonneo/probe/SkyProbe.java",
            "probe/horizonneo/probe/ExtraCodecProbe.java", "probe/horizonneo/probe/RegistryCodecProbe.java", "probe/horizonneo/probe/IngredientProbe.java",
            "probe/horizonneo/probe/RecipeProbe.java",
            "probe/horizonneo/probe/GameBlocksProbe.java", "probe/horizonneo/probe/MenuProbe.java", "probe/horizonneo/probe/ClickProbe.java",
            "probe/horizonneo/probe/StationProbe.java", "probe/horizonneo/probe/PlantProbe.java", "probe/horizonneo/probe/SmallProbe.java", "probe/horizonneo/probe/LoadProbe.java", "probe/horizonneo/probe/LettersProbe.java", "probe/horizonneo/probe/TankProbe.java");

    /**
     * Classes of the probe deleted once it is compiled (AbsentProbe): what naming a class that isn't there does, and
     * a class whose interface or superclass isn't.
     */
    static final List<String> ABSENT = List.of("horizonneo/probe/HorizonProbeAbsent.class", "horizonneo/probe/HorizonProbeAbsentFace.class",
            "horizonneo/probe/HorizonProbeAbsentBase.class");

    /** The client's probe: its questions, then the canvas that says what the game's classes draw, and the one for the stand-ins. */
    static final List<String> CLIENT_PROBE = List.of("probe/client/horizonneo/probe/ClientProbe.java", "probe/client/horizonneo/probe/DrawProbe.java",
            "probe/client/horizonneo/probe/ModelProbe.java", "probe/client/horizonneo/probe/BeingDrawnProbe.java",
            "probe/client/horizonneo/probe/ArrowDrawnProbe.java", "probe/client/horizonneo/probe/WaysProbe.java", "probe/client/horizonneo/probe/HumanoidProbe.java", "probe/client/horizonneo/probe/FlatProbe.java",
            "probe/client/horizonneo/probe/WidgetProbe.java");
    static final List<String> CLIENT_REAL = List.of("probe/client/real/net/minecraft/client/gui/HorizonCanvas.java", "probe/client/real/net/minecraft/client/renderer/texture/HorizonFiles.java",
            "probe/client/real/org/lwjgl/opengl/GL11.java", "probe/client/real/org/lwjgl/opengl/GL14.java",
            "probe/client/real/org/lwjgl/opengl/GL20.java", "probe/client/real/org/lwjgl/glfw/GLFW.java");
    static final List<String> CLIENT_OURS = List.of("probe/client/ours/net/minecraft/client/gui/HorizonCanvas.java", "probe/client/ours/net/minecraft/client/gui/HorizonPieces.java",
            "probe/client/ours/net/minecraft/client/renderer/texture/HorizonFiles.java", "probe/client/ours/net/minecraft/world/level/HorizonAsk.java", "probe/natives/HorizonLog.java");

    /** Natives of the stand-ins' that the translation writes in Rust, as the JVM running the probe is given them. */
    static final List<String> NATIVES = List.of("probe/natives/HorizonLog.java", "probe/natives/HorizonAsk.java");

    /** A run of the probe: what it printed, or why it couldn't run. */
    record Run(List<String> lines, String problem) {}

    /**
     * horizonSrc: Horizon's source, whose NeoForge oracle (`dump`'s) runs the probe as a mod in the server, the game's
     * registries filled: its answers are compared with the stand-ins' too. Null: the probe runs outside only.
     * client: a launcher's libraries folder, where NeoForge's client of the same version is: the stand-ins of the client's
     * own classes are compared with it, their signatures and what they answer and draw. Null: they aren't checked.
     */
    static int run(Path server, Path horizonSrc, String python, Path client, PrintStream out, PrintStream err) throws IOException {
        List<Path> jars = Dump.classpath(server), clientJars = client == null ? null : clientJars(client, jars);
        Map<String, ClassData> model = Library.classes();
        Map<String, ClassData> outside = JavaWorld.outside(jars);
        List<String> standIns = model.keySet().stream().filter(Library::standIn).sorted().toList();
        // NeoForge's jars have some of the client's classes on a server too: those are compared there.
        List<String> clients = standIns.stream().filter(StandIns::clients).filter(n -> !outside.containsKey(n)).toList();
        int problems = signatures(model, outside, standIns.stream().filter(n -> !clients.contains(n)).toList(), "server", out);
        if (clientJars != null) problems += signatures(model, JavaWorld.outside(clientJars), clients, "client", out);
        else if (!clients.isEmpty()) out.println("not checked: " + clients.size() + " stand-ins of the client's own classes, which a server doesn't have (--client gives them)");
        Path work = Files.createTempDirectory("horizonneo-standins");
        try {
            Path modelDir = work.resolve("model");
            writeModel(modelDir);
            String natives = natives(work.resolve("natives"), modelDir);
            if (natives != null) {
                out.println("problem: the stand-ins' natives for the probe: " + natives);
                return 1;
            }
            String cp = String.join(java.io.File.pathSeparator, jars.stream().map(p -> p.toAbsolutePath().toString()).toList());
            Run game = probe(work.resolve("game"), cp);
            Run ours = probe(work.resolve("ours"), modelDir.toString());
            if (game.problem() != null) {
                out.println("problem: the probe doesn't run against the server's jars: " + game.problem());
                return 1;
            }
            if (ours.problem() != null) {
                out.println("problem: the probe doesn't run against the stand-ins: " + ours.problem());
                return 1;
            }
            int differ = 0;
            int n = Math.max(game.lines().size(), ours.lines().size());
            for (int i = 0; i < n; i++) {
                String g = i < game.lines().size() ? game.lines().get(i) : "(nothing)";
                String o = i < ours.lines().size() ? ours.lines().get(i) : "(nothing)";
                if (g.equals(o)) continue;
                if (differ++ < 20) out.println("problem: the game gives `" + g + "`, the stand-ins `" + o + "`");
            }
            if (differ > 20) out.println("problem: and " + (differ - 20) + " more differences");
            if (differ == 0) out.println("ok: the game and the stand-ins give the same " + game.lines().size() + " answers to the probe");
            problems += differ;
            if (horizonSrc != null) {
                Run oursInServer = probe(work.resolve("ours-server"), modelDir.toString(), List.of("server"));
                if (oursInServer.problem() != null) {
                    out.println("problem: the probe's server questions don't run against the stand-ins: " + oursInServer.problem());
                    problems++;
                } else {
                    problems += inServer(server, horizonSrc, python, cp, work, oursInServer.lines(), out);
                }
            }
            out.println("Ran the game's classes from " + jars.size() + " jars in " + server + " as a library, to observe their answers: no server, no world, no mod.");
            if (clientJars != null) {
                problems += client(clientJars, modelDir, work.resolve("client"), out);
                out.println("Ran the client's classes from " + client + " as a library too: no window, no game started.");
            }
            return problems == 0 ? 0 : 1;
        } finally {
            delete(work);
        }
    }

    /** Whether a class is one of the client's, by its package. */
    static boolean clients(String name) {
        return name.startsWith("net/minecraft/client/") || name.startsWith("com/mojang/blaze3d/") || name.startsWith("net/neoforged/neoforge/client/");
    }

    /** Those stand-ins' signatures against the server's classes or the client's: how many problems. */
    private static int signatures(Map<String, ClassData> model, Map<String, ClassData> outside, List<String> those, String whose, PrintStream out) {
        Map<String, String> leftOut = new java.util.TreeMap<>(Library.checkStandIns(model, outside));
        leftOut.keySet().retainAll(those);
        List<String> missing = those.stream().filter(n -> !outside.containsKey(n)).map(n -> n.replace('/', '.')).toList();
        leftOut.forEach((name, why) -> out.println("problem: " + name.replace('/', '.') + ": " + why));
        if (!missing.isEmpty()) out.println("problem: " + missing.size() + " of the stand-ins aren't classes of this " + whose + "'s: " + String.join(", ", missing));
        if (leftOut.isEmpty() && missing.isEmpty()) out.println("ok: the " + those.size() + " stand-ins " + (whose.equals("client") ? "of the client's own classes " : "") + "have the supertypes and the methods of the " + whose + "'s classes");
        return leftOut.size() + (missing.isEmpty() ? 0 : 1);
    }

    /**
     * What the client's classes run on, found in a launcher's libraries folder: NeoForge's client and the game's, of the server's
     * versions, then the server's own libraries, then those only a client has. The folder holds every version its launcher installed.
     */
    static List<Path> clientJars(Path libraries, List<Path> server) throws IOException {
        List<Path> out = new ArrayList<>(), rest = new ArrayList<>();
        for (Path p : server) {
            String name = p.getFileName().toString();
            java.util.regex.Matcher neoforge = java.util.regex.Pattern.compile("neoforge-(.*)-server\\.jar").matcher(name), game = java.util.regex.Pattern.compile("server-(.*)-srg\\.jar").matcher(name);
            if (neoforge.matches()) {
                out.add(libraries.resolve("net/neoforged/neoforge").resolve(neoforge.group(1)).resolve("neoforge-" + neoforge.group(1) + "-client.jar"));
            } else if (game.matches()) {
                Path folder = libraries.resolve("net/minecraft/client").resolve(game.group(1));
                out.add(folder.resolve("client-" + game.group(1) + "-srg.jar"));
                out.add(folder.resolve("client-" + game.group(1) + "-extra.jar"));
            } else {
                rest.add(p);
            }
        }
        for (Path p : out) if (!Files.isRegularFile(p)) throw new IOException(libraries + " has no NeoForge client of the server's version: " + libraries.relativize(p) + " isn't there");
        out.addAll(rest);
        for (String group : List.of("org/lwjgl", "com/ibm/icu", "com/mojang/text2speech", "net/java/dev/jna", "com/github/oshi")) {
            Path folder = libraries.resolve(group);
            if (!Files.isDirectory(folder)) continue;
            try (Stream<Path> s = Files.walk(folder)) {
                s.filter(p -> p.toString().endsWith(".jar")).sorted().forEach(out::add);
            }
        }
        return out;
    }

    /** The client's probe on the client's classes and on the stand-ins, compared: how many answers differ (1 when it couldn't run). */
    private static int client(List<Path> jars, Path modelDir, Path work, PrintStream out) throws IOException {
        // The client's own code counts on what NeoForge opens of it as it loads it.
        Path opened = work.resolve("opened");
        AccessOpener.open(jars, opened);
        String cp = opened.toAbsolutePath() + java.io.File.pathSeparator + String.join(java.io.File.pathSeparator, jars.stream().map(p -> p.toAbsolutePath().toString()).toList());
        List<String> real = new ArrayList<>(CLIENT_PROBE), ours = new ArrayList<>(CLIENT_PROBE);
        real.addAll(CLIENT_REAL);
        ours.addAll(CLIENT_OURS);
        // Java 24 warns of the Unsafe that makes the client's objects without starting it, and refuses it later on.
        List<String> options = new ArrayList<>(List.of("-Djava.awt.headless=true", "-Dstdout.encoding=UTF-8"));
        if (Runtime.version().feature() >= 24) options.add("--sun-misc-unsafe-memory-access=allow");
        Run game = clientProbe(work.resolve("game"), cp, real, options), mine = clientProbe(work.resolve("ours"), modelDir.toString(), ours, List.of("-Dstdout.encoding=UTF-8"));
        if (game.problem() != null) {
            out.println("problem: the client's probe doesn't run against the client's jars: " + game.problem());
            return 1;
        }
        if (mine.problem() != null) {
            out.println("problem: the client's probe doesn't run against the stand-ins: " + mine.problem());
            return 1;
        }
        // The game's own log goes to the same place: the probe's lines are "question: answer", its are "[time] ..." and what was thrown.
        List<String> said = game.lines().stream().filter(l -> !l.matches("(\\[|\\t|java\\.|Caused by: ).*")).toList();
        int differ = 0;
        for (int i = 0; i < Math.max(said.size(), mine.lines().size()); i++) {
            String g = i < said.size() ? said.get(i) : "(nothing)", o = i < mine.lines().size() ? mine.lines().get(i) : "(nothing)";
            if (g.equals(o)) continue;
            if (differ++ < 20) out.println("problem: the client gives `" + g + "`, the stand-ins `" + o + "`");
        }
        if (differ > 20) out.println("problem: and " + (differ - 20) + " more differences from the client");
        if (differ == 0) out.println("ok: the client and the stand-ins give the same " + said.size() + " answers to its probe");
        return differ;
    }

    /** Compiles those files of the client's probe's against cp and runs it: what it printed. Its classes come before cp's. */
    private static Run clientProbe(Path dir, String cp, List<String> files, List<String> options) throws IOException {
        Path classes = dir.resolve("classes");
        Files.createDirectories(classes);
        List<String> args = new ArrayList<>(List.of("--release", "21", "-proc:none", "-nowarn", "-Xlint:none", "-cp", cp, "-d", classes.toString()));
        for (String name : files) {
            Path src = dir.resolve("src").resolve(name);
            Files.createDirectories(src.getParent());
            try (InputStream in = StandIns.class.getResourceAsStream("/" + name)) {
                if (in == null) return new Run(List.of(), "this tool's jar doesn't carry " + name + " (build it with build.sh)");
                Files.copy(in, src);
            }
            args.add(src.toString());
        }
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) return new Run(List.of(), "this Java has no compiler (a JDK is needed, not a JRE)");
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        // --release hides sun.misc.Unsafe behind a warning, not an error.
        if (javac.run(null, said, said, args.toArray(String[]::new)) != 0) {
            return new Run(List.of(), "it doesn't compile: " + said.toString(StandardCharsets.UTF_8).lines().filter(l -> l.contains("error:")).findFirst().orElse(firstLine(said.toString(StandardCharsets.UTF_8))));
        }
        List<String> command = new ArrayList<>(List.of(ProcessHandle.current().info().command().orElse("java"), "-Xmx1G"));
        command.addAll(options);
        command.addAll(List.of("-cp", classes + java.io.File.pathSeparator + cp, "horizonneo.probe.ClientProbe"));
        return ran(dir, command);
    }

    static final String SERVER_MOD = "probe/server/horizonneo/probe/InServer.java", SERVER_TOML = "probe/server/META-INF/neoforge.mods.toml";

    /** The probe mod's recipes (RecipeProbe), under data/horizonprobe/recipe/. */
    static final List<String> RECIPES = List.of("craft/bucket", "craft/less", "craft/one", "craft/shaped", "craft/twice", "grind/coal", "grind/coal_again", "grind/compound", "grind/condition_fails", "grind/condition_holds", "grind/no_count", "grind/no_input", "grind/none", "grind/refused", "grind/unknown_item", "grind/woods", "order/a", "order/bb", "order/ccc", "order/d", "order/ee", "order/fff", "order/g", "order/hh", "other/no_type", "other/unknown_type", "smelt/dirt", "smelt/empty", "smelt/none", "smelt/woods");

    /** The probe mod's data maps (DataMapProbe), under data/horizonprobe/data_maps/: each a type's file, right or wrong. */
    static final List<String> DATA_MAPS = List.of("item/after", "item/bad_id", "item/bad_value", "item/broken", "item/comment", "item/either", "item/empty_values", "item/extra_key", "item/lenient", "item/long_form", "item/named",
            "item/named_wrong", "item/no_values", "item/null_replace", "item/null_value", "item/numbers", "item/other_replace", "item/plain", "item/record", "item/remove_bad", "item/remove_map", "item/remove_text", "item/removed",
            "item/replace_null", "item/replace_text", "item/replaced", "item/root_condition", "item/shared", "item/tagged", "item/tags", "item/tags_after", "item/thrown", "item/trailing", "item/twice", "item/two_names",
            "item/unknown_id", "item/unknown_tag", "item/value_null", "item/values_list", "item/whole_list", "damage_type/hurts", "horizonprobe/kinds/counted", "horizonprobe/kinds/sub/deep", "horizonprobe/kinds/unregistered");

    /** The probe mod's data (its tags, its fuel, its recipes, its data maps), at their paths under probe/server/. */
    static final List<String> SERVER_DATA = Stream.of(Stream.of("data/horizonprobe/tags/item/probed.json", "data/horizonprobe/tags/item/woods.json", "data/horizonprobe/tags/block/blocks.json",
            "data/horizonprobe/tags/horizonprobe/kinds/odd.json", "data/neoforge/data_maps/item/furnace_fuels.json"), RECIPES.stream().map(r -> "data/horizonprobe/recipe/" + r + ".json"),
            DATA_MAPS.stream().map(m -> "data/horizonprobe/data_maps/" + m + ".json")).flatMap(s -> s).toList();

    /**
     * The probe as a mod (probe/server/), run in the server by `dump`'s path: its answers, from horizon-probe.txt where
     * the oracle's server runs, against the stand-ins'. How many differ (1 when it couldn't run).
     */
    private static int inServer(Path server, Path horizonSrc, String python, String cp, Path work, List<String> ours, PrintStream out) throws IOException {
        Path dir = work.resolve("in-server"), classes = dir.resolve("classes");
        Files.createDirectories(classes.resolve("META-INF"));
        List<String> sources = new ArrayList<>();
        for (String probe : new ArrayList<>(PROBES) {{ add(SERVER_MOD); }}) {
            Path src = dir.resolve("src").resolve(probe.substring(probe.lastIndexOf('/') + 1));
            Files.createDirectories(src.getParent());
            try (InputStream in = StandIns.class.getResourceAsStream("/" + probe)) {
                if (in == null) throw new IOException("this tool's jar doesn't carry " + probe);
                Files.copy(in, src);
            }
            sources.add(src.toString());
        }
        data(classes);
        try (InputStream in = StandIns.class.getResourceAsStream("/" + SERVER_TOML)) {
            if (in == null) throw new IOException("this tool's jar doesn't carry " + SERVER_TOML);
            Files.copy(in, classes.resolve("META-INF/neoforge.mods.toml"));
        }
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        List<String> args = new ArrayList<>(List.of("--release", "21", "-proc:none", "-nowarn", "-cp", cp, "-d", classes.toString()));
        args.addAll(sources);
        if (javac == null || javac.run(null, said, said, args.toArray(String[]::new)) != 0) {
            out.println("problem: the probe doesn't compile as a mod against the server's jars: " + firstLine(said.toString(StandardCharsets.UTF_8)));
            return 1;
        }
        for (String absent : ABSENT) Files.delete(classes.resolve(absent));
        Path jar = dir.resolve("horizonprobe.jar");
        try (java.io.OutputStream file = Files.newOutputStream(jar); java.util.jar.JarOutputStream j = new java.util.jar.JarOutputStream(file);
             Stream<Path> s = Files.walk(classes)) {
            for (Path p : s.filter(Files::isRegularFile).sorted().toList()) {
                j.putNextEntry(new java.util.jar.JarEntry(classes.relativize(p).toString().replace('\\', '/')));
                Files.copy(p, j);
                j.closeEntry();
            }
        }
        Path answers = horizonSrc.toAbsolutePath().normalize().resolve(Dump.HOME).resolve("runs").resolve("export").resolve("horizon-probe.txt");
        Files.deleteIfExists(answers);
        // The probe's config files, written new by NeoForge each run (their text is compared).
        Path configs = answers.getParent().resolve("config");
        if (Files.isDirectory(configs)) {
            try (Stream<Path> s = Files.list(configs)) {
                for (Path p : s.filter(p -> p.getFileName().toString().startsWith("horizonprobe-")).toList()) Files.delete(p);
            }
        }
        ByteArrayOutputStream dumpSaid = new ByteArrayOutputStream();
        ModJar mod = ModJar.open(jar);
        int exit;
        try (PrintStream quiet = new PrintStream(dumpSaid, true, StandardCharsets.UTF_8)) {
            exit = Dump.run(mod, NeoForgeFrontend.read(mod), new Dump.Options(server, horizonSrc, dir.resolve("facts.json"), python), quiet, quiet);
        } catch (ModsToml.Invalid e) {
            throw new IOException("the probe's neoforge.mods.toml doesn't read: " + e.getMessage());
        }
        if (exit != 0 || !Files.isRegularFile(answers)) {
            out.println("problem: the probe didn't run in the server (dump's exit " + exit + "):");
            dumpSaid.toString(StandardCharsets.UTF_8).lines().skip(Math.max(0, dumpSaid.toString(StandardCharsets.UTF_8).lines().count() - 15)).forEach(l -> out.println("  " + l));
            return 1;
        }
        // Kept where the server ran (Horizon's .local, git-ignored) until the next run: the game's answers, and the
        // stand-ins' beside them, to read (only the first differences are printed).
        List<String> game = Files.readAllLines(answers, StandardCharsets.UTF_8);
        Files.write(answers.resolveSibling("horizon-probe-standins.txt"), ours, StandardCharsets.UTF_8);
        int differ = 0;
        for (int i = 0; i < Math.max(game.size(), ours.size()); i++) {
            String g = i < game.size() ? game.get(i) : "(nothing)";
            String o = i < ours.size() ? ours.get(i) : "(nothing)";
            if (g.equals(o)) continue;
            if (differ++ < 20) out.println("problem: in a server, the game gives `" + g + "`, the stand-ins `" + o + "`");
        }
        if (differ > 20) out.println("problem: and " + (differ - 20) + " more differences in the server");
        if (differ == 0) out.println("ok: in a NeoForge server, the game and the stand-ins give the same " + game.size() + " answers to the probe");
        return differ;
    }

    /** The probe mod's data beside its classes: the server reads it, and the stand-ins are given its recipes (RecipeProbe). */
    static void data(Path classes) throws IOException {
        for (String data : SERVER_DATA) {
            try (InputStream in = StandIns.class.getResourceAsStream("/probe/server/" + data)) {
                if (in == null) throw new IOException("this tool's jar doesn't carry probe/server/" + data);
                Files.createDirectories(classes.resolve(data).getParent());
                Files.copy(in, classes.resolve(data));
            }
        }
        Path constants = classes.resolve("horizonneo/probe/constants.txt");
        Files.createDirectories(constants.getParent());
        Files.writeString(constants, constants());
    }

    /** What of the stand-ins' constants can be told in words, by the type of their field: the rest is what the other probes ask. */
    private static final java.util.Set<String> TOLD = java.util.Set.of("I", "J", "F", "D", "Z", "B", "S", "C", "Ljava/lang/String;", "Ljava/util/Optional;", "Lnet/minecraft/resources/ResourceKey;",
            "Lnet/minecraft/tags/TagKey;", "Lnet/minecraft/resources/ResourceLocation;", "Lnet/minecraft/core/Holder;", "Lnet/minecraft/core/Holder$Reference;", "Lnet/neoforged/neoforge/registries/DeferredHolder;",
            "Lnet/minecraft/world/level/block/Block;", "Lnet/minecraft/world/item/Item;", "Lnet/minecraft/world/level/material/Fluid;", "Lnet/minecraft/world/level/material/FlowingFluid;",
            "Lnet/minecraft/world/entity/EntityType;", "Lnet/minecraft/world/effect/MobEffect;", "Lnet/minecraft/world/entity/ai/attributes/Attribute;", "Lnet/minecraft/sounds/SoundEvent;",
            "Lnet/minecraft/world/level/block/SoundType;", "Lnet/minecraft/network/chat/Component;", "Lnet/minecraft/world/phys/shapes/VoxelShape;", "Lnet/minecraft/world/phys/Vec3;",
            "Lnet/minecraft/core/Vec3i;", "Lnet/minecraft/core/BlockPos;", "Lnet/minecraft/world/phys/AABB;", "Lnet/minecraft/world/entity/EntityDimensions;", "Lnet/minecraft/core/Direction;",
            "Lnet/minecraft/world/level/block/state/properties/BooleanProperty;", "Lnet/minecraft/world/level/block/state/properties/IntegerProperty;",
            "Lnet/minecraft/world/level/block/state/properties/EnumProperty;", "Lnet/minecraft/world/level/block/state/properties/DirectionProperty;");

    /** Every constant of the stand-ins that can be told in words, "class field" a line, for AllConstantsProbe: no class of the client's, which a server hasn't. */
    private static String constants() throws IOException {
        StringBuilder b = new StringBuilder();
        try (InputStream index = StandIns.class.getResourceAsStream("/model/index.txt")) {
            if (index == null) throw new IOException("this tool's jar carries no model (build it with build.sh)");
            for (String line : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                String name = line.strip();
                if (name.isEmpty() || !Library.standIn(name) || Library.bridge(name) || !name.startsWith("net/") || name.contains("/client/")) continue;
                try (InputStream in = StandIns.class.getResourceAsStream("/model/" + name)) {
                    ClassData c = ClassData.parse(in.readAllBytes());
                    if ((c.access & 1) == 0) continue;
                    for (ClassData.Field f : c.fields) {
                        if ((f.access() & 0x1019) == 0x19 && TOLD.contains(f.descriptor())) b.append(name, 0, name.length() - 6).append(' ').append(f.name()).append('\n');
                    }
                }
            }
        }
        return b.toString().replace('/', '.');
    }

    /** The model's classes, out of this tool's jar, as a folder a JVM runs them from. */
    private static void writeModel(Path dir) throws IOException {
        try (InputStream index = StandIns.class.getResourceAsStream("/model/index.txt")) {
            if (index == null) throw new IOException("this tool's jar carries no model (build it with build.sh)");
            for (String line : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                String name = line.strip();
                if (name.isEmpty() || !(Library.standIn(name) || Library.bridge(name))) continue;
                try (InputStream in = StandIns.class.getResourceAsStream("/model/" + name)) {
                    if (in == null) throw new IOException("the model's " + name + " is missing from this tool's jar");
                    Path to = dir.resolve(name);
                    Files.createDirectories(to.getParent());
                    Files.copy(in, to);
                }
            }
        }
    }

    /** Compiles the stand-ins' natives of the probe's (NATIVES) over the model's classes: null, or why it couldn't. */
    private static String natives(Path src, Path modelDir) throws IOException {
        Files.createDirectories(src);
        List<String> args = new ArrayList<>(List.of("--release", "21", "-proc:none", "-nowarn", "-cp", modelDir.toString(), "-d", modelDir.toString()));
        for (String name : NATIVES) {
            Path file = src.resolve(name.substring(name.lastIndexOf('/') + 1));
            try (InputStream in = StandIns.class.getResourceAsStream("/" + name)) {
                if (in == null) return "this tool's jar doesn't carry " + name + " (build it with build.sh)";
                Files.copy(in, file);
            }
            args.add(file.toString());
        }
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) return "this Java has no compiler (a JDK is needed, not a JRE)";
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        return javac.run(null, said, said, args.toArray(String[]::new)) == 0 ? null : "they don't compile: " + firstLine(said.toString(StandardCharsets.UTF_8));
    }

    /** Compiles the probe against cp into dir, runs it with cp, and returns what it printed. */
    static Run probe(Path dir, String cp) throws IOException {
        return probe(dir, cp, List.of());
    }

    /** As probe(dir, cp), the probe given these arguments ("server": what needs the game started too). */
    static Run probe(Path dir, String cp, List<String> probeArgs) throws IOException {
        Path classes = dir.resolve("classes");
        Files.createDirectories(classes);
        List<String> sources = new ArrayList<>();
        for (String probe : PROBES) {
            Path src = dir.resolve("src").resolve(probe.substring(probe.lastIndexOf('/') + 1));
            Files.createDirectories(src.getParent());
            try (InputStream in = StandIns.class.getResourceAsStream("/" + probe)) {
                if (in == null) return new Run(List.of(), "this tool's jar doesn't carry " + probe + " (build it with build.sh)");
                Files.copy(in, src);
            }
            sources.add(src.toString());
        }
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        if (javac == null) return new Run(List.of(), "this Java has no compiler (a JDK is needed, not a JRE)");
        ByteArrayOutputStream said = new ByteArrayOutputStream();
        List<String> args = new ArrayList<>(List.of("--release", "21", "-proc:none", "-nowarn", "-cp", cp, "-d", classes.toString()));
        args.addAll(sources);
        if (javac.run(null, said, said, args.toArray(String[]::new)) != 0) {
            return new Run(List.of(), "it doesn't compile: " + firstLine(said.toString(StandardCharsets.UTF_8)));
        }
        for (String absent : ABSENT) Files.delete(classes.resolve(absent));
        if (probeArgs.contains("server")) data(classes);
        String jvm = ProcessHandle.current().info().command().orElse("java");
        // HotSpot drops the message of a JVM exception it throws often at one place, once compiled: kept here, and in the server (Dump).
        List<String> command = new ArrayList<>(List.of(jvm, "-XX:-OmitStackTraceInFastThrow", "-cp", classes + java.io.File.pathSeparator + cp, "horizonneo.probe.GameProbe"));
        command.addAll(probeArgs);
        return ran(dir, command);
    }

    /** Runs a probe in its folder: what it printed, or why it couldn't. */
    private static Run ran(Path dir, List<String> command) throws IOException {
        Path printed = dir.resolve("out.txt"), errors = dir.resolve("err.txt");
        Process p = new ProcessBuilder(command)
                // In its own folder: the game's logger writes logs/ where it runs, which is deleted with it.
                .directory(dir.toFile()).redirectOutput(printed.toFile()).redirectError(errors.toFile()).start();
        try {
            if (!p.waitFor(300, TimeUnit.SECONDS)) {
                p.destroyForcibly();
                return new Run(List.of(), "it didn't end in 300 s");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            p.destroyForcibly();
            return new Run(List.of(), "interrupted");
        }
        if (p.exitValue() != 0) return new Run(List.of(), "it ended with " + p.exitValue() + ": " + firstLine(Files.readString(errors, StandardCharsets.ISO_8859_1)));
        return new Run(Files.readAllLines(printed, StandardCharsets.UTF_8), null);
    }

    private static String firstLine(String text) {
        String t = text.strip();
        int nl = t.indexOf('\n');
        return nl < 0 ? t : t.substring(0, nl);
    }

    private static void delete(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        List<Path> all = new ArrayList<>();
        try (Stream<Path> s = Files.walk(dir)) {
            s.sorted(Comparator.reverseOrder()).forEach(all::add);
        }
        for (Path p : all) Files.delete(p);
    }
}
