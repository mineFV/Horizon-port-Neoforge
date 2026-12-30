package horizonneo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * The mod's classes as the translator sees them (the uniform object model, CLAUDE.md phase 4 (b)): every object is
 * an `Arc<Obj>` with a class id and its fields in slots, a superclass's first, as a JVM lays them out; `null` is
 * `None`. This answers what the JVM would: a field's slot, a static field's place, which method a call selects
 * for each class an object can be of, whether a type is another's subtype.
 *
 * The world is closed: the only objects are those the translated code makes (`new`, arrays, lambdas). So a type
 * test or a virtual call is decided over the classes the translation instantiates. A supertype outside the jar
 * (the game's, Java's library) hides its own supertypes: a question that needs them has no answer, and what asks
 * it isn't translated.
 */
final class JavaWorld {
    static final String OBJECT = "java/lang/Object";
    /** The arrays of primitives, with fixed ids 1 to 8 (their stores truncate by their kind). */
    static final List<String> PRIMITIVE_ARRAYS = List.of("[Z", "[B", "[C", "[S", "[I", "[J", "[F", "[D");

    /** The jar's classes, the library model's (`Library`) and reached open library classes (`OpenLibraries`). */
    final Map<String, ClassData> classes;
    /** The jar's own classes. */
    final Set<String> jar;
    /** Reached open library classes translated from their own jars (neither in `jar` nor in the model). */
    final Set<String> openClasses = new java.util.TreeSet<>();
    /** Classes outside the jar and the model, known for their supertypes alone. */
    private final Map<String, ClassData> outside;
    /** Lazy source of open library classes, for on-demand discovery and carried jar lookups. */
    private final OpenLibraries.Index openIndex;
    /** True while JarRust is discovering which open library classes the mod reaches. */
    boolean discovering;
    private final Set<String> openChecked = new HashSet<>();
    /** Ids by type: a class's internal name, an array's descriptor, a lambda's key. */
    private final Map<String, Integer> ids = new TreeMap<>();
    private int next = PRIMITIVE_ARRAYS.size() + 1;

    JavaWorld(Map<String, ClassData> jar) {
        this(jar, Map.of());
    }

    JavaWorld(Map<String, ClassData> jar, Map<String, ClassData> model) {
        this(jar, model, Map.of());
    }

    /**
     * outside: classes of the game, NeoForge and the libraries the mod runs with (`--server`), known for their
     * supertypes alone: they answer subtype questions, and are never translated nor laid out.
     */
    JavaWorld(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside) {
        this(jar, model, outside, OpenLibraries.Index.EMPTY, Set.of());
    }

    JavaWorld(Map<String, ClassData> jar, Map<String, ClassData> model, Map<String, ClassData> outside,
            OpenLibraries.Index openIndex, Set<String> openClasses) {
        this.outside = outside;
        this.openIndex = openIndex == null ? OpenLibraries.Index.EMPTY : openIndex;
        this.openClasses.addAll(openClasses);
        Map<String, ClassData> all = new TreeMap<>(model);
        all.putAll(jar);
        this.classes = all;
        this.jar = new java.util.TreeSet<>(jar.keySet());
        for (int i = 0; i < PRIMITIVE_ARRAYS.size(); i++) ids.put(PRIMITIVE_ARRAYS.get(i), i + 1);
        for (String name : classes.keySet()) if (concrete(name)) ids.put(name, next++);
    }

    /** Whether {@code name} is an open library class translated from its own jar (neither mod nor model). */
    boolean isOpen(String name) {
        return openClasses.contains(name);
    }

    /** Whether {@code name} belongs to a jar the mod carries ({@code META-INF/jarjar/}) and isn't forbidden. */
    boolean isCarried(String name) {
        return openIndex.isCarriedOpen(name);
    }

    /**
     * During discovery, loads {@code type} (and its open supertypes) on demand if it is an open library class not
     * already in {@code jar} or the model. A no-op once discovery is finished.
     */
    void onReference(String type) {
        if (!discovering || type == null || type.isEmpty()) return;
        String name = type;
        while (name.startsWith("[")) name = name.substring(1);
        if (name.length() <= 1) return;
        if (name.startsWith("L") && name.endsWith(";")) name = name.substring(1, name.length() - 1);
        ensureOpen(name);
    }

    void ensureOpen(String name) {
        if (!discovering || name == null || name.isEmpty() || !openChecked.add(name)) return;
        ClassData c = classes.get(name);
        if (c == null && openIndex.hasOpen(name)) {
            c = openIndex.openClass(name);
            if (c != null) {
                classes.put(name, c);
                openClasses.add(name);
                supers.clear();
            }
        }
        if (c != null) {
            if (c.superName != null) ensureOpen(c.superName);
            for (String iface : c.interfaces) ensureOpen(iface);
        }
    }

    // ---- ids ----

    /** A type's id, given when first asked for an array or a lambda. */
    int id(String type) {
        Integer id = ids.get(type);
        if (id != null) return id;
        // An array, a lambda, or a type with no objects of its own (an interface, an abstract class, a type outside
        // the jar): it has an id when a class object stands for it, or for the class objects' tables.
        ids.put(type, next);
        return next++;
    }

