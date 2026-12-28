package horizonneo;

import horizonneo.Analysis.AccessFile;
import horizonneo.Analysis.ApiArea;
import horizonneo.Analysis.ConfigUse;
import horizonneo.Analysis.EntryPoint;
import horizonneo.Analysis.GameClass;
import horizonneo.Analysis.Injector;
import horizonneo.Analysis.Listener;
import horizonneo.Analysis.MixinClass;
import horizonneo.Analysis.Registration;
import horizonneo.Analysis.Registry;
import horizonneo.BusFacts.Bus;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What an analysed mod's parts become in Horizon, written as report.md (to read) and report.json (the same, for programs).
 *
 * Each part gets one of these statuses:
 *
 * - translated: its Java, which `port` translates to Rust and the package runs in Horizon;
 * - content: data and assets, a content mod (.hmod);
 * - left-out: nothing here carries it over;
 * - info: nothing to convert.
 *
 * A status is never a guess: after `port` it is read in the translation and in the content it made, and what isn't known is said.
 */
final class Report {
    /** One part of the mod and what becomes of it. horizon and note may be null. */
    record Feature(String category, String source, String detail, String horizon, String status, String note) {}

    private static final String TRANSLATED = "translated", CONTENT = "content", LEFT_OUT = "left-out", INFO = "info";

    private static final String[][] STATUSES = {
        {TRANSLATED, "Its Java, which `port` translates to Rust and the package runs in Horizon."},
        {CONTENT, "Data and assets: a content mod (.hmod)."},
        {LEFT_OUT, "Nothing here carries it over."},
        {INFO, "Nothing to convert."},
    };

    private static final String LATER_CONTENT = "Carried over by Horizon's horizon-port-pack when the mod is converted (`port`).";

    /** The game's packages a mod's class may extend into, and what such a class is; anything else is plain code. */
    private static final String[][] FAMILIES = {
        {"net/minecraft/world/level/block/entity/", "a block entity"},
        {"net/minecraft/world/level/block/", "a block"},
        {"net/minecraft/world/item/", "an item"},
        {"net/minecraft/world/entity/", "an entity"},
        {"net/minecraft/client/gui/", "a screen or a widget"},
        {"net/minecraft/world/inventory/", "a menu"},
        {"net/minecraft/client/renderer/", "rendering code"},
        {"net/minecraft/client/model/", "rendering code"},
        {"net/minecraft/client/particle/", "rendering code"},
        {"net/minecraft/world/level/levelgen/", "world generation in code"},
    };

    private final ModJar jar;
    private final NeoForgeFrontend frontend;
    private final Analysis a;
    /** What `port` made of the mod, null when it was only analysed. */
    private final Port.Outcome converted;
    /** Every event the stand-ins' code or the mod's own makes, and so sends, with the classes each extends. */
    private final Set<String> sent;
    /** By class, once translated: how many methods it has, how many are translated, and how many instructions of these refuse when they run. */
    private final Map<String, int[]> shares = new HashMap<>();

    /** converted: what `port` made of the mod, null when it was only analysed. */
    Report(ModJar jar, NeoForgeFrontend frontend, Analysis analysis, Port.Outcome converted) throws IOException {
        this.jar = jar;
        this.frontend = frontend;
        this.a = analysis;
        this.converted = converted;
        Map<String, ClassData> classes = new HashMap<>(Library.classes());
        classes.putAll(JarRust.classes(jar));
        this.sent = made(classes);
        if (converted != null && converted.java() != null) {
            JarRust.Result java = converted.java();
            java.translated().keySet().forEach(m -> {
                int[] n = shares.computeIfAbsent(m.owner(), k -> new int[3]);
                n[0]++;
                n[1]++;
                n[2] += java.at().getOrDefault(m, Map.of()).size();
            });
            java.why().keySet().forEach(m -> shares.computeIfAbsent(m.owner(), k -> new int[3])[0]++);
        }
    }

    /** The classes some code of these makes an object of, with the classes they extend. */
    private static Set<String> made(Map<String, ClassData> classes) {
        Set<String> out = new HashSet<>();
        for (ClassData c : classes.values()) {
            for (ClassData.Method m : c.methods) {
                for (ClassData.Op op : m.code()) {
                    if (op.kind() != ClassData.Kind.NEW) continue;
                    ClassData up = classes.get(op.owner());
                    for (String name = op.owner(); name != null && out.add(name); up = classes.get(name)) name = up == null ? null : up.superName;
                }
            }
        }
        return out;
    }

