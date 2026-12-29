package horizonneo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * What of the mod's classes its code finds at run time by a name (java.lang.reflect's fields and methods, Class.forName), and what FML's scan of its
 * jar gives it (ModFileScanData): the translation's world is closed, so they are listed here, and only they are found (JarMembers, HorizonScan).
 *
 * An annotation is listed when the mod's code has its class as a constant (Mekanism's `Type.getType(ContainerSync.class)`); a field one is on, and
 * the methods of its class its texts name (`getter = "getVolume"`), are found by their names; and so is a member whose name is a text constant beside
 * its class's in a method that calls one taking a class then a text (`getGetterHandle(TileEntityBasicLaser.class, "digging")`).
 */
final class Reflection {
    /** A field, or a method (the other is null), and the class that declares it. */
    record Found(String owner, ClassData.Field field, ClassData.Method method) {
        String name() {
            return field != null ? field.name() : method.name();
        }

        int access() {
            return field != null ? field.access() : method.access() | 0x10000;
        }

        /** Its type or what it gives, for -1; its parameters' from 0. */
        List<String> types() {
            if (field != null) return List.of(field.descriptor());
            List<String> all = new ArrayList<>(List.of(ClassData.returns(method.descriptor())));
            all.addAll(ClassData.parameters(method.descriptor()));
            return all;
        }
    }

    /** An annotation as FML's scan gives it: its type, what it is on ("TYPE", "FIELD", "METHOD"), the class, the member, its values. */
    record Scanned(String type, String on, String owner, String member, Map<String, Object> values) {}

    final List<Found> members = new ArrayList<>();
    final List<Scanned> scanned = new ArrayList<>();
    /** The classes Class.forName finds: those that own a member found so, or something scanned. */
    final Set<String> classes = new TreeSet<>();

    static Reflection of(JavaWorld world) {
        Reflection out = new Reflection();
        Set<String> jar = new TreeSet<>(world.jar), asked = new TreeSet<>();
        Map<String, Found> found = new LinkedHashMap<>();
        for (String c : jar) {
            for (ClassData.Method m : world.cls(c).methods) {
                Set<String> types = new LinkedHashSet<>(), texts = new LinkedHashSet<>();
                boolean named = false;
                for (ClassData.Op op : m.code()) {
                    switch (op.kind()) {
                        case TYPE -> types.add(op.owner());
                        case STRING -> texts.add((String) op.value());
                        case CALL, NEW -> named |= op.descriptor() != null && op.descriptor().contains("Ljava/lang/Class;Ljava/lang/String;");
                        default -> {
                        }
                    }
                }
                for (String t : types) {
                    if (world.knownClass(t) != null && (world.knownClass(t).access & 0x2000) != 0) asked.add("L" + t + ";");
                    if (named && world.jar.contains(t)) for (String text : texts) out.named(world, found, t, text, false);
                }
            }
        }
        for (String c : inEntries(world, jar)) {
            ClassData data = world.cls(c);
            for (ClassData.Annotation a : data.annotations) out.scan(asked, a, "TYPE", c, c.replace('/', '.'));
            for (ClassData.Field f : data.fields) {
                for (ClassData.Annotation a : f.annotations()) {
                    if (!out.scan(asked, a, "FIELD", c, f.name())) continue;
                    found.putIfAbsent(c + "#" + f.name(), new Found(c, f, null));
                    for (Object v : a.values().values()) for (Object text : v instanceof List<?> l ? l : List.of(v)) if (text instanceof String s && !s.isEmpty()) out.named(world, found, c, s, true);
                }
            }
            for (ClassData.Method m : data.methods) for (ClassData.Annotation a : m.annotations()) out.scan(asked, a, "METHOD", c, m.name() + m.descriptor());
        }
        // Observed (essais' explore Scan): FML gives the last it met first, class after class of the jar's entries.
        java.util.Collections.reverse(out.scanned);
        out.members.addAll(found.values());
        for (Found f : out.members) out.classes.add(f.owner());
        for (Scanned s : out.scanned) out.classes.add(s.owner());
        return out;
    }

    /** The jar's classes in the order of its entries, where that is known, then the others by name. */
    private static List<String> inEntries(JavaWorld world, Set<String> jar) {
        Set<String> all = new LinkedHashSet<>();
        for (String c : world.order) if (jar.contains(c)) all.add(c);
        all.addAll(jar);
        return new ArrayList<>(all);
    }

