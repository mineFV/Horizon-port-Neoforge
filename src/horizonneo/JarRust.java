package horizonneo;

import horizonneo.MethodRust.Need;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The translator over a whole jar: every method of the mod's own classes is checked (`MethodRust.check`), then
 * what each needs is weighed against what is translated, until nothing changes: a call of a method that isn't
 * translated, a virtual call one of whose targets isn't, a class whose initializer isn't. The world is closed
 * (`JavaWorld`): a virtual call and a type test are decided over the classes the translated code instantiates.
 * The rest is written into one Rust module with the runtime of the uniform object model, the dispatchers, type
 * tests, class initializers and lambda classes it uses.
 *
 * The bytecode is read from the jar; nothing is decompiled.
 */
final class JarRust {
    private JarRust() {}

    /** A method of the jar, by class, name and descriptor. */
    record Id(String owner, String name, String descriptor) implements Comparable<Id> {
        /** As `owner.name` and the descriptor joined compare, without joining them: the maps below ask it millions of times. */
        @Override
        public int compareTo(Id o) {
            int owners = owner.compareTo(o.owner), names = owners == 0 ? name.compareTo(o.name) : 0;
            // String.compareTo gives the first letters' difference, which decides, or, where one begins the other, their lengths'.
            if (owners != 0 && owners != owner.length() - o.owner.length()) return owners;
            if (names != 0 && names != name.length() - o.name.length()) return names;
            if (owners == 0 && names == 0) return descriptor.compareTo(o.descriptor);
            int length = owner.length() + 1 + name.length() + descriptor.length(), others = o.owner.length() + 1 + o.name.length() + o.descriptor.length();
            for (int i = 0; i < Math.min(length, others); i++) {
                int difference = at(i) - o.at(i);
                if (difference != 0) return difference;
            }
            return length - others;
        }

        private char at(int i) {
            int n = owner.length();
            if (i < n) return owner.charAt(i);
            if (i == n) return '.';
            i -= n + 1;
            return i < name.length() ? name.charAt(i) : descriptor.charAt(i - name.length());
        }

        String display() {
            return owner.replace('/', '.') + "." + name + descriptor;
        }
    }

