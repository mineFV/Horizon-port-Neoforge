package horizonneo;

import horizonneo.Analysis.Registration;
import horizonneo.Analysis.Registry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * The mod's declarative content (its data and assets) as a Horizon content mod, a `.hmod`.
 *
 * Both steps are Horizon's own, run unchanged (`HorizonTools`): `horizon-port-pack check` carries
 * the jar's `assets/` and `data/` over into a folder content mod, upgrading what the game's version
 * changed, and `cargo horizon-mod build` packs that folder with the checks the game makes when it
 * reads content. Nothing of the mod's code is read for it but names.
 *
 * One thing in a carry is a guess, and Horizon says so: without NeoForge running, it declares a
 * block for each blockstate file, copying the vanilla block whose properties look closest (a block
 * with none copies stone), and an item for each item model, copying the stick. The mod's own
 * hardness, sounds, shapes and stack sizes are in its code. So a carry that declares anything is
 * packed only when the user asked for approximate answers too; otherwise its folder is written
 * under `todo/`, with every declaration listed, for a person to check and pack.
 *
 * With the mod's facts (`dump`, Horizon's NeoForge oracle), the carry is Horizon's pipeline instead
 * (`import`, `inventory`, `carry`), which reads them: each block gets the vanilla template of its class
 * and states, with the mod's own hardness, resistance, light, tool need, map colour and sounds, and
 * each item its stack size and components. Nothing is a guess then, so it is packed; what a template
 * doesn't reproduce, and what has no template, is listed (`Oracle`).
 */
final class Content {
    private Content() {}

    /**
     * Something the content mod declares. kind: `block`, `item`... id: `namespace:name`.
     * template: the vanilla thing it copies. registered: the mod's code registers that id; null when the
     * analysis didn't find it and couldn't read every register, so whether the code registers it isn't known.
     */
    record Declared(String kind, String id, String template, Boolean registered) {}

    /**
     * What became of the content. state: "packed" (file is the `.hmod`, folder its source),
     * "todo" (folder only, not packed), "none" (nothing to carry), "failed" (a tool refused),
     * "no-tools" (Horizon's tools aren't built). file, folder: paths in the bundle, null when
     * not written. summary, ports, skipped: Horizon's own words on the jar. undeclared: blocks
     * and items the mod registers that the carry didn't declare. leftOut: files the carry kept
     * out, each with why, as paths in the bundle. why: what state it is and why, in words.
     */
    record Result(String state, String file, String folder, int files, String summary, List<String> ports, List<String> skipped,
                  List<Declared> declared, List<String> undeclared, Map<String, String> leftOut, String why, Oracle oracle) {
        Result {
            ports = List.copyOf(ports);
            skipped = List.copyOf(skipped);
            declared = List.copyOf(declared);
            undeclared = List.copyOf(undeclared);
        }

        /** A carry without the mod's facts. */
        Result(String state, String file, String folder, int files, String summary, List<String> ports, List<String> skipped,
               List<Declared> declared, List<String> undeclared, Map<String, String> leftOut, String why) {
            this(state, file, folder, files, summary, ports, skipped, declared, undeclared, leftOut, why, null);
        }

        boolean packed() {
            return state.equals("packed");
        }
    }

    /**
     * What a carry made from the mod's facts says beyond its declarations. unknown: the blocks and items it
     * left out, each with why (no vanilla template with that class and those states, or its block left out).
     * differences: for a declared one, what its template doesn't reproduce.
     */
    record Oracle(Map<String, String> unknown, Map<String, List<String>> differences) {
        Oracle {
            unknown = Map.copyOf(unknown);
            differences = Map.copyOf(differences);
        }
    }

    static final String FOLDER = "content", TODO_FOLDER = "todo/content", LEFT_OUT = "todo/content-left-out";

    private static final int SECONDS = 15 * 60;