    Map<String, Integer> ids() {
        return ids;
    }

    // ---- classes ----

    ClassData cls(String name) {
        return classes.get(name);
    }

    boolean interfaceType(String name) {
        ClassData c = classes.get(name);
        return c != null && (c.access & ClassData.INTERFACE) != 0;
    }

    /** The jar's services files (META-INF/services): each service's providers, as listed, by internal name. */
    final Map<String, List<String>> services = new TreeMap<>();

    /** The jar's mods, in the order NeoForge loads them; empty when its metadata isn't given. */
    List<String> mods = List.of();
    /** The jar's @Mod classes a server makes, by their mod, in that order (JarRust.serverMods); null until they are looked for. */
    Map<String, List<String>> serverMods;
    /** The jar's @Mod classes for a client alone (JarRust.clientMods); null until they are looked for. */
    List<String> clientMods;

    /**
     * The providers ServiceLoader makes of a service of the jar's: each listed once, in order; null when that isn't
     * known (a service outside the jar may have providers elsewhere) or one can't be made as the JDK makes it: a
     * public, concrete class of the jar, a subtype of the service, with a public constructor without parameters.
     */
    List<String> providers(String service) {
        if (!jar.contains(service) && !isCarried(service)) return null;
        List<String> listed = services.getOrDefault(service, List.of());
        for (String p : listed) {
            ClassData c = (jar.contains(p) || isCarried(p)) ? classes.get(p) : null;
            if (c == null || !concrete(p) || (c.access & ClassData.PUBLIC) == 0 || !Boolean.TRUE.equals(subtype(p, service))) return null;
            boolean constructor = false;
            for (ClassData.Method m : c.methods) if (m.name().equals("<init>") && m.descriptor().equals("()V") && (m.access() & ClassData.PUBLIC) != 0) constructor = true;
            if (!constructor) return null;
        }
        return listed;
    }

    /** How many instance fields of each kind a class holds (its superclasses' included): 32-bit primitives (I/F), 64-bit (J/D), lock-free final leaf refs (F), and mutable references (A). */
    record Counts(int i, int j, int f, int a) {}

    private static final int FINAL = 0x0010;
    private final Map<String, Set<String>> onceFields = new HashMap<>();
    private Set<String> reflectedFields;

    /** Whether a descriptor is a final leaf reference type whose objects can never hold a cycle. */
    private static boolean isLeafRef(String d) {
        if (d.length() == 2 && d.charAt(0) == '[') return "ZBCSIJFD".indexOf(d.charAt(1)) >= 0;
        return switch (d) {
            case "Ljava/lang/String;", "Ljava/lang/Class;", "Ljava/lang/Integer;", "Ljava/lang/Long;",
                    "Ljava/lang/Float;", "Ljava/lang/Double;", "Ljava/lang/Boolean;", "Ljava/lang/Byte;",
                    "Ljava/lang/Character;", "Ljava/lang/Short;" -> true;
            default -> false;
        };
    }

    private boolean reflectedField(String cls, String name) {
        if (reflectedFields == null) {
            Set<String> s = new HashSet<>();
            for (Reflection.Found m : reflection().members) if (m.field() != null) s.add(m.owner() + "#" + m.name());
            reflectedFields = s;
        }
        return reflectedFields.contains(cls + "#" + name);
    }

    /**
     * Whether a static final Ref field or an instance final leaf-Ref field can live in a lock-free `OnceLock<Ref>`:
     * written at most once in `<clinit>` / `<init>` outside any loop, never written by reflection, and (for instance
     * fields) a leaf type that can never participate in a reference cycle.
     */
    boolean onceField(String cls, ClassData.Field f) {
        if ((f.access() & FINAL) == 0 || kind(f.descriptor()) != 'A') return false;
        if (!f.isStatic()) {
            if (!isLeafRef(f.descriptor())) return false;
            if (jar.contains(cls) && reflectedField(cls, f.name())) return false;
        }
        return onceFields.computeIfAbsent(cls, this::computeOnceFields).contains((f.isStatic() ? "S:" : "I:") + f.name() + ":" + f.descriptor());
    }