    /**
     * What came out. methods: how many methods have a body. translated: the Rust name of each one translated.
     * why: why each other one isn't. rust: the module's text. functions: every method written (the model's too), by
     * its function's name in rust. refusing: the methods of lambdas made whose method isn't translated (they refuse
     * when run), with why. With JavaWorld.refuseWhenRun: whole, the mod's methods written all the same though they
     * can't be translated (they refuse when called), with why; at, the instructions of the mod's translated methods
     * that refuse when they run, by pc, with why; calls, the virtual calls that refuse on some classes (no method
     * translated there: the call, the class, why), each with the mod's methods that make it, none when only the model's
     * or the stand-ins' code does.
     */
    record Result(int methods, Map<Id, String> translated, Map<Id, String> why, String rust, Map<Id, String> functions, Map<Id, String> refusing,
            Map<Id, String> whole, Map<Id, Map<Integer, String>> at, Map<String, Set<Id>> calls, List<OpenLibraries.Translated> libraries) {
        Result(int methods, Map<Id, String> translated, Map<Id, String> why, String rust, Map<Id, String> functions, Map<Id, String> refusing) {
            this(methods, translated, why, rust, functions, refusing, Map.of(), Map.of(), Map.of(), List.of());
        }

        Result(int methods, Map<Id, String> translated, Map<Id, String> why, String rust, Map<Id, String> functions, Map<Id, String> refusing,
                Map<Id, String> whole, Map<Id, Map<Integer, String>> at, Map<String, Set<Id>> calls) {
            this(methods, translated, why, rust, functions, refusing, whole, at, calls, List.of());
        }

        /** How many methods each reason keeps out, the most first. */
        Map<String, Integer> reasons() {
            Map<String, Integer> counts = new HashMap<>();
            for (String w : why.values()) counts.merge(kind(w), 1, Integer::sum);
            Map<String, Integer> out = new LinkedHashMap<>();
            counts.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue() != 0 ? b.getValue() - a.getValue() : a.getKey().compareTo(b.getKey()))
                    .forEach(e -> out.put(e.getKey(), e.getValue()));
            return out;
        }
    }

    /** A reason without what is particular to the method: what comes before its first colon. */
    static String kind(String why) {
        if (why.contains(", which isn't translated")) return "it needs a method of the mod that isn't translated";
        int colon = why.indexOf(": ");
        String k = colon < 0 ? why : why.substring(0, colon);
        int bracket = k.indexOf(" (");
        return bracket < 0 ? k : k.substring(0, bracket);
    }

    static Result translate(ModJar jar) throws IOException {
        return translate(jar, Map.of());
    }

    /** outside: classes the mod runs with, known for their supertypes alone (`JavaWorld.outside`). */
    static Result translate(ModJar jar, Map<String, ClassData> outside) throws IOException {
        return translate(jar, Library.classes(), outside);
    }

    /** model: the library model's classes and the game's stand-ins, as `Library.checkStandIns` left them. */
    static Result translate(ModJar jar, Map<String, ClassData> model, Map<String, ClassData> outside) throws IOException {
        return translate(jar, model, outside, false);
    }

    /** refuseWhenRun: what can't be translated refuses when it runs, rather than keeping out what needs it (JavaWorld). */
    static Result translate(ModJar jar, Map<String, ClassData> model, Map<String, ClassData> outside, boolean refuseWhenRun) throws IOException {
        return translate(jar, model, outside, refuseWhenRun, true);
    }

    /** bridged: whether a bridge is written over it (JavaWorld). */
    static Result translate(ModJar jar, Map<String, ClassData> model, Map<String, ClassData> outside, boolean refuseWhenRun, boolean bridged) throws IOException {
        try (OpenLibraries.Index open = OpenLibraries.Index.open(jar, List.of())) {
            return translate(jar, model, outside, open, refuseWhenRun, bridged);
        }
    }

    /** open: lazy index of open libraries from the server and the mod's carried jars (OpenLibraries). */
    static Result translate(ModJar jar, Map<String, ClassData> model, Map<String, ClassData> outside, OpenLibraries.Index open,
            boolean refuseWhenRun, boolean bridged) throws IOException {
        return translate(classes(jar), model, outside, open, services(jar), carried(jar), order(jar), refuseWhenRun, bridged, mods(jar));
    }

    /** The ids of the jar's mods, in the order NeoForge loads them; none when its metadata can't be read. */
    static List<String> mods(ModJar jar) {
        try {
            return jar.modsToml() == null ? List.of() : ModsToml.read(jar.modsToml(), jar.jarVersion()).loading().stream().map(ModsToml.Mod::modId).toList();
        } catch (ModsToml.Invalid e) {
            return List.of();
        }
    }

    /** The jar's classes in the order of its entries, by internal name (as `classes` reads them). */
    static List<String> order(ModJar jar) throws IOException {
        List<String> out = new ArrayList<>();
        try (ZipFile zip = new ZipFile(jar.path().toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (e.isDirectory() || !name.endsWith(".class") || name.startsWith("META-INF/") || name.endsWith("module-info.class")) continue;
                out.add(name.substring(0, name.length() - ".class".length()));
            }
        }
        return out;
    }

    /**
     * The classes in the jars the mod carries (META-INF/jarjar/*.jar, and nested ones), by internal name:
     * there when it runs, never taken for absent (JavaWorld.carried).
     */
    static Set<String> carried(ModJar jar) throws IOException {
        return OpenLibraries.carriedClassNames(jar);
    }

    /**
     * The jar's services files (META-INF/services/<service>): each service's providers, by internal name, as the JDK
     * reads them (observed): a line's text before a '#', trimmed; each provider once, in its first place.
     */
    static Map<String, List<String>> services(ModJar jar) throws IOException {
        Map<String, List<String>> out = new TreeMap<>();
        try (ZipFile zip = new ZipFile(jar.path().toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (e.isDirectory() || !name.startsWith("META-INF/services/") || name.length() == "META-INF/services/".length()) continue;
                String file = name.substring("META-INF/services/".length());
                if (file.contains("/")) continue;
                String service = file.replace('.', '/');
                List<String> providers = new ArrayList<>();
                String text = new String(ModJar.read(zip, e, Analyzer.MAX_CLASS), java.nio.charset.StandardCharsets.UTF_8);
                for (String line : text.split("\n")) {
                    int hash = line.indexOf('#');
                    String p = (hash >= 0 ? line.substring(0, hash) : line).trim().replace('.', '/');
                    if (!p.isEmpty() && !providers.contains(p)) providers.add(p);
                }
                out.put(service, providers);
            }
        }
        return out;
    }

    /** The jar's classes, by internal name (not those under META-INF/, as versioned or module ones). */
    static Map<String, ClassData> classes(ModJar jar) throws IOException {
        Map<String, ClassData> classes = new TreeMap<>();
        try (ZipFile zip = new ZipFile(jar.path().toFile())) {
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                ZipEntry e = entries.nextElement();
                String name = e.getName();
                if (e.isDirectory() || !name.endsWith(".class") || name.startsWith("META-INF/") || name.endsWith("module-info.class")) continue;
                ClassData c = ClassData.parse(ModJar.read(zip, e, Analyzer.MAX_CLASS));
                classes.put(c.name, c);
            }
        }
        return classes;
    }

    static Result translate(Map<String, ClassData> classes) throws IOException {
        return translate(classes, Library.classes());
    }

    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model) {
        return translate(jar, model, Map.of());
    }

    /**
     * jar: the mod's classes; model: the library model's (`Library`), translated with them where the mod reaches them;
     * outside: classes known for their supertypes alone.
     */
    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside) {
        return translate(jar, model, outside, Map.of());
    }

    /** services: the jar's services files (`services`), for ServiceLoader. */
    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside, Map<String, List<String>> services) {
        return translate(jar, model, outside, services, Set.of());
    }

    /** carried: the classes in the jars the mod carries (`carried`), never taken for absent. */
    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside, Map<String, List<String>> services,
            Set<String> carried) {
        return translate(jar, model, outside, services, carried, false);
    }

    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside, Map<String, List<String>> services,
            Set<String> carried, boolean refuseWhenRun) {
        return translate(jar, model, outside, services, carried, List.of(), refuseWhenRun, true, List.of());
    }

    /** order: the jar's classes in the order of its entries (`order`), for FML's @EventBusSubscriber classes. mods: the ids of its mods, in the order they are loaded (`mods`). */
    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside, Map<String, List<String>> services,
            Set<String> carried, List<String> order, boolean refuseWhenRun, boolean bridged, List<String> mods) {
        return translate(jar, model, outside, OpenLibraries.Index.EMPTY, services, carried, order, refuseWhenRun, bridged, mods);
    }

    /** What on-demand discovery found of open libraries: the classes reached, and the methods reached in them. */
    private record Discovery(Map<String, ClassData> classes, Set<Id> methods) {}

    /**
     * Walks outwards from the mod's methods (and the bridge's when bridged) to find only the open library classes and
     * methods that are actually reached. Unreached classes of a server's 40 000 are never parsed.
     */
    private static Discovery discoverOpen(Map<String, ClassData> jar, Map<String, ClassData> baseModel, Map<String, ClassData> outside,
            OpenLibraries.Index open, Map<String, List<String>> services, Set<String> carried, List<String> order,
            boolean refuseWhenRun, boolean bridged) {
        JavaWorld dw = new JavaWorld(jar, baseModel, outside, open, Set.of());
        dw.services.putAll(services);
        dw.carried.addAll(carried);
        dw.order.addAll(order);
        dw.refuseWhenRun = refuseWhenRun;
        dw.bridged = bridged;
        dw.discovering = true;

        // Mod classes may extend or implement open library types.
        for (String c : jar.keySet()) dw.ensureOpen(c);

        java.util.Deque<Id> todo = new java.util.ArrayDeque<>();
        Set<Id> visited = new java.util.HashSet<>();
        Set<String> instClasses = new java.util.HashSet<>(), instArrays = new java.util.HashSet<>(),
                instLambdas = new java.util.HashSet<>(), constants = new java.util.HashSet<>();
        Set<Need> dispatches = new java.util.HashSet<>();
        boolean[] flags = new boolean[2]; // 0: enumsSeen, 1: servicesSeen

        java.util.function.Consumer<Id> enqueue = new java.util.function.Consumer<>() {
            @Override
            public void accept(Id id) {
                if (id == null || id.owner().equals("[")) return;
                dw.ensureOpen(id.owner());
                if (visited.add(id)) todo.add(id);
                for (Id extra : Library.callsOf(id)) accept(extra);
            }
        };
        java.util.function.Consumer<String> enqueueInit = type -> {
            dw.onReference(type);
            for (String c : dw.initOrder(type)) {
                if (dw.declared(c, "<clinit>", "()V") != null) enqueue.accept(new Id(c, "<clinit>", "()V"));
            }
        };
        java.util.function.Consumer<String> addClass = c -> {
            dw.onReference(c);
            if (!instClasses.add(c)) return;
            enqueueInit.accept(c);
            for (Need d : dispatches) {
                if (Boolean.TRUE.equals(dw.subtype(c, d.type()))) {
                    JavaWorld.Selected s = dw.select(c, d.name(), d.descriptor());
                    if (s.id() != null) enqueue.accept(s.id());
                }
            }
            if (flags[0] && dw.enumClass(c)) enqueue.accept(new Id(c, "values", "()[L" + c + ";"));
        };
        java.util.function.Consumer<String> addArray = a -> {
            dw.onReference(a);
            if (!instArrays.add(a)) return;
            for (Need d : dispatches) {
                if (Boolean.TRUE.equals(dw.subtype(a, d.type()))) {
                    JavaWorld.Selected s = arraySelects(dw, d.name(), d.descriptor());
                    if (s.id() != null) enqueue.accept(s.id());
                }
            }
        };
        java.util.function.Consumer<String> addLambda = key -> {
            if (!instLambdas.add(key)) return;
            for (Need d : dispatches) {
                if (Boolean.TRUE.equals(dw.subtype(key, d.type()))) {
                    ClassData.LambdaSite site = dw.lambdas.get(key);
                    if (site != null && !(site.samName().equals(d.name()) && site.erased().equals(d.descriptor()))) {
                        JavaWorld.Selected s = dw.selectOnLambda(key, d.name(), d.descriptor());
                        if (s.id() != null) enqueue.accept(s.id());
                    }
                }
            }
        };
        java.util.function.Consumer<String> addServiceProviders = service -> {
            dw.onReference(service);
            for (String p : dw.services.getOrDefault(service, List.of())) dw.onReference(p);
            List<String> ps = dw.providers(service);
            if (ps == null) return;
            for (String p : ps) {
                addClass.accept(p);
                enqueue.accept(new Id(p, "<init>", "()V"));
                enqueueInit.accept(p);
            }
        };
        java.util.function.Consumer<String> addConstant = t -> {
            dw.onReference(t);
            if (!constants.add(t)) return;
            if (flags[0] && dw.enumClass(t)) enqueue.accept(new Id(t, "values", "()[L" + t + ";"));
            if (flags[1] && dw.services.containsKey(t)) addServiceProviders.accept(t);
        };

        for (String c : Library.thrownClasses()) if (dw.concrete(c)) addClass.accept(c);
        if (dw.concrete(MethodRust.STRING)) {
            addClass.accept(MethodRust.STRING);
            addArray.accept("[C");
        }
        if (dw.concrete(MethodRust.CLASS)) addClass.accept(MethodRust.CLASS);
        for (List<String> mods : serverMods(dw).values()) for (String mod : mods) if (dw.concrete(mod)) addClass.accept(mod);
        for (String client : clientMods(dw)) if (dw.concrete(client)) addClass.accept(client);

        for (ClassData c : jar.values()) {
            for (ClassData.Method m : c.methods) if (m.body() != null) enqueue.accept(new Id(c.name, m.name(), m.descriptor()));
        }
        if (bridged) {
            for (ClassData c : baseModel.values()) {
                if (!Library.bridge(c.name)) continue;
                for (ClassData.Method m : c.methods) if (m.body() != null) enqueue.accept(new Id(c.name, m.name(), m.descriptor()));
            }
        }

        while (!todo.isEmpty()) {
            Id id = todo.poll();
            ClassData owner = dw.cls(id.owner());
            if (owner == null) continue;
            dw.ensureOpen(id.owner());
            ClassData.Method m = dw.declared(id.owner(), id.name(), id.descriptor());
            if (m == null || m.body() == null) continue;
            if (MethodRust.initsOnEntry(id.owner(), m, dw)) enqueueInit.accept(id.owner());
            MethodRust.Check check;
            try {
                check = MethodRust.check(id.owner(), m, owner.pool, dw);
            } catch (ClassData.Malformed | Bytecode.Invalid e) {
                continue;
            }
            for (Need n : check.needs()) {
                switch (n.kind()) {
                    case "call", "body" -> enqueue.accept(n.id());
                    case "lambda" -> {
                        addLambda.accept(n.type());
                        enqueue.accept(n.id());
                    }
                    case "init", "bodyinit" -> enqueueInit.accept(n.type());
                    case "new" -> {
                        if (n.type().startsWith("[")) addArray.accept(n.type());
                        else addClass.accept(n.type());
                    }
                    case "newvia" -> {
                        addClass.accept(n.type());
                        enqueue.accept(n.id());
                    }
                    case "class" -> addConstant.accept(n.type());
                    case "enums" -> {
                        if (!flags[0]) {
                            flags[0] = true;
                            for (String c : List.copyOf(instClasses)) if (dw.enumClass(c)) enqueue.accept(new Id(c, "values", "()[L" + c + ";"));
                            for (String t : List.copyOf(constants)) if (dw.enumClass(t)) enqueue.accept(new Id(t, "values", "()[L" + t + ";"));
                        }
                    }
                    case "services" -> {
                        if (!flags[1]) {
                            flags[1] = true;
                            for (String t : List.copyOf(constants)) if (dw.services.containsKey(t)) addServiceProviders.accept(t);
                        }
                    }
                    case "dispatch" -> {
                        dw.onReference(n.type());
                        if (!dispatches.add(n)) break;
                        for (String a : List.copyOf(instArrays)) {
                            if (Boolean.TRUE.equals(dw.subtype(a, n.type()))) {
                                JavaWorld.Selected s = arraySelects(dw, n.name(), n.descriptor());
                                if (s.id() != null) enqueue.accept(s.id());
                            }
                        }
                        for (String c : List.copyOf(instClasses)) {
                            if (Boolean.TRUE.equals(dw.subtype(c, n.type()))) {
                                JavaWorld.Selected s = dw.select(c, n.name(), n.descriptor());
                                if (s.id() != null) enqueue.accept(s.id());
                            }
                        }
                        for (String key : List.copyOf(instLambdas)) {
                            if (Boolean.TRUE.equals(dw.subtype(key, n.type()))) {
                                ClassData.LambdaSite site = dw.lambdas.get(key);
                                if (site != null && !(site.samName().equals(n.name()) && site.erased().equals(n.descriptor()))) {
                                    JavaWorld.Selected s = dw.selectOnLambda(key, n.name(), n.descriptor());
                                    if (s.id() != null) enqueue.accept(s.id());
                                }
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
        }
        Map<String, ClassData> foundClasses = new TreeMap<>();
        for (String name : dw.openClasses) foundClasses.put(name, dw.cls(name));
        Set<Id> foundMethods = new java.util.HashSet<>();
        for (Id id : visited) if (dw.openClasses.contains(id.owner())) foundMethods.add(id);
        return new Discovery(foundClasses, foundMethods);
    }

    static Result translate(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside, OpenLibraries.Index open,
            Map<String, List<String>> services, Set<String> carried, List<String> order, boolean refuseWhenRun, boolean bridged, List<String> mods) {
        OpenLibraries.Index index = open == null ? OpenLibraries.Index.EMPTY : open;
        Map<String, List<String>> allServices = new TreeMap<>();
        services.forEach((s, ps) -> allServices.put(s, new ArrayList<>(ps)));
        index.services().forEach((s, ps) -> {
            List<String> target = allServices.computeIfAbsent(s, k -> new ArrayList<>());
            for (String p : ps) if (!target.contains(p)) target.add(p);
        });
        Set<String> allCarried = new TreeSet<>(carried);
        allCarried.addAll(index.carriedNames());
        Map<String, ClassData> baseModel = Library.named(Library.kinds(Library.glue(model, jar), jar), jar);
        Discovery discovered = index.hasNoOpen() ? new Discovery(Map.of(), Set.of())
                : discoverOpen(jar, baseModel, outside, index, allServices, allCarried, order, refuseWhenRun, bridged);
        Map<String, ClassData> effectiveModel = baseModel;
        if (!discovered.classes().isEmpty()) {
            // If a carried library references game constants or item/block kinds, keep those in the model too.
            boolean refsGame = discovered.classes().values().stream().anyMatch(c -> c.classRefs.stream().anyMatch(r -> r.startsWith("net/minecraft/")));
            if (refsGame) {
                Map<String, ClassData> combined = new TreeMap<>(jar);
                discovered.classes().forEach(combined::putIfAbsent);
                effectiveModel = Library.named(Library.kinds(Library.glue(model, jar), combined), combined);
            }
            Map<String, ClassData> withOpen = new TreeMap<>(effectiveModel);
            discovered.classes().forEach(withOpen::putIfAbsent);
            effectiveModel = withOpen;
        }
        JavaWorld world = discovered.classes().isEmpty()
                ? new JavaWorld(jar, effectiveModel, outside)
                : new JavaWorld(jar, effectiveModel, outside, index, discovered.classes().keySet());
        world.services.putAll(allServices);
        world.carried.addAll(allCarried);
        world.order.addAll(order);
        world.mods = List.copyOf(mods);
        world.refuseWhenRun = refuseWhenRun;
        world.bridged = bridged;
        // With refuseWhenRun: the methods written though they can't be translated (refusing when called), and the
        // instructions of the others that refuse when they run.
        Map<Id, String> whole = new TreeMap<>();
        Map<Id, Map<Integer, String>> at = new TreeMap<>();
        Map<String, Set<Id>> calls = new TreeMap<>();
        int methods = 0;
        Map<Id, String> why = new TreeMap<>();
        Map<Id, List<Need>> needs = new TreeMap<>();
        Map<Id, ClassData> owners = new HashMap<>();
        Map<Id, ClassData.Method> bodies = new HashMap<>();
        for (ClassData c : world.classes.values()) {
            boolean own = world.jar.contains(c.name);
            boolean isOpen = world.isOpen(c.name);
            for (ClassData.Method m : c.methods) {
                Id id = new Id(c.name, m.name(), m.descriptor());
                if (m.body() == null) {
                    if (isOpen && (m.access() & 0x0100) != 0 && Library.nativeOf(id) == null) why.put(id, "it is a native method");
                    continue;
                }
                if (isOpen && !discovered.methods().contains(id)) continue;
                if (own) methods++;
                MethodRust.Check check;
                try {
                    check = MethodRust.check(c.name, m, c.pool, world);
                } catch (ClassData.Malformed | Bytecode.Invalid e) {
                    check = new MethodRust.Check("its bytecode doesn't decode: " + e.getMessage(), List.of());
                }
                if (check.why() != null) {
                    why.put(id, check.why());
                    if (refuseWhenRun) {
                        // Written all the same: a call to it refuses.
                        whole.put(id, check.why());
                        List<Need> initOnly = new ArrayList<>();
                        if (isOpen && MethodRust.initsOnEntry(c.name, m, world) && !world.initLeaves(c.name)) initOnly.add(new Need("init", null, c.name, null, null));
                        needs.put(id, initOnly);
                        owners.put(id, c);
                        bodies.put(id, m);
                    }
                } else {
                    needs.put(id, check.needs());
                    if (!check.refusing().isEmpty()) at.put(id, check.refusing());
                    owners.put(id, c);
                    bodies.put(id, m);
                }
            }
        }

        Map<Id, String> translated = new TreeMap<>();
        Map<Id, String> functionNames = Map.of();
        Map<Id, String> refusing = new TreeMap<>();
        String rust;
        // Every method that checks, for revive: settle drops methods for good.
        Map<Id, List<Need>> pool = new TreeMap<>(needs);
        // Written until every method written has what it needs written too: one whose flow can't be followed drops out.
        while (true) {
            if (refuseWhenRun) {
                settleWhenRun(world, needs, why, whole, at);
            } else {
            // Two ways, each leaving methods that have what they need; the one that leaves more of the mod's is kept.
            // The other first drops what drops whatever objects there are (a call, a class initializer): the objects
            // are then only those of the methods that may stay, and fewer objects ask less of the type tests and
            // virtual calls. Neither way's methods are always more than the other's.
            Map<Id, List<Need>> first = new TreeMap<>(needs);
            Map<Id, String> whyFirst = new TreeMap<>(why);
            settle(world, first, whyFirst, null, true);
            settleAndRevive(world, pool, first, whyFirst);
            settleAndRevive(world, pool, needs, why);
            if (own(world, first) > own(world, needs)) {
                needs.clear();
                needs.putAll(first);
                why.clear();
                why.putAll(whyFirst);
            }
            }
            Map<Id, List<Need>> written = fewest(world, needs);
            Map<Id, String> names = names(written.keySet());
            // BridgeRust and tests call HorizonBridge/HorizonMekanism with owned Ref arguments: keep a thin pub wrapper
            // of the original name while translated code calls the borrowed `&Ref` body (`ji_*`).
            Map<Id, String> internal = new HashMap<>(names);
            Set<Id> wrapped = new TreeSet<>();
            if (world.bridged) {
                for (Id id : written.keySet()) {
                    if (!id.owner().equals(BridgeRust.BRIDGE) && !id.owner().equals(BridgeRust.MEKANISM)) continue;
                    ClassData.Method m = bodies.get(id);
                    if (m == null || !m.isStatic()) continue;
                    if (ClassData.parameters(id.descriptor()).stream().noneMatch(p -> JavaWorld.kind(p) == 'A')) continue;
                    internal.put(id, "ji_" + names.get(id));
                    wrapped.add(id);
                }
            }
            functionNames = names;
            Writing w = new Writing(world, written, internal);
            w.at.putAll(at);
            translated.clear();
            StringBuilder functions = new StringBuilder();
            Set<String> helpers = new TreeSet<>();
            boolean again = false;
            int fromModel = 0;
            for (Id id : List.copyOf(written.keySet())) {
                w.writing = id;
                try {
                    boolean refusesWhole = whole.containsKey(id);
                    MethodRust.Done done = refusesWhole ? MethodRust.writeRefusing(id.owner(), bodies.get(id), internal.get(id), whole.get(id), world, w)
                            : MethodRust.write(id.owner(), bodies.get(id), owners.get(id).pool, internal.get(id), world, w);
                    functions.append('\n').append(done.rust());
                    helpers.addAll(done.helpers());
                    if (world.jar.contains(id.owner())) {
                        if (!refusesWhole) translated.put(id, names.get(id));
                    } else {
                        fromModel++;
                    }
                } catch (RuntimeException e) {
                    why.put(id, "its flow couldn't be followed: " + e.getMessage());
                    if (refuseWhenRun) {
                        // Written all the same, refusing when called.
                        whole.put(id, why.get(id));
                        needs.put(id, new ArrayList<>());
                        at.remove(id);
                    } else {
                        needs.remove(id);
                        pool.remove(id);
                    }
                    again = true;
                }
            }
            w.writing = null;
            if (again) continue;
            functions.append(exports(world, w, internal));
            for (Id id : wrapped) {
                List<String> ps = ClassData.parameters(id.descriptor());
                String r = ClassData.returns(id.descriptor());
                StringBuilder sig = new StringBuilder(), args = new StringBuilder();
                for (int k = 0; k < ps.size(); k++) {
                    if (k > 0) {
                        sig.append(", ");
                        args.append(", ");
                    }
                    sig.append('p').append(k).append(": ").append(MethodRust.rust(ps.get(k)));
                    args.append(JavaWorld.kind(ps.get(k)) == 'A' ? "&p" : "p").append(k);
                }
                functions.append("\n#[allow(dead_code, non_snake_case)]\npub fn ").append(names.get(id)).append('(').append(sig)
                        .append(") -> JR<").append(r.equals("V") ? "()" : MethodRust.rust(r)).append("> {\n    ")
                        .append(internal.get(id)).append('(').append(args).append(")\n}\n");
            }
            rust = w.module(translated.size(), methods, fromModel, helpers, functions.toString());
            for (Id id : w.refusing) refusing.put(id, why.getOrDefault(id, "it isn't written: no translated method reaches it"));
            // The dispatchers are written with the module: which of their calls refuse on some classes, and who makes them.
            calls.clear();
            for (Map.Entry<String, Set<String>> e : w.refusedCalls.entrySet()) {
                Set<Id> by = new TreeSet<>();
                for (Id c : w.callers.getOrDefault(e.getKey(), Set.of())) if (world.jar.contains(c.owner())) by.add(c);
                for (String said : e.getValue()) calls.computeIfAbsent(said, k -> new TreeSet<>()).addAll(by);
            }
            break;
        }
        // Stats per open library jar that had classes or methods written.
        List<OpenLibraries.Translated> libraries = libraryStats(world, index, functionNames.keySet(), whole, at);
        // The model's own methods aren't the mod's: only the mod's are reported.
        // HORIZONNEO_ALL_REASONS (a diagnostic): keep the reasons of the model's and the bridge's methods too.
        if (System.getenv("HORIZONNEO_ALL_REASONS") == null) why.keySet().removeIf(id -> !world.jar.contains(id.owner()));
        Map<Id, String> wholeOwn = new TreeMap<>();
        Map<Id, Map<Integer, String>> atOwn = new TreeMap<>();
        for (Map.Entry<Id, String> e : whole.entrySet()) if (world.jar.contains(e.getKey().owner()) && functionNames.containsKey(e.getKey())) wholeOwn.put(e.getKey(), e.getValue());
        for (Map.Entry<Id, Map<Integer, String>> e : at.entrySet()) if (translated.containsKey(e.getKey())) atOwn.put(e.getKey(), e.getValue());
        return new Result(methods, translated, why, rust, functionNames, refusing, wholeOwn, atOwn, calls, libraries);
    }

    /** Per-jar statistics for the open library classes and methods written into the translation. */
    private static List<OpenLibraries.Translated> libraryStats(JavaWorld world, OpenLibraries.Index index, Set<Id> written,
            Map<Id, String> whole, Map<Id, Map<Integer, String>> at) {
        if (world.openClasses.isEmpty()) return List.of();
        Map<String, Set<String>> classesByJar = new TreeMap<>();
        Map<String, Set<String>> licencesByJar = new TreeMap<>();
        Map<String, Integer> methodsByJar = new TreeMap<>();
        Map<String, Integer> refusingByJar = new TreeMap<>();
        Map<String, Map<String, Integer>> reasonsByJar = new TreeMap<>();
        for (Id id : written) {
            if (!world.isOpen(id.owner())) continue;
            String jarName = index.jarOf(id.owner());
            if (jarName == null) continue;
            classesByJar.computeIfAbsent(jarName, k -> new TreeSet<>()).add(id.owner());
            String lic = index.licenceOf(id.owner());
            if (lic != null) licencesByJar.computeIfAbsent(jarName, k -> new TreeSet<>()).add(lic);
            methodsByJar.merge(jarName, 1, Integer::sum);
            Map<Integer, String> places = at.get(id);
            if (places != null) {
                for (String w : places.values()) {
                    refusingByJar.merge(jarName, 1, Integer::sum);
                    reasonsByJar.computeIfAbsent(jarName, k -> new HashMap<>()).merge(kind(w), 1, Integer::sum);
                }
            }
            if (whole.containsKey(id)) {
                refusingByJar.merge(jarName, 1, Integer::sum);
                reasonsByJar.computeIfAbsent(jarName, k -> new HashMap<>()).merge(kind(whole.get(id)), 1, Integer::sum);
            }
        }
        List<OpenLibraries.Translated> out = new ArrayList<>();
        for (String jarName : classesByJar.keySet()) {
            Map<String, Integer> sortedReasons = new LinkedHashMap<>();
            reasonsByJar.getOrDefault(jarName, Map.of()).entrySet().stream()
                    .sorted((a, b) -> b.getValue() - a.getValue() != 0 ? b.getValue() - a.getValue() : a.getKey().compareTo(b.getKey()))
                    .forEach(e -> sortedReasons.put(e.getKey(), e.getValue()));
            String licence = String.join(", ", licencesByJar.getOrDefault(jarName, Set.of()));
            out.add(new OpenLibraries.Translated(jarName, licence.isEmpty() ? "unknown" : licence,
                    classesByJar.get(jarName).size(), methodsByJar.getOrDefault(jarName, 0),
                    refusingByJar.getOrDefault(jarName, 0), sortedReasons));
        }
        return out;
    }

    /**
     * settle with JavaWorld.refuseWhenRun: nothing is kept out for what it calls, initializes or makes, since every
     * method is written (one that can't be translated refusing when called), and a virtual call that can't select a
     * method on a class refuses there (Writing.dispatch). What a method can't do at all yet, it refuses whole: a type
     * test that can't be told over the objects there are, a class initialized whose superclass is outside the jar.
     * Until none is left to change: what a method refusing whole made, it no longer makes.
     */
    private static void settleWhenRun(JavaWorld world, Map<Id, List<Need>> needs, Map<Id, String> why, Map<Id, String> whole, Map<Id, Map<Integer, String>> at) {
        for (boolean changed = true; changed; ) {
            changed = false;
            Instances inst = instances(world, needs);
            for (Id id : List.copyOf(needs.keySet())) {
                if (whole.containsKey(id)) continue;
                for (Need n : needs.get(id)) {
                    if (n.kind().equals("dispatch")) continue;
                    String reason = unmet(n, world, needs, why, inst, null);
                    if (reason == null) continue;
                    why.put(id, reason);
                    whole.put(id, reason);
                    needs.put(id, new ArrayList<>());
                    at.remove(id);
                    changed = true;
                    break;
                }
            }
        }
    }

    static final String MOD = "Lnet/neoforged/fml/common/Mod;", BUS = "Lnet/neoforged/bus/api/IEventBus;", CONTAINER = "Lnet/neoforged/fml/ModContainer;", DIST = "Lnet/neoforged/api/distmarker/Dist;";
    /** Which side's process it is (HorizonBridge.side), for a constructor that asks. */
    private static final Id SIDE = new Id(BridgeRust.BRIDGE, "side", "()" + DIST);

    /**
     * What Horizon's side of the bridge (BridgeRust) calls that Java can't name: `jexport_mod`, which makes a mod's
     * object as NeoForge does when it loads the mod (its class initialized, then its constructor run, given the mod's
     * event bus and its container, as it asks), or objects, where several classes are that mod's; nothing for one that has none. Which mod: by the order they are loaded in. Written when the jar has a
     * @Mod class and the constructors of all of them are translated.
     */
    static String exports(JavaWorld world, Writing w, Map<Id, String> names) {
        Map<String, List<String>> mods = serverMods(world);
        List<Id> made = modConstructors(world, names::containsKey);
        if (made.isEmpty() || made.size() < mods.values().stream().mapToInt(List::size).sum()) return "";
        StringBuilder arms = new StringBuilder(), all = new StringBuilder();
        int which = 0, next = 0;
        for (List<String> classes : mods.values()) {
            if (!classes.isEmpty()) arms.append("        ").append(which).append(" => {\n");
            for (int k = 0; k < classes.size(); k++, next++) {
                all.append(all.length() == 0 ? "" : ", ").append(classes.get(k).replace('/', '.'));
                arms.append("            ").append(making(world, w, names, made.get(next)).replace("\n", "\n            ")).append('\n');
            }
            if (!classes.isEmpty()) arms.append("        }\n");
            which++;
        }
        return "\n/// A mod's object (" + all + "), made as NeoForge makes it when it loads the mod: its class\n"
                + "/// initialized, then its constructor run, given what it asks for of its event bus and its container. What the\n/// bridge calls first, for each mod in its turn.\n"
                + "#[allow(dead_code)]\npub fn jexport_mod(which: usize, bus: Ref, container: Ref) -> JR<()> {\n"
                + "    let _ = (&bus, &container);\n    match which {\n" + arms + "        _ => {}\n    }\n    Ok(())\n}\n";
    }

    /** The lines that make `o`, an object of a @Mod class, by that constructor, from `bus` and `container`. */
    private static String making(JavaWorld world, Writing w, Map<Id, String> names, Id made) {
        List<String> args = new ArrayList<>();
        for (String p : ClassData.parameters(made.descriptor())) args.add(p.equals(BUS) ? "&bus" : p.equals(CONTAINER) ? "&container" : "&" + names.get(SIDE) + "()?");
        JavaWorld.Counts n = world.counts(made.owner());
        return w.init(made.owner()) + "()?;\n"
                + "let o = jnew(" + w.id(made.owner()) + ", " + n.i() + ", " + n.j() + ", " + n.f() + ", " + n.a() + ");\n"
                + names.get(made) + "(&o" + (args.isEmpty() ? "" : ", " + String.join(", ", args)) + ")?;";
    }

    /**
     * The jar's @Mod classes a server makes, by the mod each names, in the order the mods are loaded (JavaWorld.mods; those no metadata lists after them), each mod's in their names' order. A @Mod class
     * whose dist doesn't hold the dedicated server isn't made on a server (Mekanism's MekanismClient, dist = CLIENT): NeoForge makes only the others.
     */
    static Map<String, List<String>> serverMods(JavaWorld world) {
        if (world.serverMods != null) return world.serverMods;
        Map<String, List<String>> all = new LinkedHashMap<>();
        for (String id : world.mods) all.put(id, new ArrayList<>());
        for (String c : mods(world, "DEDICATED_SERVER")) all.computeIfAbsent(modOf(world, c), k -> new ArrayList<>()).add(c);
        return world.serverMods = all;
    }

    /** The mod a @Mod class names. */
    private static String modOf(JavaWorld world, String c) {
        String id = world.cls(c).annotation(MOD).text("value");
        return id == null ? "" : id;
    }

    private static List<String> mods(JavaWorld world, String side) {
        List<String> mods = new ArrayList<>();
        for (String c : world.jar) {
            ClassData.Annotation mod = world.cls(c).annotation(MOD);
            if (mod != null && (mod.values().get("dist") == null || mod.list("dist").stream().anyMatch(d -> d instanceof ClassData.EnumConstant e && e.name().equals(side)))) mods.add(c);
        }
        return mods;
    }

    /** The jar's @Mod classes for a client alone, which NeoForge makes there after the mod's own: made once the client's side is asked for (HorizonSubscribers.clientMods). */
    static List<String> clientMods(JavaWorld world) {
        if (world.clientMods == null) {
            List<String> mods = mods(world, "CLIENT");
            mods.removeAll(mods(world, "DEDICATED_SERVER"));
            mods.sort(java.util.Comparator.comparingInt(c -> { int i = world.mods.indexOf(modOf(world, c)); return i < 0 ? Integer.MAX_VALUE : i; }));
            world.clientMods = mods;
        }
        return world.clientMods;
    }

    /** The constructors that make the mods' objects (`exports`), of those `there` are: fewer than the classes when one can't be made. */
    static List<Id> modConstructors(JavaWorld world, java.util.function.Predicate<Id> there) {
        List<Id> out = new ArrayList<>();
        for (List<String> classes : serverMods(world).values()) {
            for (String c : classes) {
                Id made = constructor(world, c, there);
                if (made != null) out.add(made);
            }
        }
        return out;
    }

    /** NeoForge gives a @Mod class's constructor what it asks for among the bus, the container and the side, in any order. */
    private static Id constructor(JavaWorld world, String mod, java.util.function.Predicate<Id> there) {
        if (!world.concrete(mod)) return null;
        for (ClassData.Method m : world.cls(mod).methods) {
            if (!m.name().equals("<init>")) continue;
            List<String> asks = ClassData.parameters(m.descriptor());
            if (new java.util.HashSet<>(asks).size() != asks.size() || !List.of(BUS, CONTAINER, DIST).containsAll(asks) || asks.contains(DIST) && !there.test(SIDE)) continue;
            Id init = new Id(mod, "<init>", m.descriptor());
            if (there.test(init)) return init;
        }
        return null;
    }

    /**
     * The methods to write, the fewest that have what they need: begun with the jar's and the bridge's and the objects these make, then what they reach on those, as long as that makes others. Begun from the
     * objects of all there is, as `reached` alone is, whatever keeps only itself alive would stay: a text joined with an object leads to every class's toString, whose classes other toStrings make.
     */
    private static Map<Id, List<Need>> fewest(JavaWorld world, Map<Id, List<Need>> needs) {
        Map<Id, List<Need>> now = new TreeMap<>();
        for (Id id : needs.keySet()) if (first(world, id)) now.put(id, needs.get(id));
        while (true) {
            Map<Id, List<Need>> next = new TreeMap<>();
            for (Id id : reached(world, needs, instances(world, now))) next.put(id, needs.get(id));
            if (next.size() == now.size()) return next;
            now = next;
        }
    }

    /** The jar's methods, and the bridge's (HorizonBridge: what Horizon's hook points call, Library.bridge): all else is written for them. */
    private static boolean first(JavaWorld world, Id id) {
        return world.jar.contains(id.owner()) || world.bridged && !world.isOpen(id.owner()) && Library.bridge(id.owner());
    }

    /**
     * What the jar's methods and the bridge's reach (a call, a class initializer, a method a virtual call may select on one of these objects), themselves among them.
     */
    private static Set<Id> reached(JavaWorld world, Map<Id, List<Need>> needs, Instances inst) {
        Set<Id> out = new TreeSet<>();
        java.util.Deque<Id> todo = new java.util.ArrayDeque<>();
        Set<Need> asked = new java.util.HashSet<>();
        for (Id id : needs.keySet()) if (first(world, id)) todo.add(id);
        while (!todo.isEmpty()) {
            Id id = todo.poll();
            if (!needs.containsKey(id) || !out.add(id)) continue;
            for (Need n : needs.get(id)) {
                switch (n.kind()) {
                    case "call", "lambda", "body" -> {
                        todo.add(n.id());
                        todo.addAll(Library.callsOf(n.id()));
                    }
                    case "enums" -> {
                        for (String e : inst.enums(world)) todo.add(new Id(e, "values", "()[L" + e + ";"));
                    }
                    case "services" -> {
                        for (String p : inst.providers(world)) {
                            todo.add(new Id(p, "<init>", "()V"));
                            for (String c : world.initOrder(p)) if (world.declared(c, "<clinit>", "()V") != null) todo.add(new Id(c, "<clinit>", "()V"));
                        }
                    }
                    case "init", "bodyinit" -> {
                        for (String c : world.initOrder(n.type())) if (world.declared(c, "<clinit>", "()V") != null) todo.add(new Id(c, "<clinit>", "()V"));
                    }
                    case "dispatch" -> {
                        // The same call is made from thousands of methods.
                        if (!asked.add(n)) continue;
                        Runs runs = inst.runs(n, world);
                        if (runs.array() != null && runs.array().id() != null) todo.add(runs.array().id());
                        for (List<On> all : List.of(runs.classes(), runs.lambdas())) for (On on : all) if (on.selected() != null && on.selected().id() != null) todo.add(on.selected().id());
                    }
                    default -> {
                    }
                }
            }
        }
        return out;
    }

    // ---- what each method needs, until nothing changes ----

    /** A lambda's first parameter's class, as its site instantiates it; null when it has none or it isn't a class. */
    static String lambdaFirstParameter(JavaWorld world, String key) {
        ClassData.LambdaSite site = world.lambdas.get(key);
        if (site == null || site.instantiated() == null) return null;
        List<String> params = ClassData.parameters(site.instantiated());
        if (params.isEmpty() || !params.get(0).startsWith("L")) return null;
        return JavaWorld.type(params.get(0));
    }

    /**
     * What the translated methods instantiate: classes and arrays they make, lambda sites they reach; tests: the
     * type tests' answers over them, by type, asked once per set; calls: what each virtual call may run, asked once too, and of: which are of a type; before: the
     * set these are what is left of, a round earlier (`left`), whose answers hold here for what is still there.
     */
    record Instances(Set<String> classes, Set<String> arrays, Set<String> lambdas, Set<String> constants, Map<String, Optional<String>> tests, Map<Need, Runs> calls,
            Map<String, List<On>> of, Instances[] before) {
        Instances(Set<String> classes, Set<String> arrays, Set<String> lambdas, Set<String> constants) {
            this(classes, arrays, lambdas, constants, new HashMap<>(), new HashMap<>(), new HashMap<>(), new Instances[1]);
        }

        /** The classes, then the lambdas, that are of a type or that may be (nothing selected yet: `sure` or not), in their order. */
        List<On> of(String type, JavaWorld world) {
            List<On> known = of.get(type);
            if (known == null) {
                known = new ArrayList<>();
                for (Set<String> all : List.of(classes, lambdas)) {
                    for (String c : all) {
                        Boolean sub = world.subtype(c, type);
                        if (sub == null || sub) known.add(new On(c, all == lambdas, sub != null, null));
                    }
                }
                of.put(type, known);
            }
            return known;
        }

        /** These, known to be what is left of an earlier set (null: of none). */
        Instances left(Instances of) {
            before[0] = of;
            if (of != null) of.before[0] = null;
            return this;
        }

        /** What that virtual call may run on these objects ("dispatch"). */
        Runs runs(Need n, JavaWorld world) {
            Runs known = calls.get(n);
            if (known == null) {
                Runs earlier = before[0] == null ? null : before[0].calls.get(n);
                known = earlier == null ? Runs.of(this, n, world) : earlier.left(this, n, world);
                calls.put(n, known);
            }
            return known;
        }

        /** Why a type test's answer isn't certain over these objects, null when it is: over fewer objects, it stays certain. */
        String test(String type, java.util.function.Supplier<String> why) {
            Optional<String> known = tests.get(type);
            if (known == null) {
                Optional<String> earlier = before[0] == null ? null : before[0].tests.get(type);
                known = earlier != null && earlier.isEmpty() ? earlier : Optional.ofNullable(why.get());
                tests.put(type, known);
            }
            return known.orElse(null);
        }

        /**
         * The services ServiceLoader may be asked for, those of the jar's with a class constant (an interface's object
         * is no object's class), whose providers can be made (JavaWorld.providers); with their providers.
         */
        Set<String> services(JavaWorld world) {
            Set<String> out = new TreeSet<>();
            for (String t : constants) if (world.services.containsKey(t) && world.providers(t) != null) out.add(t);
            return out;
        }

        Set<String> providers(JavaWorld world) {
            Set<String> out = new TreeSet<>();
            for (String s : services(world)) out.addAll(world.providers(s));
            return out;
        }

        /** The enums a class object may stand for: of a class constant, or of an object's getClass(). */
        Set<String> enums(JavaWorld world) {
            Set<String> out = new TreeSet<>();
            for (Set<String> types : List.of(classes, constants)) for (String t : types) if (world.enumClass(t)) out.add(t);
            return out;
        }

        /**
         * Whether what a method makes (an object, a lambda, a class constant) is among these. A class constant only
         * counts for the enums a class object may stand for: one of another type, or of an enum already among them,
         * adds nothing.
         */
        boolean has(Need n, JavaWorld world) {
            return switch (n.kind()) {
                case "new", "newvia" -> (n.type().startsWith("[") ? arrays : classes).contains(n.type());
                case "lambda" -> lambdas.contains(n.type());
                case "class" -> !world.enumClass(n.type()) || enums(world).contains(n.type());
                default -> true;
            };
        }

        List<String> all() {
            List<String> out = new ArrayList<>(classes);
            out.addAll(arrays);
            out.addAll(lambdas);
            return out;
        }
    }

    /** An object a virtual call may be made on (a class or a lambda's site), whether it is of the call's type for sure, and what the call selects there then. */
    private record On(String type, boolean lambda, boolean sure, JavaWorld.Selected selected) {}

    /**
     * What a virtual call may run: on an array, when one of these is of its type (null: none is), on each class and on each
     * lambda whose own method isn't the one called. The same call is made from thousands of methods, looked at round after round.
     */
    private record Runs(JavaWorld.Selected array, List<On> classes, List<On> lambdas) {
        /** The same call on fewer objects. */
        Runs left(Instances inst, Need n, JavaWorld world) {
            List<On> classes = new ArrayList<>(this.classes.size()), lambdas = new ArrayList<>(this.lambdas.size());
            for (On on : this.classes) if (inst.classes().contains(on.type())) classes.add(on);
            for (On on : this.lambdas) if (inst.lambdas().contains(on.type())) lambdas.add(on);
            return new Runs(array == null ? null : onArray(inst, n, world), classes, lambdas);
        }

        private static JavaWorld.Selected onArray(Instances inst, Need n, JavaWorld world) {
            for (String a : inst.arrays()) if (Boolean.TRUE.equals(world.subtype(a, n.type()))) return arraySelects(world, n.name(), n.descriptor());
            return null;
        }

        static Runs of(Instances inst, Need n, JavaWorld world) {
            JavaWorld.Selected array = onArray(inst, n, world);
            List<On> classes = new ArrayList<>(), lambdas = new ArrayList<>();
            for (On on : inst.of(n.type(), world)) {
                if (!on.sure()) {
                    (on.lambda() ? lambdas : classes).add(on);
                } else if (!on.lambda()) {
                    classes.add(new On(on.type(), false, true, world.select(on.type(), n.name(), n.descriptor())));
                } else {
                    ClassData.LambdaSite site = world.lambdas.get(on.type());
                    if (site.samName().equals(n.name()) && site.erased().equals(n.descriptor())) continue;
                    lambdas.add(new On(on.type(), true, true, world.selectOnLambda(on.type(), n.name(), n.descriptor())));
                }
            }
            return new Runs(array, classes, lambdas);
        }
    }

    static Instances instances(JavaWorld world, Map<Id, List<Need>> needs) {
        Set<String> classes = new TreeSet<>(), arrays = new TreeSet<>(), lambdas = new TreeSet<>(), constants = new TreeSet<>();
        // What the runtime makes itself: the exceptions it throws, with their messages; class objects (getClass).
        for (String c : Library.thrownClasses()) if (world.concrete(c)) classes.add(c);
        if (world.concrete(MethodRust.STRING)) {
            classes.add(MethodRust.STRING);
            arrays.add("[C");
        }
        if (world.concrete(MethodRust.CLASS)) classes.add(MethodRust.CLASS);
        // The mods' objects, which the bridge makes (exports): no method of the mod's does, and their own are called on them.
        for (Id mod : modConstructors(world, needs::containsKey)) classes.add(mod.owner());
        for (String client : clientMods(world)) if (constructor(world, client, needs::containsKey) != null) classes.add(client);
        boolean services = false;
        for (List<Need> list : needs.values()) {
            for (Need n : list) {
                if (n.kind().equals("new")) (n.type().startsWith("[") ? arrays : classes).add(n.type());
                // A constructor's reference makes its object only where the constructor is translated (MethodRust).
                if (n.kind().equals("newvia") && needs.containsKey(n.id())) classes.add(n.type());
                if (n.kind().equals("lambda")) lambdas.add(n.type());
                if (n.kind().equals("class")) constants.add(n.type());
                if (n.kind().equals("services")) services = true;
            }
        }
        Instances inst = new Instances(classes, arrays, lambdas, constants);
        // ServiceLoader makes the providers of the services it may be asked for.
        if (services) classes.addAll(inst.providers(world));
        return inst;
    }

    private static void settleAndRevive(JavaWorld world, Map<Id, List<Need>> pool, Map<Id, List<Need>> needs, Map<Id, String> why) {
        settle(world, needs, why, null, false);
        while (revive(world, pool, needs, why)) {
            // What came back may let more come back.
        }
    }

    /** The needs that ask something of every object there may be. */
    private static final Set<String> OVER_OBJECTS = Set.of("dispatch", "enums", "services", "test");

    /**
     * Drops the methods whose needs aren't met until none is left to drop; objectsAside: only by the needs that ask
     * nothing of the objects there may be. The objects there can be are those the methods left make; with frozen,
     * frozen's, and a method that would make one frozen hasn't drops out (it keeps the reason it had).
     */
    private static void settle(JavaWorld world, Map<Id, List<Need>> needs, Map<Id, String> why, Instances frozen, boolean objectsAside) {
        Instances last = null;
        for (boolean changed = true; changed; ) {
            changed = false;
            // A round only drops methods: what they make can only be fewer.
            Instances inst = frozen != null ? frozen : objectsAside ? null : (last = instances(world, needs).left(last));
            // With the objects free to shrink: a class of the mod a virtual call may reach, whose method isn't
            // translated, loses its makers rather than the callers (see POISON).
            Map<String, String> poison = frozen == null && !objectsAside ? new TreeMap<>() : null;
            for (Id id : List.copyOf(needs.keySet())) {
                for (Need n : needs.get(id)) {
                    if (objectsAside && OVER_OBJECTS.contains(n.kind())) continue;
                    // A constructor's reference whose constructor isn't translated makes nothing.
                    boolean makesNothing = n.kind().equals("newvia") && !needs.containsKey(n.id());
                    if (frozen != null && !makesNothing && !frozen.has(n, world)) {
                        why.putIfAbsent(id, "it makes an object no other translated method makes");
                        needs.remove(id);
                        changed = true;
                        break;
                    }
                    String reason = unmet(n, world, needs, why, inst, poison);
                    if (reason == null) continue;
                    why.put(id, reason);
                    needs.remove(id);
                    changed = true;
                    break;
                }
            }
            if (poison == null || poison.isEmpty()) continue;
            for (Id id : List.copyOf(needs.keySet())) {
                for (Need n : needs.get(id)) {
                    // ServiceLoader makes its providers where it may be asked for them.
                    if (n.kind().equals("services") && inst != null) {
                        String p = inst.providers(world).stream().filter(poison::containsKey).findFirst().orElse(null);
                        if (p != null) {
                            why.put(id, "ServiceLoader may make an object of " + p.replace('/', '.') + " that a virtual call may reach, and " + poison.get(p));
                            needs.remove(id);
                            changed = true;
                            break;
                        }
                    }
                    boolean makes = n.kind().equals("new") || n.kind().equals("lambda") || n.kind().equals("newvia") && needs.containsKey(n.id());
                    if (!makes || !poison.containsKey(n.type())) continue;
                    String made = n.kind().equals("lambda") ? "a lambda of " + world.lambdaInterface(n.type()).replace('/', '.') : "an object of " + n.type().replace('/', '.');
                    why.put(id, "it makes " + made + " that a virtual call may reach, and " + poison.get(n.type()));
                    needs.remove(id);
                    changed = true;
                    break;
                }
            }
        }
    }

    /**
     * When a virtual call may reach a class of the mod (or a lambda of the mod's) whose method isn't translated (or
     * can't be told: a default method outside the jar, a supertype unknown), the methods that make its objects drop
     * out, not the callers: one class made in one place, reached through Consumer
     * or Iterator, otherwise kept every method that iterates out. Both keep each method left with what it needs. On
     * Mekanism: 7594 methods without, 8871 for calls on types outside the jar alone, 8967 for every call.
     * The game's stand-ins (game/) too: a BlockPos, whose hashCode isn't modelled, otherwise kept every method that
     * puts into a HashMap out (on Mekanism, 7955 against 9075 before the stand-ins).
     */
    private static boolean poisonable(JavaWorld world, String instance) {
        // The mod's object: the bridge makes it, no method does.
        if (serverMods(world).values().stream().anyMatch(all -> all.contains(instance)) || clientMods(world).contains(instance)) return false;
        String owner = instance.startsWith(JavaWorld.LAMBDA) ? instance.substring(JavaWorld.LAMBDA.length(), instance.indexOf('#')) : instance;
        if (world.jar.contains(owner) || (world.cls(owner) != null && (Library.standIn(owner) || world.isOpen(owner)))) return true;
        // The model's own classes too (java.*), but those the runtime makes itself (no method of it is their maker): a
        // ServiceLoader's iterator whose next can't be translated otherwise kept every Iterator.next out (Mekanism:
        // 9528 methods against 11964).
        return Library.library(owner) && world.cls(owner) != null && !instance.startsWith("[") && !Library.thrownClasses().contains(owner)
                && !owner.equals(MethodRust.STRING) && !owner.equals(MethodRust.CLASS);
    }

    /**
     * settle drops a method for good, though what dropped it may go later: Enum.valueOf drops while an enum whose
     * values() isn't translated has a class constant, and stays dropped once the method with that constant drops in
     * turn. So every method is checked again over frozen objects, those that the methods the mod's reach make, and a
     * method that would make more stays out: each method reached then still has what it needs. True when more of the
     * mod's came back. (Taking in what the methods back make instead, until the objects cover it, brought fewer back
     * on Mekanism: the objects some make cost many others.)
     */
    private static boolean revive(JavaWorld world, Map<Id, List<Need>> pool, Map<Id, List<Need>> needs, Map<Id, String> why) {
        Instances frozen = instances(world, reachedNeeds(world, needs));
        Map<Id, List<Need>> again = new TreeMap<>(pool);
        Map<Id, String> whyAgain = new TreeMap<>(why);
        settle(world, again, whyAgain, frozen, false);
        if (own(world, again) <= own(world, needs)) return false;
        needs.clear();
        needs.putAll(again);
        why.clear();
        why.putAll(whyAgain);
        why.keySet().removeAll(needs.keySet());
        return true;
    }

    /** The needs of the methods written: only what the mod's methods reach runs, and makes objects. */
    private static Map<Id, List<Need>> reachedNeeds(JavaWorld world, Map<Id, List<Need>> needs) {
        Map<Id, List<Need>> out = new TreeMap<>();
        for (Id id : reached(world, needs, instances(world, needs))) out.put(id, needs.get(id));
        return out;
    }

    private static long own(JavaWorld world, Map<Id, List<Need>> needs) {
        return needs.keySet().stream().filter(id -> world.jar.contains(id.owner())).count();
    }

    /** Why a need isn't met by what is translated; null when it is. */
    static String unmet(Need n, JavaWorld world, Map<Id, List<Need>> needs, Map<Id, String> why, Instances inst) {
        return unmet(n, world, needs, why, inst, null);
    }

    /** HORIZONNEO_ALL_POISON (a diagnostic): each class whose makers a missing method drops, with every such method, once. */
    private static final java.util.Set<String> POISON_SEEN = System.getenv("HORIZONNEO_ALL_POISON") == null ? null : java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static void allPoison(String instance, String reason) {
        if (POISON_SEEN != null && POISON_SEEN.add(instance + " " + reason)) System.err.println("poison: " + instance.replace('/', '.') + ": " + reason);
    }

    /** poison: where a class (or lambda) of the mod a virtual call may reach is put, with why, instead of failing. */
    static String unmet(Need n, JavaWorld world, Map<Id, List<Need>> needs, Map<Id, String> why, Instances inst, Map<String, String> poison) {
        switch (n.kind()) {
            case "call" -> {
                return untranslated("it calls ", n.id(), needs, why);
            }
            case "init" -> {
                if (world.initLeaves(n.type())) return "it initializes a class whose superclass is outside the jar: " + n.type().replace('/', '.');
                for (String c : world.initOrder(n.type())) {
                    Id clinit = new Id(c, "<clinit>", "()V");
                    if (world.declared(c, "<clinit>", "()V") != null) {
                        String r = untranslated("it initializes " + c.replace('/', '.') + ", whose initializer ", clinit, needs, why);
                        if (r != null) return r;
                    }
                }
                return null;
            }
            case "dispatch" -> {
                Runs runs = inst.runs(n, world);
                if (runs.array() != null) {
                    JavaWorld.Selected s = runs.array();
                    if (s.why() != null) return "a virtual call may reach an array: " + n.type().replace('/', '.') + "." + n.name() + " " + s.why();
                    String r = met(s.id(), needs) ? null : untranslated("it calls " + n.type().replace('/', '.') + "." + n.name() + ", which on an array runs ", s.id(), needs, why);
                    if (r != null) return r;
                }
                for (On on : runs.classes()) {
                    String c = on.type(), r;
                    JavaWorld.Selected s = on.selected();
                    if (s == null) {
                        r = "a virtual call isn't certain: whether " + c.replace('/', '.') + " is a " + n.type().replace('/', '.') + " can't be told";
                    } else if (s.why() == null && met(s.id(), needs)) {
                        continue;
                    } else {
                        r = s.why() != null ? "a virtual call isn't certain: " + n.type().replace('/', '.') + "." + n.name() + " " + s.why()
                                : untranslated("it calls " + n.type().replace('/', '.') + "." + n.name() + ", which may run ", s.id(), needs, why);
                    }
                    if (r != null && poison != null && poisonable(world, c)) {
                        poison.putIfAbsent(c, r);
                        allPoison(c, r);
                        continue;
                    }
                    if (r != null) return r;
                }
                for (On on : runs.lambdas()) {
                    String key = on.type(), r;
                    JavaWorld.Selected s = on.selected();
                    if (s == null) {
                        r = "a virtual call isn't certain: whether a lambda of " + world.lambdaInterface(key).replace('/', '.') + " is a " + n.type().replace('/', '.') + " can't be told";
                    } else if (s.why() == null && met(s.id(), needs)) {
                        continue;
                    } else {
                        r = s.why() != null ? "a virtual call isn't certain: on a lambda, " + n.type().replace('/', '.') + "." + n.name() + " " + s.why()
                                : untranslated("it calls " + n.name() + " on a lambda, which may run ", s.id(), needs, why);
                    }
                    if (r != null && poison != null && poisonable(world, key)) {
                        poison.putIfAbsent(key, r);
                        allPoison(key, r);
                        continue;
                    }
                    if (r != null) return r;
                }
                return null;
            }
            case "enums" -> {
                for (String e : inst.enums(world)) {
                    String r = untranslated("it asks an enum's class for its constants, and ", new Id(e, "values", "()[L" + e + ";"), needs, why);
                    if (r != null) return r;
                }
                return null;
            }
            case "services" -> {
                for (String p : inst.providers(world)) {
                    String r = unmet(new Need("init", null, p, null, null), world, needs, why, inst, null);
                    if (r == null) r = untranslated("it makes a service's provider, and ", new Id(p, "<init>", "()V"), needs, why);
                    if (r != null) return "ServiceLoader may make " + p.replace('/', '.') + ": " + r;
                }
                return null;
            }
            case "test" -> {
                return inst.test(n.type(), () -> testWhy(n, world, inst));
            }
            default -> {
                return null;
            }
        }
    }

    /** Why a type test (or an aastore's) isn't certain over every object there can be; null when it is. */
    private static String testWhy(Need n, JavaWorld world, Instances inst) {
        switch (n.kind()) {
            case "test" -> {
                if (n.type().equals("aastore")) {
                    for (String a : inst.arrays()) {
                        if (a.length() == 2) continue;
                        String component = JavaWorld.type(a.substring(1));
                        for (String x : inst.all()) {
                            if (world.subtype(x, component) == null) return "a type test isn't certain: whether " + x + " goes into an array of " + component.replace('/', '.') + " can't be told";
                        }
                    }
                    return null;
                }
                for (String x : inst.all()) {
                    if (world.subtype(x, n.type()) == null) return "a type test isn't certain: whether " + x + " is a " + n.type().replace('/', '.') + " can't be told";
                }
                return null;
            }
            default -> {
                return null;
            }
        }
    }

    /** What a virtual call selects on an array: Object's method (an array's clone isn't modelled yet). */
    static JavaWorld.Selected arraySelects(JavaWorld world, String name, String descriptor) {
        if (name.equals("clone") && descriptor.equals("()Ljava/lang/Object;")) return new JavaWorld.Selected(new Id("[", "clone", descriptor), null);
        if (world.declared(JavaWorld.OBJECT, name, descriptor) == null) return new JavaWorld.Selected(null, "(Object has no " + name + ")");
        return new JavaWorld.Selected(new Id(JavaWorld.OBJECT, name, descriptor), null);
    }

    /** Whether that method is translated and no native: the usual answer, before a reason is written (`untranslated`). */
    private static boolean met(Id id, Map<Id, List<Need>> needs) {
        return needs.containsKey(id) && Library.nativeOf(id) == null;
    }

    private static String untranslated(String said, Id id, Map<Id, List<Need>> needs, Map<Id, String> why) {
        if (Library.nativeOf(id) != null) {
            for (Id c : Library.callsOf(id)) {
                String r = untranslated(said, c, needs, why);
                if (r != null) return r;
            }
            return null;
        }
        if (needs.containsKey(id)) return null;
        return said + id.display() + ", which isn't translated (" + (why.containsKey(id) ? why.get(id) : "it has no body in the jar") + ")";
    }

    // ---- writing ----

    /** The names the methods ask for, and what they name, written once all functions are. */
    static final class Writing implements MethodRust.Names {
        final JavaWorld world;
        final Map<Id, List<Need>> needs;
        final Map<Id, String> functions;
        final Instances inst;
        final Map<String, String> dispatchers = new LinkedHashMap<>();
        final Map<String, String> tests = new LinkedHashMap<>();
        final Map<String, Integer> classIndex = new TreeMap<>();
        final Set<String> inits = new TreeSet<>(), statics = new TreeSet<>(), lambdaNews = new TreeSet<>();
        /** The methods of the lambdas written whose method (or its class's initializer) isn't: they refuse when run. */
        final Set<Id> refusing = new TreeSet<>();
        /** With JavaWorld.refuseWhenRun: each method's instructions that refuse when they run, by pc, with why. */
        final Map<Id, Map<Integer, String>> at = new TreeMap<>();
        /**
         * With JavaWorld.refuseWhenRun: the virtual calls whose dispatcher refuses on some classes (no method written
         * there), by the dispatcher's key, each refusal said as the report says it. A call made from translated code that
         * reaches such a class refuses when it runs, though no instruction of the caller's is listed in {@link #at}.
         */
        final Map<String, Set<String>> refusedCalls = new TreeMap<>();
        /** The methods written that make each virtual call, by its dispatcher's key; {@link #writing}, the one being written. */
        final Map<String, Set<Id>> callers = new TreeMap<>();
        Id writing;

        @Override
        public String refusal(Id method, int pc) {
            Map<Integer, String> of = at.get(method);
            return of == null ? null : of.get(pc);
        }

        Writing(JavaWorld world, Map<Id, List<Need>> needs, Map<Id, String> functions) {
            this.world = world;
            this.needs = needs;
            this.functions = functions;
            this.inst = instances(world, needs);
        }

        final Map<String, String> literals = new LinkedHashMap<>();
        final Set<String> natives = new TreeSet<>();

        final Map<String, String> objectMethodNames = new LinkedHashMap<>();

        @Override
        public String objectMethods(String key) {
            return objectMethodNames.computeIfAbsent(key, k -> "jobject_methods_" + objectMethodNames.size());
        }

        @Override
        public String literal(String text) {
            return literals.computeIfAbsent(text, k -> "jliteral_" + literals.size());
        }

        @Override
        public String function(Id id) {
            Library.Native n = Library.nativeOf(id);
            if (n != null) {
                natives.add(n.name());
                return n.name();
            }
            String name = functions.get(id);
            if (name == null) throw new IllegalStateException(id.display() + " isn't translated");
            return name;
        }

        @Override
        public String dispatcher(String owner, String name, String descriptor) {
            String key = owner + "." + name + descriptor;
            if (writing != null) callers.computeIfAbsent(key, k -> new TreeSet<>()).add(writing);
            return dispatchers.computeIfAbsent(key, k -> "jd_" + dispatchers.size() + "_" + snake(name));
        }

        @Override
        public String typeTest(String type) {
            return tests.computeIfAbsent(type, k -> "jis_" + tests.size());
        }

        int index(String cls) {
            return classIndex.computeIfAbsent(cls, k -> classIndex.size());
        }

        @Override
        public String init(String cls) {
            inits.add(cls);
            return "jinit_" + index(cls);
        }

        @Override
        public String statics(String cls) {
            statics.add(cls);
            return "JSTATICS_" + index(cls);
        }

        @Override
        public int id(String type) {
            return world.id(type);
        }

        @Override
        public String lambdaNew(String key) {
            lambdaNews.add(key);
            return "jlambda_" + world.id(key) + "_new";
        }

        String module(int translated, int methods, int fromModel, Set<String> helpers, String functionText) {
            StringBuilder parts = new StringBuilder();
            // The runtime's exceptions and texts, made from the model's classes: asked for first, as they ask for type tests.
            String worldText = worldRuntime();
            // Lambdas and dispatchers may ask for more of each other, type tests and initializers: written until none is new.
            Set<String> doneLambdas = new TreeSet<>(), doneDispatchers = new TreeSet<>(), doneObjectMethods = new TreeSet<>();
            StringBuilder generated = new StringBuilder();
            for (boolean more = true; more; ) {
                more = false;
                for (String key : new ArrayList<>(inst.lambdas())) {
                    if (doneLambdas.add(key)) {
                        generated.append(lambda(key));
                        more = true;
                    }
                }
                for (String k : new ArrayList<>(dispatchers.keySet())) {
                    if (doneDispatchers.add(k)) {
                        generated.append(dispatch(k));
                        more = true;
                    }
                }
                for (String k : new ArrayList<>(objectMethodNames.keySet())) {
                    if (doneObjectMethods.add(k)) {
                        generated.append(objectMethodsFn(k));
                        more = true;
                    }
                }
            }
            StringBuilder initText = new StringBuilder();
            Set<String> doneInits = new TreeSet<>();
            for (boolean more = true; more; ) {
                more = false;
                for (String c : new ArrayList<>(inits)) if (doneInits.add(c)) {
                    initText.append(initializer(c));
                    more = true;
                }
            }
            StringBuilder staticText = new StringBuilder();
            for (String c : statics) staticText.append(staticStore(c));
            StringBuilder testText = new StringBuilder();
            tests.forEach((type, name) -> testText.append(test(name, type)));
            StringBuilder literalText = new StringBuilder();
            literals.forEach((text, name) -> literalText.append(literal(name, text)));
            StringBuilder nativeText = new StringBuilder();
            // In a fixed order: Map.ofEntries iterates in an order of its own each run.
            for (Map.Entry<String, Library.Native> e : new TreeMap<>(Library.NATIVES).entrySet()) {
                Library.Native n = e.getValue();
                if (!natives.contains(n.name())) continue;
                String text = n.rust();
                List<Id> calls = Library.NATIVE_CALLS.getOrDefault(n.name(), List.of());
                for (int k = 0; k < calls.size(); k++) text = text.replace("{CALL" + k + "}", function(calls.get(k)));
                nativeText.append('\n').append(text);
            }
            if (natives.contains("jnative_float_text") || natives.contains("jnative_double_text")) nativeText.append(Library.NUMBER_TEXT);
            if (natives.stream().anyMatch(Library.UNICODE_NATIVES::contains)) nativeText.append('\n').append(Library.unicodeText());
            if (natives.stream().anyMatch(Library.NUMBER_NATIVES::contains)) nativeText.append('\n').append(Library.numbersText());

            parts.append("// The mod's methods translated from their bytecode by horizon-port-neoforge's own translator, with Java's\n");
            parts.append("// semantics: wrapping int arithmetic, shifts modulo the width, saturating float casts, NaN as each comparison\n");
            parts.append("// treats it, Math's exact results, and StrictMath's (fdlibm's) for its transcendental functions and Math's. Objects\n");
            parts.append("// follow a uniform model: a reference is an Option<Arc<Obj>>, fields are slots, a virtual call matches on the\n");
            parts.append("// object's class. A method returns a Result: what Java throws is an Err holding the exception, an object of the\n");
            parts.append("// library model's (horizon-port-neoforge's lib/, translated here too).\n");
            parts.append("// ").append(translated).append(" of ").append(methods).append(" methods of the mod, and ").append(fromModel)
                    .append(" of the library model; translation.md says why the others aren't.\n");
            int maxId = 0;
            for (int id : world.ids().values()) if (id > maxId) maxId = id;
            parts.append("#[allow(dead_code)]\nconst JCLASS_COUNT: usize = ").append(maxId + 1).append(";\n");
            parts.append(RUNTIME);
            parts.append(CYCLES);
            parts.append(never());
            parts.append(worldText);
            parts.append(accepts());
            for (String h : helpers) parts.append('\n').append("#[allow(dead_code)]\n").append(MethodRust.HELPERS.get(h)).append('\n');
            if (MethodRust.needsFdlibm(helpers)) parts.append('\n').append(MethodRust.fdlibmText());
            if (natives.contains(Library.LOCAL_TIME)) parts.append('\n').append(Library.localTimeText());
            parts.append(staticText).append(initText).append(testText).append(literalText).append(nativeText).append(generated).append(functionText);
            return parts.toString();
        }

        /** The ids of the instantiated types that are subtypes of type. */
        List<Integer> idsOf(String type) {
            List<Integer> out = new ArrayList<>();
            for (String x : inst.all()) {
                Boolean sub = world.subtype(x, type);
                if (sub == null) throw new IllegalStateException("whether " + x + " is a " + type + " can't be told");
                if (sub) out.add(world.id(x));
            }
            out.sort(null);
            return out;
        }

        private static String matches(List<Integer> ids) {
            return ids.isEmpty() ? "false" : "matches!(c, " + String.join(" | ", ids.stream().map(String::valueOf).toList()) + ")";
        }

        String test(String name, String type) {
            return "\n/// Whether an object of class c is a `" + type.replace('/', '.') + "`.\n#[allow(dead_code, unused_variables)]\nfn " + name + "(c: u32) -> bool {\n    "
                    + matches(idsOf(type)) + "\n}\n";
        }

        /** A text constant: its String, interned, made the first time it is asked for. */
        String literal(String name, String text) {
            StringBuilder units = new StringBuilder();
            for (int i = 0; i < text.length(); i++) units.append(i == 0 ? "" : ", ").append((int) text.charAt(i));
            return "\n/// " + MethodRust.rustText(text).replace("\n", " ") + "\n#[allow(dead_code)]\nfn " + name + "() -> Ref {\n    static TEXT: LazyLock<Ref> = LazyLock::new(|| jintern(&["
                    + units + "]));\n    TEXT.clone()\n}\n";
        }

        /** The natives that read the class objects' tables: when one is written, the tables are. */
        static final Set<String> CLASS_NATIVES = Set.of("jnative_object_get_class", "jnative_class_name", "jnative_class_simple_name",
                "jnative_class_canonical_name", "jnative_class_instance", "jnative_class_assignable", "jnative_class_flags", "jnative_class_super",
                "jnative_class_enum_values", "jnative_class_primitive", "jnative_system_arraycopy", "jnative_class_component",
                "jnative_horizon_event_type", "jnative_horizon_subscriber", "jnative_horizon_subscriber_event", "jnative_horizon_bus_subscriber_type",
                "jnative_member_owner", "jnative_member_type", "jnative_member_named");

        /** The class objects' tables, over every type with an id and their supertypes (each given an id here). */
        String classTables() {
            // Every supertype of a type with an id gets one: the tables walk them.
            java.util.Deque<String> todo = new java.util.ArrayDeque<>(world.ids().keySet());
            todo.addAll(List.of(JavaWorld.OBJECT, "java/lang/Cloneable", "java/io/Serializable"));
            for (char k : JavaWorld.PRIMITIVES.toCharArray()) todo.add(JavaWorld.PRIMITIVE + k);
            Set<String> seen = new java.util.HashSet<>();
            while (!todo.isEmpty()) {
                String t = todo.poll();
                if (!seen.add(t)) continue;
                world.id(t);
                if (t.startsWith("[")) {
                    String component = t.substring(1);
                    if (component.length() > 1) todo.add(JavaWorld.type(component));
                } else if (t.startsWith(JavaWorld.LAMBDA)) {
                    todo.add(world.lambdaInterface(t));
                    String first = lambdaFirstParameter(world, t);
                    if (first != null) todo.add(first);
                } else {
                    ClassData c = world.knownClass(t);
                    if (c == null) continue;
                    if (c.superName != null) todo.add(c.superName);
                    todo.addAll(c.interfaces);
                }
            }
            Map<String, Integer> ids = new TreeMap<>(world.ids());
            StringBuilder sup = new StringBuilder(), ifs = new StringBuilder(), comp = new StringBuilder(), flags = new StringBuilder(),
                    simple = new StringBuilder(), canonical = new StringBuilder();
            for (Map.Entry<String, Integer> e : ids.entrySet()) {
                String t = e.getKey();
                int id = e.getValue();
                int f = 0;
                if (t.startsWith(JavaWorld.PRIMITIVE)) {
                    f = 8;
                } else if (t.startsWith("[")) {
                    f = 4;
                    String component = t.substring(1);
                    if (component.length() > 1) comp.append("        ").append(id).append(" => ").append(world.id(JavaWorld.type(component))).append(",\n");
                    sup.append("        ").append(id).append(" => ").append(world.id(JavaWorld.OBJECT)).append(",\n");
                } else if (t.startsWith(JavaWorld.LAMBDA)) {
                    sup.append("        ").append(id).append(" => ").append(world.id(JavaWorld.OBJECT)).append(",\n");
                    ifs.append("        ").append(id).append(" => &[").append(world.id(world.lambdaInterface(t))).append("],\n");
                    if (world.jar.contains(t.substring(JavaWorld.LAMBDA.length(), t.indexOf('#')))) f |= 16;
                } else {
                    ClassData c = world.knownClass(t);
                    if (c != null) {
                        if ((c.access & ClassData.INTERFACE) != 0) f |= 1;
                        if (world.enumClass(t)) f |= 2;
                        if (world.jar.contains(t)) f |= 16;
                        if (c.superName != null && (c.access & ClassData.INTERFACE) == 0) sup.append("        ").append(id).append(" => ").append(world.id(c.superName)).append(",\n");
                        if (!c.interfaces.isEmpty()) {
                            List<String> list = new ArrayList<>();
                            for (String i : c.interfaces) list.add(String.valueOf(world.id(i)));
                            ifs.append("        ").append(id).append(" => &[").append(String.join(", ", list)).append("],\n");
                        }
                    }
                }
                if (f != 0) flags.append("        ").append(id).append(" => ").append(f).append(",\n");
                simple.append("        ").append(id).append(" => ").append(MethodRust.rustText(simpleName(t))).append(",\n");
                String can = canonicalName(t);
                if (can != null) canonical.append("        ").append(id).append(" => Some(").append(MethodRust.rustText(can)).append("),\n");
            }
            StringBuilder lambdaFirst = new StringBuilder();
            for (Map.Entry<String, Integer> e : ids.entrySet()) {
                if (!e.getKey().startsWith(JavaWorld.LAMBDA)) continue;
                String first = lambdaFirstParameter(world, e.getKey());
                if (first != null) lambdaFirst.append("        ").append(e.getValue()).append(" => ").append(world.id(first)).append(",\n");
            }
            StringBuilder primitives = new StringBuilder();
            for (char k : JavaWorld.PRIMITIVES.toCharArray()) primitives.append("        b'").append(k).append("' => ").append(world.id(JavaWorld.PRIMITIVE + k)).append(",\n");
            StringBuilder enums = new StringBuilder();
            for (String e : inst.enums(world)) {
                String fn = functions.get(new Id(e, "values", "()[L" + e + ";"));
                if (fn != null) enums.append("        ").append(world.id(e)).append(" => ").append(fn).append("(),\n");
            }
            JavaWorld.FieldAt idSlot = world.field(MethodRust.CLASS, "id", "I", false);
            if (idSlot.why() != null) throw new IllegalStateException("the library model's Class has no id field");
            JavaWorld.Counts classCounts = world.counts(MethodRust.CLASS);
            return "\n// ---- class objects: one for each type, and their tables ----\n"
                    + "#[allow(dead_code)]\nconst JCLASS: u32 = " + world.id(MethodRust.CLASS) + ";\n"
                    + "#[allow(dead_code)]\nconst JCLASS_COUNTS: (usize, usize, usize, usize) = (" + classCounts.i() + ", " + classCounts.j() + ", " + classCounts.f() + ", " + classCounts.a() + ");\n"
                    + "#[allow(dead_code)]\nconst JOBJECT: u32 = " + world.id(JavaWorld.OBJECT) + ";\n"
                    + "#[allow(dead_code)]\nconst JCLONEABLE: u32 = " + world.id("java/lang/Cloneable") + ";\n"
                    + "#[allow(dead_code)]\nconst JSERIALIZABLE: u32 = " + world.id("java/io/Serializable") + ";\n"
                    + "\n/// A class's superclass (0: none, an interface, Object).\n#[allow(dead_code)]\nfn jclass_super(c: u32) -> u32 {\n    match c {\n" + sup + "        _ => 0,\n    }\n}\n"
                    + "\n/// A type's direct interfaces.\n#[allow(dead_code)]\nfn jclass_interfaces(c: u32) -> &'static [u32] {\n    match c {\n" + ifs + "        _ => &[],\n    }\n}\n"
                    + "\n/// An array of references' component type (0: not one).\n#[allow(dead_code)]\nfn jclass_component(c: u32) -> u32 {\n    match c {\n" + comp + "        _ => 0,\n    }\n}\n"
                    + "\n/// 1: an interface, 2: an enum's own class, 4: an array, 8: a primitive type or void, 16: the mod's (its loader's).\n#[allow(dead_code)]\nfn jclass_flags(c: u32) -> i32 {\n    match c {\n" + flags + "        _ => 0,\n    }\n}\n"
                    + "\n/// getSimpleName.\n#[allow(dead_code)]\nfn jclass_simple(c: u32) -> &'static str {\n    match c {\n" + simple + "        _ => \"?\",\n    }\n}\n"
                    + "\n/// getCanonicalName (None for a local or anonymous class, a lambda's).\n#[allow(dead_code)]\nfn jclass_canonical(c: u32) -> Option<&'static str> {\n    match c {\n" + canonical + "        _ => None,\n    }\n}\n"
                    + "\n/// A lambda's first parameter's type, as its site instantiates it (0: none, or not a class): what NeoForge's bus\n/// reads of a listener given without its event's class.\n#[allow(dead_code)]\nfn jlambda_first_parameter(c: u32) -> u32 {\n    match c {\n" + lambdaFirst + "        _ => 0,\n    }\n}\n"
                    + "\n/// The id of a primitive type or void, from its descriptor.\n#[allow(dead_code)]\nfn jclass_primitive(descriptor: i32) -> u32 {\n    match descriptor as u8 {\n" + primitives + "        _ => 0,\n    }\n}\n"
                    + "\n/// An enum's values(), from its class's id; null for any other type.\n#[allow(dead_code)]\nfn jenum_values(c: u32) -> JR<Ref> {\n    match c {\n" + enums + "        _ => Ok(None),\n    }\n}\n"
                    + """

                    /// Whether an object of type a is one of type t (Class.isInstance, isAssignableFrom).
                    #[allow(dead_code)]
                    fn jinstance_of(t: u32, a: u32) -> bool {
                        if a == t {
                            return true;
                        }
                        if jclass_flags(a) & 8 != 0 || jclass_flags(t) & 8 != 0 {
                            return false;
                        }
                        if t == JOBJECT {
                            return true;
                        }
                        if jclass_flags(a) & 4 != 0 {
                            if jclass_flags(t) & 4 == 0 {
                                return t == JCLONEABLE || t == JSERIALIZABLE;
                            }
                            let (ca, ct) = (jclass_component(a), jclass_component(t));
                            return ca != 0 && ct != 0 && jinstance_of(ct, ca);
                        }
                        let mut todo = vec![a];
                        let mut seen = Vec::new();
                        while let Some(c) = todo.pop() {
                            if c == t {
                                return true;
                            }
                            if seen.contains(&c) {
                                continue;
                            }
                            seen.push(c);
                            let s = jclass_super(c);
                            if s != 0 {
                                todo.push(s);
                            }
                            todo.extend_from_slice(jclass_interfaces(c));
                        }
                        false
                    }

                    /// The one class object of a type.
                    #[allow(dead_code)]
                    #[inline]
                    fn jclass_object(c: u32) -> Ref {
                        static OBJECTS: LazyLock<Box<[OnceLock<Ref>]>> = LazyLock::new(|| (0..JCLASS_COUNT).map(|_| OnceLock::new()).collect());
                        OBJECTS[c as usize]
                            .get_or_init(|| {
                                let o = jnew(JCLASS, JCLASS_COUNTS.0, JCLASS_COUNTS.1, JCLASS_COUNTS.2, JCLASS_COUNTS.3);
                                jset_i(&o, JCLASS_ID, c as i32);
                                o
                            })
                            .clone()
                    }
                    """
                    + "#[allow(dead_code)]\nconst JCLASS_ID: usize = " + idSlot.slot() + ";\n";
        }

        /** getSimpleName, as the JDK gives it from the InnerClasses attribute. */
        String simpleName(String t) {
            if (t.startsWith(JavaWorld.PRIMITIVE)) return primitiveName(t.charAt(JavaWorld.PRIMITIVE.length()));
            if (t.startsWith("[")) {
                String component = t.substring(1);
                return (component.length() == 1 ? primitiveName(component.charAt(0)) : simpleName(JavaWorld.type(component))) + "[]";
            }
            if (t.startsWith(JavaWorld.LAMBDA)) {
                String name = t.substring(JavaWorld.LAMBDA.length(), t.indexOf('#')) + "$$Lambda";
                return name.substring(name.lastIndexOf('/') + 1);
            }
            ClassData c = world.knownClass(t);
            if (c != null && c.nested) return c.innerName == null ? "" : c.innerName;
            return t.substring(t.lastIndexOf('/') + 1);
        }

        /** getCanonicalName: null for a local or anonymous class, a lambda's, or an array of one. */
        String canonicalName(String t) {
            if (t.startsWith(JavaWorld.PRIMITIVE)) return primitiveName(t.charAt(JavaWorld.PRIMITIVE.length()));
            if (t.startsWith("[")) {
                String component = t.substring(1);
                if (component.length() == 1) return primitiveName(component.charAt(0)) + "[]";
                String c = canonicalName(JavaWorld.type(component));
                return c == null ? null : c + "[]";
            }
            if (t.startsWith(JavaWorld.LAMBDA)) return null;
            ClassData c = world.knownClass(t);
            if (c != null && c.nested) {
                if (c.outerName == null || c.innerName == null) return null;
                String outer = canonicalName(c.outerName);
                return outer == null ? null : outer + "." + c.innerName;
            }
            return t.replace('/', '.');
        }

        private static String primitiveName(char k) {
            return switch (k) {
                case 'Z' -> "boolean";
                case 'B' -> "byte";
                case 'C' -> "char";
                case 'S' -> "short";
                case 'I' -> "int";
                case 'J' -> "long";
                case 'F' -> "float";
                case 'V' -> "void";
                default -> "double";
            };
        }

        /**
         * ServiceLoader's tables: by service class id, how many providers the jar lists, their names, and each made as
         * `new` makes it (its class initialized, then its constructor without parameters). A service whose providers
         * can't be made (JavaWorld.providers) has none here: -1, refused.
         */
        String serviceTables() {
            StringBuilder count = new StringBuilder(), names = new StringBuilder(), make = new StringBuilder();
            for (String service : world.services.keySet()) {
                List<String> providers = inst.services(world).contains(service) ? world.providers(service) : null;
                boolean all = providers != null;
                if (all) for (String p : providers) if (functions.get(new Id(p, "<init>", "()V")) == null) all = false;
                if (!all) {
                    if (world.jar.contains(service) || world.isCarried(service)) count.append("        ").append(world.id(service)).append(" => -1,\n");
                    continue;
                }
                int s = world.id(service);
                count.append("        ").append(s).append(" => ").append(providers.size()).append(",\n");
                for (int i = 0; i < providers.size(); i++) {
                    String p = providers.get(i);
                    names.append("        (").append(s).append(", ").append(i).append(") => ").append(MethodRust.rustText(p.replace('/', '.'))).append(",\n");
                    JavaWorld.Counts pc = world.counts(p);
                    make.append("        (").append(s).append(", ").append(i).append(") => {\n            ").append(init(p)).append("()?;\n            let o = jnew(")
                            .append(world.id(p)).append(", ").append(pc.i()).append(", ").append(pc.j()).append(", ").append(pc.f()).append(", ").append(pc.a()).append(");\n            ").append(functions.get(new Id(p, "<init>", "()V")))
                            .append("(&o)?;\n            Ok(o)\n        }\n");
                }
            }
            return "\n// ---- ServiceLoader: the providers the jar lists (META-INF/services) ----\n"
                    + "\n/// How many providers of a service the jar lists (none for one of the jar's it has no file for); -1 when that isn't known.\n#[allow(dead_code)]\nfn jservice_count(c: u32) -> i32 {\n    match c {\n" + count + "        _ => if jclass_flags(c) & 16 != 0 { 0 } else { -1 },\n    }\n}\n"
                    + "\n/// A provider's name.\n#[allow(dead_code)]\nfn jservice_name(c: u32, i: i32) -> &'static str {\n    match (c, i) {\n" + names + "        _ => \"?\",\n    }\n}\n"
                    + "\n/// A provider made.\n#[allow(dead_code)]\nfn jservice_make(c: u32, i: i32) -> JR<Ref> {\n    match (c, i) {\n" + make + "        _ => Ok(None),\n    }\n}\n";
        }

        /** The event bus's priorities, in their order (EventPriority's ordinals). */
        static final List<String> PRIORITIES = List.of("HIGHEST", "HIGH", "NORMAL", "LOW", "LOWEST");

        /**
         * The jar's @SubscribeEvent methods, for the bridge's event bus (HorizonEventBus: register), and its
         * @EventBusSubscriber classes, for FML's registering them (HorizonSubscribers). A method's id is its place among
         * all the jar's, its classes by name, each class's in its class file's order; a class's annotation's members
         * absent are their defaults (read in FML 4.0.45's annotation: both sides, no mod named, the game's bus). The
         * classes come in the order of FML's scan, observed for Mekanism's nine as the reverse of the jar's entries
         * (essais/mekanism/trace-v116), taken so for any jar (its names' order when the entries weren't read): a probe of
         * another jar's order is to do. A method that isn't translated, or a class whose initializer isn't, refuses when
         * called.
         */
        String subscriberTables() {
            StringBuilder ofClass = new StringBuilder(), event = new StringBuilder(), flags = new StringBuilder(), names = new StringBuilder(),
                    calls = new StringBuilder();
            int next = 0;
            for (String c : new TreeSet<>(world.jar)) {
                ClassData data = world.cls(c);
                List<String> ids = new ArrayList<>();
                for (ClassData.Method m : data.methods) {
                    ClassData.Annotation subscribe = m.annotation(Analyzer.SUBSCRIBE);
                    if (subscribe == null) continue;
                    int id = next++;
                    ids.add(String.valueOf(id));
                    List<String> taken = ClassData.parameters(m.descriptor());
                    String type = taken.size() == 1 && taken.get(0).startsWith("L") ? ClassData.internal(taken.get(0)) : null;
                    if (type != null) event.append("        ").append(id).append(" => ").append(world.id(type)).append(",\n");
                    int f = m.isStatic() ? 1 : 0;
                    if (Boolean.TRUE.equals(subscribe.values().get("receiveCanceled"))) f |= 2;
                    int priority = subscribe.values().get("priority") instanceof ClassData.EnumConstant e ? PRIORITIES.indexOf(e.name()) : PRIORITIES.indexOf("NORMAL");
                    if (priority < 0) throw new IllegalStateException(c + "." + m.name() + ": a priority the bus hasn't");
                    f |= priority << 2;
                    flags.append("        ").append(id).append(" => ").append(f).append(",\n");
                    names.append("        ").append(id).append(" => ").append(MethodRust.rustText(c.replace('/', '.') + "." + m.name())).append(",\n");
                    String fn = type == null ? null : functions.get(new Id(c, m.name(), m.descriptor()));
                    String ret = ClassData.returns(m.descriptor());
                    if (fn == null) {
                        String why = type == null ? "doesn't take one event" : "isn't translated";
                        calls.append("        ").append(id).append(" => Err(jexception(JID_UNSUPPORTED, Some(")
                                .append(MethodRust.rustText(c.replace('/', '.') + "." + m.name() + m.descriptor() + " " + why + " (horizon-port-neoforge)")).append("))),\n");
                    } else {
                        calls.append("        ").append(id).append(" => ").append(fn).append(m.isStatic() ? "(event)" : "(target, event)").append(ret.equals("V") ? "" : ".map(|_| ())")
                                .append(",\n");
                    }
                }
                if (!ids.isEmpty()) ofClass.append("        ").append(world.id(c)).append(" => &[").append(String.join(", ", ids)).append("],\n");
            }
            List<String> scan = new ArrayList<>();
            for (String c : world.order) if (world.jar.contains(c) && !scan.contains(c)) scan.add(c);
            for (String c : new TreeSet<>(world.jar)) if (!scan.contains(c)) scan.add(c);
            java.util.Collections.reverse(scan);
            StringBuilder types = new StringBuilder(), busFlags = new StringBuilder(), modids = new StringBuilder(), inits = new StringBuilder();
            int i = 0;
            for (String c : scan) {
                ClassData data = world.cls(c);
                ClassData.Annotation a = data.annotation(Analyzer.SUBSCRIBER);
                if (a == null) continue;
                types.append(world.id(c)).append(", ");
                int f = 0;
                List<Object> sides = a.values().containsKey("value") ? a.list("value") : List.of(new ClassData.EnumConstant("", "CLIENT"), new ClassData.EnumConstant("", "DEDICATED_SERVER"));
                for (Object side : sides) {
                    if (!(side instanceof ClassData.EnumConstant e)) continue;
                    if (e.name().equals("CLIENT")) f |= 1;
                    if (e.name().equals("DEDICATED_SERVER")) f |= 2;
                }
                String modid = a.text("modid");
                if (modid != null && !modid.isEmpty()) {
                    f |= 8;
                    modids.append("        ").append(i).append(" => Some(").append(MethodRust.rustText(modid)).append("),\n");
                }
                busFlags.append("        ").append(i).append(" => ").append(f).append(",\n");
                boolean initialized = !world.initLeaves(c);
                for (String up : world.initOrder(c)) {
                    if (world.declared(up, "<clinit>", "()V") != null && functions.get(new Id(up, "<clinit>", "()V")) == null) initialized = false;
                }
                if (initialized) {
                    inits.append("        ").append(i).append(" => ").append(init(c)).append("(),\n");
                } else {
                    inits.append("        ").append(i).append(" => Err(jexception(JID_UNSUPPORTED, Some(")
                            .append(MethodRust.rustText("initializing " + c.replace('/', '.') + ": its initializer, or a superclass's, isn't translated (horizon-port-neoforge)"))
                            .append("))),\n");
                }
                i++;
            }
            StringBuilder clients = new StringBuilder(), clientIds = new StringBuilder();
            List<String> clientMods = clientMods(world);
            for (int k = 0; k < clientMods.size(); k++) {
                Id made = constructor(world, clientMods.get(k), functions::containsKey);
                clientIds.append(k == 0 ? "" : ", ").append(MethodRust.rustText(modOf(world, clientMods.get(k))));
                clients.append("        ").append(k).append(" => ");
                if (made != null) clients.append("{\n            ").append(making(world, this, functions, made).replace("\n", "\n            ")).append("\n            Ok(())\n        }\n");
                else clients.append("Err(jexception(JID_UNSUPPORTED, Some(").append(MethodRust.rustText(clientMods.get(k).replace('/', '.') + ": what its constructor asks for isn't given here, or it isn't translated (horizon-port-neoforge)")).append("))),\n");
            }
            return "\n// ---- the jar's @SubscribeEvent methods and @EventBusSubscriber classes ----\n"
                    + "\n/// How many @Mod classes it has for a client alone; and one of them made, as the mod's own object is.\n#[allow(dead_code)]\nconst JCLIENT_MODS: i32 = " + clientMods.size() + ";\n"
                    + "/// The mod each is of.\n#[allow(dead_code)]\nconst JCLIENT_MOD_IDS: &[&str] = &[" + clientIds + "];\n"
                    + "#[allow(dead_code, unused_variables)]\nfn jclient_mod(i: i32, bus: &Ref, container: &Ref) -> JR<()> {\n    match i {\n" + clients + "        _ => Ok(()),\n    }\n}\n"
                    + "\n/// The ids of the @SubscribeEvent methods a class declares, in its class file's order.\n#[allow(dead_code)]\nfn jsubscribers(c: u32) -> &'static [i32] {\n    match c {\n"
                    + ofClass + "        _ => &[],\n    }\n}\n"
                    + "\n/// A @SubscribeEvent method's one parameter's class (0: it hasn't one parameter of a class).\n#[allow(dead_code)]\nfn jsubscriber_event(id: i32) -> u32 {\n    match id {\n"
                    + event + "        _ => 0,\n    }\n}\n"
                    + "\n/// 1: static; 2: it takes cancelled events; 4 times its priority's ordinal.\n#[allow(dead_code)]\nfn jsubscriber_flags(id: i32) -> i32 {\n    match id {\n"
                    + flags + "        _ => 0,\n    }\n}\n"
                    + "\n/// Its class's binary name, a dot and its name.\n#[allow(dead_code)]\nfn jsubscriber_name(id: i32) -> &'static str {\n    match id {\n"
                    + names + "        _ => \"?\",\n    }\n}\n"
                    + "\n/// The method called with the event: on target, unless it is static.\n#[allow(dead_code, unused_variables)]\nfn jsubscriber_call(id: i32, target: &Ref, event: &Ref) -> JR<()> {\n    match id {\n"
                    + calls + "        _ => Ok(()),\n    }\n}\n"
                    + "\n/// The jar's @EventBusSubscriber classes, in the order of FML's scan.\n#[allow(dead_code)]\nconst JBUS_SUBSCRIBERS: &[u32] = &[" + types + "];\n"
                    + "\n/// 1: its sides hold the client; 2: the dedicated server; 8: it names a mod.\n#[allow(dead_code)]\nfn jbus_subscriber_flags(i: i32) -> i32 {\n    match i {\n"
                    + busFlags + "        _ => 0,\n    }\n}\n"
                    + "\n/// The mod it names.\n#[allow(dead_code)]\nfn jbus_subscriber_modid(i: i32) -> Option<&'static str> {\n    match i {\n"
                    + modids + "        _ => None,\n    }\n}\n"
                    + "\n/// Its class initialized (Class.forName with initialize true).\n#[allow(dead_code)]\nfn jbus_subscriber_init(i: i32) -> JR<()> {\n    match i {\n"
                    + inits + "        _ => Ok(()),\n    }\n}\n";
        }

        /**
         * The part of the runtime that the model's classes shape: the ids of the exceptions the runtime throws, how
         * their message and cause are kept, how a String keeps its units, each class's name.
         */
        String worldRuntime() {
            // The subscribers' tables first, which give the jar's classes and events ids; then the class objects' tables,
            // which give ids to supertypes, which jclass_name then names.
            String subscribers = natives.stream().anyMatch(n -> n.startsWith("jnative_horizon_subscriber") || n.startsWith("jnative_horizon_bus_subscriber"))
                    ? subscriberTables() : "";
            // So do the members found by their names.
            String members = natives.stream().anyMatch(n -> n.startsWith("jnative_member") || n.startsWith("jnative_scanned")) ? Reflection.tables(world, world.reflection(), id -> {
                ClassData.Method m = world.declared(id.owner(), id.name(), id.descriptor());
                return m.isStatic() || (m.access() & 0x0002) != 0 ? functions.get(id) : dispatcher(id.owner(), id.name(), id.descriptor());
            }, c -> world.initOrder(c).stream().anyMatch(up -> world.declared(up, "<clinit>", "()V") != null) && !world.initLeaves(c) ? init(c) : null) : "";
            String classes = natives.stream().anyMatch(CLASS_NATIVES::contains) ? classTables() : "";
            StringBuilder b = new StringBuilder("\n// ---- the runtime's exceptions and texts, from the library model ----\n");
            b.append(classes);
            b.append(subscribers);
            b.append(members);
            if (natives.stream().anyMatch(n -> n.startsWith("jnative_class_service"))) b.append(serviceTables());
            StringBuilder layouts = new StringBuilder();
            for (Map.Entry<String, String> e : Library.THROWN.entrySet()) {
                b.append("#[allow(dead_code)]\nconst ").append(e.getKey()).append(": u32 = ").append(world.concrete(e.getValue()) ? world.id(e.getValue()) : 0).append(";\n");
                if (world.concrete(e.getValue())) {
                    JavaWorld.Counts c = world.counts(e.getValue());
                    layouts.append("        ").append(e.getKey()).append(" => (").append(c.i()).append(", ").append(c.j()).append(", ").append(c.f()).append(", ").append(c.a()).append("),\n");
                }
            }
            JavaWorld.Counts throwableCounts = world.counts("java/lang/Throwable");
            // Each exception the runtime makes has its class's fields (Throwable's suppressed ones among them).
            b.append("\n/// The field counts of an exception the runtime throws.\n#[allow(dead_code)]\nfn jthrown_counts(class: u32) -> (usize, usize, usize, usize) {\n    match class {\n")
                    .append(layouts).append("        _ => (").append(throwableCounts.i()).append(", ").append(throwableCounts.j()).append(", ").append(throwableCounts.f()).append(", ").append(throwableCounts.a()).append("),\n    }\n}\n");
            String throwable = "java/lang/Throwable";
            JavaWorld.FieldAt message = world.field(throwable, "detailMessage", "Ljava/lang/String;", false);
            JavaWorld.FieldAt cause = world.field(throwable, "cause", "Ljava/lang/Throwable;", false);
            JavaWorld.FieldAt value = world.field(MethodRust.STRING, "value", "[C", false);
            if (message.why() != null || cause.why() != null || value.why() != null) throw new IllegalStateException("the library model lacks Throwable's or String's fields");
            String errorTest = typeTest("java/lang/Error");
            JavaWorld.Counts stringCounts = world.counts(MethodRust.STRING);
            b.append("const JMESSAGE: usize = ").append(message.slot()).append(";\nconst JCAUSE: usize = ").append(cause.slot()).append(";\nconst JVALUE: usize = ")
                    .append(value.slot()).append(";\n");
            b.append("#[allow(dead_code)]\nconst JSTRING: u32 = ").append(world.id(MethodRust.STRING)).append(";\n");
            b.append("#[allow(dead_code)]\nconst JSTRING_COUNTS: (usize, usize, usize, usize) = (").append(stringCounts.i()).append(", ").append(stringCounts.j()).append(", ").append(stringCounts.f()).append(", ").append(stringCounts.a()).append(");\n");
            b.append("\n/// Each class's binary name, as getClass().getName() gives it.\n#[allow(dead_code)]\nfn jclass_name(c: u32) -> &'static str {\n    match c {\n");
            for (Map.Entry<String, Integer> e : new TreeMap<>(world.ids()).entrySet()) {
                String t = e.getKey();
                String shown = t.startsWith(JavaWorld.LAMBDA) ? t.substring(JavaWorld.LAMBDA.length(), t.indexOf('#')).replace('/', '.') + "$$Lambda"
                        : t.startsWith(JavaWorld.PRIMITIVE) ? primitiveName(t.charAt(JavaWorld.PRIMITIVE.length())) : t.replace('/', '.');
                b.append("        ").append(e.getValue()).append(" => ").append(MethodRust.rustText(shown)).append(",\n");
            }
            b.append("        _ => \"?\",\n    }\n}\n");
            b.append("""

                    /// A String of these UTF-16 units: a char array (class 3) in the model's String.
                    #[allow(dead_code)]
                    fn jstring_of(units: &[u16]) -> Ref {
                        let chars = jobject(3, JData::Char(units.iter().map(|u| AtomicU16::new(*u)).collect()));
                        let s = jnew(JSTRING, JSTRING_COUNTS.0, JSTRING_COUNTS.1, JSTRING_COUNTS.2, JSTRING_COUNTS.3);
                        %s(&s, JVALUE, chars);
                        s
                    }

                    #[allow(dead_code)]
                    fn jstring(text: &str) -> Ref {
                        jstring_of(&text.encode_utf16().collect::<Vec<u16>>())
                    }

                    /// Who answers HorizonAsk.ask: set by Horizon's side of the bridge (bridge.rs).
                    #[allow(dead_code)]
                    pub static JWORLD: std::sync::OnceLock<fn(&[u16]) -> Option<Vec<u16>>> = std::sync::OnceLock::new();

                    /// Who answers HorizonAsk.tag, set there too: with a tag of the mod's.
                    #[allow(dead_code)]
                    pub static JTAGS: std::sync::OnceLock<fn(&[u16]) -> JR<Ref>> = std::sync::OnceLock::new();

                    /// A piece of what a screen of the mod's draws (HorizonPieces.draw, HorizonDrawing's kinds): its text's
                    /// UTF-16 units, a stack, the matrix it is drawn under, its places and its numbers.
                    #[allow(dead_code)]
                    pub struct JDraw {
                        pub kind: i32,
                        pub text: Option<Vec<u16>>,
                        pub stack: Ref,
                        pub matrix: Vec<f32>,
                        pub places: Vec<f32>,
                        pub numbers: Vec<i32>,
                    }

                    thread_local! {
                        #[allow(dead_code)]
                        static JDRAWN: std::cell::RefCell<Vec<JDraw>> = const { std::cell::RefCell::new(Vec::new()) };
                    }

                    /// What was drawn on this thread since this was last asked, in its order.
                    #[allow(dead_code)]
                    pub fn jdrawn() -> Vec<JDraw> {
                        JDRAWN.with(|d| std::mem::take(&mut *d.borrow_mut()))
                    }

                    /// Horizon's side of the bridge (HorizonBridge): a Java String from UTF-16 units, as Horizon's NBT
                    /// keeps text.
                    #[allow(dead_code)]
                    pub fn jbridge_string(units: &[u16]) -> Ref {
                        jstring_of(units)
                    }

                    /// A Java String's UTF-16 units; None for null.
                    #[allow(dead_code)]
                    pub fn jbridge_units(s: &Ref) -> Option<Vec<u16>> {
                        if s.is_none() {
                            return None;
                        }
                        jstring_units(s).ok()
                    }

                    /// A String's units.
                    #[allow(dead_code)]
                    fn jstring_units(s: &Ref) -> JR<Vec<u16>> {
                        let chars = %s(s, JVALUE)?;
                        let JData::Char(units) = &jobj(&chars)?.data else { unreachable!() };
                        Ok(units.iter().map(|u| u.load(Ordering::Acquire)).collect())
                    }

                    /// A String as Rust text (unpaired surrogates as U+FFFD).
                    #[allow(dead_code)]
                    fn jstring_text(s: &Ref) -> String {
                        match jstring_units(s) {
                            Ok(units) => String::from_utf16_lossy(&units),
                            Err(_) => "null".to_string(),
                        }
                    }

                    /// One String of each text, the literals' among them (String.intern).
                    #[allow(dead_code)]
                    fn jintern(units: &[u16]) -> Ref {
                        static TABLE: LazyLock<Mutex<std::collections::HashMap<Vec<u16>, Ref>>> = LazyLock::new(|| Mutex::new(std::collections::HashMap::new()));
                        let mut table = jlock(&*TABLE);
                        if let Some(s) = table.get(units) {
                            return s.clone();
                        }
                        let s = jstring_of(units);
                        table.insert(units.to_vec(), s.clone());
                        s
                    }

                    /// An exception the runtime throws, as its constructor with a message would make it: its cause not yet given.
                    #[allow(dead_code)]
                    fn jexception(class: u32, message: Option<&str>) -> Ref {
                        let (ni, nj, nf, na) = jthrown_counts(class);
                        let e = jnew(class, ni, nj, nf, na);
                        jset_a(&e, JMESSAGE, message.map(jstring).unwrap_or(None));
                        jset_a(&e, JCAUSE, e.clone());
                        e
                    }

                    /// A virtual call on an object of a class that the translation didn't count among those it makes: its own error, said
                    /// where it happens.
                    #[allow(dead_code)]
                    #[cold]
                    fn junforeseen<T>(class: u32) -> JR<T> {
                        let why = format!("a virtual call on an object of a class the translation didn't count: {} (horizon-port-neoforge)", jclass_name(class));
                        Err(jexception(JID_UNSUPPORTED, Some(&why)))
                    }

                    /// What naming a class that isn't there throws (MethodRust.absentError), as observed in a server: NoClassDefFoundError
                    /// with the name the instruction gives, caused by the class loader's ClassNotFoundException with the class's binary name.
                    #[allow(dead_code)]
                    fn jno_class(named: &str, binary: &str) -> Ref {
                        let cause = jexception(JID_CLASS_NOT_FOUND, Some(binary));
                        jset_a(&cause, JCAUSE, None);
                        let e = jexception(JID_NO_CLASS, Some(named));
                        jset_a(&e, JCAUSE, cause);
                        e
                    }

                    /// What a class initializer threw, as the JVM hands it on: an Error as it is, anything else in an ExceptionInInitializerError.
                    #[allow(dead_code)]
                    fn jinit_failed(e: Ref) -> Ref {
                        if jinstanceof(&e, %s) == 1 {
                            return e;
                        }
                        let x = jexception(JID_INITIALIZER, None);
                        jset_a(&x, JMESSAGE, None);
                        jset_a(&x, JCAUSE, e);
                        x
                    }

                    /// An exception as a line: its class, and its message when it has one; then what brought it about, and what that.
                    #[allow(dead_code)]
                    pub fn jdescribe(e: &Ref) -> String {
                        let (mut said, mut now) = (String::new(), e.clone());
                        for _ in 0..8 {
                            let Some(o) = now else { break };
                            let message = o.jref_at(JMESSAGE);
                            let cause = o.jref_at(JCAUSE);
                            if !said.is_empty() {
                                said.push_str(", caused by ");
                            }
                            said.push_str(jclass_name(o.class));
                            if let Some(m) = message {
                                said.push_str(": ");
                                said.push_str(&jstring_text(&Some(m)));
                            }
                            // An exception with none is its own.
                            now = match cause {
                                Some(c) if !std::sync::Arc::ptr_eq(&c, &o) => Some(c),
                                _ => None,
                            };
                        }
                        if said.is_empty() { "null".to_string() } else { said }
                    }
                    """.formatted(value.once() ? "jset_af" : "jset_a", value.once() ? "jget_af" : "jget_a", errorTest));
            return b.toString();
        }

        /** What aastore lets into each array of references: the instances of its component type. */
        String accepts() {
            StringBuilder b = new StringBuilder("\n/// Whether an array of class `array` takes an object of class `value` (aastore's ArrayStoreException).\n");
            b.append("#[allow(dead_code, unused_variables)]\nfn jaccepts(array: u32, value: u32) -> bool {\n    let c = value;\n    match array {\n");
            // Only where a translated method stores into an array of references: then each answer is certain (settle).
            boolean stores = needs.values().stream().flatMap(List::stream).anyMatch(n -> n.kind().equals("test") && n.type().equals("aastore"));
            for (String a : stores ? inst.arrays() : Set.<String>of()) {
                if (a.length() == 2) continue;
                b.append("        ").append(world.id(a)).append(" => ").append(matches(idsOf(JavaWorld.type(a.substring(1))))).append(",\n");
            }
            b.append("        _ => true,\n    }\n}\n");
            return b.toString();
        }

        /**
         * The types none of whose objects can hold, however far, one of its own type: a text, a number, a position. The
         * collector needn't note them. A field may hold any object there is of its type's, so one of Object's keeps a type out.
         */
        String never() {
            Map<String, List<String>> holds = new LinkedHashMap<>();
            for (String t : inst.all()) {
                List<String> all = new ArrayList<>();
                if (t.startsWith("[")) {
                    all.add(t.substring(1));
                } else if (t.startsWith(JavaWorld.LAMBDA)) {
                    ClassData.LambdaSite site = world.lambdas.get(t);
                    if (site == null) continue;
                    all.addAll(ClassData.parameters(site.site()));
                } else {
                    for (String c = t; c != null && !c.equals(JavaWorld.OBJECT); ) {
                        ClassData data = world.cls(c);
                        if (data == null) {
                            all.add("Ljava/lang/Object;");
                            break;
                        }
                        for (ClassData.Field f : data.fields) if (!f.isStatic()) all.add(f.descriptor());
                        c = data.superName;
                    }
                }
                holds.put(t, all.stream().filter(d -> JavaWorld.kind(d) == 'A').distinct().toList());
            }
            Set<String> never = new java.util.HashSet<>(), others = new java.util.LinkedHashSet<>(holds.keySet());
            for (boolean more = true; more; ) {
                more = false;
                Map<String, Boolean> fine = new HashMap<>();
                for (java.util.Iterator<String> i = others.iterator(); i.hasNext(); ) {
                    String t = i.next();
                    boolean all = true;
                    for (String d : holds.get(t)) {
                        Boolean known = fine.get(d);
                        if (known == null) {
                            String type = JavaWorld.type(d);
                            known = !type.equals(JavaWorld.OBJECT) && others.stream().allMatch(o -> Boolean.FALSE.equals(world.subtype(o, type)));
                            fine.put(d, known);
                        }
                        if (!known) {
                            all = false;
                            break;
                        }
                    }
                    if (!all) continue;
                    never.add(t);
                    i.remove();
                    more = true;
                }
            }
            java.util.BitSet bits = new java.util.BitSet();
            for (String t : never) bits.set(world.id(t));
            StringBuilder b = new StringBuilder("\n/// Whether no object of class c can hold, however far, one of its own class: the collector needn't note it (a bit for each id).\n#[allow(dead_code)]\nfn jnever(c: u32) -> bool {\n    static BITS: &[u64] = &[");
            long[] words = bits.toLongArray();
            for (int k = 0; k < words.length; k++) b.append(k == 0 ? "" : k % 8 == 0 ? ",\n        " : ", ").append("0x").append(Long.toHexString(words[k]));
            return b.append("];\n    BITS.get((c >> 6) as usize).is_some_and(|w| w >> (c & 63) & 1 == 1)\n}\n").toString();
        }

        /** A negative literal without the parentheses it has as an operand: a whole argument needs none. */
        static String bare(String literal) {
            return literal.startsWith("(-") && literal.endsWith(")") && literal.indexOf('(', 1) < 0 ? literal.substring(1, literal.length() - 1) : literal;
        }

        String staticStore(String c) {
            StringBuilder b = new StringBuilder("\n/// The static fields of `" + c.replace('/', '.') + "`, as prepared before it initializes.\n");
            b.append("static JSTATICS_").append(index(c)).append(": LazyLock<JStatics> = LazyLock::new(|| JStatics { i: Box::new([");
            List<String> is = new ArrayList<>(), js = new ArrayList<>(), fs = new ArrayList<>(), as = new ArrayList<>();
            for (ClassData.Field f : world.statics(c)) {
                char k = JavaWorld.kind(f.descriptor());
                Object constant = f.constant();
                switch (k) {
                    case 'I' -> is.add("AtomicU32::new(" + (constant instanceof Number n ? bare(MethodRust.literal(n.intValue())) + " as u32" : "0") + ")");
                    case 'F' -> is.add("AtomicU32::new(" + (constant instanceof Number n ? "f32::to_bits(" + bare(MethodRust.literal(n.floatValue())) + ")" : "0") + ")");
                    case 'J' -> js.add("AtomicU64::new(" + (constant instanceof Number n ? bare(MethodRust.literal(n.longValue())) + " as u64" : "0") + ")");
                    case 'D' -> js.add("AtomicU64::new(" + (constant instanceof Number n ? "f64::to_bits(" + bare(MethodRust.literal(n.doubleValue())) + ")" : "0") + ")");
                    default -> {
                        if (world.onceField(c, f)) fs.add(constant instanceof String text ? "OnceLock::from(" + literal(text) + "())" : "OnceLock::new()");
                        else as.add(constant instanceof String text ? literal(text) + "()" : "None");
                    }
                }
            }
            b.append(String.join(", ", is)).append("]), j: Box::new([").append(String.join(", ", js))
                    .append("]), f: Box::new([").append(String.join(", ", fs))
                    .append("]), a: Mutex::new(Box::new([").append(String.join(", ", as)).append("])) });\n");
            return b.toString();
        }

        String initializer(String c) {
            int n = index(c);
            StringBuilder b = new StringBuilder("\n/// `" + c.replace('/', '.') + "` initialized once, its superclass first (JVMS 5.5).\n");
            b.append("static JINIT_").append(n).append(": JInit = JInit::new();\n#[allow(dead_code)]\n#[inline]\nfn jinit_").append(n).append("() -> JR<()> {\n    jinit(&JINIT_").append(n)
                    .append(", ").append(MethodRust.rustText(c.replace('/', '.'))).append(", || {\n");
            ClassData data = world.cls(c);
            if (data.superName != null && world.cls(data.superName) != null && (data.access & ClassData.INTERFACE) == 0) {
                b.append("        ").append(init(data.superName)).append("()?;\n");
            }
            if (world.declared(c, "<clinit>", "()V") != null) b.append("        ").append(function(new Id(c, "<clinit>", "()V"))).append("()?;\n");
            b.append("        Ok(())\n    })\n}\n");
            return b.toString();
        }

        /** A dispatcher: the method each instantiated class selects, by its class id. */
        String dispatch(String key) {
            String name = dispatchers.get(key);
            int paren = key.indexOf('(');
            String head = key.substring(0, paren), descriptor = key.substring(paren);
            String owner = head.substring(0, head.lastIndexOf('.')), method = head.substring(head.lastIndexOf('.') + 1);
            List<String> params = ClassData.parameters(descriptor);
            String r = ClassData.returns(descriptor);
            StringBuilder sig = new StringBuilder("this: &Ref"), args = new StringBuilder("this");
            for (int k = 0; k < params.size(); k++) {
                sig.append(", a").append(k).append(": ").append(MethodRust.rustParam(params.get(k)));
                args.append(", a").append(k);
            }
            Map<String, List<Integer>> arms = new TreeMap<>();
            // With JavaWorld.refuseWhenRun: the classes on which the call selects no method written, refusing there.
            Map<String, List<Integer>> refused = new TreeMap<>();
            String called = owner.replace('/', '.') + "." + method + descriptor;
            for (String a : inst.arrays()) {
                if (!Boolean.TRUE.equals(world.subtype(a, owner))) continue;
                JavaWorld.Selected sel = arraySelects(world, method, descriptor);
                if (world.refuseWhenRun && !written(sel.id())) {
                    refused.computeIfAbsent(called + " on an array: " + (sel.why() != null ? sel.why() : "the method isn't written"), x -> new ArrayList<>()).add(world.id(a));
                    continue;
                }
                arms.computeIfAbsent(function(sel.id()), x -> new ArrayList<>()).add(world.id(a));
            }
            for (String c : inst.classes()) {
                if (!Boolean.TRUE.equals(world.subtype(c, owner))) continue;
                JavaWorld.Selected sel = world.select(c, method, descriptor);
                if (world.refuseWhenRun && !written(sel.id())) {
                    refused.computeIfAbsent(called + " on " + c.replace('/', '.') + ": " + (sel.why() != null ? sel.why() : unwrittenWhy(sel.id())), x -> new ArrayList<>()).add(world.id(c));
                    continue;
                }
                arms.computeIfAbsent(function(sel.id()), x -> new ArrayList<>()).add(world.id(c));
            }
            for (String l : inst.lambdas()) {
                if (!Boolean.TRUE.equals(world.subtype(l, owner))) continue;
                ClassData.LambdaSite site = world.lambdas.get(l);
                String target;
                if (site.samName().equals(method) && site.erased().equals(descriptor)) {
                    target = "jlambda_" + world.id(l) + "_call";
                } else {
                    JavaWorld.Selected sel = world.selectOnLambda(l, method, descriptor);
                    if (world.refuseWhenRun && !written(sel.id())) {
                        refused.computeIfAbsent(called + " on a lambda: " + (sel.why() != null ? sel.why() : "the method isn't written"), x -> new ArrayList<>()).add(world.id(l));
                        continue;
                    }
                    target = function(sel.id());
                }
                arms.computeIfAbsent(target, x -> new ArrayList<>()).add(world.id(l));
            }
            StringBuilder b = new StringBuilder("\n/// `" + owner.replace('/', '.') + "." + method + descriptor + "`, called virtually: the method each class selects.\n");
            b.append("#[allow(dead_code, non_snake_case, unused_variables)]\nfn ").append(name).append('(').append(sig).append(") -> JR<").append(r.equals("V") ? "()" : MethodRust.rust(r)).append("> {\n");
            b.append("    match jclass(&this)? {\n");
            arms.forEach((target, ids) -> b.append("        ").append(String.join(" | ", ids.stream().sorted().map(String::valueOf).toList())).append(" => ")
                    .append(target).append('(').append(args).append("),\n"));
            refused.forEach((why, ids) -> b.append("        ").append(String.join(" | ", ids.stream().sorted().map(String::valueOf).toList()))
                    .append(" => Err(jexception(JID_UNSUPPORTED, Some(").append(MethodRust.rustText("a virtual call selects no translated method: " + why + " (horizon-port-neoforge)"))
                    .append("))),\n"));
            for (String why : refused.keySet()) refusedCalls.computeIfAbsent(key, k -> new TreeSet<>()).add("`" + called + "`" + why.substring(called.length()));
            // Every class there may be has its arm. With refuseWhenRun, one the translation didn't count refuses all the same,
            // where it is called: a panic would stop the mod's thread.
            b.append(world.refuseWhenRun ? "        c => junforeseen(c),\n    }\n}\n" : "        _ => unreachable!(),\n    }\n}\n");
            return b.toString();
        }

        /** Whether a method selected is written (or is a native of the model's), so a dispatcher's arm can call it. */
        boolean written(Id id) {
            return id != null && (functions.containsKey(id) || Library.nativeOf(id) != null || id.owner().equals("["));
        }

        private String unwrittenWhy(Id id) {
            if (id != null && world.isOpen(id.owner())) {
                ClassData.Method m = world.declared(id.owner(), id.name(), id.descriptor());
                if (m != null && m.body() == null && (m.access() & 0x0100) != 0) return "it is a native method";
            }
            return "the method isn't written";
        }

        /** A record's equals, hashCode or toString, as ObjectMethods.bootstrap makes it. */
        String objectMethodsFn(String key) {
            MethodRust.ObjectMethodsSite site = world.objectMethods.get(key);
            String name = objectMethodNames.get(key);
            StringBuilder b = new StringBuilder("\n/// The record `" + site.record().replace('/', '.') + "`'s " + site.method() + ", as ObjectMethods makes it.\n");
            b.append("#[allow(dead_code, non_snake_case, unused_parens, unused_variables, unused_mut)]\n");
            List<JavaWorld.FieldAt> fields = site.fields();
            switch (site.method()) {
                case "toString" -> {
                    String simple = site.record().substring(site.record().lastIndexOf('/') + 1);
                    simple = simple.substring(simple.lastIndexOf('$') + 1).replaceFirst("^[0-9]+", "");
                    List<String> pieces = new ArrayList<>();
                    StringBuilder text = new StringBuilder(simple).append('[');
                    for (int k = 0; k < fields.size(); k++) {
                        text.append(k == 0 ? "" : ", ").append(site.names().get(k)).append('=');
                        pieces.add(literal(text.toString()) + "()");
                        text.setLength(0);
                        JavaWorld.FieldAt f = fields.get(k);
                        String value = (f.once() ? "jget_af" : MethodRust.read("jget", f.kind())) + "(this, " + f.slot() + ")?";
                        String d = f.descriptor().length() == 1 && (f.descriptor().equals("B") || f.descriptor().equals("S")) ? "I" : f.descriptor();
                        String arg = f.kind() == 'A' ? "&" + value : Writing.toEdge(d, value);
                        pieces.add(function(MethodRust.textOf(f.descriptor())) + "(" + arg + ")?");
                    }
                    text.append(']');
                    pieces.add(literal(text.toString()) + "()");
                    b.append("fn ").append(name).append("(this: &Ref) -> JR<Ref> {\n");
                    b.append("    let parts = jnewarray(").append(world.id("[Ljava/lang/String;")).append(", b'A', ").append(pieces.size()).append(")?;\n");
                    for (int k = 0; k < pieces.size(); k++) b.append("    japut_a(&parts, ").append(k).append(", ").append(pieces.get(k)).append(")?;\n");
                    b.append("    ").append(function(MethodRust.CONCAT)).append("(&parts)\n}\n");
                }
                case "hashCode" -> {
                    b.append("fn ").append(name).append("(this: &Ref) -> JR<i32> {\n    let mut h: i32 = 0;\n");
                    for (JavaWorld.FieldAt f : fields) {
                        String value = (f.once() ? "jget_af" : MethodRust.read("jget", f.kind())) + "(this, " + f.slot() + ")?";
                        String arg = f.kind() == 'A' ? "&" + value : Writing.toEdge(f.descriptor(), value);
                        b.append("    h = h.wrapping_mul(31).wrapping_add(").append(function(MethodRust.hashOf(f.descriptor()))).append('(')
                                .append(arg).append(")?);\n");
                    }
                    b.append("    Ok(h)\n}\n");
                }
                default -> {
                    b.append("fn ").append(name).append("(this: &Ref, o: &Ref) -> JR<bool> {\n");
                    b.append("    if jinstanceof(o, ").append(typeTest(site.record())).append(") == 0 {\n        return Ok(false);\n    }\n");
                    for (JavaWorld.FieldAt f : fields) {
                        String g = f.once() ? "jget_af" : MethodRust.read("jget", f.kind());
                        String mine = g + "(this, " + f.slot() + ")?", theirs = g + "(o, " + f.slot() + ")?";
                        JarRust.Id eq = MethodRust.equalsOf(f.descriptor());
                        String differs = eq == null ? mine + " != " + theirs
                                : f.kind() == 'A' ? "!" + function(eq) + "(&" + mine + ", &" + theirs + ")?"
                                : function(eq) + "(" + mine + ", " + theirs + ")? != 0";
                        b.append("    if ").append(differs).append(" {\n        return Ok(false);\n    }\n");
                    }
                    b.append("    Ok(true)\n}\n");
                }
            }
            return b.toString();
        }

        /** A lambda's class: made with its captured values, run through its interface's method. */
        String lambda(String key) {
            ClassData.LambdaSite site = world.lambdas.get(key);
            int id = world.id(key);
            List<String> captured = ClassData.parameters(site.site());
            List<String> sam = ClassData.parameters(site.erased());
            Id impl = new Id(site.owner(), site.name(), site.descriptor());
            // A private method (an interface's own lambda body among them) isn't selected: it is called as it is.
            ClassData.Method target = world.declared(site.owner(), site.name(), site.descriptor());
            boolean direct = target != null && (target.access() & 0x0002) != 0;
            int kind = direct && (site.kind() == 5 || site.kind() == 9) ? 7 : site.kind();
            boolean runs = runs(site, kind, impl);
            int ni = 0, nj = 0, na = 0;
            int[] capSlot = new int[captured.size()];
            for (int k = 0; k < captured.size(); k++) {
                capSlot[k] = switch (JavaWorld.kind(captured.get(k))) {
                    case 'I', 'F' -> ni++;
                    case 'J', 'D' -> nj++;
                    default -> na++;
                };
            }
            StringBuilder b = new StringBuilder("\n/// A lambda of `" + JavaWorld.type(ClassData.returns(site.site())).replace('/', '.')
                    + (runs ? "` that runs `" : "` that would run `") + site.owner().replace('/', '.') + "." + site.name() + site.descriptor()
                    + (runs ? "`.\n" : "`, which isn't translated: it refuses when run.\n"));
            b.append("#[allow(dead_code, non_snake_case, unused_parens)]\nfn jlambda_").append(id).append("_new(");
            for (int k = 0; k < captured.size(); k++) b.append(k == 0 ? "" : ", ").append("c").append(k).append(": ").append(MethodRust.rust(captured.get(k)));
            b.append(") -> Ref {\n    let o = jnew(").append(id).append(", ").append(ni).append(", ").append(nj).append(", 0, ").append(na).append(");\n");
            for (int k = 0; k < captured.size(); k++) {
                char held = JavaWorld.kind(captured.get(k));
                b.append("    ").append(MethodRust.read("jset", held)).append("(&o, ").append(capSlot[k]).append(", ").append(fromEdge(captured.get(k), "c" + k)).append(");\n");
            }
            b.append("    o\n}\n");

            String r = ClassData.returns(site.erased());
            b.append("#[allow(dead_code, non_snake_case, unused_variables, unused_parens)]\nfn jlambda_").append(id).append("_call(this: &Ref");
            for (int k = 0; k < sam.size(); k++) b.append(", a").append(k).append(": ").append(MethodRust.rustParam(sam.get(k)));
            b.append(") -> JR<").append(r.equals("V") ? "()" : MethodRust.rust(r)).append("> {\n");
            if (!runs) {
                // Made all the same, it refuses when run, naming what it would run.
                refusing.add(impl);
                b.append("    Err(jexception(JID_UNSUPPORTED, Some(").append(MethodRust.rustText("a lambda's method isn't translated: "
                        + impl.display() + " (horizon-port-neoforge)")).append(")))\n}\n");
                return b.toString();
            }
            List<String> given = new ArrayList<>(), types = new ArrayList<>();
            List<Boolean> borrowed = new ArrayList<>();
            for (int k = 0; k < captured.size(); k++) {
                char held = JavaWorld.kind(captured.get(k));
                b.append("    let c").append(k).append(": ").append(MethodRust.rust(captured.get(k))).append(" = ")
                        .append(toEdge(captured.get(k), MethodRust.read("jget", held) + "(this, " + capSlot[k] + ")?")).append(";\n");
                given.add("c" + k);
                types.add(captured.get(k));
                borrowed.add(false);
            }
            for (int k = 0; k < sam.size(); k++) {
                given.add("a" + k);
                types.add(sam.get(k));
                borrowed.add(JavaWorld.kind(sam.get(k)) == 'A');
            }
            List<String> taken = new ArrayList<>();
            if (site.kind() == 5 || site.kind() == 7 || site.kind() == 9) taken.add("L" + site.owner() + ";");
            taken.addAll(ClassData.parameters(site.descriptor()));
            List<String> args = new ArrayList<>();
            for (int k = 0; k < given.size(); k++) args.add(adaptArg(given.get(k), borrowed.get(k), types.get(k), taken.get(k)));
            String call;
            switch (kind) {
                case 5, 9 -> call = dispatcher(site.owner(), site.name(), site.descriptor()) + "(" + String.join(", ", args) + ")?";
                case 8 -> {
                    JavaWorld.Counts oc = world.counts(site.owner());
                    b.append("    ").append(init(site.owner())).append("()?;\n");
                    b.append("    let o = jnew(").append(world.id(site.owner())).append(", ").append(oc.i()).append(", ").append(oc.j()).append(", ").append(oc.f()).append(", ").append(oc.a()).append(");\n");
                    List<String> withThis = new ArrayList<>(List.of("&o"));
                    withThis.addAll(args);
                    b.append("    ").append(function(impl)).append('(').append(String.join(", ", withThis)).append(")?;\n");
                    call = "o";
                }
                default -> call = function(impl) + "(" + String.join(", ", args) + ")?";
            }
            String ir = site.kind() == 8 ? "L" + site.owner() + ";" : ClassData.returns(site.descriptor());
            if (r.equals("V")) b.append("    ").append(call).append(";\n    Ok(())\n");
            else b.append("    Ok(").append(adapt(call, ir, r)).append(")\n");
            b.append("}\n");
            return b.toString();
        }

        /** Adapts an argument `e` (`borrowed`: already `&Ref`) for a callee parameter (`&Ref` when `to` is a reference). */
        private String adaptArg(String e, boolean borrowed, String from, String to) {
            boolean pf = MethodRust.primitive(from), pt = MethodRust.primitive(to);
            if (pf && pt) return from.equals(to) ? e : "(" + e + " as " + MethodRust.rust(to) + ")";
            if (!pf && !pt) {
                String r = borrowed ? e : "&" + e;
                return from.equals(to) || to.equals("Ljava/lang/Object;") ? r : "{ jcheck(" + r + ", " + typeTest(JavaWorld.type(to)) + ")?; " + r + " }";
            }
            if (pf) {
                String b = MethodRust.box(from);
                return "&" + function(new Id(b, "valueOf", "(" + from + ")L" + b + ";")) + "(" + e + ")?";
            }
            String held = MethodRust.unboxed(from);
            String through = held != null ? held : to;
            String b = MethodRust.box(through);
            String r = borrowed ? e : "&" + e;
            String value = held != null ? dispatcher(b, MethodRust.UNBOX.get(through), "()" + through) + "(" + r + ")?"
                    : "{ jcheck(" + r + ", " + typeTest(b) + ")?; " + dispatcher(b, MethodRust.UNBOX.get(through), "()" + through) + "(" + r + ")? }";
            return through.equals(to) ? value : "(" + value + " as " + MethodRust.rust(to) + ")";
        }

        /**
         * Whether a lambda's method runs here: translated, and for a constructor's reference its class's initializers
         * too (the lambda initializes the class first). A method another one dispatches to has its own need.
         */
        private boolean runs(ClassData.LambdaSite site, int kind, Id impl) {
            if (MethodRust.where(site.owner(), world) != null) return false;
            if (kind == 5 || kind == 9) return true;
            if (Library.nativeOf(impl) == null && !functions.containsKey(impl)) return false;
            if (kind == 8) {
                if (world.initLeaves(site.owner())) return false;
                for (String c : world.initOrder(site.owner())) {
                    if (world.declared(c, "<clinit>", "()V") != null && !functions.containsKey(new Id(c, "<clinit>", "()V"))) return false;
                }
            }
            return true;
        }

        /**
         * A value of descriptor from, as Rust at a function's edge, made one of descriptor to as LambdaMetafactory's
         * adapter does: widened, boxed, unboxed (cast into the box first when it isn't one), or cast. The check
         * (`MethodRust.adaptNeeds`) made sure each is possible and translated.
         */
        @Override
        public String adapt(String e, String from, String to) {
            boolean pf = MethodRust.primitive(from), pt = MethodRust.primitive(to);
            if (pf && pt) return from.equals(to) ? e : "(" + e + " as " + MethodRust.rust(to) + ")";
            if (!pf && !pt) {
                return from.equals(to) || to.equals("Ljava/lang/Object;") ? e : "jcheckcast(" + e + ", " + typeTest(JavaWorld.type(to)) + ")?";
            }
            if (pf) {
                String b = MethodRust.box(from);
                return function(new Id(b, "valueOf", "(" + from + ")L" + b + ";")) + "(" + e + ")?";
            }
            String held = MethodRust.unboxed(from);
            String through = held != null ? held : to;
            String b = MethodRust.box(through);
            String object = held != null ? e : "jcheckcast(" + e + ", " + typeTest(b) + ")?";
            String value = dispatcher(b, MethodRust.UNBOX.get(through), "()" + through) + "(&" + object + ")?";
            return through.equals(to) ? value : "(" + value + " as " + MethodRust.rust(to) + ")";
        }

        /** A value of a descriptor's type at a function's edge, as the int a slot keeps. */
        static String fromEdge(String d, String e) {
            return "ZBCS".indexOf(d.charAt(0)) >= 0 ? "(" + e + " as i32)" : e;
        }

        static String toEdge(String d, String e) {
            return switch (d) {
                case "Z" -> "(" + e + " != 0)";
                case "B" -> "(" + e + " as i8)";
                case "C" -> "(" + e + " as u16)";
                case "S" -> "(" + e + " as i16)";
                default -> e;
            };
        }
    }

    /**
     * What Java's collector takes and counting references doesn't: objects that hold one another. CPython's collector's way,
     * in Rust without `unsafe`: an object's count less the references its fellows hold is how many come from elsewhere, so
     * the stacks of the calls under way needn't be read. Looking runs between two calls of the mod's Java, on its one thread.
     */
    static final String CYCLES = """

            // ---- cycles ----
            //
            // A reference counts its object, which goes with the last of them; objects that hold one another (a linked map's entries,
            // an exception, its own cause, a screen and its parts) would stay for good. So the thread that runs the mod's Java notes
            // each object a field or an array comes to hold, and between two calls it looks at those it noted: the references to
            // one, less those the others looked at hold, are the ones from elsewhere (a static, the bridge, an object not noted);
            // those that none of these leads to hold only one another, and are let go. One kept by mistake only costs its place.

            /// In Obj.noted: noted; no object of its class can hold one that holds it (jnever); the rest is one more than its place
            /// among those looked at, while they are.
            #[allow(dead_code)]
            const JNOTED: u32 = 1 << 31;
            #[allow(dead_code)]
            const JNEVER: u32 = 1 << 30;

            /// How many objects are noted before they are looked at: HORIZONNEO_HEAP's number when the environment has it, and
            /// each look is then told on the error stream, with what it let go.
            #[allow(dead_code)]
            const JYOUNG: usize = 50_000;
            #[allow(dead_code)]
            static JHEAP_SAID: LazyLock<Option<usize>> = LazyLock::new(|| Some(std::env::var("HORIZONNEO_HEAP").ok()?.parse().unwrap_or(JYOUNG)));

            #[allow(dead_code)]
            struct JHeap {
                /// Noted since the last look, and those that stayed after one.
                young: Vec<Weak<Obj>>,
                old: Vec<Weak<Obj>>,
                /// How many of the old came since all of them were looked at, and how many there were then.
                added: usize,
                stayed: usize,
                /// How many were let go, by class, and how many times it looked.
                gone: std::collections::BTreeMap<u32, u64>,
                looks: [u64; 2],
            }

            thread_local! {
                /// The objects noted by this thread; None on a thread that notes none.
                #[allow(dead_code)]
                static JHEAP: std::cell::RefCell<Option<JHeap>> = const { std::cell::RefCell::new(None) };
            }

            /// How many of the threads the mod's Java started run its code now, those that wait left out (for a notify, a time, a
            /// monitor, an initializer): nothing is looked at while one does, which may change it. And whether objects are
            /// being looked at: one that would go on waits until they no longer are.
            #[allow(dead_code)]
            static JGATE: (Mutex<(usize, bool)>, Condvar) = (Mutex::new((0, false)), Condvar::new());

            thread_local! {
                /// On a thread the Java started: how many waits it is in, one in another (once notified, one waits for its monitor).
                #[allow(dead_code)]
                static JAWAY: std::cell::Cell<Option<u32>> = const { std::cell::Cell::new(None) };
            }

            #[allow(dead_code)]
            fn jgate(runs: bool) {
                let mut gate = jlock(&JGATE.0);
                if !runs {
                    gate.0 -= 1;
                    return;
                }
                while gate.1 {
                    gate = JGATE.1.wait(gate).unwrap_or_else(|e| e.into_inner());
                }
                gate.0 += 1;
            }

            /// While this lives, the thread the Java started runs its code (true), or waits (false).
            #[allow(dead_code)]
            struct JRunning(bool);

            impl JRunning {
                /// On a thread just started, before it does anything.
                #[allow(dead_code)]
                fn one() -> JRunning {
                    JAWAY.with(|a| a.set(Some(0)));
                    jgate(true);
                    JRunning(true)
                }

                /// Around what waits, on any thread.
                #[allow(dead_code)]
                fn away() -> JRunning {
                    if let Some(waits) = JAWAY.with(|a| a.get()) {
                        JAWAY.with(|a| a.set(Some(waits + 1)));
                        if waits == 0 {
                            jgate(false);
                        }
                    }
                    JRunning(false)
                }
            }

            impl Drop for JRunning {
                fn drop(&mut self) {
                    match JAWAY.with(|a| a.get()) {
                        None => {}
                        Some(_) if self.0 => {
                            JAWAY.with(|a| a.set(None));
                            jgate(false);
                        }
                        Some(waits) => {
                            JAWAY.with(|a| a.set(Some(waits - 1)));
                            if waits == 1 {
                                jgate(true);
                            }
                        }
                    }
                }
            }

            /// A reference about to go into a field or an array: its object noted the first time.
            #[allow(dead_code)]
            #[inline]
            fn jnote(v: &Ref) {
                if let Some(o) = v {
                    if o.noted.load(Ordering::Relaxed) == 0 {
                        jnote_new(o);
                    }
                }
            }

            #[allow(dead_code)]
            fn jnote_new(o: &Arc<Obj>) {
                JHEAP.with(|heap| {
                    if let Some(h) = &mut *heap.borrow_mut() {
                        let never = jnever(o.class);
                        if o.noted.swap(if never { JNEVER } else { JNOTED }, Ordering::Relaxed) == 0 && !never {
                            h.young.push(Arc::downgrade(o));
                        }
                    }
                });
            }

            /// From now on this thread notes objects, for jcollect: the one thread that runs the mod's Java.
            #[allow(dead_code)]
            pub fn jcollector() {
                JHEAP.with(|heap| {
                    *heap.borrow_mut() = Some(JHeap { young: Vec::new(), old: Vec::new(), added: 0, stayed: 0, gone: std::collections::BTreeMap::new(), looks: [0; 2] });
                });
            }

            /// The objects there are now stay for good: what a mod makes as it loads. They aren't looked at any more.
            #[allow(dead_code)]
            pub fn jsettle() {
                JHEAP.with(|heap| {
                    if let Some(h) = &mut *heap.borrow_mut() {
                        (h.young, h.old, h.added, h.stayed) = (Vec::new(), Vec::new(), 0, 0);
                    }
                });
            }

            /// Between two calls: those noted since the last look, once they are many; and all of them, once those that stay
            /// have grown by a quarter. `now`: all of them, whatever their number.
            #[allow(dead_code)]
            pub fn jcollect(now: bool) {
                JHEAP.with(|heap| {
                    let mut heap = heap.borrow_mut();
                    let Some(h) = &mut *heap else {
                        return;
                    };
                    let many = JHEAP_SAID.unwrap_or(JYOUNG);
                    if !now && h.young.len() < many {
                        return;
                    }
                    {
                        let mut gate = jlock(&JGATE.0);
                        if gate.0 > 0 {
                            return;
                        }
                        gate.1 = true;
                    }
                    let young = std::mem::take(&mut h.young);
                    let stay = jlook(young, &mut h.gone);
                    h.looks[0] += 1;
                    h.added += stay.len();
                    h.old.extend(stay);
                    if now || h.added > many.max(h.stayed / 4) {
                        let old = std::mem::take(&mut h.old);
                        h.old = jlook(old, &mut h.gone);
                        h.looks[1] += 1;
                        (h.added, h.stayed) = (0, h.old.len());
                    }
                    jlock(&JGATE.0).1 = false;
                    JGATE.1.notify_all();
                });
            }

            /// How many objects this thread has noted that are still counted, how many looks there were (at the young, at all),
            /// and how many objects were let go, by class.
            #[allow(dead_code)]
            pub fn jheap() -> (usize, [u64; 2], Vec<(&'static str, u64)>) {
                JHEAP.with(|heap| match &*heap.borrow() {
                    None => (0, [0; 2], Vec::new()),
                    Some(h) => (h.young.len() + h.old.len(), h.looks, h.gone.iter().map(|(c, n)| (jclass_name(*c), *n)).collect()),
                })
            }

            /// Those of the list that stay; the others are let go.
            #[allow(dead_code)]
            fn jlook(list: Vec<Weak<Obj>>, gone: &mut std::collections::BTreeMap<u32, u64>) -> Vec<Weak<Obj>> {
                let (began, noted, before) = (std::time::Instant::now(), list.len(), if JHEAP_SAID.is_some() { gone.clone() } else { Default::default() });
                let (mut stay, mut held) = (Vec::new(), Vec::new());
                for w in list {
                    if let Some(o) = w.upgrade() {
                        held.push(o);
                        stay.push(w);
                    }
                }
                for (i, o) in held.iter().enumerate() {
                    o.noted.store(JNOTED | (i as u32 + 1), Ordering::Relaxed);
                }
                let place = |o: &Arc<Obj>| ((o.noted.load(Ordering::Relaxed) & !(JNOTED | JNEVER)) as usize).checked_sub(1);
                // Less the one held here.
                let mut elsewhere: Vec<usize> = held.iter().map(|o| Arc::strong_count(o) - 1).collect();
                for o in &held {
                    o.jfor_refs(|child| {
                        if let Some(i) = place(child) {
                            elsewhere[i] = elsewhere[i].saturating_sub(1);
                        }
                    });
                }
                let mut lives: Vec<bool> = elsewhere.iter().map(|n| *n > 0).collect();
                let mut todo: Vec<usize> = (0..held.len()).filter(|i| lives[*i]).collect();
                while let Some(i) = todo.pop() {
                    held[i].jfor_refs(|child| {
                        if let Some(k) = place(child) {
                            if !lives[k] {
                                lives[k] = true;
                                todo.push(k);
                            }
                        }
                    });
                }
                let mut dead = Vec::new();
                for (o, lives) in held.iter().zip(&lives) {
                    o.noted.store(JNOTED, Ordering::Relaxed);
                    if !lives {
                        o.jclear_refs(&mut dead);
                        *gone.entry(o.class).or_default() += 1;
                    }
                }
                let mut each = lives.iter();
                stay.retain(|_| each.next().is_some_and(|l| *l));
                // The objects first, emptied: what they held goes after them, one by one, however long their chain.
                let counted = held.len();
                drop(held);
                drop(dead);
                if JHEAP_SAID.is_some() {
                    let mut by: Vec<(u64, &str)> = gone.iter().map(|(c, n)| (n - before.get(c).unwrap_or(&0), jclass_name(*c))).filter(|(n, _)| *n > 0).collect();
                    by.sort_by(|a, b| b.cmp(a));
                    let by: Vec<String> = by.iter().take(12).map(|(n, c)| format!("{} {}", n, c)).collect();
                    eprintln!("[heap] {} noted, {} still there, {} let go, {:?}: {}", noted, counted, counted - stay.len(), began.elapsed(), by.join(", "));
                }
                stay
            }
            """;

    /** The uniform object model's runtime, written once at the top of the module. */
    static final String RUNTIME = """

            #[allow(unused_imports)]
            use std::sync::{Arc, Condvar, LazyLock, Mutex, MutexGuard, OnceLock, Weak};
            #[allow(unused_imports)]
            use std::sync::atomic::{AtomicI8, AtomicI16, AtomicI32, AtomicI64, AtomicU8, AtomicU16, AtomicU32, AtomicU64, Ordering};

            /// A reference: None is null.
            pub type Ref = Option<Arc<Obj>>;

            /// What a method gives: its value, or the exception it throws.
            pub type JR<T> = Result<T, Ref>;

            /// How a block in a try range ends: on to the next block, or out of the method with its value.
            #[allow(dead_code)]
            pub enum JFlow<T> {
                Next,
                Return(T),
            }

            #[derive(Debug)]
            #[allow(dead_code)]
            struct JFields {
                i: Box<[AtomicU32]>,
                j: Box<[AtomicU64]>,
                f: Box<[OnceLock<Ref>]>,
                a: Mutex<Box<[Ref]>>,
            }

            /// An object's fields or an array's elements: primitives live in atomics (Acquire/Release, no mutex),
            /// final leaf references in OnceLock (no mutex), mutable references behind a mutex; small objects sit inline.
            #[derive(Debug)]
            #[allow(dead_code)]
            enum JData {
                Small { i: [AtomicU32; 4], a: Mutex<[Ref; 5]> },
                SmallF { i: [AtomicU32; 4], f: OnceLock<Ref>, a: Mutex<[Ref; 3]> },
                SmallJ { i: [AtomicU32; 2], j: [AtomicU64; 2], a: Mutex<[Ref; 4]> },
                Big(Box<JFields>),
                Bool(Box<[AtomicU8]>),
                Byte(Box<[AtomicI8]>),
                Char(Box<[AtomicU16]>),
                Short(Box<[AtomicI16]>),
                Int(Box<[AtomicI32]>),
                Long(Box<[AtomicI64]>),
                Float(Box<[AtomicU32]>),
                Double(Box<[AtomicU64]>),
                Refs(u32, Mutex<Box<[Ref]>>),
            }

            /// A class's static fields, split by kind like an object's.
            #[allow(dead_code)]
            struct JStatics {
                i: Box<[AtomicU32]>,
                j: Box<[AtomicU64]>,
                f: Box<[OnceLock<Ref>]>,
                a: Mutex<Box<[Ref]>>,
            }

            /// An object: its class id, what the collector notes of it (below, "cycles"), and its fields or elements.
            #[derive(Debug)]
            pub struct Obj {
                pub class: u32,
                noted: AtomicU32,
                data: JData,
            }

            #[allow(dead_code)]
            impl Obj {
                #[inline]
                fn atom_i(&self, slot: usize) -> &AtomicU32 {
                    match &self.data {
                        JData::Small { i, .. } | JData::SmallF { i, .. } => &i[slot],
                        JData::SmallJ { i, .. } => &i[slot],
                        JData::Big(b) => &b.i[slot],
                        _ => unreachable!(),
                    }
                }

                #[inline]
                fn atom_j(&self, slot: usize) -> &AtomicU64 {
                    match &self.data {
                        JData::SmallJ { j, .. } => &j[slot],
                        JData::Big(b) => &b.j[slot],
                        _ => unreachable!(),
                    }
                }

                #[inline]
                fn once_ref(&self, slot: usize) -> &OnceLock<Ref> {
                    match &self.data {
                        JData::SmallF { f, .. } => f,
                        JData::Big(b) => &b.f[slot],
                        _ => unreachable!(),
                    }
                }

                fn jref_at(&self, slot: usize) -> Ref {
                    match &self.data {
                        JData::Small { a, .. } => jlock(a).get(slot).cloned().flatten(),
                        JData::SmallF { a, .. } => jlock(a).get(slot).cloned().flatten(),
                        JData::SmallJ { a, .. } => jlock(a).get(slot).cloned().flatten(),
                        JData::Big(b) => jlock(&b.a).get(slot).cloned().flatten(),
                        _ => None,
                    }
                }

                fn jfor_refs(&self, mut f: impl FnMut(&Arc<Obj>)) {
                    match &self.data {
                        JData::Small { a, .. } => for r in jlock(a).iter().flatten() { f(r); },
                        JData::SmallF { a, .. } => for r in jlock(a).iter().flatten() { f(r); },
                        JData::SmallJ { a, .. } => for r in jlock(a).iter().flatten() { f(r); },
                        JData::Big(b) => for r in jlock(&b.a).iter().flatten() { f(r); },
                        JData::Refs(_, a) => for r in jlock(a).iter().flatten() { f(r); },
                        _ => {}
                    }
                }

                fn jclear_refs(&self, out: &mut Vec<Arc<Obj>>) {
                    match &self.data {
                        JData::Small { a, .. } => for r in jlock(a).iter_mut() { if let Some(x) = r.take() { out.push(x); } },
                        JData::SmallF { a, .. } => for r in jlock(a).iter_mut() { if let Some(x) = r.take() { out.push(x); } },
                        JData::SmallJ { a, .. } => for r in jlock(a).iter_mut() { if let Some(x) = r.take() { out.push(x); } },
                        JData::Big(b) => for r in jlock(&b.a).iter_mut() { if let Some(x) = r.take() { out.push(x); } },
                        JData::Refs(_, a) => for r in jlock(a).iter_mut() { if let Some(x) = r.take() { out.push(x); } },
                        _ => {}
                    }
                }
            }

            #[allow(dead_code)]
            #[inline]
            fn jobject(class: u32, data: JData) -> Ref {
                Some(Arc::new(Obj { class, noted: AtomicU32::new(0), data }))
            }

            #[allow(dead_code)]
            #[inline]
            fn jlock<T>(m: &Mutex<T>) -> MutexGuard<'_, T> {
                m.lock().unwrap_or_else(|e| e.into_inner())
            }

            #[allow(dead_code)]
            #[inline]
            fn jnew(class: u32, ni: usize, nj: usize, nf: usize, na: usize) -> Ref {
                let data = if ni <= 4 && nj == 0 && nf == 0 && na <= 5 {
                    JData::Small { i: [const { AtomicU32::new(0) }; 4], a: Mutex::new([const { None }; 5]) }
                } else if ni <= 4 && nj == 0 && nf == 1 && na <= 3 {
                    JData::SmallF { i: [const { AtomicU32::new(0) }; 4], f: OnceLock::new(), a: Mutex::new([const { None }; 3]) }
                } else if ni <= 2 && nj <= 2 && nf == 0 && na <= 4 {
                    JData::SmallJ { i: [const { AtomicU32::new(0) }; 2], j: [const { AtomicU64::new(0) }; 2], a: Mutex::new([const { None }; 4]) }
                } else {
                    JData::Big(Box::new(JFields {
                        i: (0..ni).map(|_| AtomicU32::new(0)).collect(),
                        j: (0..nj).map(|_| AtomicU64::new(0)).collect(),
                        f: (0..nf).map(|_| OnceLock::new()).collect(),
                        a: Mutex::new(vec![None; na].into_boxed_slice()),
                    }))
                };
                jobject(class, data)
            }

            /// A slot of an object just made (never null).
            #[allow(dead_code)]
            #[inline]
            fn jset_i(r: &Ref, slot: usize, v: i32) {
                if let Some(o) = r { o.atom_i(slot).store(v as u32, Ordering::Release); }
            }

            #[allow(dead_code)]
            #[inline]
            fn jset_j(r: &Ref, slot: usize, v: i64) {
                if let Some(o) = r { o.atom_j(slot).store(v as u64, Ordering::Release); }
            }

            #[allow(dead_code)]
            #[inline]
            fn jset_f(r: &Ref, slot: usize, v: f32) {
                if let Some(o) = r { o.atom_i(slot).store(v.to_bits(), Ordering::Release); }
            }

            #[allow(dead_code)]
            #[inline]
            fn jset_d(r: &Ref, slot: usize, v: f64) {
                if let Some(o) = r { o.atom_j(slot).store(v.to_bits(), Ordering::Release); }
            }

            #[allow(dead_code)]
            #[inline]
            fn jset_af(r: &Ref, slot: usize, v: Ref) {
                if let Some(o) = r { let _ = o.once_ref(slot).set(v); }
            }

            #[allow(dead_code)]
            #[inline]
            fn jset_a(r: &Ref, slot: usize, v: Ref) {
                if let Some(o) = r {
                    jnote(&v);
                    match &o.data {
                        JData::Small { a, .. } => jlock(a)[slot] = v,
                        JData::SmallF { a, .. } => jlock(a)[slot] = v,
                        JData::SmallJ { a, .. } => jlock(a)[slot] = v,
                        JData::Big(b) => jlock(&b.a)[slot] = v,
                        JData::Refs(_, a) => jlock(a)[slot] = v,
                        _ => unreachable!(),
                    }
                }
            }

            #[allow(dead_code)]
            #[cold]
            fn jnull<T>() -> JR<T> {
                Err(jexception(JID_NULL_POINTER, None))
            }

            #[allow(dead_code)]
            #[inline]
            fn jobj(r: &Ref) -> JR<&Arc<Obj>> {
                match r {
                    Some(o) => Ok(o),
                    None => jnull(),
                }
            }

            #[allow(dead_code)]
            #[inline]
            fn jclass(r: &Ref) -> JR<u32> {
                Ok(jobj(r)?.class)
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_i(r: &Ref, slot: usize) -> JR<i32> {
                Ok(jobj(r)?.atom_i(slot).load(Ordering::Acquire) as i32)
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_i(r: &Ref, slot: usize, v: i32) -> JR<()> {
                jobj(r)?.atom_i(slot).store(v as u32, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_j(r: &Ref, slot: usize) -> JR<i64> {
                Ok(jobj(r)?.atom_j(slot).load(Ordering::Acquire) as i64)
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_j(r: &Ref, slot: usize, v: i64) -> JR<()> {
                jobj(r)?.atom_j(slot).store(v as u64, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_f(r: &Ref, slot: usize) -> JR<f32> {
                Ok(f32::from_bits(jobj(r)?.atom_i(slot).load(Ordering::Acquire)))
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_f(r: &Ref, slot: usize, v: f32) -> JR<()> {
                jobj(r)?.atom_i(slot).store(v.to_bits(), Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_d(r: &Ref, slot: usize) -> JR<f64> {
                Ok(f64::from_bits(jobj(r)?.atom_j(slot).load(Ordering::Acquire)))
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_d(r: &Ref, slot: usize, v: f64) -> JR<()> {
                jobj(r)?.atom_j(slot).store(v.to_bits(), Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_af(r: &Ref, slot: usize) -> JR<Ref> {
                Ok(jobj(r)?.once_ref(slot).get().cloned().flatten())
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_af(r: &Ref, slot: usize, v: Ref) -> JR<()> {
                let _ = jobj(r)?.once_ref(slot).set(v);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jget_a(r: &Ref, slot: usize) -> JR<Ref> {
                Ok(match &jobj(r)?.data {
                    JData::Small { a, .. } => jlock(a)[slot].clone(),
                    JData::SmallF { a, .. } => jlock(a)[slot].clone(),
                    JData::SmallJ { a, .. } => jlock(a)[slot].clone(),
                    JData::Big(b) => jlock(&b.a)[slot].clone(),
                    _ => unreachable!(),
                })
            }

            #[allow(dead_code)]
            #[inline]
            fn jput_a(r: &Ref, slot: usize, v: Ref) -> JR<()> {
                let o = jobj(r)?;
                jnote(&v);
                match &o.data {
                    JData::Small { a, .. } => jlock(a)[slot] = v,
                    JData::SmallF { a, .. } => jlock(a)[slot] = v,
                    JData::SmallJ { a, .. } => jlock(a)[slot] = v,
                    JData::Big(b) => jlock(&b.a)[slot] = v,
                    _ => unreachable!(),
                }
                Ok(())
            }

            #[allow(dead_code)]
            fn jclone_once(x: &OnceLock<Ref>) -> OnceLock<Ref> {
                match x.get() {
                    Some(v) => OnceLock::from(v.clone()),
                    None => OnceLock::new(),
                }
            }

            /// Shallow copy of an object or array, for Object.clone and array.clone.
            #[allow(dead_code)]
            fn jclone_obj(o: &Arc<Obj>) -> Ref {
                let data = match &o.data {
                    JData::Small { i, a } => JData::Small {
                        i: std::array::from_fn(|k| AtomicU32::new(i[k].load(Ordering::Acquire))),
                        a: Mutex::new(jlock(a).clone()),
                    },
                    JData::SmallF { i, f, a } => JData::SmallF {
                        i: std::array::from_fn(|k| AtomicU32::new(i[k].load(Ordering::Acquire))),
                        f: jclone_once(f),
                        a: Mutex::new(jlock(a).clone()),
                    },
                    JData::SmallJ { i, j, a } => JData::SmallJ {
                        i: std::array::from_fn(|k| AtomicU32::new(i[k].load(Ordering::Acquire))),
                        j: std::array::from_fn(|k| AtomicU64::new(j[k].load(Ordering::Acquire))),
                        a: Mutex::new(jlock(a).clone()),
                    },
                    JData::Big(b) => JData::Big(Box::new(JFields {
                        i: b.i.iter().map(|x| AtomicU32::new(x.load(Ordering::Acquire))).collect(),
                        j: b.j.iter().map(|x| AtomicU64::new(x.load(Ordering::Acquire))).collect(),
                        f: b.f.iter().map(jclone_once).collect(),
                        a: Mutex::new(jlock(&b.a).clone()),
                    })),
                    JData::Bool(s) => JData::Bool(s.iter().map(|x| AtomicU8::new(x.load(Ordering::Acquire))).collect()),
                    JData::Byte(s) => JData::Byte(s.iter().map(|x| AtomicI8::new(x.load(Ordering::Acquire))).collect()),
                    JData::Char(s) => JData::Char(s.iter().map(|x| AtomicU16::new(x.load(Ordering::Acquire))).collect()),
                    JData::Short(s) => JData::Short(s.iter().map(|x| AtomicI16::new(x.load(Ordering::Acquire))).collect()),
                    JData::Int(s) => JData::Int(s.iter().map(|x| AtomicI32::new(x.load(Ordering::Acquire))).collect()),
                    JData::Long(s) => JData::Long(s.iter().map(|x| AtomicI64::new(x.load(Ordering::Acquire))).collect()),
                    JData::Float(s) => JData::Float(s.iter().map(|x| AtomicU32::new(x.load(Ordering::Acquire))).collect()),
                    JData::Double(s) => JData::Double(s.iter().map(|x| AtomicU64::new(x.load(Ordering::Acquire))).collect()),
                    JData::Refs(n, a) => JData::Refs(*n, Mutex::new(jlock(a).clone())),
                };
                jobject(o.class, data)
            }

            #[allow(dead_code)]
            fn jarray_floats(r: &Ref) -> Vec<f32> {
                match r.as_ref().map(|a| &a.data) {
                    Some(JData::Float(s)) => s.iter().map(|x| f32::from_bits(x.load(Ordering::Acquire))).collect(),
                    _ => Vec::new(),
                }
            }

            #[allow(dead_code)]
            fn jarray_ints(r: &Ref) -> Vec<i32> {
                match r.as_ref().map(|a| &a.data) {
                    Some(JData::Int(s)) => s.iter().map(|x| x.load(Ordering::Acquire)).collect(),
                    _ => Vec::new(),
                }
            }

            #[allow(dead_code)]
            fn jatomic_i_swap(r: &Ref, v: i32) -> JR<i32> {
                Ok(jobj(r)?.atom_i(0).swap(v as u32, Ordering::AcqRel) as i32)
            }

            #[allow(dead_code)]
            fn jatomic_i_cas(r: &Ref, expected: i32, v: i32) -> JR<bool> {
                Ok(jobj(r)?.atom_i(0).compare_exchange(expected as u32, v as u32, Ordering::AcqRel, Ordering::Acquire).is_ok())
            }

            #[allow(dead_code)]
            fn jatomic_i_add(r: &Ref, delta: i32) -> JR<i32> {
                Ok(jobj(r)?.atom_i(0).fetch_add(delta as u32, Ordering::AcqRel) as i32)
            }

            #[allow(dead_code)]
            fn jatomic_j_swap(r: &Ref, v: i64) -> JR<i64> {
                Ok(jobj(r)?.atom_j(0).swap(v as u64, Ordering::AcqRel) as i64)
            }

            #[allow(dead_code)]
            fn jatomic_j_cas(r: &Ref, expected: i64, v: i64) -> JR<bool> {
                Ok(jobj(r)?.atom_j(0).compare_exchange(expected as u64, v as u64, Ordering::AcqRel, Ordering::Acquire).is_ok())
            }

            #[allow(dead_code)]
            fn jatomic_j_add(r: &Ref, delta: i64) -> JR<i64> {
                Ok(jobj(r)?.atom_j(0).fetch_add(delta as u64, Ordering::AcqRel) as i64)
            }

            #[allow(dead_code)]
            fn jatomic_a_swap(r: &Ref, v: &Ref) -> JR<Ref> {
                let o = jobj(r)?;
                let v = (*v).clone();
                jnote(&v);
                Ok(match &o.data {
                    JData::Small { a, .. } => std::mem::replace(&mut jlock(a)[0], v),
                    JData::SmallF { a, .. } => std::mem::replace(&mut jlock(a)[0], v),
                    JData::SmallJ { a, .. } => std::mem::replace(&mut jlock(a)[0], v),
                    JData::Big(b) => std::mem::replace(&mut jlock(&b.a)[0], v),
                    _ => unreachable!(),
                })
            }

            #[allow(dead_code)]
            fn jatomic_a_cas(r: &Ref, expected: &Ref, v: &Ref) -> JR<bool> {
                let o = jobj(r)?;
                let cas = |slot: &mut Ref| {
                    if !jsame(slot, expected) {
                        return false;
                    }
                    let v = (*v).clone();
                    jnote(&v);
                    *slot = v;
                    true
                };
                Ok(match &o.data {
                    JData::Small { a, .. } => cas(&mut jlock(a)[0]),
                    JData::SmallF { a, .. } => cas(&mut jlock(a)[0]),
                    JData::SmallJ { a, .. } => cas(&mut jlock(a)[0]),
                    JData::Big(b) => cas(&mut jlock(&b.a)[0]),
                    _ => unreachable!(),
                })
            }

            /// Java's == on references.
            #[allow(dead_code)]
            #[inline]
            fn jsame(a: &Ref, b: &Ref) -> bool {
                match (a, b) {
                    (None, None) => true,
                    (Some(x), Some(y)) => Arc::ptr_eq(x, y),
                    _ => false,
                }
            }

            /// Java's monitors: by object, the thread that holds it and how many times (they are reentrant); how many threads
            /// wait for one another holds, which a release wakes; by object, those in its wait: how many, and how many
            /// notifies it had since the first of them came; plus per-thread interrupt flags and LockSupport permits keyed
            /// by monotonic thread id. A release or a notify no one waits for wakes no one: each is a call to the system.
            #[allow(dead_code)]
            struct JMonitors {
                held: std::collections::HashMap<usize, (std::thread::ThreadId, u32)>,
                blocked: usize,
                waiting: std::collections::HashMap<usize, (u32, u64)>,
                interrupted: std::collections::HashSet<i64>,
                permits: std::collections::HashSet<i64>,
            }

            /// The monitors; what a release wakes; what a notify wakes.
            #[allow(dead_code)]
            static JMONITORS: LazyLock<(Mutex<JMonitors>, Condvar, Condvar)> = LazyLock::new(|| {
                let none = JMonitors {
                    held: std::collections::HashMap::new(),
                    blocked: 0,
                    waiting: std::collections::HashMap::new(),
                    interrupted: std::collections::HashSet::new(),
                    permits: std::collections::HashSet::new(),
                };
                (Mutex::new(none), Condvar::new(), Condvar::new())
            });

            /// Condition variable waking threads parked in LockSupport or sleeping in Thread.sleep.
            #[allow(dead_code)]
            static JPARK_CV: Condvar = Condvar::new();

            /// Waits for a monitor another thread holds to be let go (or a wake-up of its own: the caller looks again).
            #[allow(dead_code)]
            fn jmonitor_blocked<'a>(mut m: std::sync::MutexGuard<'a, JMonitors>, released: &Condvar) -> std::sync::MutexGuard<'a, JMonitors> {
                let away = JRunning::away();
                m.blocked += 1;
                m = released.wait(m).unwrap_or_else(|e| e.into_inner());
                m.blocked -= 1;
                drop(away);
                m
            }

            thread_local! {
                /// The current thread's Thread object, once asked for or started.
                #[allow(dead_code)]
                static JCURRENT: std::cell::RefCell<Ref> = const { std::cell::RefCell::new(None) };
            }

            /// monitorenter: waits while another thread holds the object's monitor.
            #[allow(dead_code)]
            fn jmonitor_enter(r: &Ref) -> JR<()> {
                let key = Arc::as_ptr(jobj(r)?) as usize;
                let me = std::thread::current().id();
                let (lock, released, _) = &*JMONITORS;
                let mut m = jlock(lock);
                loop {
                    match m.held.get_mut(&key) {
                        None => {
                            m.held.insert(key, (me, 1));
                            return Ok(());
                        }
                        Some((owner, count)) if *owner == me => {
                            *count += 1;
                            return Ok(());
                        }
                        _ => m = jmonitor_blocked(m, released),
                    }
                }
            }

            /// monitorexit: an IllegalMonitorStateException unless this thread holds the monitor.
            #[allow(dead_code)]
            fn jmonitor_exit(r: &Ref) -> JR<()> {
                let key = Arc::as_ptr(jobj(r)?) as usize;
                let me = std::thread::current().id();
                let (lock, released, _) = &*JMONITORS;
                let mut m = jlock(lock);
                match m.held.get_mut(&key) {
                    Some((owner, count)) if *owner == me => {
                        *count -= 1;
                        if *count == 0 {
                            m.held.remove(&key);
                            if m.blocked > 0 {
                                released.notify_all();
                            }
                        }
                        Ok(())
                    }
                    _ => Err(jexception(JID_ILLEGAL_MONITOR, None)),
                }
            }

            thread_local! {
                /// The monitors this thread entered in the stand-ins' own code, once for each time, in order.
                #[allow(dead_code)]
                static JOURS: std::cell::RefCell<Vec<usize>> = const { std::cell::RefCell::new(Vec::new()) };
            }

            /// monitorenter, in the stand-ins' own code.
            #[allow(dead_code)]
            fn jmonitor_enter_ours(r: &Ref) -> JR<()> {
                jmonitor_enter(r)?;
                let key = Arc::as_ptr(jobj(r)?) as usize;
                JOURS.with(|ours| ours.borrow_mut().push(key));
                Ok(())
            }

            /// monitorexit there.
            #[allow(dead_code)]
            fn jmonitor_exit_ours(r: &Ref) -> JR<()> {
                let key = Arc::as_ptr(jobj(r)?) as usize;
                JOURS.with(|ours| {
                    let mut ours = ours.borrow_mut();
                    if let Some(last) = ours.iter().rposition(|k| *k == key) {
                        ours.remove(last);
                    }
                });
                jmonitor_exit(r)
            }

            /// Lets go of the monitors this thread holds by the stand-ins' own code alone, while it waits long for what the world answers: who needs one of them
            /// may be who the answer waits for. Never the mod's own. What was let go, for jours_taken_back.
            #[allow(dead_code)]
            pub fn jours_let_go() -> Vec<(usize, u32)> {
                let ours = JOURS.with(|ours| ours.borrow().clone());
                let mut gone: Vec<(usize, u32)> = Vec::new();
                if ours.is_empty() {
                    return gone;
                }
                let me = std::thread::current().id();
                let (lock, released, _) = &*JMONITORS;
                let mut m = jlock(lock);
                for key in &ours {
                    let times = ours.iter().filter(|k| *k == key).count() as u32;
                    if m.held.get(key).is_some_and(|(owner, count)| *owner == me && *count == times) {
                        m.held.remove(key);
                        gone.push((*key, times));
                    }
                }
                if !gone.is_empty() && m.blocked > 0 {
                    released.notify_all();
                }
                gone
            }

            /// Takes them back, in the order they were entered.
            #[allow(dead_code)]
            pub fn jours_taken_back(gone: Vec<(usize, u32)>) {
                if gone.is_empty() {
                    return;
                }
                let me = std::thread::current().id();
                let (lock, released, _) = &*JMONITORS;
                let mut m = jlock(lock);
                for (key, times) in gone {
                    while m.held.contains_key(&key) {
                        m = jmonitor_blocked(m, released);
                    }
                    m.held.insert(key, (me, times));
                }
            }

            /// athrow: the exception, or a NullPointerException for null.
            #[allow(dead_code)]
            fn jthrow(e: Ref) -> Ref {
                if e.is_none() { jexception(JID_NULL_POINTER, None) } else { e }
            }

            #[allow(dead_code)]
            fn jdiv_i32(a: i32, b: i32) -> JR<i32> {
                if b == 0 { Err(jexception(JID_ARITHMETIC, Some("/ by zero"))) } else { Ok(a.wrapping_div(b)) }
            }

            #[allow(dead_code)]
            fn jrem_i32(a: i32, b: i32) -> JR<i32> {
                if b == 0 { Err(jexception(JID_ARITHMETIC, Some("/ by zero"))) } else { Ok(a.wrapping_rem(b)) }
            }

            #[allow(dead_code)]
            fn jdiv_i64(a: i64, b: i64) -> JR<i64> {
                if b == 0 { Err(jexception(JID_ARITHMETIC, Some("/ by zero"))) } else { Ok(a.wrapping_div(b)) }
            }

            #[allow(dead_code)]
            fn jrem_i64(a: i64, b: i64) -> JR<i64> {
                if b == 0 { Err(jexception(JID_ARITHMETIC, Some("/ by zero"))) } else { Ok(a.wrapping_rem(b)) }
            }

            #[allow(dead_code)]
            fn jnewarray_len(class: u32, kind: u8, n: usize) -> Ref {
                let data = match kind {
                    b'Z' => JData::Bool((0..n).map(|_| AtomicU8::new(0)).collect()),
                    b'B' => JData::Byte((0..n).map(|_| AtomicI8::new(0)).collect()),
                    b'C' => JData::Char((0..n).map(|_| AtomicU16::new(0)).collect()),
                    b'S' => JData::Short((0..n).map(|_| AtomicI16::new(0)).collect()),
                    b'I' => JData::Int((0..n).map(|_| AtomicI32::new(0)).collect()),
                    b'J' => JData::Long((0..n).map(|_| AtomicI64::new(0)).collect()),
                    b'F' => JData::Float((0..n).map(|_| AtomicU32::new(0)).collect()),
                    b'D' => JData::Double((0..n).map(|_| AtomicU64::new(0)).collect()),
                    _ => JData::Refs(n as u32, Mutex::new(vec![None; n].into_boxed_slice())),
                };
                jobject(class, data)
            }

            #[allow(dead_code)]
            fn jnewarray(class: u32, kind: u8, n: i32) -> JR<Ref> {
                if n < 0 {
                    return Err(jexception(JID_NEGATIVE_SIZE, Some(&n.to_string())));
                }
                Ok(jnewarray_len(class, kind, n as usize))
            }

            /// multianewarray: every count is looked at first, the outermost dimension's first (a negative one throws
            /// even below a zero), then the arrays are made, each dimension's of its own class.
            #[allow(dead_code)]
            fn jmultinewarray(classes: &[u32], kind: u8, counts: &[i32]) -> JR<Ref> {
                if let Some(n) = counts.iter().find(|n| **n < 0) {
                    return Err(jexception(JID_NEGATIVE_SIZE, Some(&n.to_string())));
                }
                Ok(jdimensions(classes, kind, counts))
            }

            /// An array of the first count's dimension, its components the next dimension's arrays; the last one's are
            /// their type's zero (null when the type has more dimensions than there are counts).
            #[allow(dead_code)]
            fn jdimensions(classes: &[u32], kind: u8, counts: &[i32]) -> Ref {
                let n = counts[0] as usize;
                if counts.len() == 1 {
                    return jnewarray_len(classes[0], kind, n);
                }
                let made: Box<[Ref]> = (0..n)
                    .map(|_| {
                        let v = jdimensions(&classes[1..], kind, &counts[1..]);
                        jnote(&v);
                        v
                    })
                    .collect();
                jobject(classes[0], JData::Refs(n as u32, Mutex::new(made)))
            }

            #[allow(dead_code)]
            #[cold]
            fn jindex_err(len: usize, i: i32) -> JR<usize> {
                Err(jexception(JID_ARRAY_INDEX, Some(&format!("Index {} out of bounds for length {}", i, len))))
            }

            #[allow(dead_code)]
            #[inline]
            fn jindex(len: usize, i: i32) -> JR<usize> {
                if (i as usize) >= len { jindex_err(len, i) } else { Ok(i as usize) }
            }

            #[allow(dead_code)]
            #[inline]
            fn jalen(r: &Ref) -> JR<i32> {
                Ok(match &jobj(r)?.data {
                    JData::Bool(s) => s.len(),
                    JData::Byte(s) => s.len(),
                    JData::Char(s) => s.len(),
                    JData::Short(s) => s.len(),
                    JData::Int(s) => s.len(),
                    JData::Long(s) => s.len(),
                    JData::Float(s) => s.len(),
                    JData::Double(s) => s.len(),
                    JData::Refs(n, _) => *n as usize,
                    _ => unreachable!(),
                } as i32)
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_b(r: &Ref, i: i32) -> JR<i32> {
                match &jobj(r)?.data {
                    JData::Bool(s) => Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire) as i32),
                    JData::Byte(s) => Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire) as i32),
                    _ => unreachable!(),
                }
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_c(r: &Ref, i: i32) -> JR<i32> {
                let JData::Char(s) = &jobj(r)?.data else { unreachable!() };
                Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire) as i32)
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_s(r: &Ref, i: i32) -> JR<i32> {
                let JData::Short(s) = &jobj(r)?.data else { unreachable!() };
                Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire) as i32)
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_i(r: &Ref, i: i32) -> JR<i32> {
                let JData::Int(s) = &jobj(r)?.data else { unreachable!() };
                Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire))
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_j(r: &Ref, i: i32) -> JR<i64> {
                let JData::Long(s) = &jobj(r)?.data else { unreachable!() };
                Ok(s[jindex(s.len(), i)?].load(Ordering::Acquire))
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_f(r: &Ref, i: i32) -> JR<f32> {
                let JData::Float(s) = &jobj(r)?.data else { unreachable!() };
                Ok(f32::from_bits(s[jindex(s.len(), i)?].load(Ordering::Acquire)))
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_d(r: &Ref, i: i32) -> JR<f64> {
                let JData::Double(s) = &jobj(r)?.data else { unreachable!() };
                Ok(f64::from_bits(s[jindex(s.len(), i)?].load(Ordering::Acquire)))
            }

            #[allow(dead_code)]
            #[inline]
            fn jaget_a(r: &Ref, i: i32) -> JR<Ref> {
                let JData::Refs(_, a) = &jobj(r)?.data else { unreachable!() };
                let s = jlock(a);
                Ok(s[jindex(s.len(), i)?].clone())
            }

            /// bastore: a boolean array keeps the lowest bit, a byte array the lowest byte.
            #[allow(dead_code)]
            #[inline]
            fn jbastore(r: &Ref, i: i32, v: i32) -> JR<()> {
                match &jobj(r)?.data {
                    JData::Bool(s) => s[jindex(s.len(), i)?].store((v & 1) as u8, Ordering::Release),
                    JData::Byte(s) => s[jindex(s.len(), i)?].store(v as i8, Ordering::Release),
                    _ => unreachable!(),
                }
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_c(r: &Ref, i: i32, v: i32) -> JR<()> {
                let JData::Char(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v as u16, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_s(r: &Ref, i: i32, v: i32) -> JR<()> {
                let JData::Short(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v as i16, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_i(r: &Ref, i: i32, v: i32) -> JR<()> {
                let JData::Int(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_j(r: &Ref, i: i32, v: i64) -> JR<()> {
                let JData::Long(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v, Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_f(r: &Ref, i: i32, v: f32) -> JR<()> {
                let JData::Float(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v.to_bits(), Ordering::Release);
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn japut_d(r: &Ref, i: i32, v: f64) -> JR<()> {
                let JData::Double(s) = &jobj(r)?.data else { unreachable!() };
                s[jindex(s.len(), i)?].store(v.to_bits(), Ordering::Release);
                Ok(())
            }

            /// Reference array store without type check (for internally constructed String[] in concat/ObjectMethods).
            #[allow(dead_code)]
            #[inline]
            fn japut_a(r: &Ref, i: i32, v: Ref) -> JR<()> {
                let JData::Refs(_, a) = &jobj(r)?.data else { unreachable!() };
                let mut s = jlock(a);
                let k = jindex(s.len(), i)?;
                jnote(&v);
                s[k] = v;
                Ok(())
            }

            /// aastore: null first, then the index, then the store's type (ArrayStoreException, named by the value's class).
            #[allow(dead_code)]
            #[inline]
            fn jaastore(r: &Ref, i: i32, v: Ref) -> JR<()> {
                let o = jobj(r)?;
                let JData::Refs(_, a) = &o.data else { unreachable!() };
                let mut s = jlock(a);
                let k = jindex(s.len(), i)?;
                if let Some(x) = &v {
                    if !jaccepts(o.class, x.class) {
                        return Err(jexception(JID_ARRAY_STORE, Some(jclass_name(x.class))));
                    }
                }
                jnote(&v);
                s[k] = v;
                Ok(())
            }

            /// Copies elements between two already-validated arrays (System.arraycopy).
            #[allow(dead_code)]
            fn jarraycopy_data(s: &Arc<Obj>, sp: usize, d: &Arc<Obj>, dp: usize, len: usize, sc: u32, dc: u32) -> JR<()> {
                macro_rules! copy_prim {
                    ($src:expr, $dst:expr) => {{
                        if Arc::ptr_eq(s, d) && dp > sp {
                            for k in (0..len).rev() { $dst[dp + k].store($src[sp + k].load(Ordering::Acquire), Ordering::Release); }
                        } else {
                            for k in 0..len { $dst[dp + k].store($src[sp + k].load(Ordering::Acquire), Ordering::Release); }
                        }
                    }};
                }
                match (&s.data, &d.data) {
                    (JData::Bool(a), JData::Bool(b)) => copy_prim!(a, b),
                    (JData::Byte(a), JData::Byte(b)) => copy_prim!(a, b),
                    (JData::Char(a), JData::Char(b)) => copy_prim!(a, b),
                    (JData::Short(a), JData::Short(b)) => copy_prim!(a, b),
                    (JData::Int(a), JData::Int(b)) => copy_prim!(a, b),
                    (JData::Long(a), JData::Long(b)) => copy_prim!(a, b),
                    (JData::Float(a), JData::Float(b)) => copy_prim!(a, b),
                    (JData::Double(a), JData::Double(b)) => copy_prim!(a, b),
                    (JData::Refs(_, sa), JData::Refs(_, da)) => {
                        let part: Vec<Ref> = jlock(sa)[sp..sp + len].to_vec();
                        let (scomp, dcomp) = (jclass_component(sc), jclass_component(dc));
                        let check = !(scomp == dcomp || jinstance_of(dcomp, scomp));
                        let mut g = jlock(da);
                        for (k, v) in part.into_iter().enumerate() {
                            if check {
                                if let Some(o) = &v {
                                    if !jinstance_of(dcomp, o.class) {
                                        return Err(jexception(JID_ARRAY_STORE, Some(&format!(
                                            "arraycopy: element type mismatch: can not cast one of the elements of {}[] to the type of the destination array, {}",
                                            jclass_name(scomp), jclass_name(dcomp)))));
                                    }
                                }
                            }
                            jnote(&v);
                            g[dp + k] = v;
                        }
                    }
                    _ => unreachable!(),
                }
                Ok(())
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_i(s: &LazyLock<JStatics>, slot: usize) -> i32 {
                s.i[slot].load(Ordering::Acquire) as i32
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_i(s: &LazyLock<JStatics>, slot: usize, v: i32) {
                s.i[slot].store(v as u32, Ordering::Release);
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_j(s: &LazyLock<JStatics>, slot: usize) -> i64 {
                s.j[slot].load(Ordering::Acquire) as i64
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_j(s: &LazyLock<JStatics>, slot: usize, v: i64) {
                s.j[slot].store(v as u64, Ordering::Release);
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_f(s: &LazyLock<JStatics>, slot: usize) -> f32 {
                f32::from_bits(s.i[slot].load(Ordering::Acquire))
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_f(s: &LazyLock<JStatics>, slot: usize, v: f32) {
                s.i[slot].store(v.to_bits(), Ordering::Release);
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_d(s: &LazyLock<JStatics>, slot: usize) -> f64 {
                f64::from_bits(s.j[slot].load(Ordering::Acquire))
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_d(s: &LazyLock<JStatics>, slot: usize, v: f64) {
                s.j[slot].store(v.to_bits(), Ordering::Release);
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_af(s: &LazyLock<JStatics>, slot: usize) -> Ref {
                s.f[slot].get().cloned().flatten()
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_af(s: &LazyLock<JStatics>, slot: usize, v: Ref) {
                let _ = s.f[slot].set(v);
            }

            #[allow(dead_code)]
            #[inline]
            fn jsget_a(s: &LazyLock<JStatics>, slot: usize) -> Ref {
                jlock(&s.a)[slot].clone()
            }

            #[allow(dead_code)]
            #[inline]
            fn jsput_a(s: &LazyLock<JStatics>, slot: usize, v: Ref) {
                jlock(&s.a)[slot] = v;
            }

            /// checkcast (borrowed, leaving the value on the stack); a ClassCastException has no message here.
            #[allow(dead_code)]
            fn jcheck(r: &Ref, ok: fn(u32) -> bool) -> JR<()> {
                if let Some(o) = r {
                    if !ok(o.class) {
                        return Err(jexception(JID_CLASS_CAST, None));
                    }
                }
                Ok(())
            }

            /// checkcast; a ClassCastException has no message here (the JDK's names class loaders).
            #[allow(dead_code)]
            fn jcheckcast(r: Ref, ok: fn(u32) -> bool) -> JR<Ref> {
                jcheck(&r, ok)?;
                Ok(r)
            }

            #[allow(dead_code)]
            fn jinstanceof(r: &Ref, ok: fn(u32) -> bool) -> i32 {
                match r {
                    Some(o) if ok(o.class) => 1,
                    _ => 0,
                }
            }

            /// A class's initialization (JVMS 5.5): once; the thread that runs it may come back to it, the others wait.
            /// A class whose initializer threw is erroneous: using it again throws NoClassDefFoundError, caused by an ExceptionInInitializerError that says
            /// what it threw (observed on Java 21 and 25).
            pub struct JInit {
                /// Whether it was initialized, seen without the lock: nearly every use of a class finds it so.
                ready: std::sync::atomic::AtomicBool,
                state: Mutex<(u8, Option<std::thread::ThreadId>)>,
                done: Condvar,
                /// What its initializer threw, as the JVM keeps it for those who use the class again.
                why: Mutex<String>,
            }

            #[allow(dead_code)]
            impl JInit {
                pub const fn new() -> JInit {
                    JInit { ready: std::sync::atomic::AtomicBool::new(false), state: Mutex::new((0, None)), done: Condvar::new(), why: Mutex::new(String::new()) }
                }
            }

            #[allow(dead_code)]
            #[inline]
            fn jinit(i: &JInit, name: &str, run: fn() -> JR<()>) -> JR<()> {
                if i.ready.load(Ordering::Acquire) { Ok(()) } else { jinit_now(i, name, run) }
            }

            #[allow(dead_code)]
            #[cold]
            fn jinit_now(i: &JInit, name: &str, run: fn() -> JR<()>) -> JR<()> {
                let me = std::thread::current().id();
                let mut s = jlock(&i.state);
                loop {
                    match *s {
                        (2, _) => return Ok(()),
                        (3, _) => {
                            let e = jexception(JID_NO_CLASS, Some(&format!("Could not initialize class {}", name)));
                            let first = jexception(JID_INITIALIZER, Some(jlock(&i.why).as_str()));
                            jset_a(&first, JCAUSE, None);
                            jset_a(&e, JCAUSE, first);
                            return Err(e);
                        }
                        (1, Some(t)) if t == me => return Ok(()),
                        (1, _) => {
                            let away = JRunning::away();
                            s = i.done.wait(s).unwrap_or_else(|e| e.into_inner());
                            drop(away);
                        }
                        _ => break,
                    }
                }
                *s = (1, Some(me));
                drop(s);
                let result = run();
                if let Err(Some(e)) = &result {
                    let message = match e.jref_at(JMESSAGE) {
                        Some(m) => format!(": {}", jstring_text(&Some(m))),
                        _ => String::new(),
                    };
                    *jlock(&i.why) = format!("Exception {}{} [in thread \\"{}\\"]", jclass_name(e.class), message, std::thread::current().name().unwrap_or("main"));
                }
                *jlock(&i.state) = (if result.is_ok() { 2 } else { 3 }, None);
                i.ready.store(result.is_ok(), Ordering::Release);
                i.done.notify_all();
                result.map_err(jinit_failed)
            }
            """;

    /** Each method's Rust name: `class_name__method_name`, made unique by its descriptor, then by a number. */
    static Map<Id, String> names(Set<Id> ids) {
        Map<String, List<Id>> byBase = new TreeMap<>();
        for (Id id : new TreeSet<>(ids)) byBase.computeIfAbsent(snake(simple(id.owner())) + "__" + snake(id.name()), k -> new ArrayList<>()).add(id);
        Map<Id, String> out = new HashMap<>();
        Set<String> taken = new TreeSet<>();
        byBase.forEach((base, list) -> {
            for (Id id : list) {
                String name = list.size() == 1 ? base : base + "__" + descriptorWord(id.descriptor());
                String unique = name;
                for (int n = 2; !taken.add(unique); n++) unique = name + "_" + n;
                out.put(id, unique);
            }
        });
        return out;
    }

    private static String simple(String internal) {
        return internal.substring(internal.lastIndexOf('/') + 1);
    }

    private static String descriptorWord(String descriptor) {
        String params = descriptor.substring(1, descriptor.indexOf(')'));
        if (params.isEmpty()) return "v";
        StringBuilder b = new StringBuilder();
        for (String p : ClassData.parameters(descriptor)) {
            if (b.length() > 0) b.append('_');
            b.append(p.startsWith("L") ? snake(simple(JavaWorld.type(p))) : p.startsWith("[") ? "arr_" + snake(simple(p.replaceAll("[\\[L;]", ""))) : p.toLowerCase(java.util.Locale.ROOT));
        }
        return b.toString();
    }

    /** `MathUtil$Inner` as `math_util_inner`, `lambda$x$0` as `lambda_x_0`. */
    static String snake(String name) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (Character.isUpperCase(c)) {
                boolean afterSmall = i > 0 && (Character.isLowerCase(name.charAt(i - 1)) || Character.isDigit(name.charAt(i - 1)));
                boolean beforeSmall = i > 0 && Character.isUpperCase(name.charAt(i - 1)) && i + 1 < name.length() && Character.isLowerCase(name.charAt(i + 1));
                if ((afterSmall || beforeSmall) && b.length() > 0 && b.charAt(b.length() - 1) != '_') b.append('_');
                b.append(Character.toLowerCase(c));
            } else if (c < 128 && Character.isLetterOrDigit(c)) {
                b.append(c);
            } else if (b.length() > 0 && b.charAt(b.length() - 1) != '_') {
                b.append('_');
            }
        }
        String s = b.toString().replaceAll("_+$", "");
        if (s.isEmpty() || Character.isDigit(s.charAt(0))) s = "m_" + s;
        return s;
    }

    /** translation.md: the count, the reasons, and each method left out with why. */
    static String report(Result r) {
        StringBuilder b = new StringBuilder("# What horizon-port-neoforge's own translator translated\n\n");
        b.append(r.translated().size()).append(" of ").append(r.methods()).append(" methods with a body, from their bytecode");
        b.append(". Objects, arrays, fields, inheritance, lambdas, exceptions and the library model (texts, boxes, collections, Class objects, streams...) are translated; the game comes next.\n\n");
        b.append("| Why the others aren't | Methods |\n|---|---|\n");
        r.reasons().forEach((w, n) -> b.append("| ").append(w.replace("|", "\\|")).append(" | ").append(n).append(" |\n"));
        b.append("\n## Translated\n\n");
        r.translated().forEach((id, name) -> b.append("- `").append(id.display()).append("` as `").append(name).append("`\n"));
        b.append("\n## Not translated\n\n");
        r.why().forEach((id, w) -> b.append("- `").append(id.display()).append("`: ").append(w).append('\n'));
        b.append("\n## Lambdas made whose method isn't translated\n\nEach is made all the same, and refuses when run (an UnsupportedOperationException naming its method).\n\n");
        r.refusing().forEach((id, w) -> b.append("- `").append(id.display()).append("`: ").append(w).append('\n'));
        if (!r.whole().isEmpty() || !r.at().isEmpty()) {
            b.append("\n## Methods written all the same, refusing when called\n\nWhat can't be translated refuses when it runs (`--refuse-when-run`): each of these, called, throws an UnsupportedOperationException saying why.\n\n");
            r.whole().forEach((id, w) -> b.append("- `").append(id.display()).append("`: ").append(w).append('\n'));
            b.append("\n## Instructions refusing when they run\n\nIn methods translated otherwise: each instruction here throws an UnsupportedOperationException saying why when it runs, and only then.\n\n");
            r.at().forEach((id, places) -> places.forEach((pc, w) -> b.append("- `").append(id.display()).append("` at ").append(pc).append(": ").append(w).append('\n')));
        }
        if (!r.calls().isEmpty()) {
            b.append("\n## Virtual calls refusing on some classes\n\nA virtual call refuses when it runs on an object of a class that selects no translated method for it (an UnsupportedOperationException saying why), though no instruction of its caller is listed above: the call, the class, why, and the mod's methods that make it.\n\n");
            r.calls().forEach((said, by) -> b.append("- ").append(said).append(by.isEmpty() ? "; made by the library model's or the stand-ins' code alone"
                    : "; made by " + String.join(", ", by.stream().map(id -> "`" + id.display() + "`").toList())).append('\n'));
        }
        if (!r.libraries().isEmpty()) {
            b.append("\n## Libraries translated with it\n\nOpen libraries translated from their own jars on demand (only what is reached).\n\n");
            b.append("| Jar | Licence | Classes | Methods | Refusing instructions | First reasons |\n|---|---|---|---|---|---|\n");
            for (OpenLibraries.Translated lib : r.libraries()) {
                List<String> top = new ArrayList<>();
                int shown = 0;
                for (Map.Entry<String, Integer> e : lib.reasons().entrySet()) {
                    if (shown++ == 5) break;
                    top.add(e.getKey() + " (" + e.getValue() + ")");
                }
                b.append("| `").append(lib.jar()).append("` | ").append(lib.licence().replace("|", "\\|")).append(" | ")
                        .append(lib.classes()).append(" | ").append(lib.methods()).append(" | ").append(lib.refusing()).append(" | ")
                        .append(top.isEmpty() ? "none" : String.join(", ", top).replace("|", "\\|")).append(" |\n");
            }
        }
        return b.toString();
    }
}