    /**
     * Carries the jar's content over and writes it into the bundle. work: an empty temporary
     * folder. approximate: pack a carry that declares blocks or items too. facts: the mod's facts, in the
     * NeoForge oracle's format (`dump`), or null.
     */
    static Result carry(ModJar jar, Analysis analysis, HorizonTools tools, Path work, Path bundle, boolean approximate, Path facts) throws IOException {
        if (analysis.census().assets() + analysis.census().data() == 0) {
            return none("none", null, "the jar holds no `assets/` and no `data/`: there is nothing to carry");
        }
        if (tools == null) {
            return none("no-tools", null, "Horizon's tools for it aren't built: " + HorizonTools.HOW + " (or name their folder with --horizon-tools)");
        }
        Path out = work.resolve("carried");
        HorizonTools.Run check = tools.portPack(List.of("check", jar.path().toAbsolutePath().toString(), out.toString()), SECONDS);
        if (check.exit() != 0) return none("failed", null, "horizon-port-pack refused the jar: " + last(check.err().isBlank() ? check.out() : check.err()));

        String summary = null;
        List<String> ports = new ArrayList<>(), skipped = new ArrayList<>();
        Map<String, Object> report = Map.of();
        try {
            if (Files.isRegularFile(out.resolve("check.json"))) {
                Map<String, Object> said = Json.object(Json.parse(Files.readString(out.resolve("check.json"), StandardCharsets.UTF_8)));
                summary = Json.text(said, "summary");
                for (Object p : Json.array(said.get("ports"))) if (p instanceof String s) ports.add(s);
                for (Object s : Json.array(said.get("skipped"))) if (s instanceof String t) skipped.add(t);
            }
            if (Files.isRegularFile(out.resolve("carry-report.json"))) {
                report = Json.object(Json.parse(Files.readString(out.resolve("carry-report.json"), StandardCharsets.UTF_8)));
            }
        } catch (Json.Invalid e) {
            return none("failed", summary, "what horizon-port-pack wrote about the jar can't be read (" + e.getMessage() + ")");
        }

        Path carried = out.resolve("carry");
        boolean several = false;
        Oracle oracle = null;
        Map<String, String> leftOut;
        if (facts == null) {
            leftOut = leftOut(out.resolve("outside"), report, bundle);
        } else {
            // The pipeline carries one mod's: a jar that holds several is given it once for each, with that one's files alone, and what comes of them is put together.
            List<ModJar> each = Join.apart(jar, Files.createDirectory(work.resolve("apart")));
            Map<String, ClassData> classes = JarRust.classes(jar);
            Map<String, String> unknown = new TreeMap<>();
            Map<String, List<String>> differences = new TreeMap<>();
            leftOut = new TreeMap<>();
            for (int i = 0; i < each.size(); i++) {
                Path from = pipeline(each.get(i), tools, facts, work.resolve("pipeline" + i));
                try {
                    report = Json.object(Json.parse(Files.readString(from.resolve("carry-report.json"), StandardCharsets.UTF_8)));
                } catch (Json.Invalid e) {
                    return none("failed", summary, "what horizon-port-pack wrote about the carry can't be read (" + e.getMessage() + ")");
                }
                Oracle of = oracle(report, from.getFileName().toString());
                Path its = from.resolve("carry");
                if (Files.isDirectory(its)) of = declareLeftOut(facts, its, from.resolve("outside"), report, of, classes);
                unknown.putAll(of.unknown());
                differences.putAll(of.differences());
                leftOut.putAll(leftOut(from.resolve("outside"), report, bundle));
                // Each is a content mod, checked as one: the tools' own rules are for one mod's declarations, and what holds several is Horizon's to check as it is built.
                if (each.size() > 1 && Files.isDirectory(its)) {
                    Built built = build(tools, its);
                    if (built.refused() != null) {
                        return new Result("failed", null, null, 0, summary, ports, skipped, List.of(), List.of(), leftOut, each.get(i).name() + ": " + built.refused(), null);
                    }
                    Files.copy(built.file(), bundle.resolve(built.file().getFileName().toString()), StandardCopyOption.REPLACE_EXISTING);
                    delete(its.resolve("target"));
                }
                if (i == 0) carried = its;
                else if (Files.isDirectory(its)) join(its, carried);
                several = each.size() > 1;
            }
            oracle = new Oracle(unknown, differences);
        }
        Path manifest = carried.resolve("horizon-mod.toml");
        List<Path> files = Files.isDirectory(carried) ? files(carried) : List.of();
        int count = (int) files.stream().filter(f -> !f.equals(manifest)).count();
        if (count == 0) {
            return new Result("none", null, null, 0, summary, ports, skipped, List.of(), List.of(), leftOut,
                    summary != null && !Files.isDirectory(carried) ? "horizon-port-pack carried nothing over: " + summary
                            : "horizon-port-pack found nothing of it that a content mod holds");
        }

        List<Declared> declared = facts == null ? declared(carried, analysis) : declared(carried, factIds(facts));
        List<String> undeclared = facts == null ? undeclared(declared, analysis) : List.of();
        String guessed = declared.isEmpty() ? null : guessed(declared);
        if (guessed != null && !approximate && facts == null) {
            copy(carried, bundle.resolve(TODO_FOLDER));
            return new Result("todo", null, TODO_FOLDER, count, summary, ports, skipped, declared, undeclared, leftOut,
                    "not packed: it declares " + guessed + ", each copying a vanilla one that is Horizon's guess. `--allow-approximate` packs it as it is");
        }

        String name;
        if (several) {
            name = from(carried) + ".hmod";
        } else {
            Built built = build(tools, carried);
            if (built.refused() != null) {
                delete(carried.resolve("target"));
                copy(carried, bundle.resolve(TODO_FOLDER));
                return new Result("failed", null, TODO_FOLDER, count, summary, ports, skipped, declared, undeclared, leftOut, built.refused(), oracle);
            }
            name = built.file().getFileName().toString();
            Files.copy(built.file(), bundle.resolve(name), StandardCopyOption.REPLACE_EXISTING);
            delete(carried.resolve("target"));
        }
        copy(carried, bundle.resolve(FOLDER));
        return new Result("packed", name, FOLDER, count, summary, ports, skipped, declared, undeclared, leftOut,
                "packed and checked by `cargo horizon-mod`" + (guessed == null ? "; it declares no block or item, so nothing in it is a guess"
                        : facts != null ? "; it declares " + guessed + ", each from the mod's facts in NeoForge"
                        : "; it declares " + guessed + ", each copying a vanilla one that is Horizon's guess, as `--allow-approximate` asked"), oracle);
    }