    private boolean scan(Set<String> asked, ClassData.Annotation a, String on, String owner, String member) {
        if (!asked.contains(a.type())) return false;
        scanned.add(new Scanned(a.type(), on, owner, member, a.values()));
        return true;
    }

    /** The members of that name: the class's own, or above it in the jar as well (`above`: a method an annotation names may be inherited). */
    private void named(JavaWorld world, Map<String, Found> found, String owner, String name, boolean above) {
        for (String c = owner; c != null && world.jar.contains(c); c = above ? world.cls(c).superName : null) {
            ClassData data = world.cls(c);
            for (ClassData.Field f : data.fields) if (!above && f.name().equals(name)) found.putIfAbsent(c + "#" + name, new Found(c, f, null));
            for (ClassData.Method m : data.methods) {
                if (m.name().equals(name) && !name.startsWith("<")) found.putIfAbsent(c + "#" + name + m.descriptor(), new Found(c, null, m));
            }
        }
    }

    /**
     * The scanned annotations as HorizonScan reads them, a text each: the type, what it is on, the class's descriptor, the member, then its values,
     * their name before each, a value a letter and its text (a list: how many, then each), all a line each.
     */
    static String text(Scanned s) {
        StringBuilder b = new StringBuilder(s.type()).append('\n').append(s.on()).append("\nL").append(s.owner()).append(";\n").append(s.member());
        s.values().forEach((name, value) -> {
            b.append('\n').append(name);
            value(b, value);
        });
        return b.toString();
    }

    private static void value(StringBuilder b, Object value) {
        switch (value) {
            case String s -> b.append("\nS").append(s.replace("\\", "\\\\").replace("\n", "\\n"));
            case Boolean v -> b.append("\nZ").append(v);
            case Character v -> b.append("\nC").append((int) v);
            case Byte v -> b.append("\nB").append(v);
            case Short v -> b.append("\nH").append(v);
            case Integer v -> b.append("\nI").append(v);
            case Long v -> b.append("\nJ").append(v);
            case Float v -> b.append("\nF").append(Float.floatToRawIntBits(v));
            case Double v -> b.append("\nD").append(Double.doubleToRawLongBits(v));
            case ClassData.TypeName v -> b.append("\nT").append(v.descriptor());
            case ClassData.EnumConstant v -> b.append("\nE").append(v.type()).append(' ').append(v.name());
            // An array of a primitive type is one still, unless it is empty; any other is a list.
            case List<?> l -> {
                b.append(!l.isEmpty() && (l.get(0) instanceof Number || l.get(0) instanceof Boolean || l.get(0) instanceof Character) ? "\nP" : "\nL").append(l.size());
                for (Object v : l) value(b, v);
            }
            // An annotation in one: FML gives its own object for it, which isn't modelled.
            default -> b.append("\nA");
        }
    }

    /** An int as a function takes one of that type. */
    private static String edge(String type, String e) {
        return switch (type) {
            case "Z" -> e + " != 0";
            case "B" -> e + " as i8";
            case "C" -> e + " as u16";
            case "S" -> e + " as i16";
            default -> e;
        };
    }