    private Set<String> computeOnceFields(String cls) {
        ClassData data = classes.get(cls);
        if (data == null) return Set.of();
        Set<String> ok = new HashSet<>();
        for (ClassData.Field f : data.fields) {
            if ((f.access() & FINAL) != 0 && kind(f.descriptor()) == 'A' && (f.isStatic() || isLeafRef(f.descriptor()))) {
                ok.add((f.isStatic() ? "S:" : "I:") + f.name() + ":" + f.descriptor());
            }
        }
        if (ok.isEmpty()) return Set.of();
        for (ClassData.Method m : data.methods) {
            if (m.body() == null) continue;
            List<Bytecode.Insn> code;
            try {
                code = Bytecode.decode(m.body().code());
            } catch (Bytecode.Invalid e) {
                return Set.of();
            }
            List<int[]> back = new ArrayList<>();
            for (Bytecode.Insn insn : code) {
                for (int t : insn.targets()) if (t <= insn.pc()) back.add(new int[] {t, insn.pc()});
            }
            Set<String> seenInMethod = new HashSet<>();
            for (Bytecode.Insn insn : code) {
                int op = insn.op();
                if (op != Bytecode.PUTSTATIC && op != Bytecode.PUTFIELD) continue;
                String[] ref = data.pool.member(insn.index());
                if (!ref[0].equals(cls)) continue;
                String key = (op == Bytecode.PUTSTATIC ? "S:" : "I:") + ref[1] + ":" + ref[2];
                if (!ok.contains(key)) continue;
                String expected = op == Bytecode.PUTSTATIC ? "<clinit>" : "<init>";
                boolean inLoop = false;
                for (int[] b : back) if (b[0] <= insn.pc() && insn.pc() <= b[1]) inLoop = true;
                if (!m.name().equals(expected) || inLoop || !seenInMethod.add(key)) ok.remove(key);
            }
        }
        return ok;
    }

    /** A class of the jar that can have objects: not an interface nor abstract, with every superclass in the jar. */
    boolean concrete(String name) {
        ClassData c = classes.get(name);
        if (c == null || (c.access & (ClassData.INTERFACE | ClassData.ABSTRACT)) != 0) return false;
        for (String s = c.superName; s != null && !s.equals(OBJECT); ) {
            ClassData up = classes.get(s);
            if (up == null) return false;
            s = up.superName;
        }
        return c.superName != null || name.equals(OBJECT);
    }

    /** The instance fields' counts by kind, the superclasses' included; null when a superclass isn't in the jar. */
    Counts counts(String name) {
        if (name.equals(OBJECT)) return new Counts(0, 0, 0, 0);
        ClassData c = classes.get(name);
        if (c == null || c.superName == null) return null;
        Counts sup = counts(c.superName);
        if (sup == null) return null;
        int i = sup.i(), j = sup.j(), f = sup.f(), a = sup.a();
        for (ClassData.Field field : c.fields) {
            if (field.isStatic()) continue;
            switch (kind(field.descriptor())) {
                case 'I', 'F' -> i++;
                case 'J', 'D' -> j++;
                default -> {
                    if (onceField(name, field)) f++;
                    else a++;
                }
            }
        }
        return new Counts(i, j, f, a);
    }

    /** The stack kind of a descriptor: I (int, boolean, byte, char, short), J, F, D, A (a reference). */
    static char kind(String d) {
        return switch (d.charAt(0)) {
            case 'J' -> 'J';
            case 'F' -> 'F';
            case 'D' -> 'D';
            case 'L', '[' -> 'A';
            default -> 'I';
        };
    }

    // ---- fields ----

    /** A field as resolved: the class that declares it, its slot there, its kind. why: why it can't be, else null. */
    private Set<String> jarDeclared;

    /** Whether a class of the jar declares a method of this name and descriptor (MethodRust.sides). */
    boolean jarDeclares(String name, String descriptor) {
        if (jarDeclared == null) {
            Set<String> s = new java.util.HashSet<>();
            for (String c : jar) for (ClassData.Method m : classes.get(c).methods) s.add(m.name() + m.descriptor());
            jarDeclared = s;
        }
        return jarDeclared.contains(name + descriptor);
    }

    record FieldAt(String declaring, int slot, char kind, String descriptor, Object constant, boolean once, String why) {}

    FieldAt field(String owner, String name, String descriptor, boolean isStatic) {
        if (isStatic) {
            // The JVM's order: the class, its superinterfaces, then its superclass.
            Deque<String> todo = new ArrayDeque<>(List.of(owner));
            Set<String> seen = new HashSet<>();
            while (!todo.isEmpty()) {
                String c = todo.poll();
                if (!seen.add(c)) continue;
                ClassData data = classes.get(c);
                if (data == null) {
                    if (c.equals(OBJECT)) continue;
                    return new FieldAt(null, 0, ' ', descriptor, null, false, "a static field outside the jar: " + owner.replace('/', '.') + "." + name + " (in " + c.replace('/', '.') + " or above it)");
                }
                int si = 0, sj = 0, sf = 0, sa = 0;
                for (ClassData.Field f : data.fields) {
                    if (!f.isStatic()) continue;
                    char k = kind(f.descriptor());
                    boolean once = k == 'A' && onceField(c, f);
                    int slot = switch (k) {
                        case 'I', 'F' -> si++;
                        case 'J', 'D' -> sj++;
                        default -> once ? sf++ : sa++;
                    };
                    if (f.name().equals(name) && f.descriptor().equals(descriptor)) {
                        return new FieldAt(c, slot, k, descriptor, f.constant(), once, null);
                    }
                }
                todo.addAll(data.interfaces);
                if (data.superName != null) todo.add(data.superName);
            }
            return new FieldAt(null, 0, ' ', descriptor, null, false, "a static field it can't find: " + owner.replace('/', '.') + "." + name);
        }
        for (String c = owner; c != null && !c.equals(OBJECT); ) {
            ClassData data = classes.get(c);
            if (data == null) return new FieldAt(null, 0, ' ', descriptor, null, false, "a field of a class outside the jar: " + c.replace('/', '.') + "." + name);
            Counts before = counts(data.superName);
            if (before == null) return new FieldAt(null, 0, ' ', descriptor, null, false, "a field of a class whose superclass is outside the jar: " + c.replace('/', '.') + "." + name);
            int si = before.i(), sj = before.j(), sf = before.f(), sa = before.a();
            for (ClassData.Field f : data.fields) {
                if (f.isStatic()) continue;
                char k = kind(f.descriptor());
                boolean once = k == 'A' && onceField(c, f);
                int slot = switch (k) {
                    case 'I', 'F' -> si++;
                    case 'J', 'D' -> sj++;
                    default -> once ? sf++ : sa++;
                };
                if (f.name().equals(name) && f.descriptor().equals(descriptor)) return new FieldAt(c, slot, k, descriptor, null, once, null);
            }
            c = data.superName;
        }
        return new FieldAt(null, 0, ' ', descriptor, null, false, "a field it can't find: " + owner.replace('/', '.') + "." + name);
    }