    /** What `cargo horizon-mod` made of a content mod's folder: its file, checked, or why it refused. */
    private record Built(Path file, String refused) {}

    private static Built build(HorizonTools tools, Path carried) throws IOException {
        HorizonTools.Run build = tools.horizonMod(List.of("build"), carried, SECONDS);
        Path packed = null;
        Path target = carried.resolve("target").resolve("horizon-mod");
        if (build.exit() == 0 && Files.isDirectory(target)) {
            try (Stream<Path> s = Files.list(target)) {
                List<Path> made = s.filter(f -> f.getFileName().toString().endsWith(".hmod")).toList();
                if (made.size() == 1) packed = made.get(0);
            }
        }
        if (packed == null) return new Built(null, "cargo horizon-mod build refused it: " + last(build.err().isBlank() ? build.out() : build.err()));
        HorizonTools.Run checked = tools.horizonMod(List.of("check", packed.toString()), carried, SECONDS);
        return checked.exit() == 0 ? new Built(packed, null) : new Built(packed, "cargo horizon-mod check refused the file: " + last(checked.err().isBlank() ? checked.out() : checked.err()));
    }

    /** The id a content mod's manifest gives it. */
    private static String from(Path carried) throws IOException {
        try {
            return Toml.text(Toml.parse(Files.readString(carried.resolve("horizon-mod.toml"), StandardCharsets.UTF_8)).root(), "id");
        } catch (Toml.Problem e) {
            throw new IOException("horizon-mod.toml, as horizon-port-pack wrote it, " + e.getMessage());
        }
    }

    /** What was carried of another of the jar's mods, put in with the first's: its files, and its id among the package's namespaces. */
    private static void join(Path from, Path to) throws IOException {
        Path manifest = to.resolve("horizon-mod.toml");
        if (!Files.isRegularFile(manifest)) {
            copy(from, to);
            return;
        }
        for (Path file : files(from)) {
            Path name = from.relativize(file), there = to.resolve(name.toString());
            if (name.toString().equals("horizon-mod.toml")) continue;
            Files.createDirectories(there.getParent());
            if (!Files.exists(there)) Files.copy(file, there);
        }
        try {
            String text = Files.readString(manifest, StandardCharsets.UTF_8);
            Map<String, Object> own = Toml.parse(text).root(), other = Toml.parse(Files.readString(from.resolve("horizon-mod.toml"), StandardCharsets.UTF_8)).root();
            java.util.Set<String> all = new java.util.TreeSet<>(Toml.texts(own.get("namespaces")));
            all.add(Toml.text(other, "id"));
            all.addAll(Toml.texts(other.get("namespaces")));
            all.remove(Toml.text(own, "id"));
            String line = "namespaces = " + all.stream().map(n -> "\"" + n + "\"").collect(java.util.stream.Collectors.joining(", ", "[", "]"));
            boolean said = own.get("namespaces") != null;
            StringBuilder b = new StringBuilder();
            for (String l : text.split("\n", -1)) {
                if (said && l.startsWith("namespaces = ")) l = line;
                b.append(b.length() == 0 ? "" : "\n").append(l);
                // Beside its other lines, before any table of its.
                if (!said && l.startsWith("id = ")) b.append('\n').append(line);
            }
            Files.writeString(manifest, b.toString(), StandardCharsets.UTF_8);
        } catch (Toml.Problem e) {
            throw new IOException("horizon-mod.toml, as horizon-port-pack wrote it, " + e.getMessage());
        }
    }