    /** The members' tables, for JarMembers' natives: `dispatcher` the function that calls a method (null: none does), `init` the one that initializes a class (null: nothing to). */
    static String tables(JavaWorld world, Reflection all, java.util.function.Function<JarRust.Id, String> dispatcher, java.util.function.Function<String, String> init) {
        StringBuilder owners = new StringBuilder(), slots = new StringBuilder(), types = new StringBuilder(), named = new StringBuilder();
        Map<Character, StringBuilder> calls = new LinkedHashMap<>();
        for (char k : "VIJFDA".toCharArray()) calls.put(k, new StringBuilder());
        int i = 0;
        for (Found f : all.members) {
            owners.append("    (").append(world.id(f.owner())).append(", ").append(MethodRust.rustText(f.name())).append(", ").append(f.access()).append("),\n");
            List<String> ids = new ArrayList<>();
            for (String t : f.types()) ids.add(String.valueOf(t.equals("V") ? world.id(JavaWorld.PRIMITIVE + "V") : t.length() == 1 ? world.id(JavaWorld.PRIMITIVE + t) : world.id(JavaWorld.type(t))));
            types.append("        ").append(i).append(" => &[").append(String.join(", ", ids)).append("],\n");
            if (f.field() != null) {
                if (!f.field().isStatic()) slots.append("        ").append(i).append(" => ").append(world.field(f.owner(), f.name(), f.field().descriptor(), false).slot()).append(",\n");
            } else {
                List<String> takes = ClassData.parameters(f.method().descriptor());
                String gives = ClassData.returns(f.method().descriptor());
                if (takes.size() <= 1) {
                    String call = dispatcher.apply(new JarRust.Id(f.owner(), f.name(), f.method().descriptor()));
                    if (call == null) continue;
                    List<String> given = new ArrayList<>();
                    if (!f.method().isStatic()) given.add("on");
                    if (takes.size() == 1) {
                        String t = takes.get(0);
                        given.add(edge(t, switch (JavaWorld.kind(t)) {
                            case 'I' -> "n";
                            case 'J' -> "l";
                            case 'F' -> "f";
                            case 'D' -> "d";
                            default -> "a";
                        }));
                    }
                    String made = call + "(" + String.join(", ", given) + ")";
                    char kind = gives.equals("V") ? 'V' : JavaWorld.kind(gives);
                    if (kind == 'I' && !gives.equals("I")) made += ".map(|v| v as i32)";
                    calls.get(kind).append("        ").append(i).append(" => ").append(made).append(",\n");
                }
            }
            i++;
        }
        for (String c : all.classes) {
            String made = init.apply(c);
            named.append("        ").append(MethodRust.rustText(c.replace('/', '.'))).append(" => ").append(made == null ? "" : "{\n            " + made + "()?;\n            ").append("Ok(").append(world.id(c)).append(')')
                    .append(made == null ? "" : "\n        }").append(",\n");
        }
        StringBuilder b = new StringBuilder("\n// ---- the members of the jar's classes found by their names (java.lang.reflect), and its scanned annotations ----\n");
        b.append("\n/// Each one's class, its name and its access flags (0x10000 more: a method).\n#[allow(dead_code)]\nstatic JMEMBERS: &[(u32, &str, i32)] = &[\n").append(owners).append("];\n");
        b.append("\n/// A field's type; what a method gives, then what it takes.\n#[allow(dead_code)]\nfn jmember_types(i: i32) -> &'static [u32] {\n    match i {\n").append(types).append("        _ => &[],\n    }\n}\n");
        b.append("\n/// Where a field is in its object.\n#[allow(dead_code, unreachable_code)]\nfn jmember_slot(i: i32) -> JR<usize> {\n    Ok(match i {\n").append(slots)
                .append("        _ => return Err(jexception(JID_UNSUPPORTED, Some(\"no field of that number (horizon-port-neoforge)\"))),\n    })\n}\n");
        Map<Character, String> gives = Map.of('V', "()", 'I', "i32", 'J', "i64", 'F', "f32", 'D', "f64", 'A', "Ref");
        calls.forEach((k, text) -> b.append("\n/// A method of these called, its one parameter the value of its kind.\n#[allow(dead_code, unused_variables, clippy::too_many_arguments)]\nfn jmember_call_").append(Character.toLowerCase(k))
                .append("(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<").append(gives.get(k)).append("> {\n    match i {\n").append(text)
                .append("        _ => Err(jexception(JID_UNSUPPORTED, Some(\"no method of that number (horizon-port-neoforge)\"))),\n    }\n}\n"));
        b.append("\n/// Class.forName's: a class's id, once it is initialized; 0 for one that isn't among these.\n#[allow(dead_code)]\nfn jclass_named(name: &str) -> JR<u32> {\n    match name {\n").append(named)
                .append("        _ => Ok(0),\n    }\n}\n");
        b.append("\n/// The annotations FML's scan of the jar gives, as HorizonScan reads them.\n#[allow(dead_code)]\nstatic JSCANNED: &[&str] = &[\n");
        for (Scanned s : all.scanned) b.append("    ").append(MethodRust.rustText(text(s))).append(",\n");
        return b.append("];\n").toString();
    }
}