    /**
     * The method of a stand-in's that gives a field of the game's class it doesn't keep (`horizonField_` and the field's name): what Horizon says each
     * time it is read (how a player is turned, how hard a block of the game's is); or that is told what is written to it (`horizonPut_`). null for a
     * field that is there, or that has none.
     */
    String[] standsFor(String owner, String name, String descriptor, boolean read) {
        // Named by a class of the mod's too: its code reads what it has of the game's by its own name (this.yBodyRot).
        if (isOpen(owner) || field(owner, name, descriptor, false).why() == null) return null;
        String[] method = read ? new String[] {"horizonField_" + name, "()" + descriptor} : new String[] {"horizonPut_" + name, "(" + descriptor + ")V"};
        for (String c = owner; c != null && classes.containsKey(c); c = classes.get(c).superName) if (declared(c, method[0], method[1]) != null) return method;
        return null;
    }

    private Reflection reflection;

    /** The members of the jar's classes its code finds by their names, and its scanned annotations. */
    Reflection reflection() {
        if (reflection == null) reflection = Reflection.of(this);
        return reflection;
    }

    /** A class's static fields, in slot order. */
    List<ClassData.Field> statics(String name) {
        List<ClassData.Field> out = new ArrayList<>();
        for (ClassData.Field f : classes.get(name).fields) if (f.isStatic()) out.add(f);
        return out;
    }

    /** The classes initialized before this one, from the top: its superclasses in the jar, then it. */
    List<String> initOrder(String name) {
        List<String> out = new ArrayList<>();
        for (String c = name; c != null && classes.containsKey(c); c = classes.get(c).superName) out.add(0, c);
        return out;
    }

    /** Whether initializing the class reaches a superclass outside the jar (other than Object), whose own initializer isn't known. */
    boolean initLeaves(String name) {
        String c = name;
        while (c != null && classes.containsKey(c)) c = classes.get(c).superName;
        return c != null && !c.equals(OBJECT);
    }

    // ---- the JDK's own types, for their supertypes ----

    private final Map<String, ClassData> jdk = new TreeMap<>();

    /**
     * A class of Java's library the model doesn't have, read from the JDK this tool runs on (`jrt:/`), for its
     * supertypes only: they are the same in every JDK since the type came in. null when it isn't one of the JDK's.
     */
    ClassData jdkClass(String name) {
        if (!name.startsWith("java/") && !name.startsWith("javax/")) return null;
        if (jdk.containsKey(name)) return jdk.get(name);
        ClassData found = null;
        try {
            java.nio.file.FileSystem jrt = java.nio.file.FileSystems.getFileSystem(java.net.URI.create("jrt:/"));
            int slash = name.lastIndexOf('/');
            java.nio.file.Path modules = jrt.getPath("/packages", name.substring(0, slash).replace('/', '.'));
            if (java.nio.file.Files.isDirectory(modules)) {
                try (var list = java.nio.file.Files.list(modules)) {
                    for (java.nio.file.Path module : list.toList()) {
                        java.nio.file.Path file = jrt.getPath("/modules", module.getFileName().toString(), name + ".class");
                        if (java.nio.file.Files.isRegularFile(file)) found = ClassData.parse(java.nio.file.Files.readAllBytes(file));
                    }
                }
            }
        } catch (java.io.IOException | RuntimeException e) {
            found = null;
        }
        jdk.put(name, found);
        return found;
    }

    /** A type's superclass and interfaces, from the jar, the model, the JDK, the classes outside or carried jars; null when none has it. */
    private ClassData known(String name) {
        ClassData c = classes.get(name);
        if (c != null) return c;
        c = jdkClass(name);
        if (c != null) return c;
        c = outside.get(name);
        return c != null ? c : openIndex.openClass(name);
    }