    // ---- with the mod's facts: Horizon's pipeline ----

    /**
     * The jar through `horizon-port-pack`'s pipeline, as a one-mod instance with the facts in its work
     * folder: `import`, `inventory --offline`, `carry`. Returns the mod's folder in it (`carry/`,
     * `carry-report.json`, `outside/`).
     */
    private static Path pipeline(ModJar jar, HorizonTools tools, Path facts, Path dir) throws IOException {
        Path instance = dir.resolve("instance").toAbsolutePath(), w = dir.resolve("work").toAbsolutePath();
        Files.createDirectories(instance.resolve("mods"));
        Files.copy(jar.path(), instance.resolve("mods").resolve(jar.path().getFileName()));
        step(tools, List.of("import", instance.toString(), w.toString()), "import");
        step(tools, List.of("inventory", w.toString(), "--offline"), "inventory");
        Files.createDirectories(w.resolve("oracle"));
        Files.copy(facts, w.resolve("oracle/facts.json"));
        // The jar by the key the inventory gave it: carry takes only the mods it classed as content otherwise.
        List<String> keys = new ArrayList<>();
        try {
            for (Object r : Json.array(Json.parse(Files.readString(w.resolve("inventory.json"), StandardCharsets.UTF_8)))) {
                String key = Json.text(Json.object(r), "key");
                if (key != null) keys.add(key);
            }
        } catch (Json.Invalid e) {
            throw new IOException("horizon-port-pack's inventory.json can't be read: " + e.getMessage());
        }
        if (keys.size() != 1) throw new IOException("horizon-port-pack's inventory holds " + keys.size() + " mods for one jar");
        step(tools, List.of("carry", w.toString(), keys.get(0)), "carry");
        Path mods = w.resolve("mods");
        List<Path> carried;
        try (Stream<Path> s = Files.isDirectory(mods) ? Files.list(mods) : Stream.empty()) {
            carried = s.filter(Files::isDirectory).toList();
        }
        if (carried.size() != 1) throw new IOException("horizon-port-pack's carry made " + carried.size() + " mod folders out of one jar, in " + mods);
        return carried.get(0);
    }

    private static void step(HorizonTools tools, List<String> args, String what) throws IOException {
        HorizonTools.Run run = tools.portPack(args, SECONDS);
        if (run.exit() != 0) throw new IOException("horizon-port-pack " + what + " failed: " + last(run.err().isBlank() ? run.out() : run.err()));
    }