    /** Writes dir/report.md and dir/report.json. */
    void write(Path dir) throws IOException {
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("report.md"), markdown(), StandardCharsets.UTF_8);
        Files.writeString(dir.resolve("report.json"), Json.write(json()), StandardCharsets.UTF_8);
    }

    /** One line for the terminal. */
    String summary() {
        ModInfo info = frontend.info();
        Map<String, Integer> counts = counts(features());
        List<String> parts = new ArrayList<>();
        for (String[] s : STATUSES) if (counts.get(s[0]) > 0) parts.add(counts.get(s[0]) + " " + s[0]);
        return info.name() + " " + info.version() + ": " + a.census().classes() + " classes, " + a.entryPoints().size() + " @Mod classes, "
                + a.listeners().size() + " event listeners, " + a.registries().stream().mapToInt(r -> r.entries().size()).sum() + " registrations, "
                + a.mixins().size() + " Mixin classes" + (parts.isEmpty() ? "" : " (" + String.join(", ", parts) + ")");
    }

    // ---- what each part becomes ----

    List<Feature> features() {
        List<Feature> out = new ArrayList<>();
        for (EntryPoint e : a.entryPoints()) {
            out.add(code("entrypoint", dotted(e.className()), "@Mod(\"" + e.modId() + "\"), " + sideWords(e.side()), e.className(),
                    e.unknownParameters().isEmpty() ? null : "Its constructor takes " + String.join(", ", e.unknownParameters()) + ", which NeoForge doesn't hand a @Mod class."));
        }
        for (Listener l : a.listeners()) out.add(feature(l));
        Set<String> registeredClasses = new HashSet<>();
        for (Registry r : a.registries()) {
            for (Registration e : r.entries()) {
                if (e.objectClass() != null) registeredClasses.add(e.objectClass());
                out.add(feature(r, e));
            }
        }
        for (ConfigUse c : a.configs()) {
            out.add(new Feature("config", or(c.spec(), "?"), "a " + or(c.type(), "?") + " config, registered in " + c.registeredIn(), null, TRANSLATED, "Its files are in Horizon's config folder."));
        }
        for (MixinClass m : a.mixins()) {
            String targets = m.targets().isEmpty() ? "?" : String.join(", ", m.targets().stream().map(ClassData::simple).toList());
            // A Mixin class no config lists is never applied: there is nothing of it to convert.
            String status = m.config() == null ? INFO : LEFT_OUT;
            String note = m.config() == null ? "No Mixin config lists this class, so Mixin doesn't apply it."
                    : "It changes a class of the game's own code, which Horizon doesn't have: what it does has to be done there by hand.";
            if (m.injectors().isEmpty()) out.add(new Feature("mixin", dotted(m.className()), "a Mixin into " + targets + " with no injector", null, status, note));
            for (Injector i : m.injectors()) out.add(new Feature("mixin", dotted(m.className()) + "." + i.handler(), injectorWords(i, targets), null, status, note));
        }
        for (AccessFile f : a.accessTransformers()) {
            out.add(new Feature("access", f.file(), f.lines().size() + (f.lines().size() == 1 ? " access transformer entry" : " access transformer entries")
                    + (f.declared() ? "" : " (the metadata doesn't list this file)"),
                    null, INFO, "Nothing to convert on its own: the stand-ins for the game's classes declare what mods call as mods see it."));
        }
        for (GameClass g : a.gameClasses()) {
            if (registeredClasses.contains(g.className())) continue;
            String family = family(g.gameSuper());
            out.add(code("class", dotted(g.className()), "extends " + ClassData.simple(g.gameSuper()) + (family == null ? "" : ": " + family), g.className(), null));
        }
        for (ApiArea area : a.apiAreas()) {
            boolean buildTime = area.area().equals("data generators") || area.area().equals("game tests");
            out.add(new Feature("api", String.join(", ", area.usedBy().stream().map(ClassData::simple).toList()), "uses " + area.area(), null,
                    buildTime ? INFO : TRANSLATED, buildTime ? "It runs when the mod is built or tested, not in the game." : "As far as the stand-ins for NeoForge's classes go."));
        }
        if (a.census().assets() + a.census().data() > 0) {
            Content.Result content = converted == null ? null : converted.content();
            out.add(new Feature("content", "the jar's resources", count(a.census().assets(), "asset file") + ", " + count(a.census().data(), "data file"),
                    content != null && content.packed() ? "`" + content.file() + "`" : "a content mod (.hmod)", content == null || content.packed() ? CONTENT : LEFT_OUT,
                    content == null ? LATER_CONTENT : sentence(List.of(content.packed() ? "in `" + content.file() + "`, " + content.why() : content.why()))));
        }
        return out;
    }

    /** A part that is a class of the mod's: its code, and once translated, how much of it is. */
    private Feature code(String category, String source, String detail, String className, String note) {
        String share = share(className);
        boolean none = share == null ? converted != null : shares.get(className)[1] == 0 && shares.get(className)[0] > 0;
        List<String> notes = new ArrayList<>();
        if (note != null) notes.add(note);
        if (share != null) notes.add(share);
        else if (converted != null) notes.add("the mod's Java isn't translated here");
        return new Feature(category, source, detail, null, none ? LEFT_OUT : TRANSLATED, sentence(notes));
    }

    /** How much of a class's code is translated, in words; null when nothing of the mod's was. */
    private String share(String className) {
        if (converted == null || converted.java() == null) return null;
        int[] n = shares.computeIfAbsent(className, k -> new int[3]);
        if (n[0] == 0) return "it has no method of its own";
        String refusing = n[2] == 0 ? "" : ", " + count(n[2], "instruction") + " of which " + (n[2] == 1 ? "refuses" : "refuse") + " when run";
        return n[1] == n[0] ? (n[0] == 1 ? "its one method is" : "its " + n[0] + " methods are") + " translated" + refusing
                : n[1] + " of its " + n[0] + " methods " + (n[1] == 1 ? "is" : "are") + " translated" + refusing;
    }

    /** Whether something here sends that event: the stand-ins, as Horizon tells what happens, or the mod itself. */
    private boolean sent(Listener l) {
        return l.event() != null && sent.contains(l.event());
    }

    /** The events the mod listens to that nothing here sends, by their short names: their listeners never run in Horizon. */
    List<String> unsent() {
        return a.listeners().stream().filter(l -> l.registered() && l.event() != null && !sent(l)).map(l -> ClassData.simple(l.event())).distinct().sorted().toList();
    }

    private Feature feature(Listener l) {
        String event = l.event() == null ? "an event that couldn't be read" : ClassData.simple(l.event());
        String detail = event + ", " + (l.bus() == Bus.UNKNOWN ? "bus not known" : Analyzer.word(l.bus()) + " bus") + ", " + sideWords(l.side());
        List<String> notes = new ArrayList<>(l.notes());
        if (!l.registered() && l.registeredBy().startsWith("@EventBusSubscriber")) {
            // Sure: NeoForge takes such a class's static methods and nothing else.
            notes.add(0, "not registered, so NeoForge doesn't call it");
            return new Feature("listener", handler(l), detail, null, INFO, sentence(notes));
        }
        // Not sure: a registration this didn't read may still exist.
        if (!l.registered()) notes.add(0, "no registration that covers it was found: if nothing registers it, NeoForge never calls it");
        if (l.event() != null && !sent(l)) {
            notes.add("nothing here sends that event yet: it never runs in Horizon");
            return new Feature("listener", handler(l), detail, null, LEFT_OUT, sentence(notes));
        }
        return code("listener", handler(l), detail, l.handlerClass(), notes.isEmpty() ? null : sentence(notes));
    }

    private Feature feature(Registry r, Registration e) {
        String kind = or(r.kind(), "?");
        String source = e.holderField() != null ? e.holderField() : ClassData.simple(r.declaredIn()) + "." + r.field();
        String detail = kind + " " + id(r, e) + (e.objectClass() == null ? "" : " (" + ClassData.simple(e.objectClass()) + ")");
        if (!kind.equals("BLOCK") && !kind.equals("ITEM")) return code("registry", source, detail, r.declaredIn(), null);
        // A block or an item: the content mod declares it, and what its own class does is that class's Java.
        String behaviour = null;
        if (e.objectClass() != null && !e.objectClass().startsWith("net/minecraft/")) {
            for (GameClass g : a.gameClasses()) if (g.className().equals(e.objectClass()) && !g.methods().isEmpty()) behaviour = "its class has behaviour of its own (" + String.join(", ", g.methods()) + ")";
            if (share(e.objectClass()) != null) behaviour = (behaviour == null ? "" : behaviour + ": ") + share(e.objectClass());
        }
        Content.Result content = converted == null ? null : converted.content();
        List<String> notes = new ArrayList<>();
        String status = CONTENT, where = "a content mod (.hmod)";
        if (content == null) {
            notes.add("declared by the content mod `port` makes");
        } else if (!content.packed() && !content.state().equals("todo")) {
            status = LEFT_OUT;
            where = null;
            notes.add("not carried over: " + content.why());
        } else {
            Content.Declared declared = null;
            String wanted = r.namespace() + ":" + e.name(), own = kind.equals("BLOCK") ? "block" : "item";
            for (Content.Declared d : content.declared()) {
                // A block's own item goes with its block.
                if (d.id().equals(wanted) && (d.kind().equals(own) || d.kind().equals("block"))) declared = d;
            }
            if (declared == null) {
                status = LEFT_OUT;
                where = null;
                notes.add("the content mod doesn't declare it: the jar has no blockstate or item model that Horizon's carry takes it from");
            } else {
                where = content.packed() ? "`" + content.file() + "`" : null;
                if (!content.packed()) status = LEFT_OUT;
                notes.add("declared in " + (content.packed() ? where : "`" + content.folder() + "/`, which isn't packed") + ", on `" + declared.template() + "`"
                        + (content.oracle() != null ? ", with the mod's own numbers" : ": Horizon's guess, to check against the mod's code"));
            }
        }
        if (behaviour != null) notes.add(behaviour);
        return new Feature("registry", source, detail, where, status, sentence(notes));
    }

    static Map<String, Integer> counts(List<Feature> features) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String[] s : STATUSES) counts.put(s[0], 0);
        for (Feature f : features) counts.merge(f.status(), 1, Integer::sum);
        return counts;
    }

    private static String family(String gameClass) {
        for (String[] f : FAMILIES) if (gameClass.startsWith(f[0])) return f[1];
        return null;
    }

    // ---- report.md ----

    String markdown() {
        ModInfo info = frontend.info();
        ModsToml toml = frontend.toml();
        List<Feature> features = features();
        Map<String, Integer> counts = counts(features);
        StringBuilder b = new StringBuilder();
        b.append("# ").append(info.name()).append(' ').append(info.version()).append(": what it does, and what converts to Horizon\n\n");
        b.append('`').append(jar.name()).append("`, a NeoForge mod (`").append(info.id()).append("`). Declared licence: ")
                .append(toml.declaredLicense() == null ? "none" : "`" + toml.declaredLicense() + "`").append(".\n\n");
        b.append("Read from the jar's class files and resources: names, annotations and the order of the calls in each method. Nothing was decompiled, and nothing of the mod was ")
                .append(converted == null ? "" : "compiled or ").append("run.\n\n");
        b.append("| Status | Parts | Meaning |\n|---|---:|---|\n");
        for (String[] s : STATUSES) b.append("| ").append(s[0]).append(" | ").append(counts.get(s[0])).append(" | ").append(s[1]).append(" |\n");

        if (converted != null) conversion(b);

        b.append("\n## Entry points\n\n");
        if (a.entryPoints().isEmpty()) {
            b.append("No class has `@Mod`: the jar's metadata names a mod, but nothing starts it.\n");
        } else {
            b.append("| Class | Mod | Side | Its constructor takes |\n|---|---|---|---|\n");
            for (EntryPoint e : a.entryPoints()) {
                row(b, code(dotted(e.className())), code(e.modId()), e.side(), e.parameters().isEmpty() ? "nothing" : String.join(", ", e.parameters()));
            }
        }

        b.append("\n## Event listeners\n\n");
        if (a.listeners().isEmpty()) {
            b.append("None.\n");
        } else {
            b.append("| Event | Bus | Side | Handler | Registered by | Status |\n|---|---|---|---|---|---|\n");
            for (Listener l : a.listeners()) {
                row(b, l.event() == null ? "not read" : code(ClassData.simple(l.event())), l.bus() == Bus.UNKNOWN ? "not known" : Analyzer.word(l.bus()), l.side(),
                        code(handler(l)), l.registered() ? l.registeredBy() : "not registered (" + l.registeredBy() + ")", feature(l).status());
            }
            List<String> remarks = new ArrayList<>();
            for (Listener l : a.listeners()) {
                List<String> said = new ArrayList<>(l.notes());
                if (!l.priority().equals("NORMAL")) said.add("priority " + l.priority());
                if (l.receiveCanceled()) said.add("it also receives cancelled events");
                if (!said.isEmpty()) remarks.add("- " + code(handler(l)) + ": " + sentence(said));
            }
            if (!remarks.isEmpty()) b.append('\n').append(String.join("\n", remarks)).append('\n');
            long unknown = a.listeners().stream().filter(l -> l.bus() == Bus.UNKNOWN).count();
            if (unknown > 0 && !a.neoforgeJars()) {
                b.append("\nThe bus of ").append(unknown).append(unknown == 1 ? " listener isn't" : " listeners isn't")
                        .append(" known. Which bus an event is posted on is written in NeoForge's own jars, not in the mod's: ")
                        .append("give them with `--neoforge-jar` to have it read. It is never guessed from an event's name.\n");
            }
            b.append("\nHow each bus and side was told:\n\n");
            for (Listener l : a.listeners()) {
                b.append("- ").append(code(handler(l))).append(": ")
                        .append(l.bus() == Bus.UNKNOWN ? "bus not known" : Analyzer.word(l.bus()) + " bus (" + l.busFrom() + ")")
                        .append("; ").append(l.sideFrom() == null ? "either side (nothing restricts it)" : l.side() + " side (" + l.sideFrom() + ")").append(".\n");
            }
        }

        b.append("\n## Registries\n\n");
        if (a.registries().isEmpty()) {
            b.append("No `DeferredRegister`.\n");
        } else {
            b.append("| Registry | Id | Class | Registered with | Kept in | Status |\n|---|---|---|---|---|---|\n");
            for (Registry r : a.registries()) {
                for (Registration e : r.entries()) {
                    row(b, or(r.kind(), "not read"), code(id(r, e)), e.objectClass() == null ? "not read" : code(ClassData.simple(e.objectClass())),
                            code(e.how()), e.holderField() == null ? "" : code(e.holderField()), feature(r, e).status());
                }
                if (r.entries().isEmpty()) row(b, or(r.kind(), "not read"), "nothing read", "", "", code(ClassData.simple(r.declaredIn()) + "." + r.field()), "");
            }
            for (Registry r : a.registries()) {
                if (!r.onModBus()) {
                    b.append("\n`").append(ClassData.simple(r.declaredIn())).append('.').append(r.field())
                            .append("` isn't seen being put on the mod bus (`register(bus)`): NeoForge registers nothing from it unless that happens somewhere this didn't read.\n");
                }
            }
        }

        b.append("\n## Configs\n\n");
        if (a.configs().isEmpty()) {
            b.append("None registered.\n");
        } else {
            b.append("| Type | Spec | Registered in |\n|---|---|---|\n");
            for (ConfigUse c : a.configs()) row(b, or(c.type(), "not read"), c.spec() == null ? "not read" : code(c.spec()), c.registeredIn());
        }

        b.append("\n## Mixins\n\n");
        if (a.mixins().isEmpty()) {
            b.append("None.\n");
        } else {
            b.append("| Mixin class | Into | Injector | Listed in |\n|---|---|---|---|\n");
            for (MixinClass m : a.mixins()) {
                String targets = m.targets().isEmpty() ? "not read" : String.join(", ", m.targets().stream().map(t -> code(ClassData.simple(t))).toList());
                String listed = m.config() == null ? "no config" : code(m.config()) + " (" + m.environment() + ")";
                if (m.injectors().isEmpty()) row(b, code(ClassData.simple(m.className())), targets, "none", listed);
                for (Injector i : m.injectors()) row(b, code(ClassData.simple(m.className())), targets, injectorWords(i, null), listed);
            }
        }

        b.append("\n## Access transformers\n\n");
        if (a.accessTransformers().isEmpty()) {
            b.append("None.\n");
        } else {
            for (AccessFile f : a.accessTransformers()) {
                b.append('`').append(f.file()).append("`, ").append(f.lines().size()).append(f.lines().size() == 1 ? " entry" : " entries")
                        .append(f.declared() ? "" : " (in the jar, but the metadata doesn't list it)").append(":\n\n");
                for (int i = 0; i < f.lines().size() && i < 40; i++) b.append("- `").append(f.lines().get(i)).append("`\n");
                if (f.lines().size() > 40) b.append("- ... and ").append(f.lines().size() - 40).append(" more\n");
            }
        }

        b.append("\n## The rest of its code\n\n");
        if (a.gameClasses().isEmpty() && a.apiAreas().isEmpty()) b.append("No class extends a class of the game, and no other part of NeoForge's API is used.\n");
        if (!a.gameClasses().isEmpty()) {
            b.append("Classes that extend the game's:\n\n| Class | Extends | Methods of its own |\n|---|---|---|\n");
            for (GameClass g : a.gameClasses()) {
                row(b, code(ClassData.simple(g.className())), code(ClassData.simple(g.gameSuper())), g.methods().isEmpty() ? "none" : String.join(", ", g.methods()));
            }
        }
        if (!a.apiAreas().isEmpty()) {
            b.append("\nOther parts of NeoForge's API:\n\n");
            for (ApiArea area : a.apiAreas()) {
                b.append("- ").append(area.area()).append(", in ").append(String.join(", ", area.usedBy().stream().map(u -> code(ClassData.simple(u))).toList())).append('\n');
            }
        }

        b.append("\n## Content\n\n").append(a.census().classes()).append(a.census().classes() == 1 ? " class, " : " classes, ")
                .append(count(a.census().assets(), "asset file")).append(", ").append(count(a.census().data(), "data file")).append(".\n");

        if (!toml.dependencies().isEmpty()) {
            b.append("\n## Dependencies\n\n| Mod | Type | Versions | Side |\n|---|---|---|---|\n");
            for (ModsToml.Dependency d : toml.dependencies()) row(b, code(d.modId()), d.type(), code(d.versionRange()), d.side().toLowerCase(java.util.Locale.ROOT));
        }

        b.append("\n## Every part and its status\n\n| Part | What | In Horizon | Status | Note |\n|---|---|---|---|---|\n");
        for (Feature f : features) row(b, code(f.source()), f.detail(), or(f.horizon(), ""), f.status(), or(f.note(), ""));

        List<String> warnings = new ArrayList<>(info.warnings());
        warnings.addAll(a.warnings());
        if (!warnings.isEmpty()) {
            b.append("\n## Warnings\n\n");
            for (String w : warnings) b.append("- ").append(w).append(".\n");
        }
        return b.toString();
    }

    /** What `port` made: the content, and how much of the mod's Java became Rust. */
    private void conversion(StringBuilder b) {
        b.append("\n## What the conversion made\n\n");
        JarRust.Result java = converted.java();
        if (java == null) {
            b.append("- Java: not translated, which takes what `dump` reads of the mod in NeoForge (`port --facts`).\n");
        } else {
            int places = java.at().values().stream().mapToInt(Map::size).sum();
            b.append("- Java: ").append(java.translated().size()).append(" of ").append(java.methods()).append(java.methods() == 1 ? " method" : " methods").append(" translated to Rust");
            if (places > 0) b.append("; ").append(count(places, "instruction")).append(" of theirs ").append(places == 1 ? "refuses" : "refuse").append(" when run");
            b.append(" (`translation.md` lists each).\n");
        }
        if (converted.machines() != null) {
            b.append("- Block entities: ").append(count(converted.machines().ticked().size(), "type")).append(" ticked by the mod's own Java (`machines.md`).\n");
        }
        Content.Result c = converted.content();
        b.append("- Content: ").append(c.packed() ? "`" + c.file() + "`, " + c.why() : c.why()).append(".\n");
        long listeners = a.listeners().stream().filter(Listener::registered).count(), silent = a.listeners().stream().filter(l -> l.registered() && l.event() != null && !sent(l)).count();
        if (silent > 0) {
            b.append("- Event listeners: ").append(silent).append(" of ").append(listeners).append(silent == 1 ? " listens" : " listen").append(" to an event nothing here sends yet: ")
                    .append(String.join(", ", unsent())).append(".\n");
        }
    }

    // ---- report.json ----

    Map<String, Object> json() {
        ModInfo info = frontend.info();
        ModsToml toml = frontend.toml();
        List<Feature> features = features();
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("tool", "horizon-port-neoforge");
        root.put("schema", 1);
        root.put("jar", jar.name());
        root.put("mod", map("id", info.id(), "name", info.name(), "version", info.version(), "description", info.description(),
                "loader", "neoforge", "license", toml.declaredLicense(), "authors", toml.mods().get(0).authors()));
        root.put("counts", counts(features));
        if (converted != null) {
            JarRust.Result java = converted.java();
            Machines.Made machines = converted.machines();
            root.put("conversion", map("java", java == null ? null : map("methods", java.methods(), "translated", java.translated().size(), "refusingInstructions",
                    java.at().values().stream().mapToInt(Map::size).sum()), "blockEntityTypesTicked", machines == null ? null : List.copyOf(machines.ticked().keySet()), "eventsNotSent", unsent()));
            Content.Result c = converted.content();
            List<Object> declared = new ArrayList<>();
            for (Content.Declared d : c.declared()) declared.add(map("kind", d.kind(), "id", d.id(), "template", d.template(), "registered", d.registered()));
            root.put("content", map("state", c.state(), "file", c.file(), "folder", c.folder(), "files", c.files(), "summary", c.summary(), "ports", c.ports(),
                    "skipped", c.skipped(), "declared", declared, "undeclared", c.undeclared(), "leftOut", c.leftOut(), "why", c.why()));
        }
        root.put("census", map("classes", a.census().classes(), "assets", a.census().assets(), "data", a.census().data()));

        List<Object> entryPoints = new ArrayList<>();
        for (EntryPoint e : a.entryPoints()) {
            entryPoints.add(map("class", dotted(e.className()), "modId", e.modId(), "side", e.side(), "parameters", e.parameters(),
                    "unknownParameters", e.unknownParameters()));
        }
        root.put("entryPoints", entryPoints);

        List<Object> listeners = new ArrayList<>();
        for (Listener l : a.listeners()) {
            listeners.add(map("event", l.event() == null ? null : dotted(l.event()), "handlerClass", dotted(l.handlerClass()),
                    "handlerMethod", l.handlerMethod(), "lambda", l.lambda(), "registeredBy", l.registeredBy(), "registered", l.registered(),
                    "bus", Analyzer.word(l.bus()), "busFrom", l.busFrom(), "side", l.side(), "sideFrom", l.sideFrom(),
                    "priority", l.priority(), "receiveCanceled", l.receiveCanceled(), "sent", l.event() == null ? null : sent(l), "status", feature(l).status(), "notes", l.notes()));
        }
        root.put("listeners", listeners);

        List<Object> registries = new ArrayList<>();
        for (Registry r : a.registries()) {
            List<Object> entries = new ArrayList<>();
            for (Registration e : r.entries()) {
                Feature f = feature(r, e);
                entries.add(map("id", id(r, e), "how", e.how(), "class", e.objectClass() == null ? null : dotted(e.objectClass()), "classFrom", e.classFrom(),
                        "holder", e.holderField(), "status", f.status(), "note", f.note()));
            }
            registries.add(map("registry", r.kind(), "namespace", r.namespace(), "declaredIn", dotted(r.declaredIn()), "field", r.field(),
                    "onModBus", r.onModBus(), "entries", entries));
        }
        root.put("registries", registries);

        List<Object> configs = new ArrayList<>();
        for (ConfigUse c : a.configs()) configs.add(map("type", c.type(), "spec", c.spec(), "registeredIn", c.registeredIn()));
        root.put("configs", configs);

        List<Object> mixins = new ArrayList<>();
        for (MixinClass m : a.mixins()) {
            List<Object> injectors = new ArrayList<>();
            for (Injector i : m.injectors()) {
                injectors.add(map("annotation", i.annotation(), "handler", i.handler(), "methods", i.methods(), "at", i.at(),
                        "atTarget", i.atTarget(), "cancellable", i.cancellable()));
            }
            mixins.add(map("class", dotted(m.className()), "config", m.config(), "environment", m.environment(),
                    "targets", m.targets().stream().map(Report::dotted).toList(), "injectors", injectors));
        }
        root.put("mixins", mixins);

        List<Object> transformers = new ArrayList<>();
        for (AccessFile f : a.accessTransformers()) transformers.add(map("file", f.file(), "declared", f.declared(), "entries", f.lines()));
        root.put("accessTransformers", transformers);

        List<Object> gameClasses = new ArrayList<>();
        for (GameClass g : a.gameClasses()) gameClasses.add(map("class", dotted(g.className()), "extends", dotted(g.gameSuper()), "methods", g.methods()));
        root.put("gameClasses", gameClasses);

        List<Object> areas = new ArrayList<>();
        for (ApiArea area : a.apiAreas()) areas.add(map("area", area.area(), "usedBy", area.usedBy().stream().map(Report::dotted).toList()));
        root.put("apiAreas", areas);

        List<Object> dependencies = new ArrayList<>();
        for (ModsToml.Dependency d : toml.dependencies()) {
            dependencies.add(map("of", d.of(), "modId", d.modId(), "type", d.type(), "versionRange", d.versionRange(), "side", d.side()));
        }
        root.put("dependencies", dependencies);

        List<Object> rows = new ArrayList<>();
        for (Feature f : features) {
            rows.add(map("category", f.category(), "source", f.source(), "detail", f.detail(), "horizon", f.horizon(), "status", f.status(), "note", f.note()));
        }
        root.put("features", rows);
        root.put("neoforgeJars", a.neoforgeJars());
        List<String> warnings = new ArrayList<>(info.warnings());
        warnings.addAll(a.warnings());
        root.put("warnings", warnings);
        return root;
    }

    // ---- words ----

    /** A listener's handler as `Class.method`; a lambda written at the call is named by where it is. */
    static String handler(Listener l) {
        String owner = ClassData.simple(l.handlerClass());
        if (l.handlerMethod() == null) return owner + " (handler not read)";
        return l.lambda() ? owner + " (a lambda)" : owner + "." + l.handlerMethod();
    }

    private static String id(Registry r, Registration e) {
        return or(r.namespace(), "?") + ":" + or(e.name(), "?");
    }

    private static String injectorWords(Injector i, String targets) {
        StringBuilder b = new StringBuilder("@").append(i.annotation());
        if (i.at() != null) b.append('(').append(i.at()).append(')');
        if (!i.methods().isEmpty()) b.append(" on ").append(targets == null ? "" : targets + ".").append(String.join(", ", i.methods()));
        if (i.atTarget() != null) b.append(" at ").append(i.atTarget());
        if (i.cancellable()) b.append(", cancellable");
        return b.toString();
    }

    private static String sideWords(String side) {
        return switch (side) {
            case "client" -> "client only";
            case "server" -> "dedicated server only";
            case "both" -> "both sides";
            default -> "either side";
        };
    }

    /** Notes as one sentence each, null when there are none. */
    private static String sentence(List<String> notes) {
        if (notes.isEmpty()) return null;
        StringBuilder b = new StringBuilder();
        for (String n : notes) {
            if (b.length() > 0) b.append(' ');
            b.append(Character.toUpperCase(n.charAt(0))).append(n, 1, n.length());
            if (!n.endsWith(".")) b.append('.');
        }
        return b.toString();
    }

    /** "1 asset file", "2 asset files". */
    private static String count(int n, String one) {
        return n + " " + one + (n == 1 ? "" : "s");
    }

    /** `com/example/Mod$Inner` as `com.example.Mod$Inner`: a class's name as Java tools write it. */
    static String dotted(String internalName) {
        return internalName.replace('/', '.');
    }

    private static String or(String value, String fallback) {
        return value != null ? value : fallback;
    }

    private static String code(String text) {
        return "`" + text + "`";
    }

    private static void row(StringBuilder b, String... cells) {
        b.append('|');
        for (String cell : cells) b.append(' ').append(cell.replace("|", "\\|").replaceAll("\\s+", " ")).append(" |");
        b.append('\n');
    }

    private static Map<String, Object> map(Object... pairs) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) m.put((String) pairs[i], pairs[i + 1]);
        return m;
    }
}