    /**
     * The classes of these jars, by internal name, the first jar's first: what `--server` reads from a NeoForge
     * server's libraries (NeoForge's patched classes before the game's own, as `Dump.classpath` orders them).
     */
    static Map<String, ClassData> outside(List<java.nio.file.Path> jars) throws java.io.IOException {
        Map<String, ClassData> out = new java.util.HashMap<>();
        for (java.nio.file.Path p : jars) {
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(p.toFile())) {
                for (var e = zip.entries(); e.hasMoreElements(); ) {
                    java.util.zip.ZipEntry entry = e.nextElement();
                    String name = entry.getName();
                    if (entry.isDirectory() || !name.endsWith(".class") || name.startsWith("META-INF/") || name.endsWith("module-info.class")) continue;
                    String internal = name.substring(0, name.length() - ".class".length());
                    if (out.containsKey(internal)) continue;
                    try {
                        ClassData c = ClassData.parse(ModJar.read(zip, entry, Analyzer.MAX_CLASS));
                        out.putIfAbsent(c.name, c);
                    } catch (RuntimeException | java.io.IOException unreadable) {
                        // A class this reader can't parse stays unknown: questions about it stay unanswered.
                    }
                }
            }
        }
        return out;
    }

    /**
     * A supertype of c (c itself included) that isn't known, or null when every one is: an object of such a class
     * would leave every question "is it a ...?" about it without an answer, so the translation doesn't make one.
     */
    String unknownSupertype(String c) {
        Deque<String> todo = new ArrayDeque<>(List.of(c));
        Set<String> seen = new HashSet<>();
        while (!todo.isEmpty()) {
            String t = todo.poll();
            if (!seen.add(t) || t.equals(OBJECT)) continue;
            ClassData data = known(t);
            if (data == null) return t;
            todo.addAll(data.interfaces);
            if (data.superName != null) todo.add(data.superName);
        }
        return null;
    }

    // ---- subtypes ----

    /**
     * A type's supertypes, found once: its superclasses in a chain (broken: it reached a class not read, not
     * Object), and all its supertypes (unknown: one of them wasn't read). Answering each "is a a t?" from them, rather
     * than remembering each answer, keeps a big jar's pairs out of memory.
     */
    private record Supers(Set<String> chain, boolean chainBroken, Set<String> all, boolean unknownAny) {}

    private final Map<String, Supers> supers = new java.util.HashMap<>();

    private Supers supers(String start) {
        Supers found = supers.get(start);
        if (found != null) return found;
        Set<String> chain = new HashSet<>();
        boolean broken = false;
        ClassData first = known(start);
        if (first != null) {
            for (String c = first.superName; c != null; ) {
                chain.add(c);
                ClassData data = known(c);
                if (data == null) {
                    broken = !c.equals(OBJECT);
                    break;
                }
                c = data.superName;
            }
        }
        Set<String> all = new HashSet<>();
        boolean unknown = false;
        Deque<String> todo = new ArrayDeque<>(List.of(start));
        while (!todo.isEmpty()) {
            String c = todo.poll();
            if (!all.add(c)) continue;
            ClassData data = known(c);
            if (data == null) {
                if (!c.equals(OBJECT)) unknown = true;
                continue;
            }
            todo.addAll(data.interfaces);
            if (data.superName != null) todo.add(data.superName);
        }
        found = new Supers(chain, broken, all, unknown);
        supers.put(start, found);
        return found;
    }

    /** Whether type a (a class, an array descriptor or a lambda key) is a subtype of t; null when it can't be told. */
    Boolean subtype(String a, String t) {
        return subtypeOf(a, t);
    }

    private Boolean subtypeOf(String a, String t) {
        if (a.equals(t) || t.equals(OBJECT)) return true;
        if (a.startsWith("[")) {
            if (t.equals("java/lang/Cloneable") || t.equals("java/io/Serializable")) return true;
            if (!t.startsWith("[")) return false;
            String ac = a.substring(1), tc = t.substring(1);
            if (ac.length() == 1 || tc.length() == 1) return ac.equals(tc);
            return subtype(type(ac), type(tc));
        }
        if (t.startsWith("[")) return false;
        String start = a.startsWith(LAMBDA) ? lambdaInterface(a) : a;
        if (start.equals(t)) return true;
        ClassData target = classes.get(t);
        // A class of the library model that isn't public (a nested one of java.util's) has no subclass outside java.*,
        // where only the JDK may put classes: none of the jar's or the game's is one.
        if (target != null && (target.access & ClassData.PUBLIC) == 0 && t.startsWith("java/") && !a.startsWith("java/") && !a.startsWith("[")) return false;
        // A final class has no subclass: only itself is one (an array or a lambda's class never).
        if (target != null && (target.access & ClassData.FINAL) != 0 && (target.access & ClassData.INTERFACE) == 0) return false;
        if (target != null && (target.access & ClassData.INTERFACE) == 0) {
            // A class: only the superclasses lead to it (a lambda's class has Object's alone).
            if (a.startsWith(LAMBDA)) return false;
            if (known(a) == null) return jar.contains(t) && !jar.contains(a) ? false : null;
            Supers sup = supers(a);
            if (sup.chain().contains(t)) return true;
            if (!sup.chainBroken() || jar.contains(t)) return false;
            return null;
        }
        // A type outside the jar can't be a subtype of one of the jar's: the game and Java's library don't know the
        // mod, and a mod this one is built on can't be built on it in turn. Only a type outside the jar may hide
        // behind one.
        Supers sup = supers(start);
        if (sup.all().contains(t)) return true;
        if (sup.unknownAny() && !jar.contains(t)) return null;
        return false;
    }

    /** `Lfoo/Bar;` as foo/Bar, `[I` as itself. */
    static String type(String descriptor) {
        return descriptor.startsWith("L") ? descriptor.substring(1, descriptor.length() - 1) : descriptor;
    }

    // ---- methods ----

    /** The method a class declares, by name and descriptor; null when none. */
    ClassData.Method declared(String owner, String name, String descriptor) {
        ClassData c = classes.get(owner);
        if (c == null) return null;
        for (ClassData.Method m : c.methods) if (m.name().equals(name) && m.descriptor().equals(descriptor)) return m;
        return null;
    }

    /** A selected method: its id, or why there is none certain. */
    record Selected(JarRust.Id id, String why) {}

    /**
     * What invokevirtual or invokeinterface selects on an object of class r (JVMS 5.4.6): the first class up from r
     * that declares it, not private nor static nor abstract; else the one default method among its interfaces.
     */
    Selected select(String r, String name, String descriptor) {
        for (String c = r; c != null; ) {
            ClassData data = classes.get(c);
            if (data == null && c.equals(OBJECT)) break;
            if (data == null) {
                // Read from outside (the JDK's, the game's with --server): it answers which methods it declares.
                ClassData read = r.startsWith(LAMBDA) || !interfaceOutside(c) ? null : known(c);
                if (read == null) return new Selected(null, "on " + r.replace('/', '.') + " it may be " + c.replace('/', '.') + "'s, outside the jar");
                for (ClassData.Method d : read.methods) {
                    if (d.name().equals(name) && d.descriptor().equals(descriptor) && !d.isStatic() && (d.access() & (ClassData.ABSTRACT | 0x0002)) == 0) {
                        return new Selected(null, "on " + r.replace('/', '.') + " it is " + c.replace('/', '.') + "'s, outside the jar");
                    }
                }
                break;
            }
            ClassData.Method m = declared(c, name, descriptor);
            if (m != null && !m.isStatic() && (m.access() & 0x0002) == 0) {
                if ((m.access() & ClassData.ABSTRACT) != 0) break;
                return new Selected(new JarRust.Id(c, name, descriptor), null);
            }
            c = data.superName;
        }
        // Default methods: the one non-abstract among the superinterfaces.
        List<JarRust.Id> found = new ArrayList<>();
        Deque<String> todo = new ArrayDeque<>();
        for (String c = r; c != null && classes.containsKey(c); c = classes.get(c).superName) todo.addAll(classes.get(c).interfaces);
        Set<String> seen = new HashSet<>();
        while (!todo.isEmpty()) {
            String i = todo.poll();
            if (!seen.add(i)) continue;
            ClassData data = known(i);
            if (data == null) return new Selected(null, "on " + r.replace('/', '.') + " it may be a default method of " + i.replace('/', '.') + ", outside the jar");
            ClassData.Method m = null;
            for (ClassData.Method d : data.methods) if (d.name().equals(name) && d.descriptor().equals(descriptor)) m = d;
            if (m != null && !m.isStatic() && (m.access() & (ClassData.ABSTRACT | 0x0002)) == 0) found.add(new JarRust.Id(i, name, descriptor));
            todo.addAll(data.interfaces);
        }
        // The maximally-specific ones (JVMS 5.4.3.3): a default an interface overrides in a subinterface isn't one, though
        // it be an interface's read from outside (the game's TranslatableEnum, under a mod's interface that overrides it).
        List<JarRust.Id> specific = new ArrayList<>();
        for (JarRust.Id f : found) {
            boolean overridden = false;
            for (JarRust.Id g : found) if (g != f && Boolean.TRUE.equals(subtype(g.owner(), f.owner()))) overridden = true;
            if (!overridden) specific.add(f);
        }
        found = specific;
        for (JarRust.Id f : found) {
            // An interface read from outside (the JDK's, the game's) declares the default that may run: it isn't translated.
            if (!classes.containsKey(f.owner())) return new Selected(null, "on " + r.replace('/', '.') + " it is a default method of " + f.owner().replace('/', '.') + ", outside the jar");
        }
        if (found.size() == 1) return new Selected(found.get(0), null);
        if (declared(OBJECT, name, descriptor) == null && objectMethod(name, descriptor)) return new Selected(null, "it is java.lang.Object's own " + name);
        return new Selected(null, found.isEmpty() ? "nothing implements " + name + descriptor + " on " + r.replace('/', '.') : "several default methods could be " + name);
    }

    /**
     * What invokevirtual or invokeinterface selects on a lambda: its class extends Object and implements the interface,
     * so Object's methods come first (an interface that redeclares equals, as Comparator does, doesn't hide Object's),
     * then the interface's own and its defaults.
     */
    Selected selectOnLambda(String key, String name, String descriptor) {
        ClassData.Method m = declared(OBJECT, name, descriptor);
        if (m != null && !m.isStatic() && (m.access() & (ClassData.ABSTRACT | 0x0002)) == 0) return new Selected(new JarRust.Id(OBJECT, name, descriptor), null);
        return select(lambdaInterface(key), name, descriptor);
    }

    /** An enum's own class (not a constant's body): ACC_ENUM, and Enum its superclass. */
    boolean enumClass(String c) {
        ClassData data = classes.get(c);
        return data != null && (data.access & 0x4000) != 0 && "java/lang/Enum".equals(data.superName);
    }

    /**
     * The classes in the jars the mod carries (META-INF/jarjar): there when it runs, though not read here, so never
     * taken for absent.
     */
    final Set<String> carried = new HashSet<>();

    /**
     * The jar's classes in the order of its entries (JarRust.order), for the order FML registers its
     * @EventBusSubscriber classes in; empty when not read (their names' order is taken then).
     */
    final List<String> order = new ArrayList<>();

    /**
     * Whether what can't be translated refuses when it runs rather than keeping out what needs it (the maintainer's
     * plan for the first working block, 2026-12-01): an instruction whose need can't be met throws an
     * UnsupportedOperationException naming it, when it runs, and a method none of whose body can be (its bytecode, a
     * type test over the objects there are, a class it initializes outside the jar) is written all the same, its call
     * refusing; a virtual call that can't select a method on a class refuses there. See JarRust.
     */
    boolean refuseWhenRun;

    /** Whether Horizon's side of the bridge is written over the translation (BridgeRust): HorizonBridge is written for it then, and all that leads to. */
    boolean bridged = true;

    /**
     * Whether class c isn't there when the mod runs, known only with --server: not the jar's, the model's, one of the
     * server's libraries (the game's and NeoForge's among them), one the jar carries, nor the JDK's. Another mod's most
     * often: a mod's translation runs alone on Horizon, so another mod's classes aren't there, even where a modpack
     * would have them (the maintainer's decision, 2026-11-23); or the client's (clientOnly). Java's own library's are
     * never taken for absent: the JDK the mod runs on may not be the one this tool runs on.
     */
    boolean absent(String c) {
        if (!outside.containsKey("net/minecraft/server/MinecraftServer") || c.startsWith("[") || Library.library(c)) return false;
        return !classes.containsKey(c) && !outside.containsKey(c) && !carried.contains(c) && !openIndex.hasOpen(c) && jdkClass(c) == null;
    }

    /** Whether class c, of neither the jar nor the model, is there when the mod runs: one of the server's libraries, known only with --server; not one a dedicated server won't load. */
    boolean there(String c) {
        return outside.containsKey("net/minecraft/server/MinecraftServer") && outside.containsKey(c) && !clientMarked(c) && absentSupertype(c) == null;
    }

    private final Map<String, String> absentSupertypes = new HashMap<>();

    /**
     * The class that isn't there (absent) on which loading class c fails, c itself being there: as the JVM loads a
     * class's supertypes, its interfaces first, in their order, then its superclass, each of them failing on its own
     * supertypes alike (observed on Java 21 and 25); null when c loads, or isn't there itself. A class of the mod
     * implementing another mod's interface, such as Mekanism's GPIntegration (GrandPower's ILongEnergyStorage), so
     * can't be loaded: naming it throws as naming that interface does. Known only with --server, as absent is.
     */
    String absentSupertype(String c) {
        if (absentSupertypes.containsKey(c)) return absentSupertypes.get(c);
        absentSupertypes.put(c, null);
        String found = null;
        ClassData data = c.startsWith("[") || Library.library(c) || absent(c) ? null : known(c);
        if (data != null) {
            List<String> supertypes = new ArrayList<>(data.interfaces);
            if (data.superName != null) supertypes.add(data.superName);
            for (String s : supertypes) {
                found = absent(s) ? s : absentSupertype(s);
                if (found != null) break;
            }
        }
        absentSupertypes.put(c, found);
        return found;
    }

    private final Map<String, String> unlinkables = new HashMap<>();

    /**
     * The class that isn't there (absent) on which linking class c of the jar fails: one that a method of it catches, or of its superclass, linked
     * before it; null when it links. The JVM's verifier loads what a class's exception tables name, so such a class is there (a test for it, an array of
     * it, its class object), but making one, calling a static method of it or using a static field throws, each time (observed on Java 21 and 25): none
     * of its methods ever runs. Mekanism's CCComputerHelper, which catches ComputerCraft's LuaException, is one.
     */
    String unlinkable(String c) {
        if (unlinkables.containsKey(c)) return unlinkables.get(c);
        unlinkables.put(c, null);
        ClassData data = jar.contains(c) ? classes.get(c) : null;
        String found = data == null || data.superName == null ? null : unlinkable(data.superName);
        if (data != null && found == null) {
            for (ClassData.Method m : data.methods) {
                if (m.body() == null) continue;
                for (ClassData.Handler h : m.body().handlers()) if (found == null && h.type() != null && absent(h.type())) found = h.type();
            }
        }
        unlinkables.put(c, found);
        return found;
    }

    /**
     * Whether c is a class of the game or NeoForge that a dedicated server doesn't have (the client's), known only
     * with --server: a server's classes were read (MinecraftServer among them) and c isn't one of them.
     */
    boolean clientOnly(String c) {
        if (!outside.containsKey("net/minecraft/server/MinecraftServer")) return false;
        if (!(c.startsWith("net/minecraft/") || c.startsWith("com/mojang/blaze3d/") || c.startsWith("net/neoforged/"))) return false;
        return !classes.containsKey(c) && !outside.containsKey(c);
    }

    /**
     * Whether c is a class marked @OnlyIn(Dist.CLIENT), of the jar or read with --server: on a dedicated server,
     * NeoForge refuses to load it (observed: a RuntimeException, "Attempted to load class c for invalid dist
     * DEDICATED_SERVER", when an instruction naming it runs). Not one the model stands in for: the mod's own screens run
     * over those (v37), in the one program Horizon's client and its world are.
     */
    boolean clientMarked(String c) {
        if (!jar.contains(c) && classes.containsKey(c)) return false;
        ClassData d = jar.contains(c) ? classes.get(c) : outside.get(c);
        if (d == null) return false;
        for (ClassData.Annotation a : d.annotations) {
            if (a.type().equals("Lnet/neoforged/api/distmarker/OnlyIn;") && a.values().get("value") instanceof ClassData.EnumConstant e && e.name().equals("CLIENT")) return true;
        }
        return false;
    }

    /** A supertype of c that is the client's (clientOnly or clientMarked), c itself not counted; null when none is. */
    String clientSupertype(String c) {
        java.util.Deque<String> todo = new java.util.ArrayDeque<>();
        Set<String> seen = new java.util.HashSet<>();
        ClassData d = known(c);
        if (d == null) return null;
        if (d.superName != null) todo.add(d.superName);
        todo.addAll(d.interfaces);
        while (!todo.isEmpty()) {
            String t = todo.poll();
            if (!seen.add(t)) continue;
            if (clientOnly(t) || clientMarked(t)) return t;
            ClassData x = known(t);
            if (x == null) continue;
            if (x.superName != null) todo.add(x.superName);
            todo.addAll(x.interfaces);
        }
        return null;
    }

    /** A type's superclass and interfaces as far as they are known (the jar, the model, the JDK, --server); null when it isn't. */
    ClassData knownClass(String name) {
        return known(name);
    }

    /** Whether c is an interface known from outside the jar and the model. */
    private boolean interfaceOutside(String c) {
        ClassData data = known(c);
        return data != null && !classes.containsKey(c) && (data.access & ClassData.INTERFACE) != 0;
    }

    private static boolean objectMethod(String name, String descriptor) {
        return Set.of("equals(Ljava/lang/Object;)Z", "hashCode()I", "toString()Ljava/lang/String;", "getClass()Ljava/lang/Class;", "clone()Ljava/lang/Object;",
                "finalize()V", "notify()V", "notifyAll()V", "wait()V", "wait(J)V", "wait(JI)V").contains(name + descriptor);
    }

    /**
     * What invokespecial calls (JVMS 6.5, invokespecial): a constructor or a private method of the class named; a
     * superclass's method, from that class up.
     */
    Selected special(String current, String owner, String name, String descriptor) {
        if (name.equals("<init>")) {
            if (owner.equals(OBJECT)) return new Selected(null, null);
            if (!classes.containsKey(owner)) return new Selected(null, "it calls the constructor of " + owner.replace('/', '.') + ", outside the jar");
            return declared(owner, name, descriptor) == null ? new Selected(null, "no such constructor") : new Selected(new JarRust.Id(owner, name, descriptor), null);
        }
        ClassData.Method m = declared(owner, name, descriptor);
        if (m != null && (m.access() & 0x0002) != 0) return new Selected(new JarRust.Id(owner, name, descriptor), null);
        return select(owner, name, descriptor);
    }

    // ---- lambdas ----

    static final String LAMBDA = "lambda:";

    /** The key of a primitive type's or void's class object: "primitive:I" for int.class. */
    static final String PRIMITIVE = "primitive:";

    /** The descriptors of the primitive types and void. */
    static final String PRIMITIVES = "ZBCSIJFDV";

    /** The ObjectMethods sites (a record's equals, hashCode, toString), by key. */
    final Map<String, MethodRust.ObjectMethodsSite> objectMethods = new LinkedHashMap<>();

    /** The lambda sites the translation keeps, by key (`lambda:owner#index`). */
    final Map<String, ClassData.LambdaSite> lambdas = new LinkedHashMap<>();

    static String lambdaKey(String owner, int index) {
        return LAMBDA + owner + "#" + index;
    }

    String lambdaInterface(String key) {
        return JavaWorld.type(ClassData.returns(lambdas.get(key).site()));
    }

    /** The concrete classes of the jar, sorted. */
    List<String> concreteClasses() {
        List<String> out = new ArrayList<>();
        for (String name : classes.keySet()) if (concrete(name)) out.add(name);
        return out;
    }
}