    /**
     * Declares the blocks the carry left out for want of a template (`Declarations`), puts back the recipes it
     * kept out only because their result wasn't declared, and returns what is still left out and what each
     * declaration doesn't reproduce.
     */
    private static Oracle declareLeftOut(Path facts, Path carried, Path outside, Map<String, Object> report, Oracle oracle, Map<String, ClassData> classes) throws IOException {
        Map<String, Object> f;
        try {
            f = Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8)));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " isn't JSON: " + e.getMessage());
        }
        List<String> blocks = new ArrayList<>();
        for (String what : oracle.unknown().keySet()) if (what.startsWith("block ")) blocks.add(what.substring("block ".length()));
        Declarations.Made made = Declarations.declare(f, carried, blocks, classes);

        Map<String, String> unknown = new TreeMap<>(oracle.unknown());
        for (String id : made.declared()) {
            unknown.remove("block " + id);
            unknown.remove("item " + id);
        }
        for (String id : made.items()) unknown.remove("item " + id);
        made.left().forEach((id, why) -> unknown.put("block " + id, unknown.get("block " + id) + "; " + why));
        Map<String, List<String>> differences = new TreeMap<>(oracle.differences());
        made.notes().forEach((id, what) -> differences.merge(id, what, (a, b) -> {
            List<String> both = new ArrayList<>(a);
            both.addAll(b);
            return both;
        }));

        // What the carry said of the shapes it left as its template's is mended.
        for (String id : Declarations.reshape(f, carried, made.declared())) {
            differences.computeIfPresent(id, (k, all) -> {
                List<String> left = all.stream().filter(what -> !what.startsWith("shapes differ from ")).toList();
                return left.isEmpty() ? null : left;
            });
        }

        // A recipe kept out only because its result wasn't declared goes back once it is.
        for (Object o : Json.array(report.get("recipes_unregistered"))) {
            String path = String.valueOf(o);
            Path file = outside.resolve(path);
            if (!Files.isRegularFile(file)) continue;
            String result;
            try {
                Map<String, Object> recipe = Json.object(Json.parse(Files.readString(file, StandardCharsets.UTF_8)));
                Object r = recipe.get("result");
                result = r instanceof String text ? text : Json.text(Json.object(r), "id");
            } catch (Json.Invalid e) {
                continue;
            }
            if (result != null && (made.declared().contains(result) || made.items().contains(result))) {
                Path to = carried.resolve(path);
                Files.createDirectories(to.getParent());
                Files.move(file, to);
            }
        }
        return new Oracle(unknown, differences);
    }

    /** The ids the facts hold, as `block namespace:name` and `item namespace:name`: what NeoForge has registered. */
    static List<String> factIds(Path facts) throws IOException {
        Map<String, Object> f;
        try {
            f = Json.object(Json.parse(Files.readString(facts, StandardCharsets.UTF_8)));
        } catch (Json.Invalid e) {
            throw new IOException(facts + " isn't JSON: " + e.getMessage());
        }
        List<String> out = new ArrayList<>();
        for (String id : Json.object(f.get("blocks")).keySet()) out.add("block " + id);
        for (String id : Json.object(f.get("items")).keySet()) out.add("item " + id);
        return out;
    }

    /**
     * What the carry report says of the blocks and items: those left out, and what each template doesn't
     * reproduce. The report names them without their namespace, the carried mod's.
     */
    static Oracle oracle(Map<String, Object> report, String namespace) {
        Map<String, String> unknown = new TreeMap<>();
        for (String kind : List.of("block", "item")) {
            Map<String, Object> left = Json.object(report.get(kind + "s_unknown"));
            for (Map.Entry<String, Object> e : left.entrySet()) unknown.put(kind + " " + namespace + ":" + e.getKey(), String.valueOf(e.getValue()));
        }
        Map<String, List<String>> differences = new TreeMap<>();
        for (Map.Entry<String, Object> e : Json.object(report.get("differences")).entrySet()) {
            List<String> what = new ArrayList<>();
            for (Object o : Json.array(e.getValue())) what.add(String.valueOf(o));
            differences.put(namespace + ":" + e.getKey(), what);
        }
        return new Oracle(unknown, differences);
    }

    private static Result none(String state, String summary, String why) {
        return new Result(state, null, null, 0, summary, List.of(), List.of(), List.of(), List.of(), Map.of(), why);
    }

    // ---- what a carry declares ----

    /** The blocks, items and the like under `data/<namespace>/horizon/<kind>/`, in path order. */
    static List<Declared> declared(Path carried, Analysis analysis) throws IOException {
        List<String> registered = registered(analysis);
        boolean allRead = allRead(analysis);
        return declared(carried, key -> registered.contains(key) ? Boolean.TRUE : allRead ? Boolean.FALSE : null);
    }

    /** The declarations of a carry made from facts: registered is what NeoForge registered, so never unknown. */
    static List<Declared> declared(Path carried, List<String> registered) throws IOException {
        return declared(carried, key -> registered.contains(key));
    }

    /** registered: for `block namespace:name`, whether the mod registers it (null: not known). */
    private static List<Declared> declared(Path carried, java.util.function.Function<String, Boolean> registered) throws IOException {
        List<Declared> out = new ArrayList<>();
        Path data = carried.resolve("data");
        if (!Files.isDirectory(data)) return out;
        for (Path f : files(data)) {
            Path rel = data.relativize(f);
            if (rel.getNameCount() < 4 || !rel.getName(1).toString().equals("horizon") || !f.getFileName().toString().endsWith(".json")) continue;
            String kind = rel.getName(2).toString();
            String path = rel.subpath(3, rel.getNameCount()).toString().replace('\\', '/');
            String id = rel.getName(0) + ":" + path.substring(0, path.length() - ".json".length());
            String template = null;
            try {
                template = Json.text(Json.object(Json.parse(Files.readString(f, StandardCharsets.UTF_8))), "template");
            } catch (Json.Invalid e) {
                // Left without a template: the list still names it.
            }
            out.add(new Declared(kind, id, template, registered.apply(kind + " " + id)));
        }
        return out;
    }

    /**
     * Whether the analysis read every register that could hold a block or an item: none behind a wrapper of the
     * mod's own, none it couldn't tell, none whose registry kind or namespace it couldn't read.
     */
    private static boolean allRead(Analysis analysis) {
        if (!analysis.unreadRegisters().isEmpty()) return false;
        for (Registry r : analysis.registries()) {
            if ((r.kind() == null || r.namespace() == null) && !r.entries().isEmpty()) return false;
        }
        return true;
    }

    /** Every block and item the mod's code registers, as `block namespace:name`. */
    private static List<String> registered(Analysis analysis) {
        List<String> out = new ArrayList<>();
        for (Registry r : analysis.registries()) {
            String kind = "BLOCK".equals(r.kind()) ? "block" : "ITEM".equals(r.kind()) ? "item" : null;
            if (kind == null || r.namespace() == null) continue;
            for (Registration e : r.entries()) if (e.name() != null) out.add(kind + " " + r.namespace() + ":" + e.name());
        }
        return out;
    }

    /** The blocks and items the mod registers that the carry doesn't declare. A block's own item goes with its block. */
    static List<String> undeclared(List<Declared> declared, Analysis analysis) {
        List<String> have = declared.stream().map(d -> d.kind() + " " + d.id()).toList();
        List<String> out = new ArrayList<>();
        for (String r : registered(analysis)) {
            if (have.contains(r)) continue;
            if (r.startsWith("item ") && have.contains("block " + r.substring("item ".length()))) continue;
            out.add(r);
        }
        return out;
    }

    /** "2 blocks and 1 item". */
    private static String guessed(List<Declared> declared) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Declared d : declared) counts.merge(d.kind(), 1, Integer::sum);
        List<String> parts = new ArrayList<>();
        counts.forEach((kind, n) -> parts.add(n + " " + kind.replace('_', ' ') + (n == 1 ? "" : "s")));
        return parts.size() <= 1 ? String.join("", parts) : String.join(", ", parts.subList(0, parts.size() - 1)) + " and " + parts.get(parts.size() - 1);
    }

    // ---- what a carry keeps out ----

    /** Moves the files the carry kept out into the bundle's todo folder, and says why each was. */
    private static Map<String, String> leftOut(Path outside, Map<String, Object> report, Path bundle) throws IOException {
        Map<String, String> out = new TreeMap<>();
        if (!Files.isDirectory(outside)) return out;
        Map<String, String> reasons = new LinkedHashMap<>();
        for (Object f : Json.array(report.get("recipes_unregistered"))) {
            reasons.put(String.valueOf(f), "a recipe whose result is an item of the mod's that the content mod doesn't declare: the game refuses a recipe for an item it doesn't know");
        }
        for (Object f : Json.array(report.get("recipes_off"))) reasons.put(String.valueOf(f), "a recipe whose NeoForge conditions don't pass");
        Json.object(report.get("unreadable")).forEach((f, why) -> reasons.put(f, "a file the game can't read: " + why));
        for (Object f : Json.array(report.get("outside"))) {
            reasons.put(String.valueOf(f), "outside what a content mod may hold: another mod's namespace, or vanilla data that isn't a tag");
        }
        for (Path f : files(outside)) {
            String name = outside.relativize(f).toString().replace('\\', '/');
            Path to = bundle.resolve(LEFT_OUT).resolve(name);
            Files.createDirectories(to.getParent());
            Files.copy(f, to, StandardCopyOption.REPLACE_EXISTING);
            out.put(LEFT_OUT + "/" + name, reasons.getOrDefault(name, "kept out by horizon-port-pack"));
        }
        return out;
    }

    // ---- in words ----

    /** The lines of PORTING.md's section on the content. */
    static List<String> words(Result r) {
        List<String> out = new ArrayList<>();
        switch (r.state()) {
            case "none" -> out.add("No content mod was made: " + r.why() + ".");
            case "no-tools" -> out.add("**No content mod was made**: " + r.why() + ". The jar's data and assets are still to carry over.");
            case "failed" -> out.add("**No `.hmod` was made**: " + r.why() + "." + (r.folder() == null ? "" : " The folder it was to be packed from is `" + r.folder() + "/`."));
            case "todo" -> {
                out.add("The mod's data and assets were carried over by Horizon's `horizon-port-pack` into the folder content mod `" + r.folder() + "/` ("
                        + r.files() + (r.files() == 1 ? " file" : " files") + "), **" + r.why() + "**.");
                out.add("");
                out.add("TODO: check each declaration below against the mod (its hardness, sounds, shape and stack size are in its code), then pack the folder: "
                        + "`cargo horizon-mod build` in it.");
            }
            default -> out.add("The mod's data and assets are in **`" + r.file() + "`**, a content mod (" + r.files() + (r.files() == 1 ? " file" : " files")
                    + "; its folder is `" + r.folder() + "/`): carried over by Horizon's `horizon-port-pack`, " + r.why()
                    + ". It is the content alone: the package `pack` makes has it with the mod's code.");
        }
        if (r.summary() != null && (r.packed() || r.state().equals("todo"))) {
            out.add("");
            out.add("What `horizon-port-pack` says of the jar: " + r.summary() + (r.ports().isEmpty() ? "" : " It carries: " + String.join("; ", r.ports()) + "."));
        }
        if (!r.declared().isEmpty()) {
            out.add("");
            out.add("| Declared | Copies | Registered by the mod's code |");
            out.add("|---|---|---|");
            for (Declared d : r.declared()) {
                out.add("| " + d.kind() + " `" + d.id() + "` | " + (d.template() == null ? "not read" : "`" + d.template() + "`") + " | "
                        + (d.registered() == null ? "not read: some of the mod's registers weren't read (`report/report.md` names them)"
                            : d.registered() ? "yes" : "**no**: the carry declares it from an asset, the code doesn't register it") + " |");
            }
        }
        if (!r.undeclared().isEmpty() && (r.packed() || r.state().equals("todo"))) {
            out.add("");
            out.add("Registered by the mod's code, but not declared in the content mod (the jar has no blockstate or item model for them): "
                    + String.join(", ", r.undeclared().stream().map(u -> u.substring(0, u.indexOf(' ')) + " `" + u.substring(u.indexOf(' ') + 1) + "`").toList()) + ".");
        }
        if (r.oracle() != null && !r.oracle().unknown().isEmpty()) {
            out.add("");
            out.add("TODO: " + r.oracle().unknown().size() + " blocks and items the mod registers aren't declared. horizon-port-pack declares only "
                    + "a block a vanilla template takes as it is; these need a declaration with state properties of its own (Horizon's "
                    + "docs/mods.md), which this tool doesn't write yet:");
            out.add("");
            r.oracle().unknown().forEach((what, why) -> out.add("- " + what.substring(0, what.indexOf(' ')) + " `" + what.substring(what.indexOf(' ') + 1) + "`: " + why + "."));
        }
        if (r.oracle() != null && !r.oracle().differences().isEmpty()) {
            out.add("");
            out.add("What a declaration's template doesn't reproduce of the mod's (horizon-port-pack's words, then this tool's), for " + r.oracle().differences().size() + " of them:");
            out.add("");
            r.oracle().differences().forEach((id, what) -> out.add("- `" + id + "`: " + String.join("; ", what) + "."));
        }
        if (!r.leftOut().isEmpty()) {
            out.add("");
            out.add("Kept out of the content mod by the carry:");
            out.add("");
            r.leftOut().forEach((file, why) -> out.add("- `" + file + "`: " + why + "."));
        }
        return out;
    }

    // ---- files ----

    private static List<Path> files(Path dir) throws IOException {
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(Files::isRegularFile).sorted().toList();
        }
    }

    private static void copy(Path from, Path to) throws IOException {
        for (Path f : files(from)) {
            Path target = to.resolve(from.relativize(f).toString());
            Files.createDirectories(target.getParent());
            Files.copy(f, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void delete(Path dir) {
        Port.delete(dir);
    }

    /** The last line a program printed, for a message. */
    private static String last(String text) {
        String[] lines = text.strip().split("\n");
        String line = lines[lines.length - 1].strip();
        return line.isEmpty() ? "it said nothing" : line.replaceFirst("^error: ", "");
    }
}
