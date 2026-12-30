package horizonneo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The translator's model of Java's library (lib/ in this repository: our own Java, written from the Java SE API
 * specification and compiled by build.sh into this tool's jar under model/). Its classes are translated with the
 * mod's, by the same translator; its `native` methods are written here, in Rust.
 */
final class Library {
    private Library() {}

    /** The model's classes, by internal name, from this tool's jar. */
    static Map<String, ClassData> classes() throws IOException {
        Map<String, ClassData> out = new TreeMap<>();
        try (InputStream index = Library.class.getResourceAsStream("/model/index.txt")) {
            if (index == null) throw new IOException("this tool's jar carries no model of Java's library (build it with build.sh)");
            for (String line : new String(index.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                String name = line.strip();
                if (name.isEmpty()) continue;
                try (InputStream in = Library.class.getResourceAsStream("/model/" + name)) {
                    if (in == null) throw new IOException("the model's " + name + " is missing from this tool's jar");
                    ClassData c = ClassData.parse(in.readAllBytes());
                    out.put(c.name, c);
                }
            }
        }
        return out;
    }

    /**
     * This tool's glue for one mod's own API (game/.../HorizonMekanism, compiled against apis/, which build.sh leaves
     * out of the model), with the classes of that API it names.
     */
    private static final List<String> MEKANISM = List.of("mekanism/api/inventory/IMekanismInventory", "mekanism/api/inventory/IInventorySlot", "mekanism/api/energy/IStrictEnergyHandler",
            "mekanism/common/MekanismLang", "mekanism/common/util/text/EnergyDisplay");
    static final Map<String, List<String>> GLUE = Map.of("net/minecraft/world/level/block/entity/HorizonMekanism", MEKANISM, "net/minecraft/world/level/block/entity/HorizonTracked", MEKANISM);

    /** The model to translate `jar` with: without the glue for a mod's API that the jar doesn't have, which it would name. */
    static Map<String, ClassData> glue(Map<String, ClassData> model, Map<String, ClassData> jar) {
        Map<String, ClassData> out = new TreeMap<>(model);
        GLUE.forEach((glue, api) -> {
            if (!jar.keySet().containsAll(api)) out.remove(glue);
        });
        return out;
    }

    /**
     * The model with, of the stand-ins that hold the game's constants by the thousand (its blocks, its items, its sounds, its tags), those alone that a class of the mod's or another of the model's reads. Each of them is made
     * from its id by a method of a stand-in's named `named...`: for one nobody reads, those three instructions are taken out of the class's initializer, and its field is left null.
     */
    static Map<String, ClassData> named(Map<String, ClassData> model, Map<String, ClassData> jar) {
        Map<String, List<Bytecode.Insn>> holders = new TreeMap<>();
        for (ClassData c : model.values()) {
            if (!standIn(c.name) || c.methods.stream().noneMatch(m -> m.isStatic() && m.name().startsWith("named"))) continue;
            for (ClassData.Method m : c.methods) if (m.name().equals("<clinit>") && m.body().handlers().isEmpty()) holders.put(c.name, Bytecode.decode(m.body().code()));
        }
        java.util.Set<String> read = new java.util.HashSet<>();
        for (Map<String, ClassData> classes : List.of(model, jar)) {
            for (ClassData c : classes.values()) {
                if (c.classRefs.stream().noneMatch(holders::containsKey)) continue;
                for (ClassData.Method m : c.methods) {
                    if (m.body() == null) continue;
                    try {
                        for (Bytecode.Insn i : Bytecode.decode(m.body().code())) if (i.name().equals("getstatic")) read.add(String.join(".", c.pool.member(i.index())[0], c.pool.member(i.index())[1]));
                    } catch (Bytecode.Invalid | ClassData.Malformed e) {
                        // One that doesn't decode isn't translated: it reads none.
                    }
                }
            }
        }
        Map<String, ClassData> out = new TreeMap<>(model);
        holders.forEach((name, code) -> {
            ClassData c = model.get(name);
            java.io.ByteArrayOutputStream kept = new java.io.ByteArrayOutputStream();
            byte[] whole = c.methods.stream().filter(m -> m.name().equals("<clinit>")).findFirst().orElseThrow().body().code();
            for (int k = 0; k < code.size(); k++) {
                // One that jumps isn't a list of constants: a jump's length would be wrong once instructions are gone.
                if (code.get(k).targets().length > 0) return;
                int n = k + 2 < code.size() && code.get(k).name().startsWith("ldc") && code.get(k + 1).name().equals("invokestatic") && c.pool.member(code.get(k + 1).index())[1].startsWith("named")
                        && code.get(k + 2).name().equals("putstatic") && !read.contains(name + "." + c.pool.member(code.get(k + 2).index())[1]) ? 3 : 0;
                k += Math.max(0, n - 1);
                if (n == 0) kept.write(whole, code.get(k).pc(), (k + 1 < code.size() ? code.get(k + 1).pc() : whole.length) - code.get(k).pc());
            }
            out.put(name, c.with("<clinit>", kept.toByteArray()));
        });
        return out;
    }

    /** The two that make each of the game's own items and blocks of its own class: a method `kind...` for each class. */
    private static final List<String> KINDS = List.of("net/minecraft/world/item/HorizonItemKinds", "net/minecraft/world/level/block/HorizonBlockKinds");
    /** What the game's own things are made of when they are plain ones (HorizonRegistries, HorizonGameBlocks): what is told of these is told already. */
    private static final List<String> PLAIN = List.of("net/minecraft/world/item/Item", "net/minecraft/world/item/BlockItem", "net/minecraft/world/item/BucketItem", "net/minecraft/world/item/SpawnEggItem",
            "net/minecraft/world/level/block/Block", "net/minecraft/world/level/block/BucketPickup", "net/minecraft/world/level/block/LiquidBlockContainer", "net/minecraft/world/level/block/TntBlock");

    /**
     * The model with, of the classes the game's own items and blocks are of (HorizonItemKinds, HorizonBlockKinds), those alone that something tells from a plain item or block: that a class of the mod's, or of the model's own beside
     * those kinds, tests, casts to or names as a Class, itself or one of what it is; and that answer for themselves what the mod asks of any (`asked`). The others' `kind...` method gives none: a plain one is made, which nothing
     * here can tell from it, and none of its class is written.
     */
    static Map<String, ClassData> kinds(Map<String, ClassData> model, Map<String, ClassData> jar) {
        java.util.Set<String> plain = new java.util.HashSet<>();
        for (String name : PLAIN) supers(name, model, plain);
        // Each kind's method, with all that its class is that a plain one isn't.
        Map<String, java.util.Set<String>> told = new TreeMap<>();
        java.util.Set<String> kinds = new java.util.HashSet<>(KINDS), all = new java.util.HashSet<>();
        for (String holder : KINDS) {
            if (!(model.get(holder) instanceof ClassData c)) continue;
            for (ClassData.Method m : c.methods) {
                if (!m.name().startsWith("kind")) continue;
                String made = Bytecode.decode(m.body().code()).stream().filter(i -> i.name().equals("new")).map(i -> c.pool.className(i.index())).findFirst().orElseThrow();
                java.util.Set<String> is = new java.util.HashSet<>();
                supers(made, model, is);
                is.removeAll(plain);
                told.put(holder + "." + m.name(), is);
                all.addAll(is);
                kinds.add(made);
            }
        }
        java.util.Set<String> tested = new java.util.HashSet<>();
        for (Map<String, ClassData> classes : List.of(model, jar)) {
            for (ClassData c : classes.values()) {
                if (kinds.contains(c.name) || c.classRefs.stream().noneMatch(all::contains)) continue;
                for (ClassData.Method m : c.methods) {
                    if (m.body() == null) continue;
                    try {
                        for (Bytecode.Insn i : Bytecode.decode(m.body().code())) {
                            switch (i.name()) {
                                case "instanceof", "checkcast" -> tested.add(c.pool.className(i.index()).replaceAll("^\\[+L|;$", ""));
                                case "ldc", "ldc_w" -> {
                                    if (c.pool.constant(i.index()) instanceof ClassData.TypeName t) tested.add(t.descriptor().replaceAll("^\\[*L|;$", ""));
                                }
                                case "invokedynamic" -> tested.addAll(c.pool.named(i.index()));
                                default -> {}
                            }
                        }
                    } catch (Bytecode.Invalid | ClassData.Malformed e) {
                        // One that doesn't decode isn't translated: it tests none.
                    }
                }
            }
        }
        java.util.Set<String> asked = asked(model, jar, plain, kinds);
        Map<String, ClassData> out = new TreeMap<>(model);
        told.forEach((method, is) -> {
            if (is.stream().anyMatch(tested::contains)) return;
            // One whose class answers for itself what the mod asks of any.
            for (String name : is) {
                if (!asked.isEmpty() && model.get(name).methods.stream().anyMatch(m -> !m.isStatic() && !m.name().startsWith("<") && asked.contains(m.name() + m.descriptor()))) return;
            }
            int at = method.lastIndexOf('.');
            // aconst_null, areturn
            out.compute(method.substring(0, at), (name, c) -> c.with(method.substring(at + 1), new byte[] {0x01, (byte) 0xb0}));
        });
        return out;
    }

    /** What a block is asked through, and an item: its state, its stack. */
    private static final java.util.Set<String> HOLDERS = java.util.Set.of("net/minecraft/world/level/block/state/BlockBehaviour$BlockStateBase", "net/minecraft/world/level/block/state/BlockState",
            "net/neoforged/neoforge/common/extensions/IBlockStateExtension", "net/minecraft/world/item/ItemStack", "net/neoforged/neoforge/common/extensions/IItemStackExtension");
    private static final String MOB = "net/minecraft/world/entity/Mob";

    /**
     * What the mod asks of a block or an item that may be any of the game's, as each method's name and descriptor: of the thing itself, or of what its state or its stack asks of it (BlockState.isPathfindable, its
     * block's). A mod with a living being of its own has the game's paths found for it, which ask each block on the way whether one walks through it.
     */
    private static java.util.Set<String> asked(Map<String, ClassData> model, Map<String, ClassData> jar, java.util.Set<String> plain, java.util.Set<String> kinds) {
        java.util.Set<String> out = new java.util.HashSet<>(), seen = new java.util.HashSet<>();
        for (ClassData c : jar.values()) {
            for (ClassData.Method m : c.methods) asked(c, m, model, plain, kinds, out, seen);
            String up = c.superName;
            for (int k = 0; k < 64 && up != null && !up.equals(MOB); k++) up = jar.containsKey(up) ? jar.get(up).superName : model.get(up) instanceof ClassData u ? u.superName : null;
            if (MOB.equals(up)) through("net/minecraft/world/level/block/state/BlockState", "isPathfindable", "(Lnet/minecraft/world/level/pathfinder/PathComputationType;)Z", model, plain, kinds, out, seen);
        }
        return out;
    }

    private static void asked(ClassData c, ClassData.Method m, Map<String, ClassData> model, java.util.Set<String> plain, java.util.Set<String> kinds, java.util.Set<String> into, java.util.Set<String> seen) {
        if (m.body() == null) return;
        List<Bytecode.Insn> code;
        try {
            code = Bytecode.decode(m.body().code());
        } catch (Bytecode.Invalid | ClassData.Malformed e) {
            return;
        }
        for (Bytecode.Insn i : code) {
            // Not invokespecial: a class of the mod's calling the one above it asks its own block.
            if (!i.name().equals("invokevirtual") && !i.name().equals("invokeinterface")) continue;
            String[] called = c.pool.member(i.index());
            if (HOLDERS.contains(called[0])) through(called[0], called[1], called[2], model, plain, kinds, into, seen);
            else if ((plain.contains(called[0]) || kinds.contains(called[0])) && !called[0].startsWith("java/")) into.add(called[1] + called[2]);
        }
    }

    /** What a method of a state or a stack asks of its block or its item. */
    private static void through(String holder, String name, String descriptor, Map<String, ClassData> model, java.util.Set<String> plain, java.util.Set<String> kinds, java.util.Set<String> into, java.util.Set<String> seen) {
        if (!seen.add(holder + "." + name + descriptor)) return;
        java.util.Set<String> all = new java.util.LinkedHashSet<>();
        supers(holder, model, all);
        for (String at : all) {
            if (!(model.get(at) instanceof ClassData c) || at.startsWith("java/")) continue;
            for (ClassData.Method m : c.methods) {
                if (m.name().equals(name) && m.descriptor().equals(descriptor)) asked(c, m, model, plain, kinds, into, seen);
            }
        }
    }

    /** All that a class of the model is: itself, its superclasses, their interfaces. */
    private static void supers(String name, Map<String, ClassData> model, java.util.Set<String> into) {
        if (name == null || !into.add(name) || !(model.get(name) instanceof ClassData c)) return;
        supers(c.superName, model, into);
        for (String i : c.interfaces) supers(i, model, into);
    }

    /** Whether a class of the model stands in for the game's (game/), not for Java's library (lib/). */
    static boolean standIn(String name) {
        return !library(name) && !bridge(name);
    }

    /**
     * Whether a class is Java's library's: java.*, and the JDK's own packages a model class may have to be in, as a
     * program sees its class's name (sun.nio.fs.UnixPath, a Path's on Linux).
     */
    static boolean library(String name) {
        return name.startsWith("java/") || name.startsWith("javax/") || name.startsWith("jdk/") || name.startsWith("sun/");
    }

    /**
     * Whether a class of the model is this tool's own, beside the stand-ins (game/): HorizonBridge, which Horizon's
     * hook points call, and HorizonRegistries. Not the game's: not checked against it, and kept translated.
     */
    static boolean bridge(String name) {
        String simple = name.substring(name.lastIndexOf('/') + 1);
        return !library(name) && simple.startsWith("Horizon");
    }

    /**
     * The stand-ins for the game (game/) that differ from the real classes read with `--server` where a program can
     * tell, with why: their superclass or interfaces aren't the game's, or the real class declares a method that the
     * stand-in would inherit from a class above it instead. A stand-in the server doesn't have isn't checked.
     */
    static Map<String, String> checkStandIns(Map<String, ClassData> model, Map<String, ClassData> outside) {
        Map<String, String> out = new TreeMap<>();
        for (ClassData c : model.values()) {
            if (!standIn(c.name)) continue;
            ClassData real = outside.get(c.name);
            if (real == null) continue;
            if (!java.util.Objects.equals(real.superName, c.superName) || !new java.util.HashSet<>(real.interfaces).equals(new java.util.HashSet<>(c.interfaces))) {
                out.put(c.name, "its superclass or interfaces aren't the game's");
                continue;
            }
            for (ClassData.Method m : real.methods) {
                // A bridge (ACC_BRIDGE) only calls the method it stands for, with the same answer: not checked.
                if (m.isStatic() || (m.access() & (0x0002 | 0x0040)) != 0 || m.name().startsWith("<")) continue;
                if (declares(c, m.name(), m.descriptor())) continue;
                for (String s = c.superName; s != null && model.containsKey(s); s = model.get(s).superName) {
                    ClassData up = model.get(s);
                    if (declares(up, m.name(), m.descriptor())) {
                        out.put(c.name, "the game's class declares " + m.name() + m.descriptor() + ", which the stand-in would take from " + s.replace('/', '.'));
                        break;
                    }
                }
                if (out.containsKey(c.name)) break;
            }
        }
        return out;
    }

    private static boolean declares(ClassData c, String name, String descriptor) {
        for (ClassData.Method m : c.methods) if (m.name().equals(name) && m.descriptor().equals(descriptor)) return true;
        return false;
    }

    /** A native method of the model: the Rust function's name and its text. */
    record Native(String name, String rust) {}

    /** The model's native methods, by owner.name+descriptor. */
    static final Map<String, Native> NATIVES = Map.ofEntries(
            Map.entry("net/minecraft/world/level/HorizonAsk.ask(Ljava/lang/String;)Ljava/lang/String;", new Native("jnative_horizon_ask", """
                    /// HorizonAsk.ask: a question to Horizon's world, answered by the bridge (bridge.rs, JWORLD) on the
                    /// thread that holds the world; null when nothing answers.
                    #[allow(dead_code)]
                    fn jnative_horizon_ask(question: &Ref) -> JR<Ref> {
                        let units = jstring_units(question)?;
                        Ok(JWORLD.get().and_then(|ask| ask(&units)).map(|answer| jstring_of(&answer)).unwrap_or(None))
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.count()I", new Native("jnative_member_count", """
                    /// JarMembers.count: how many of the jar's members are found by their names (Reflection).
                    #[allow(dead_code)]
                    fn jnative_member_count() -> JR<i32> {
                        Ok(JMEMBERS.len() as i32)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.owner(I)Ljava/lang/Class;", new Native("jnative_member_owner", """
                    /// JarMembers.owner.
                    #[allow(dead_code)]
                    fn jnative_member_owner(i: i32) -> JR<Ref> {
                        Ok(jclass_object(JMEMBERS[i as usize].0))
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.name(I)Ljava/lang/String;", new Native("jnative_member_name", """
                    /// JarMembers.name.
                    #[allow(dead_code)]
                    fn jnative_member_name(i: i32) -> JR<Ref> {
                        Ok(jstring(JMEMBERS[i as usize].1))
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.access(I)I", new Native("jnative_member_access", """
                    /// JarMembers.access.
                    #[allow(dead_code)]
                    fn jnative_member_access(i: i32) -> JR<i32> {
                        Ok(JMEMBERS[i as usize].2)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.type(II)Ljava/lang/Class;", new Native("jnative_member_type", """
                    /// JarMembers.type: a field's (-1), what a method gives (-1) and takes (from 0); null past them.
                    #[allow(dead_code)]
                    fn jnative_member_type(i: i32, which: i32) -> JR<Ref> {
                        Ok(jmember_types(i).get((which + 1) as usize).map_or(None, |t| jclass_object(*t)))
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.named(Ljava/lang/String;)Ljava/lang/Class;", new Native("jnative_member_named", """
                    /// JarMembers.named: Class.forName's, among the classes the table has.
                    #[allow(dead_code)]
                    fn jnative_member_named(name: &Ref) -> JR<Ref> {
                        let c = jclass_named(&String::from_utf16_lossy(&jstring_units(name)?))?;
                        Ok(if c == 0 { None } else { jclass_object(c) })
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.getI(ILjava/lang/Object;)I", new Native("jnative_member_get_i", """
                    /// JarMembers.getI: a field read.
                    #[allow(dead_code)]
                    fn jnative_member_get_i(i: i32, of: &Ref) -> JR<i32> {
                        jget_i(of, jmember_slot(i)?)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.putI(ILjava/lang/Object;I)V", new Native("jnative_member_put_i", """
                    /// JarMembers.putI: a field written.
                    #[allow(dead_code)]
                    fn jnative_member_put_i(i: i32, of: &Ref, value: i32) -> JR<()> {
                        jput_i(of, jmember_slot(i)?, value)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.getJ(ILjava/lang/Object;)J", new Native("jnative_member_get_j", """
                    /// JarMembers.getJ: a field read.
                    #[allow(dead_code)]
                    fn jnative_member_get_j(i: i32, of: &Ref) -> JR<i64> {
                        jget_j(of, jmember_slot(i)?)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.putJ(ILjava/lang/Object;J)V", new Native("jnative_member_put_j", """
                    /// JarMembers.putJ: a field written.
                    #[allow(dead_code)]
                    fn jnative_member_put_j(i: i32, of: &Ref, value: i64) -> JR<()> {
                        jput_j(of, jmember_slot(i)?, value)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.getF(ILjava/lang/Object;)F", new Native("jnative_member_get_f", """
                    /// JarMembers.getF: a field read.
                    #[allow(dead_code)]
                    fn jnative_member_get_f(i: i32, of: &Ref) -> JR<f32> {
                        jget_f(of, jmember_slot(i)?)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.putF(ILjava/lang/Object;F)V", new Native("jnative_member_put_f", """
                    /// JarMembers.putF: a field written.
                    #[allow(dead_code)]
                    fn jnative_member_put_f(i: i32, of: &Ref, value: f32) -> JR<()> {
                        jput_f(of, jmember_slot(i)?, value)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.getD(ILjava/lang/Object;)D", new Native("jnative_member_get_d", """
                    /// JarMembers.getD: a field read.
                    #[allow(dead_code)]
                    fn jnative_member_get_d(i: i32, of: &Ref) -> JR<f64> {
                        jget_d(of, jmember_slot(i)?)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.putD(ILjava/lang/Object;D)V", new Native("jnative_member_put_d", """
                    /// JarMembers.putD: a field written.
                    #[allow(dead_code)]
                    fn jnative_member_put_d(i: i32, of: &Ref, value: f64) -> JR<()> {
                        jput_d(of, jmember_slot(i)?, value)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.getA(ILjava/lang/Object;)Ljava/lang/Object;", new Native("jnative_member_get_a", """
                    /// JarMembers.getA: a field read.
                    #[allow(dead_code)]
                    fn jnative_member_get_a(i: i32, of: &Ref) -> JR<Ref> {
                        jget_a(of, jmember_slot(i)?)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.putA(ILjava/lang/Object;Ljava/lang/Object;)V", new Native("jnative_member_put_a", """
                    /// JarMembers.putA: a field written.
                    #[allow(dead_code)]
                    fn jnative_member_put_a(i: i32, of: &Ref, value: &Ref) -> JR<()> {
                        jput_a(of, jmember_slot(i)?, (*value).clone())
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callV(ILjava/lang/Object;Ljava/lang/Object;IJFD)V", new Native("jnative_member_call_v", """
                    /// JarMembers.callV: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_v(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<()> {
                        jmember_call_v(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callI(ILjava/lang/Object;Ljava/lang/Object;IJFD)I", new Native("jnative_member_call_i", """
                    /// JarMembers.callI: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_i(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<i32> {
                        jmember_call_i(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callJ(ILjava/lang/Object;Ljava/lang/Object;IJFD)J", new Native("jnative_member_call_j", """
                    /// JarMembers.callJ: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_j(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<i64> {
                        jmember_call_j(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callF(ILjava/lang/Object;Ljava/lang/Object;IJFD)F", new Native("jnative_member_call_f", """
                    /// JarMembers.callF: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_f(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<f32> {
                        jmember_call_f(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callD(ILjava/lang/Object;Ljava/lang/Object;IJFD)D", new Native("jnative_member_call_d", """
                    /// JarMembers.callD: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_d(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<f64> {
                        jmember_call_d(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("java/lang/reflect/JarMembers.callA(ILjava/lang/Object;Ljava/lang/Object;IJFD)Ljava/lang/Object;", new Native("jnative_member_call_a", """
                    /// JarMembers.callA: a method called.
                    #[allow(dead_code)]
                    fn jnative_member_call_a(i: i32, on: &Ref, a: &Ref, n: i32, l: i64, f: f32, d: f64) -> JR<Ref> {
                        jmember_call_a(i, on, a, n, l, f, d)
                    }
                    """)),
            Map.entry("net/neoforged/neoforgespi/language/HorizonScan.count()I", new Native("jnative_scanned_count", """
                    /// HorizonScan.count: how many annotations of those the mod looks for its jar has (Reflection).
                    #[allow(dead_code)]
                    fn jnative_scanned_count() -> JR<i32> {
                        Ok(JSCANNED.len() as i32)
                    }
                    """)),
            Map.entry("net/neoforged/neoforgespi/language/HorizonScan.text(I)Ljava/lang/String;", new Native("jnative_scanned_text", """
                    /// HorizonScan.text: one of them (Reflection.text).
                    #[allow(dead_code)]
                    fn jnative_scanned_text(i: i32) -> JR<Ref> {
                        Ok(jstring(JSCANNED[i as usize]))
                    }
                    """)),
            Map.entry("net/minecraft/world/level/HorizonAsk.tag(Ljava/lang/String;)Lnet/minecraft/nbt/Tag;", new Native("jnative_horizon_tag", """
                    /// HorizonAsk.tag: as HorizonAsk.ask, answered with a tag of the mod's (bridge.rs, JTAGS); null when nothing answers.
                    #[allow(dead_code)]
                    fn jnative_horizon_tag(question: &Ref) -> JR<Ref> {
                        let units = jstring_units(question)?;
                        JTAGS.get().map_or(Ok(None), |ask| ask(&units))
                    }
                    """)),
            Map.entry("net/minecraft/client/gui/HorizonPieces.draw(ILjava/lang/String;Ljava/lang/Object;[F[F[I)V", new Native("jnative_horizon_draw", """
                    /// HorizonPieces.draw: a piece of what a screen of the mod's draws, kept for the bridge (jdrawn).
                    #[allow(dead_code)]
                    fn jnative_horizon_draw(kind: i32, text: &Ref, stack: &Ref, matrix: &Ref, places: &Ref, numbers: &Ref) -> JR<()> {
                        let text = if text.is_some() { Some(jstring_units(text)?) } else { None };
                        let piece = JDraw { kind, text, stack: (*stack).clone(), matrix: jarray_floats(matrix), places: jarray_floats(places), numbers: jarray_ints(numbers) };
                        JDRAWN.with(|d| d.borrow_mut().push(piece));
                        Ok(())
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.eventType(Ljava/lang/Object;)Ljava/lang/Class;", new Native("jnative_horizon_event_type", """
                    /// HorizonEventBus.eventType: a lambda's first parameter's class, as its site instantiates it (what
                    /// NeoForge's bus reads of a listener given without its event's class); null for any other object.
                    #[allow(dead_code)]
                    fn jnative_horizon_event_type(listener: &Ref) -> JR<Ref> {
                        let t = jlambda_first_parameter(jobj(listener)?.class);
                        Ok(if t == 0 { None } else { jclass_object(t) })
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.subscriber(Ljava/lang/Class;I)I", new Native("jnative_horizon_subscriber", """
                    /// HorizonEventBus.subscriber: the id of the i-th @SubscribeEvent method a class of the jar declares, in
                    /// its class file's order (JarRust.subscriberTables); -1 past the last.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber(c: &Ref, i: i32) -> JR<i32> {
                        let c = jget_i(c, JCLASS_ID)?;
                        let ids = jsubscribers(c as u32);
                        Ok(if i >= 0 && (i as usize) < ids.len() { ids[i as usize] } else { -1 })
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.subscriberEvent(I)Ljava/lang/Class;", new Native("jnative_horizon_subscriber_event", """
                    /// HorizonEventBus.subscriberEvent: a @SubscribeEvent method's one parameter's class; null when it
                    /// hasn't one parameter of a class.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_event(id: i32) -> JR<Ref> {
                        let t = jsubscriber_event(id);
                        Ok(if t == 0 { None } else { jclass_object(t) })
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.subscriberFlags(I)I", new Native("jnative_horizon_subscriber_flags", """
                    /// HorizonEventBus.subscriberFlags: 1 static, 2 receiveCanceled, 4 times its priority's ordinal.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_flags(id: i32) -> JR<i32> {
                        Ok(jsubscriber_flags(id))
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.subscriberName(I)Ljava/lang/String;", new Native("jnative_horizon_subscriber_name", """
                    /// HorizonEventBus.subscriberName: its class's binary name, a dot and its name.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_name(id: i32) -> JR<Ref> {
                        Ok(jstring(jsubscriber_name(id)))
                    }
                    """)),
            Map.entry("net/neoforged/bus/api/HorizonEventBus.subscriberCall(ILjava/lang/Object;Ljava/lang/Object;)V", new Native("jnative_horizon_subscriber_call", """
                    /// HorizonEventBus.subscriberCall: the @SubscribeEvent method called with the event, on target unless
                    /// it is static.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_call(id: i32, target: &Ref, event: &Ref) -> JR<()> {
                        jsubscriber_call(id, target, event)
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.clientMods()I", new Native("jnative_horizon_subscriber_client_mods", """
                    /// HorizonSubscribers.clientMods: how many @Mod classes the jar has for a client alone.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_client_mods() -> JR<i32> {
                        Ok(JCLIENT_MODS)
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.clientMod(ILnet/neoforged/bus/api/IEventBus;Lnet/neoforged/fml/ModContainer;)V", new Native("jnative_horizon_subscriber_client_mod", """
                    /// HorizonSubscribers.clientMod: the i-th of them made, given what it asks for.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_client_mod(i: i32, bus: &Ref, container: &Ref) -> JR<()> {
                        jclient_mod(i, bus, container)
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.clientModId(I)Ljava/lang/String;", new Native("jnative_horizon_subscriber_client_mod_id", """
                    /// HorizonSubscribers.clientModId: the mod the i-th of them is of.
                    #[allow(dead_code)]
                    fn jnative_horizon_subscriber_client_mod_id(i: i32) -> JR<Ref> {
                        Ok(jstring(usize::try_from(i).ok().and_then(|i| JCLIENT_MOD_IDS.get(i)).copied().unwrap_or_default()))
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.count()I", new Native("jnative_horizon_bus_subscriber_count", """
                    /// HorizonSubscribers.count: how many @EventBusSubscriber classes the jar has.
                    #[allow(dead_code)]
                    fn jnative_horizon_bus_subscriber_count() -> JR<i32> {
                        Ok(JBUS_SUBSCRIBERS.len() as i32)
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.type(I)Ljava/lang/Class;", new Native("jnative_horizon_bus_subscriber_type", """
                    /// HorizonSubscribers.type: the i-th @EventBusSubscriber class, in the order of FML's scan.
                    #[allow(dead_code)]
                    fn jnative_horizon_bus_subscriber_type(i: i32) -> JR<Ref> {
                        Ok(usize::try_from(i).ok().and_then(|i| JBUS_SUBSCRIBERS.get(i)).and_then(|c| jclass_object(*c)))
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.flags(I)I", new Native("jnative_horizon_bus_subscriber_flags", """
                    /// HorizonSubscribers.flags: 1 the client among its sides, 2 the dedicated server, 4 the mod's bus, 8 a mod named.
                    #[allow(dead_code)]
                    fn jnative_horizon_bus_subscriber_flags(i: i32) -> JR<i32> {
                        Ok(jbus_subscriber_flags(i))
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.modid(I)Ljava/lang/String;", new Native("jnative_horizon_bus_subscriber_modid", """
                    /// HorizonSubscribers.modid: the mod an @EventBusSubscriber class names; null when none.
                    #[allow(dead_code)]
                    fn jnative_horizon_bus_subscriber_modid(i: i32) -> JR<Ref> {
                        Ok(jbus_subscriber_modid(i).map(jstring).unwrap_or(None))
                    }
                    """)),
            Map.entry("net/neoforged/fml/common/HorizonSubscribers.initialize(I)V", new Native("jnative_horizon_bus_subscriber_init", """
                    /// HorizonSubscribers.initialize: an @EventBusSubscriber class initialized, as Class.forName with
                    /// initialize true does.
                    #[allow(dead_code)]
                    fn jnative_horizon_bus_subscriber_init(i: i32) -> JR<()> {
                        jbus_subscriber_init(i)
                    }
                    """)),
            Map.entry("com/mojang/logging/HorizonLog.write(Ljava/lang/String;Ljava/lang/String;)V", new Native("jnative_horizon_log", """
                    /// HorizonLog.write: a log line of the mod's, to Horizon's output (the standard error), with its level.
                    #[allow(dead_code)]
                    fn jnative_horizon_log(level: &Ref, text: &Ref) -> JR<()> {
                        let level = String::from_utf16_lossy(&jstring_units(level)?);
                        let text = String::from_utf16_lossy(&jstring_units(text)?);
                        eprintln!("[{}] {}", level, text);
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Object.hashCode()I", new Native("jnative_object_hash_code", """
                    /// Object.hashCode: the object's identity, a non-negative int as the JVM gives (its value is its own).
                    #[allow(dead_code)]
                    fn jnative_object_hash_code(this: &Ref) -> JR<i32> {
                        let o = jobj(this)?;
                        Ok(((Arc::as_ptr(o) as usize >> 3) as i32) & 0x7fffffff)
                    }
                    """)),
            Map.entry("java/lang/Object.jClassName()Ljava/lang/String;", new Native("jnative_object_class_name", """
                    /// getClass().getName(): the binary name of the object's class.
                    #[allow(dead_code)]
                    fn jnative_object_class_name(this: &Ref) -> JR<Ref> {
                        let c = jobj(this)?.class;
                        Ok(jstring(jclass_name(c)))
                    }
                    """)),
            Map.entry("java/lang/String.intern()Ljava/lang/String;", new Native("jnative_string_intern", """
                    /// String.intern: one string of each text, the literals' among them.
                    #[allow(dead_code)]
                    fn jnative_string_intern(this: &Ref) -> JR<Ref> {
                        let units = jstring_units(this)?;
                        Ok(jintern(&units))
                    }
                    """)),
            Map.entry("java/lang/String.floatText(F)Ljava/lang/String;", new Native("jnative_float_text", """
                    /// Float.toString.
                    #[allow(dead_code)]
                    fn jnative_float_text(f: f32) -> JR<Ref> {
                        Ok(jstring(&jfloat_text(f)))
                    }
                    """)),
            Map.entry("java/lang/String.doubleText(D)Ljava/lang/String;", new Native("jnative_double_text", """
                    /// Double.toString.
                    #[allow(dead_code)]
                    fn jnative_double_text(d: f64) -> JR<Ref> {
                        Ok(jstring(&jdouble_text(d)))
                    }
                    """)),
            Map.entry("java/lang/Float.floatToIntBits(F)I", new Native("jnative_float_bits", """
                    /// Float.floatToIntBits: every NaN as the canonical one.
                    #[allow(dead_code)]
                    fn jnative_float_bits(f: f32) -> JR<i32> {
                        Ok(if f.is_nan() { 0x7fc00000 } else { f.to_bits() as i32 })
                    }
                    """)),
            Map.entry("java/lang/Float.floatToRawIntBits(F)I", new Native("jnative_float_raw_bits", """
                    #[allow(dead_code)]
                    fn jnative_float_raw_bits(f: f32) -> JR<i32> {
                        Ok(f.to_bits() as i32)
                    }
                    """)),
            Map.entry("java/lang/Float.intBitsToFloat(I)F", new Native("jnative_float_from_bits", """
                    #[allow(dead_code)]
                    fn jnative_float_from_bits(b: i32) -> JR<f32> {
                        Ok(f32::from_bits(b as u32))
                    }
                    """)),
            Map.entry("java/lang/Double.doubleToLongBits(D)J", new Native("jnative_double_bits", """
                    /// Double.doubleToLongBits: every NaN as the canonical one.
                    #[allow(dead_code)]
                    fn jnative_double_bits(d: f64) -> JR<i64> {
                        Ok(if d.is_nan() { 0x7ff8000000000000 } else { d.to_bits() as i64 })
                    }
                    """)),
            Map.entry("java/lang/Double.doubleToRawLongBits(D)J", new Native("jnative_double_raw_bits", """
                    #[allow(dead_code)]
                    fn jnative_double_raw_bits(d: f64) -> JR<i64> {
                        Ok(d.to_bits() as i64)
                    }
                    """)),
            Map.entry("java/lang/Double.longBitsToDouble(J)D", new Native("jnative_double_from_bits", """
                    #[allow(dead_code)]
                    fn jnative_double_from_bits(b: i64) -> JR<f64> {
                        Ok(f64::from_bits(b as u64))
                    }
                    """)),
            Map.entry("java/lang/Double.jParse(Ljava/lang/String;)D", new Native("jnative_double_parse", """
                    /// Double.jParse: the nearest double to a decimal text (FloatingText.read's), ties to even.
                    #[allow(dead_code)]
                    fn jnative_double_parse(text: &Ref) -> JR<f64> {
                        Ok(String::from_utf16_lossy(&jstring_units(text)?).parse().unwrap_or(f64::NAN))
                    }
                    """)),
            Map.entry("java/lang/Float.jParse(Ljava/lang/String;)F", new Native("jnative_float_parse", """
                    /// Float.jParse: the nearest float to a decimal text (FloatingText.read's), ties to even.
                    #[allow(dead_code)]
                    fn jnative_float_parse(text: &Ref) -> JR<f32> {
                        Ok(String::from_utf16_lossy(&jstring_units(text)?).parse().unwrap_or(f32::NAN))
                    }
                    """)),
            Map.entry("[.clone()Ljava/lang/Object;", new Native("jnative_array_clone", """
                    /// An array's clone: a new array of its class with its elements (a shallow copy).
                    #[allow(dead_code)]
                    fn jnative_array_clone(this: &Ref) -> JR<Ref> {
                        Ok(jclone_obj(jobj(this)?))
                    }
                    """)),
            Map.entry("java/lang/Object.jClone()Ljava/lang/Object;", new Native("jnative_object_clone", """
                    /// Object.clone, of one that may be: a new object of its class with its fields' values.
                    #[allow(dead_code)]
                    fn jnative_object_clone(this: &Ref) -> JR<Ref> {
                        Ok(jclone_obj(jobj(this)?))
                    }
                    """)),
            Map.entry("java/lang/Object.getClass()Ljava/lang/Class;", new Native("jnative_object_get_class", """
                    /// getClass: the one class object of the object's type.
                    #[allow(dead_code)]
                    fn jnative_object_get_class(this: &Ref) -> JR<Ref> {
                        Ok(jclass_object(jobj(this)?.class))
                    }
                    """)),
            Map.entry("java/lang/Class.jName(I)Ljava/lang/String;", new Native("jnative_class_name", """
                    /// Class.getName: the binary name, one String for each (the JVM interns them).
                    #[allow(dead_code)]
                    fn jnative_class_name(c: i32) -> JR<Ref> {
                        Ok(jintern(&jclass_name(c as u32).encode_utf16().collect::<Vec<u16>>()))
                    }
                    """)),
            Map.entry("java/lang/Class.jSimpleName(I)Ljava/lang/String;", new Native("jnative_class_simple_name", """
                    #[allow(dead_code)]
                    fn jnative_class_simple_name(c: i32) -> JR<Ref> {
                        Ok(jstring(jclass_simple(c as u32)))
                    }
                    """)),
            Map.entry("java/lang/Class.jCanonicalName(I)Ljava/lang/String;", new Native("jnative_class_canonical_name", """
                    #[allow(dead_code)]
                    fn jnative_class_canonical_name(c: i32) -> JR<Ref> {
                        Ok(jclass_canonical(c as u32).map(jstring).unwrap_or(None))
                    }
                    """)),
            Map.entry("java/lang/Class.jInstance(ILjava/lang/Object;)Z", new Native("jnative_class_instance", """
                    #[allow(dead_code)]
                    fn jnative_class_instance(c: i32, o: &Ref) -> JR<bool> {
                        Ok(match o {
                            Some(x) => jinstance_of(c as u32, x.class),
                            None => false,
                        })
                    }
                    """)),
            Map.entry("java/lang/Class.jAssignable(II)Z", new Native("jnative_class_assignable", """
                    #[allow(dead_code)]
                    fn jnative_class_assignable(c: i32, other: i32) -> JR<bool> {
                        Ok(jinstance_of(c as u32, other as u32))
                    }
                    """)),
            Map.entry("java/lang/Class.jFlags(I)I", new Native("jnative_class_flags", """
                    #[allow(dead_code)]
                    fn jnative_class_flags(c: i32) -> JR<i32> {
                        Ok(jclass_flags(c as u32))
                    }
                    """)),
            Map.entry("java/lang/Class.jSuper(I)Ljava/lang/Class;", new Native("jnative_class_super", """
                    /// getSuperclass: none for Object and an interface, Object for an array.
                    #[allow(dead_code)]
                    fn jnative_class_super(c: i32) -> JR<Ref> {
                        let s = jclass_super(c as u32);
                        Ok(if s == 0 { None } else { jclass_object(s) })
                    }
                    """)),
            Map.entry("java/lang/Class.jEnumValues(I)[Ljava/lang/Enum;", new Native("jnative_class_enum_values", """
                    /// getEnumConstants: the enum's values(), a new array each time; null for any other type.
                    #[allow(dead_code)]
                    fn jnative_class_enum_values(c: i32) -> JR<Ref> {
                        jenum_values(c as u32)
                    }
                    """)),
            Map.entry("java/lang/Class.jServices(I)I", new Native("jnative_class_services", """
                    /// ServiceLoader's: how many providers of a service the jar lists, -1 when that isn't known.
                    #[allow(dead_code)]
                    fn jnative_class_services(c: i32) -> JR<i32> {
                        Ok(jservice_count(c as u32))
                    }
                    """)),
            Map.entry("java/lang/Class.jServiceProvider(II)Ljava/lang/String;", new Native("jnative_class_service_provider", """
                    /// ServiceLoader's: a provider's name, as the jar lists it.
                    #[allow(dead_code)]
                    fn jnative_class_service_provider(c: i32, i: i32) -> JR<Ref> {
                        Ok(jstring(jservice_name(c as u32, i)))
                    }
                    """)),
            Map.entry("java/lang/Class.jServiceNew(II)Ljava/lang/Object;", new Native("jnative_class_service_new", """
                    /// ServiceLoader's: a provider made, its class initialized and its constructor run.
                    #[allow(dead_code)]
                    fn jnative_class_service_new(c: i32, i: i32) -> JR<Ref> {
                        jservice_make(c as u32, i)
                    }
                    """)),
            Map.entry("java/lang/Class.jPrimitive(C)Ljava/lang/Class;", new Native("jnative_class_primitive", """
                    /// Integer.TYPE and the like: the object of a primitive type or void, by its descriptor.
                    #[allow(dead_code)]
                    fn jnative_class_primitive(descriptor: u16) -> JR<Ref> {
                        Ok(jclass_object(jclass_primitive(descriptor as i32)))
                    }
                    """)),
            Map.entry("java/lang/System.currentTimeMillis()J", new Native("jnative_system_current_time_millis", """
                    /// System.currentTimeMillis: the machine's clock, in milliseconds since 1970.
                    #[allow(dead_code)]
                    fn jnative_system_current_time_millis() -> JR<i64> {
                        Ok(match std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH) {
                            Ok(d) => d.as_millis() as i64,
                            Err(e) => -(e.duration().as_millis() as i64),
                        })
                    }
                    """)),
            Map.entry("java/time/LocalDate.jOffset(J)I", new Native("jnative_local_offset", """
                    /// How far the system's local time is from UTC at an instant, in seconds (jlocaltime).
                    #[allow(dead_code)]
                    fn jnative_local_offset(seconds: i64) -> JR<i32> {
                        jlocaltime::offset(seconds).map_err(|why| {
                            jexception(JID_UNSUPPORTED, Some(&format!("the local time isn't modelled here: {why} (horizon-port-neoforge)")))
                        })
                    }
                    """)),
            Map.entry("java/time/ZoneId.jZoneOffset(Ljava/lang/String;J)I", new Native("jnative_zone_offset", """
                    /// Offset in seconds east of UTC for an IANA zone id read from /usr/share/zoneinfo/ via jlocaltime.
                    /// Returns i32::MIN if the zone file cannot be read or parsed.
                    #[allow(dead_code)]
                    fn jnative_zone_offset(id: &Ref, seconds: i64) -> JR<i32> {
                        static CACHE: LazyLock<Mutex<std::collections::HashMap<String, Option<Vec<u8>>>>> =
                            LazyLock::new(|| Mutex::new(std::collections::HashMap::new()));
                        let name = jstring_text(id);
                        let mut cache = jlock(&CACHE);
                        let bytes = cache.entry(name.clone()).or_insert_with(|| {
                            if name.is_empty() || name.contains("..") || name.starts_with('/') {
                                return None;
                            }
                            let path = format!("/usr/share/zoneinfo/{name}");
                            std::fs::read(path).ok()
                        });
                        match bytes.as_deref().and_then(|f| jlocaltime::offset_in(f, seconds)) {
                            Some(off) => Ok(off),
                            None => Ok(i32::MIN),
                        }
                    }
                    """)),
            Map.entry("java/time/ZoneId.jSystemZoneId()Ljava/lang/String;", new Native("jnative_system_zone_id", """
                    /// Best-effort IANA id for the system default zone (from TZ or /etc/localtime symlink), or null.
                    #[allow(dead_code)]
                    fn jnative_system_zone_id() -> JR<Ref> {
                        if let Some(tz) = std::env::var_os("TZ") {
                            let s = tz.to_string_lossy();
                            let s = s.strip_prefix(':').unwrap_or(&s);
                            let s = s.strip_prefix("posix/").unwrap_or(s);
                            if !s.is_empty() && !s.contains("..") && std::fs::metadata(format!("/usr/share/zoneinfo/{s}")).is_ok() {
                                return Ok(jstring(s));
                            }
                        }
                        if let Ok(link) = std::fs::read_link("/etc/localtime") {
                            let s = link.to_string_lossy();
                            if let Some(idx) = s.find("zoneinfo/") {
                                let name = &s[idx + "zoneinfo/".len()..];
                                let name = name.strip_prefix("posix/").unwrap_or(name);
                                if !name.is_empty() {
                                    return Ok(jstring(name));
                                }
                            }
                        }
                        Ok(None)
                    }
                    """)),
            Map.entry("java/security/SecureRandom.jFillEntropy([B)V", new Native("jnative_secure_random_entropy", """
                    /// Fills a Java byte[] with OS cryptographic entropy from /dev/urandom (falling back to RandomState mixing).
                    #[allow(dead_code)]
                    fn jnative_secure_random_entropy(buf: &Ref) -> JR<()> {
                        use std::io::Read;
                        let JData::Byte(s) = &jobj(buf)?.data else { unreachable!() };
                        let len = s.len();
                        if len == 0 { return Ok(()); }
                        let mut tmp = vec![0u8; len];
                        let ok = std::fs::File::open("/dev/urandom")
                            .and_then(|mut f| f.read_exact(&mut tmp))
                            .is_ok();
                        if !ok {
                            use std::hash::{BuildHasher, Hasher};
                            static SEQ: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(1);
                            let mut pos = 0;
                            while pos < len {
                                let mut h = std::collections::hash_map::RandomState::new().build_hasher();
                                h.write_u64(SEQ.fetch_add(1, std::sync::atomic::Ordering::Relaxed));
                                let word = h.finish().to_le_bytes();
                                let n = (len - pos).min(8);
                                tmp[pos..pos + n].copy_from_slice(&word[..n]);
                                pos += n;
                            }
                        }
                        for i in 0..len {
                            s[i].store(tmp[i] as i8, Ordering::Release);
                        }
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/System.nanoTime()J", new Native("jnative_system_nano_time", """
                    /// System.nanoTime: nanoseconds from the first time it is asked (the JDK's origin is arbitrary too).
                    #[allow(dead_code)]
                    fn jnative_system_nano_time() -> JR<i64> {
                        static START: LazyLock<std::time::Instant> = LazyLock::new(std::time::Instant::now);
                        Ok(START.elapsed().as_nanos() as i64)
                    }
                    """)),
            Map.entry("java/lang/System.jIdentity(Ljava/lang/Object;)I", new Native("jnative_system_identity", """
                    /// System.identityHashCode of an object (not null): Object.hashCode's identity.
                    #[allow(dead_code)]
                    fn jnative_system_identity(x: &Ref) -> JR<i32> {
                        let o = jobj(x)?;
                        Ok(((Arc::as_ptr(o) as usize >> 3) as i32) & 0x7fffffff)
                    }
                    """)),
            Map.entry("java/text/NumberFormat.jDefaultKey()Ljava/lang/String;", new Native("jnative_number_default_key", """
                    /// NumberFormat's default locale (Locale.Category.FORMAT) as the JDK makes it from the environment on Linux,
                    /// as "language_script_country"; "!" and why where it can't be told (lib/README.md).
                    #[allow(dead_code)]
                    fn jnative_number_default_key() -> JR<Ref> {
                        static KEY: std::sync::OnceLock<String> = std::sync::OnceLock::new();
                        Ok(jstring(KEY.get_or_init(|| match jnum_default() {
                            Ok((language, script, country)) => format!("{}_{}_{}", language, script, country),
                            Err(why) => format!("!{}", why),
                        })))
                    }
                    """)),
            Map.entry("java/text/NumberFormat.jData(Ljava/lang/String;)Ljava/lang/String;", new Native("jnative_number_data", """
                    /// A locale's number formats (numbers.rs), its language's where the key isn't kept and its country is an ISO
                    /// one; null where the model has none.
                    #[allow(dead_code)]
                    fn jnative_number_data(key: &Ref) -> JR<Ref> {
                        Ok(jnum_data(&jstring_text(key)).map(jstring).unwrap_or(None))
                    }
                    """)),
            Map.entry("java/text/DecimalFormat.jCompare(DJI)I", new Native("jnative_number_compare", """
                    /// The exact value of a double (finite, not negative) against digits × 10^-scale: -1, 0 or 1; 2 where it
                    /// can't be told in 128 bits.
                    #[allow(dead_code)]
                    fn jnative_number_compare(a: f64, digits: i64, scale: i32) -> JR<i32> {
                        if !(a.is_finite() && a >= 0.0 && digits >= 0 && (0..=20).contains(&scale)) {
                            return Ok(2);
                        }
                        let bits = a.to_bits();
                        let biased = ((bits >> 52) & 0x7ff) as i32;
                        let fraction = bits & ((1u64 << 52) - 1);
                        let (m, e) = if biased == 0 { (fraction, -1074) } else { (fraction | (1u64 << 52), biased - 1075) };
                        let ten = 10u128.pow(scale as u32);
                        let shifted = |x: u128, by: i32| if by < 128 && (x.leading_zeros() as i32) > by { Some(x << by) } else { None };
                        let (left, right) = if e >= 0 {
                            (shifted(m as u128, e).and_then(|x| x.checked_mul(ten)), Some(digits as u128))
                        } else {
                            ((m as u128).checked_mul(ten), shifted(digits as u128, -e))
                        };
                        Ok(match (left, right) {
                            (Some(l), Some(r)) => match l.cmp(&r) {
                                std::cmp::Ordering::Less => -1,
                                std::cmp::Ordering::Equal => 0,
                                std::cmp::Ordering::Greater => 1,
                            },
                            _ => 2,
                        })
                    }
                    """)),
            Map.entry("sun/nio/fs/UnixPath.jUnix()Z", new Native("jnative_path_unix", """
                    /// Whether paths are the JDK's UnixPath here (Linux, macOS).
                    #[allow(dead_code)]
                    fn jnative_path_unix() -> JR<bool> {
                        Ok(cfg!(unix))
                    }
                    """)),
            Map.entry("sun/nio/fs/UnixPath.jCharset()I", new Native("jnative_path_charset", """
                    /// The charset the JDK gives a path's bytes (sun.jnu.encoding: LC_CTYPE's codeset on Linux, UTF-8 on macOS):
                    /// 1 for UTF-8, 0 for another, 2 where it can't be told.
                    #[allow(dead_code)]
                    fn jnative_path_charset() -> JR<i32> {
                        static CHARSET: std::sync::OnceLock<i32> = std::sync::OnceLock::new();
                        Ok(*CHARSET.get_or_init(jnum_charset))
                    }
                    """)),
            Map.entry("sun/nio/fs/UnixPath.jCurrentDirectory()Ljava/lang/String;", new Native("jnative_path_current_directory", """
                    /// The current directory (the JDK's user.dir), as a UTF-8 text; null where it isn't one.
                    #[allow(dead_code)]
                    fn jnative_path_current_directory() -> JR<Ref> {
                        Ok(match std::env::current_dir().ok().and_then(|d| d.to_str().map(str::to_string)) {
                            Some(d) => jstring(&d),
                            None => None,
                        })
                    }
                    """)),
            Map.entry("java/nio/file/Files.jIsDirectory(Ljava/lang/String;Z)Z", new Native("jnative_files_is_directory", """
                    /// Files.isDirectory: the link itself with NOFOLLOW_LINKS, else what it leads to.
                    #[allow(dead_code)]
                    fn jnative_files_is_directory(path: &Ref, no_follow: bool) -> JR<bool> {
                        let path = jstring_text(path);
                        let meta = if no_follow { std::fs::symlink_metadata(&path) } else { std::fs::metadata(&path) };
                        Ok(meta.map(|m| m.is_dir()).unwrap_or(false))
                    }
                    """)),
            Map.entry("java/io/PrintStream.jWrite(ZLjava/lang/String;)V", new Native("jnative_print", """
                    /// System.out's and System.err's texts.
                    #[allow(dead_code)]
                    fn jnative_print(errors: bool, text: &Ref) -> JR<()> {
                        let text = jstring_text(text);
                        if errors {
                            eprint!("{}", text);
                        } else {
                            print!("{}", text);
                        }
                        Ok(())
                    }
                    """)),
            Map.entry("java/nio/file/Files.jRead(Ljava/lang/String;)Ljava/lang/String;", new Native("jnative_files_read", """
                    /// A text file's whole text after "="; null when it isn't there; why it couldn't be read after "!".
                    #[allow(dead_code)]
                    fn jnative_files_read(path: &Ref) -> JR<Ref> {
                        Ok(match std::fs::read_to_string(jstring_text(path)) {
                            Ok(text) => jstring(&format!("={}", text)),
                            Err(e) if e.kind() == std::io::ErrorKind::NotFound => None,
                            Err(e) => jstring(&format!("!{}", e)),
                        })
                    }
                    """)),
            Map.entry("java/nio/file/Files.jCreateDirectories(Ljava/lang/String;)Ljava/lang/String;", new Native("jnative_files_create_directories", """
                    /// Files.createDirectories: null once the directory is there (made with its parents), else why not.
                    #[allow(dead_code)]
                    fn jnative_files_create_directories(path: &Ref) -> JR<Ref> {
                        Ok(match std::fs::create_dir_all(jstring_text(path)) {
                            Ok(()) => None,
                            Err(e) => jstring(&e.to_string()),
                        })
                    }
                    """)),
            Map.entry("java/util/UUID.jRandom()J", new Native("jnative_uuid_random", """
                    /// 64 random bits for randomUUID: SipHash under the keys Rust draws from the system's randomness.
                    #[allow(dead_code)]
                    fn jnative_uuid_random() -> JR<i64> {
                        use std::hash::{BuildHasher, Hasher};
                        static COUNT: std::sync::atomic::AtomicU64 = std::sync::atomic::AtomicU64::new(0);
                        let mut h = std::collections::hash_map::RandomState::new().build_hasher();
                        h.write_u64(COUNT.fetch_add(1, std::sync::atomic::Ordering::Relaxed));
                        Ok(h.finish() as i64)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicInteger.jGetAndSet(I)I", new Native("jnative_atomic_integer_get_and_set", """
                    /// AtomicInteger.getAndSet: its value is its first slot, swapped under the object's lock.
                    #[allow(dead_code)]
                    fn jnative_atomic_integer_get_and_set(this: &Ref, value: i32) -> JR<i32> {
                        jatomic_i_swap(this, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicInteger.jCompareAndSet(II)Z", new Native("jnative_atomic_integer_compare_and_set", """
                    #[allow(dead_code)]
                    fn jnative_atomic_integer_compare_and_set(this: &Ref, expected: i32, value: i32) -> JR<bool> {
                        jatomic_i_cas(this, expected, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicInteger.jGetAndAdd(I)I", new Native("jnative_atomic_integer_get_and_add", """
                    #[allow(dead_code)]
                    fn jnative_atomic_integer_get_and_add(this: &Ref, delta: i32) -> JR<i32> {
                        jatomic_i_add(this, delta)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLong.jGetAndSet(J)J", new Native("jnative_atomic_long_get_and_set", """
                    /// AtomicLong.getAndSet: its value is its first 64-bit slot, swapped atomically.
                    #[allow(dead_code)]
                    fn jnative_atomic_long_get_and_set(this: &Ref, value: i64) -> JR<i64> {
                        jatomic_j_swap(this, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLong.jCompareAndSet(JJ)Z", new Native("jnative_atomic_long_compare_and_set", """
                    #[allow(dead_code)]
                    fn jnative_atomic_long_compare_and_set(this: &Ref, expected: i64, value: i64) -> JR<bool> {
                        jatomic_j_cas(this, expected, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLong.jGetAndAdd(J)J", new Native("jnative_atomic_long_get_and_add", """
                    #[allow(dead_code)]
                    fn jnative_atomic_long_get_and_add(this: &Ref, delta: i64) -> JR<i64> {
                        jatomic_j_add(this, delta)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicBoolean.jGetAndSet(I)I", new Native("jnative_atomic_boolean_get_and_set", """
                    /// AtomicBoolean.getAndSet: its value (0 or 1) is its first 32-bit slot, swapped atomically.
                    #[allow(dead_code)]
                    fn jnative_atomic_boolean_get_and_set(this: &Ref, value: i32) -> JR<i32> {
                        jatomic_i_swap(this, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicBoolean.jCompareAndSet(II)Z", new Native("jnative_atomic_boolean_compare_and_set", """
                    #[allow(dead_code)]
                    fn jnative_atomic_boolean_compare_and_set(this: &Ref, expected: i32, value: i32) -> JR<bool> {
                        jatomic_i_cas(this, expected, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicReference.jGetAndSet(Ljava/lang/Object;)Ljava/lang/Object;", new Native("jnative_atomic_reference_get_and_set", """
                    /// AtomicReference.getAndSet: its value is its first reference slot, swapped under the object's lock.
                    #[allow(dead_code)]
                    fn jnative_atomic_reference_get_and_set(this: &Ref, value: &Ref) -> JR<Ref> {
                        jatomic_a_swap(this, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicReference.jCompareAndSet(Ljava/lang/Object;Ljava/lang/Object;)Z", new Native("jnative_atomic_reference_compare_and_set", """
                    /// By identity, as the JDK's.
                    #[allow(dead_code)]
                    fn jnative_atomic_reference_compare_and_set(this: &Ref, expected: &Ref, value: &Ref) -> JR<bool> {
                        jatomic_a_cas(this, expected, value)
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicIntegerArray.jSwap([III)I", new Native("jnative_atomic_int_array_swap", """
                    #[allow(dead_code)]
                    fn jnative_atomic_int_array_swap(arr: &Ref, i: i32, value: i32) -> JR<i32> {
                        let JData::Int(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].swap(value, Ordering::AcqRel))
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicIntegerArray.jCas([IIII)Z", new Native("jnative_atomic_int_array_cas", """
                    #[allow(dead_code)]
                    fn jnative_atomic_int_array_cas(arr: &Ref, i: i32, expected: i32, value: i32) -> JR<bool> {
                        let JData::Int(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].compare_exchange(expected, value, Ordering::AcqRel, Ordering::Acquire).is_ok())
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicIntegerArray.jAdd([III)I", new Native("jnative_atomic_int_array_add", """
                    #[allow(dead_code)]
                    fn jnative_atomic_int_array_add(arr: &Ref, i: i32, delta: i32) -> JR<i32> {
                        let JData::Int(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].fetch_add(delta, Ordering::AcqRel))
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLongArray.jSwap([JIJ)J", new Native("jnative_atomic_long_array_swap", """
                    #[allow(dead_code)]
                    fn jnative_atomic_long_array_swap(arr: &Ref, i: i32, value: i64) -> JR<i64> {
                        let JData::Long(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].swap(value, Ordering::AcqRel))
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLongArray.jCas([JIJJ)Z", new Native("jnative_atomic_long_array_cas", """
                    #[allow(dead_code)]
                    fn jnative_atomic_long_array_cas(arr: &Ref, i: i32, expected: i64, value: i64) -> JR<bool> {
                        let JData::Long(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].compare_exchange(expected, value, Ordering::AcqRel, Ordering::Acquire).is_ok())
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicLongArray.jAdd([JIJ)J", new Native("jnative_atomic_long_array_add", """
                    #[allow(dead_code)]
                    fn jnative_atomic_long_array_add(arr: &Ref, i: i32, delta: i64) -> JR<i64> {
                        let JData::Long(s) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(s.len(), i)?;
                        Ok(s[idx].fetch_add(delta, Ordering::AcqRel))
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicReferenceArray.jSwap([Ljava/lang/Object;ILjava/lang/Object;)Ljava/lang/Object;", new Native("jnative_atomic_ref_array_swap", """
                    #[allow(dead_code)]
                    fn jnative_atomic_ref_array_swap(arr: &Ref, i: i32, value: &Ref) -> JR<Ref> {
                        let JData::Refs(n, m) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(*n as usize, i)?;
                        let v = (*value).clone();
                        jnote(&v);
                        Ok(std::mem::replace(&mut jlock(m)[idx], v))
                    }
                    """)),
            Map.entry("java/util/concurrent/atomic/AtomicReferenceArray.jCas([Ljava/lang/Object;ILjava/lang/Object;Ljava/lang/Object;)Z", new Native("jnative_atomic_ref_array_cas", """
                    #[allow(dead_code)]
                    fn jnative_atomic_ref_array_cas(arr: &Ref, i: i32, expected: &Ref, value: &Ref) -> JR<bool> {
                        let JData::Refs(n, m) = &jobj(arr)?.data else { unreachable!() };
                        let idx = jindex(*n as usize, i)?;
                        let mut g = jlock(m);
                        if !jsame(&g[idx], expected) {
                            return Ok(false);
                        }
                        let v = (*value).clone();
                        jnote(&v);
                        g[idx] = v;
                        Ok(true)
                    }
                    """)),
            Map.entry("java/lang/Object.jWait(JIJ)Z", new Native("jnative_object_wait", """
                    /// Object.wait: checks monitor ownership first, then interrupt status, then releases the monitor
                    /// and waits for a notify, timeout, or interrupt, finally re-acquiring the monitor as many times
                    /// as it was held. Returns true if interrupted (interrupt status cleared).
                    #[allow(dead_code)]
                    fn jnative_object_wait(this: &Ref, millis: i64, nanos: i32, tid: i64) -> JR<bool> {
                        let key = Arc::as_ptr(jobj(this)?) as usize;
                        // Last to go: once nothing here is held any more.
                        let _away;
                        let me = std::thread::current().id();
                        let (lock, released, notified) = &*JMONITORS;
                        let mut m = jlock(lock);
                        let count = match m.held.get(&key) {
                            Some((owner, count)) if *owner == me => *count,
                            _ => return Err(jexception(JID_ILLEGAL_MONITOR, Some("current thread is not owner"))),
                        };
                        if m.interrupted.remove(&tid) {
                            return Ok(true);
                        }
                        let here = m.waiting.entry(key).or_insert((0, 0));
                        here.0 += 1;
                        let seen = here.1;
                        m.held.remove(&key);
                        if m.blocked > 0 {
                            released.notify_all();
                        }
                        _away = JRunning::away();
                        let timed = millis > 0 || nanos > 0;
                        let until = if timed {
                            let dur = std::time::Duration::from_millis(millis as u64)
                                .saturating_add(std::time::Duration::from_nanos(nanos as u64));
                            std::time::Instant::now().checked_add(dur)
                        } else {
                            None
                        };
                        while !m.interrupted.contains(&tid) && m.waiting.get(&key).is_some_and(|here| here.1 == seen) {
                            match until {
                                None => m = notified.wait(m).unwrap_or_else(|e| e.into_inner()),
                                Some(t) => {
                                    let now = std::time::Instant::now();
                                    if now >= t {
                                        break;
                                    }
                                    m = notified.wait_timeout(m, t - now).unwrap_or_else(|e| e.into_inner()).0;
                                }
                            }
                        }
                        let last = m.waiting.get_mut(&key).is_some_and(|here| {
                            here.0 -= 1;
                            here.0 == 0
                        });
                        if last {
                            m.waiting.remove(&key);
                        }
                        while m.held.contains_key(&key) {
                            m = jmonitor_blocked(m, released);
                        }
                        m.held.insert(key, (me, count));
                        Ok(m.interrupted.remove(&tid))
                    }
                    """)),
            Map.entry("java/lang/Object.jNotify()V", new Native("jnative_object_notify", """
                    /// Object.notify and notifyAll: every waiter wakes (for notify, the others' is a wake-up of their own).
                    #[allow(dead_code)]
                    fn jnative_object_notify(this: &Ref) -> JR<()> {
                        let key = Arc::as_ptr(jobj(this)?) as usize;
                        let me = std::thread::current().id();
                        let (lock, _, notified) = &*JMONITORS;
                        let mut m = jlock(lock);
                        match m.held.get(&key) {
                            Some((owner, _)) if *owner == me => {}
                            _ => return Err(jexception(JID_ILLEGAL_MONITOR, Some("current thread is not owner"))),
                        }
                        if let Some(here) = m.waiting.get_mut(&key) {
                            here.1 += 1;
                            notified.notify_all();
                        }
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Thread.jStart()V", new Native("jnative_thread_start", """
                    /// Thread.start: a thread of the system's, which runs the thread's run as its current thread.
                    #[allow(dead_code)]
                    fn jnative_thread_start(this: &Ref) -> JR<()> {
                        let t = (*this).clone();
                        std::thread::Builder::new()
                            .spawn(move || {
                                let _running = JRunning::one();
                                JCURRENT.with(|c| *c.borrow_mut() = t.clone());
                                let _ = {CALL0}(&t);
                            })
                            .expect("the system can't start a thread");
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Thread.currentThread()Ljava/lang/Thread;", new Native("jnative_thread_current", """
                    /// Thread.currentThread: the thread's object; one made the first time for a thread the translation didn't start.
                    #[allow(dead_code)]
                    fn jnative_thread_current() -> JR<Ref> {
                        let current = JCURRENT.with(|c| c.borrow().clone());
                        if current.is_some() {
                            return Ok(current);
                        }
                        let t = {CALL0}()?;
                        JCURRENT.with(|c| *c.borrow_mut() = t.clone());
                        Ok(t)
                    }
                    """)),
            Map.entry("java/lang/System.jProperty(Ljava/lang/String;)Ljava/lang/String;", new Native("jnative_system_property", """
                    /// The system's own properties, as a JVM names them there.
                    #[allow(dead_code)]
                    fn jnative_system_property(key: &Ref) -> JR<Ref> {
                        let windows = cfg!(windows);
                        let env = |name: &str| std::env::var(name).ok();
                        let value = match String::from_utf16_lossy(&jstring_units(key)?).as_str() {
                            "file.separator" => Some(std::path::MAIN_SEPARATOR.to_string()),
                            "path.separator" => Some(if windows { ";" } else { ":" }.to_string()),
                            "line.separator" => Some(if windows { "\\r\\n" } else { "\\n" }.to_string()),
                            "user.dir" => std::env::current_dir().ok().map(|p| p.display().to_string()),
                            "user.home" => env(if windows { "USERPROFILE" } else { "HOME" }),
                            "user.name" => env(if windows { "USERNAME" } else { "USER" }),
                            "java.io.tmpdir" => Some(if windows { std::env::temp_dir().display().to_string() } else { "/tmp".to_string() }),
                            "os.name" if cfg!(target_os = "linux") => Some("Linux".to_string()),
                            "os.name" if cfg!(target_os = "macos") => Some("Mac OS X".to_string()),
                            "os.name" if windows => Some("Windows".to_string()),
                            "os.arch" => Some(match std::env::consts::ARCH { "x86_64" => "amd64", other => other }.to_string()),
                            _ => None,
                        };
                        Ok(value.map_or(None, |v| jstring(&v)))
                    }
                    """)),
            Map.entry("java/lang/Thread.jSystemName()Ljava/lang/String;", new Native("jnative_thread_system_name", """
                    /// The system's name for the current thread ("main" for the first), for a thread the translation didn't start.
                    #[allow(dead_code)]
                    fn jnative_thread_system_name() -> JR<Ref> {
                        Ok(jstring(std::thread::current().name().unwrap_or("main")))
                    }
                    """)),
            Map.entry("java/lang/Thread.jSleepNanos(JIJ)Z", new Native("jnative_thread_sleep_nanos", """
                    /// Thread.sleep: interruptible timed wait on the park condvar. Returns true if interrupted.
                    #[allow(dead_code)]
                    fn jnative_thread_sleep_nanos(millis: i64, nanos: i32, tid: i64) -> JR<bool> {
                        let (lock, _, _) = &*JMONITORS;
                        let mut m = jlock(lock);
                        if m.interrupted.remove(&tid) {
                            return Ok(true);
                        }
                        if millis == 0 && nanos == 0 {
                            return Ok(false);
                        }
                        let _away = JRunning::away();
                        let dur = std::time::Duration::from_millis(millis as u64)
                            .saturating_add(std::time::Duration::from_nanos(nanos as u64));
                        let until = std::time::Instant::now().checked_add(dur);
                        while !m.interrupted.contains(&tid) {
                            match until {
                                None => m = JPARK_CV.wait(m).unwrap_or_else(|e| e.into_inner()),
                                Some(t) => {
                                    let now = std::time::Instant::now();
                                    if now >= t {
                                        break;
                                    }
                                    m = JPARK_CV.wait_timeout(m, t - now).unwrap_or_else(|e| e.into_inner()).0;
                                }
                            }
                        }
                        Ok(m.interrupted.remove(&tid))
                    }
                    """)),
            Map.entry("java/lang/Thread.jInterrupt(J)V", new Native("jnative_thread_interrupt", """
                    #[allow(dead_code)]
                    fn jnative_thread_interrupt(tid: i64) -> JR<()> {
                        let (lock, _, notified) = &*JMONITORS;
                        let mut m = jlock(lock);
                        m.interrupted.insert(tid);
                        notified.notify_all();
                        JPARK_CV.notify_all();
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Thread.jIsInterrupted(JZ)Z", new Native("jnative_thread_is_interrupted", """
                    #[allow(dead_code)]
                    fn jnative_thread_is_interrupted(tid: i64, clear: bool) -> JR<bool> {
                        let (lock, _, _) = &*JMONITORS;
                        let mut m = jlock(lock);
                        Ok(if clear { m.interrupted.remove(&tid) } else { m.interrupted.contains(&tid) })
                    }
                    """)),
            Map.entry("java/lang/Thread.jClearPermit(J)V", new Native("jnative_thread_clear_permit", """
                    #[allow(dead_code)]
                    fn jnative_thread_clear_permit(tid: i64) -> JR<()> {
                        let (lock, _, _) = &*JMONITORS;
                        let mut m = jlock(lock);
                        m.permits.remove(&tid);
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Thread.holdsLock(Ljava/lang/Object;)Z", new Native("jnative_thread_holds_lock", """
                    #[allow(dead_code)]
                    fn jnative_thread_holds_lock(obj: &Ref) -> JR<bool> {
                        let key = Arc::as_ptr(jobj(obj)?) as usize;
                        let me = std::thread::current().id();
                        let (lock, _, _) = &*JMONITORS;
                        let m = jlock(lock);
                        Ok(matches!(m.held.get(&key), Some((owner, _)) if *owner == me))
                    }
                    """)),
            Map.entry("java/util/concurrent/locks/LockSupport.jPark(JZJ)V", new Native("jnative_lock_support_park", """
                    /// LockSupport parking: consumes an available permit or returns if interrupted (leaving
                    /// interrupt status set), otherwise waits on JPARK_CV until unparked, interrupted, or timed out.
                    #[allow(dead_code)]
                    fn jnative_lock_support_park(tid: i64, timed: bool, nanos: i64) -> JR<()> {
                        if timed && nanos <= 0 {
                            return Ok(());
                        }
                        let (lock, _, _) = &*JMONITORS;
                        let mut m = jlock(lock);
                        if m.permits.remove(&tid) || m.interrupted.contains(&tid) {
                            return Ok(());
                        }
                        let _away = JRunning::away();
                        let until = if timed {
                            std::time::Instant::now().checked_add(std::time::Duration::from_nanos(nanos as u64))
                        } else {
                            None
                        };
                        while !m.permits.contains(&tid) && !m.interrupted.contains(&tid) {
                            match until {
                                None => m = JPARK_CV.wait(m).unwrap_or_else(|e| e.into_inner()),
                                Some(t) => {
                                    let now = std::time::Instant::now();
                                    if now >= t {
                                        break;
                                    }
                                    m = JPARK_CV.wait_timeout(m, t - now).unwrap_or_else(|e| e.into_inner()).0;
                                }
                            }
                        }
                        m.permits.remove(&tid);
                        Ok(())
                    }
                    """)),
            Map.entry("java/util/concurrent/locks/LockSupport.jUnpark(J)V", new Native("jnative_lock_support_unpark", """
                    #[allow(dead_code)]
                    fn jnative_lock_support_unpark(tid: i64) -> JR<()> {
                        let (lock, _, _) = &*JMONITORS;
                        let mut m = jlock(lock);
                        m.permits.insert(tid);
                        JPARK_CV.notify_all();
                        Ok(())
                    }
                    """)),
            Map.entry("java/util/concurrent/ForkJoinPool.jAvailableProcessors()I", new Native("jnative_fjp_available_processors", """
                    #[allow(dead_code)]
                    fn jnative_fjp_available_processors() -> JR<i32> {
                        Ok(std::thread::available_parallelism().map(|n| n.get() as i32).unwrap_or(1))
                    }
                    """)),
            Map.entry("java/nio/ByteOrder.jIsLittleEndian()Z", new Native("jnative_byte_order_le", """
                    #[allow(dead_code)]
                    fn jnative_byte_order_le() -> JR<bool> {
                        Ok(cfg!(target_endian = "little"))
                    }
                    """)),
            Map.entry("java/io/FileHandle.jCall(IJLjava/lang/String;[BII)J", new Native("jnative_file_call", """
                    /// Streaming file I/O and metadata dispatch for File, FileInputStream, FileOutputStream, and Files.
                    /// Ops: 1=openRead, 2=openWrite, 3=openAppend, 4=read, 5=write, 6=flush, 7=close,
                    ///      8=skip, 9=available, 10=stat(bits: 1=exists, 2=file, 4=dir), 11=length,
                    ///      12=mkdir, 13=mkdirs, 14=delete. Negative returns: -1=EOF, -2=NotFound, -3=IOError.
                    #[allow(dead_code)]
                    fn jnative_file_call(op: i32, fd: i64, path: &Ref, buf: &Ref, off: i32, len: i32) -> JR<i64> {
                        use std::io::{Read, Seek, SeekFrom, Write};
                        static TABLE: LazyLock<Mutex<(i64, std::collections::HashMap<i64, std::fs::File>)>> =
                            LazyLock::new(|| Mutex::new((1, std::collections::HashMap::new())));
                        match op {
                            1 | 2 | 3 => {
                                let p = jstring_text(path);
                                let res = if op == 1 {
                                    std::fs::File::open(&p)
                                } else {
                                    std::fs::OpenOptions::new().write(true).create(true)
                                        .truncate(op == 2).append(op == 3).open(&p)
                                };
                                match res {
                                    Ok(f) => {
                                        let mut g = jlock(&TABLE);
                                        let id = g.0;
                                        g.0 += 1;
                                        g.1.insert(id, f);
                                        Ok(id)
                                    }
                                    Err(e) if e.kind() == std::io::ErrorKind::NotFound => Ok(-2),
                                    Err(_) => Ok(-3),
                                }
                            }
                            4 => {
                                let JData::Byte(s) = &jobj(buf)?.data else { unreachable!() };
                                let o = off as usize;
                                let l = len as usize;
                                let mut tmp = vec![0u8; l];
                                let mut g = jlock(&TABLE);
                                let Some(f) = g.1.get_mut(&fd) else { return Ok(-3); };
                                match f.read(&mut tmp) {
                                    Ok(0) => Ok(-1),
                                    Ok(n) => {
                                        for i in 0..n {
                                            s[o + i].store(tmp[i] as i8, Ordering::Release);
                                        }
                                        Ok(n as i64)
                                    }
                                    Err(_) => Ok(-3),
                                }
                            }
                            5 => {
                                let JData::Byte(s) = &jobj(buf)?.data else { unreachable!() };
                                let o = off as usize;
                                let l = len as usize;
                                let mut tmp = vec![0u8; l];
                                for i in 0..l {
                                    tmp[i] = s[o + i].load(Ordering::Acquire) as u8;
                                }
                                let mut g = jlock(&TABLE);
                                let Some(f) = g.1.get_mut(&fd) else { return Ok(-3); };
                                match f.write_all(&tmp) {
                                    Ok(()) => Ok(l as i64),
                                    Err(_) => Ok(-3),
                                }
                            }
                            6 => {
                                let mut g = jlock(&TABLE);
                                let Some(f) = g.1.get_mut(&fd) else { return Ok(-3); };
                                Ok(if f.flush().is_ok() { 0 } else { -3 })
                            }
                            7 => {
                                let mut g = jlock(&TABLE);
                                g.1.remove(&fd);
                                Ok(0)
                            }
                            8 => {
                                let mut g = jlock(&TABLE);
                                let Some(f) = g.1.get_mut(&fd) else { return Ok(-3); };
                                let pos = match f.stream_position() { Ok(p) => p, Err(_) => return Ok(-3) };
                                let target = if off as i64 >= 0 { pos.saturating_add(len as u64) } else { pos };
                                let _ = target;
                                let delta = ((off as i64) << 32) | ((len as u32) as i64);
                                match f.seek(SeekFrom::Current(delta)) {
                                    Ok(new_pos) => Ok((new_pos as i64) - (pos as i64)),
                                    Err(_) => Ok(-3),
                                }
                            }
                            9 => {
                                let mut g = jlock(&TABLE);
                                let Some(f) = g.1.get_mut(&fd) else { return Ok(-3); };
                                let pos = match f.stream_position() { Ok(p) => p, Err(_) => return Ok(-3) };
                                let total = match f.metadata() { Ok(m) => m.len(), Err(_) => return Ok(0) };
                                let rem = total.saturating_sub(pos);
                                Ok(rem.min(i32::MAX as u64) as i64)
                            }
                            10 => {
                                let p = jstring_text(path);
                                match std::fs::metadata(&p) {
                                    Ok(m) => Ok(1 | if m.is_file() { 2 } else { 0 } | if m.is_dir() { 4 } else { 0 }),
                                    Err(_) => Ok(0),
                                }
                            }
                            11 => {
                                let p = jstring_text(path);
                                Ok(std::fs::metadata(&p).map(|m| m.len() as i64).unwrap_or(0))
                            }
                            12 => Ok(if std::fs::create_dir(jstring_text(path)).is_ok() { 1 } else { 0 }),
                            13 => Ok(if std::fs::create_dir_all(jstring_text(path)).is_ok() { 1 } else { 0 }),
                            14 => {
                                let p = jstring_text(path);
                                let ok = std::fs::remove_file(&p).is_ok() || std::fs::remove_dir(&p).is_ok();
                                Ok(if ok { 1 } else { 0 })
                            }
                            _ => Ok(-3),
                        }
                    }
                    """)),
            Map.entry("java/lang/Thread.jPrintError(Ljava/lang/String;)V", new Native("jnative_thread_print_error", """
                    /// What a thread's uncaught exception prints, to the standard error.
                    #[allow(dead_code)]
                    fn jnative_thread_print_error(text: &Ref) -> JR<()> {
                        eprintln!("{}", String::from_utf16_lossy(&jstring_units(text)?));
                        Ok(())
                    }
                    """)),
            Map.entry("java/lang/Character.jType(I)I", new Native("jnative_char_type", """
                    #[allow(dead_code)]
                    fn jnative_char_type(cp: i32) -> JR<i32> {
                        Ok(if (0..0x110000).contains(&cp) { juni_run(JUNI_TYPE, cp) } else { 0 })
                    }
                    """)),
            Map.entry("java/lang/Character.jLower(I)I", new Native("jnative_char_lower", """
                    #[allow(dead_code)]
                    fn jnative_char_lower(cp: i32) -> JR<i32> {
                        Ok(juni_map(JUNI_LOWER, cp))
                    }
                    """)),
            Map.entry("java/lang/Character.jUpper(I)I", new Native("jnative_char_upper", """
                    #[allow(dead_code)]
                    fn jnative_char_upper(cp: i32) -> JR<i32> {
                        Ok(juni_map(JUNI_UPPER, cp))
                    }
                    """)),
            Map.entry("java/lang/Character.jProperty(II)Z", new Native("jnative_char_property", """
                    #[allow(dead_code)]
                    fn jnative_char_property(which: i32, cp: i32) -> JR<bool> {
                        if !(0..0x110000).contains(&cp) {
                            return Ok(false);
                        }
                        let table = match which {
                            0 => JUNI_LOWERCASE,
                            1 => JUNI_UPPERCASE,
                            2 => JUNI_ALPHABETIC,
                            _ => JUNI_CASED,
                        };
                        Ok(juni_run(table, cp) != 0)
                    }
                    """)),
            Map.entry("java/lang/Character.jDigit(I)I", new Native("jnative_char_digit", """
                    /// Character.digit's value in radix 36, -1 for none.
                    #[allow(dead_code)]
                    fn jnative_char_digit(cp: i32) -> JR<i32> {
                        if cp < 0 {
                            return Ok(-1);
                        }
                        let c = cp as u32;
                        let i = JUNI_DIGIT.partition_point(|e| e.0 <= c);
                        if i == 0 {
                            return Ok(-1);
                        }
                        let (first, last, value) = JUNI_DIGIT[i - 1];
                        Ok(if c <= last { value as i32 + (c - first) as i32 } else { -1 })
                    }
                    """)),
            Map.entry("java/lang/Character.jLowerText(I)Ljava/lang/String;", new Native("jnative_char_lower_text", """
                    #[allow(dead_code)]
                    fn jnative_char_lower_text(cp: i32) -> JR<Ref> {
                        Ok(juni_text(JUNI_LOWER_TEXT, cp))
                    }
                    """)),
            Map.entry("java/lang/Character.jUpperText(I)Ljava/lang/String;", new Native("jnative_char_upper_text", """
                    #[allow(dead_code)]
                    fn jnative_char_upper_text(cp: i32) -> JR<Ref> {
                        Ok(juni_text(JUNI_UPPER_TEXT, cp))
                    }
                    """)),
            Map.entry("java/lang/System.arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V", new Native("jnative_system_arraycopy", """
                    /// System.arraycopy, checked as HotSpot checks it, with its messages; the source read first (an
                    /// overlap copies as if through a buffer); an element that can't go in stops it, those before it copied.
                    #[allow(dead_code)]
                    fn jnative_system_arraycopy(src: &Ref, src_pos: i32, dst: &Ref, dst_pos: i32, length: i32) -> JR<()> {
                        let s = jobj(src)?;
                        let d = jobj(dst)?;
                        let (sc, dc) = (s.class, d.class);
                        const KINDS: [&str; 8] = ["boolean", "byte", "char", "short", "int", "long", "float", "double"];
                        let primitive = |c: u32| (1..=8).contains(&c);
                        if jclass_flags(sc) & 4 == 0 && !primitive(sc) {
                            return Err(jexception(JID_ARRAY_STORE, Some(&format!("arraycopy: source type {} is not an array", jclass_name(sc)))));
                        }
                        if jclass_flags(dc) & 4 == 0 && !primitive(dc) {
                            return Err(jexception(JID_ARRAY_STORE, Some(&format!("arraycopy: destination type {} is not an array", jclass_name(dc)))));
                        }
                        let elements = |c: u32| if primitive(c) { KINDS[(c - 1) as usize].to_string() } else { "object array".to_string() };
                        if (primitive(sc) || primitive(dc)) && sc != dc {
                            return Err(jexception(JID_ARRAY_STORE, Some(&format!("arraycopy: type mismatch: can not copy {}[] into {}[]", elements(sc), elements(dc)))));
                        }
                        let slen = jalen(src)? as usize;
                        let dlen = jalen(dst)? as usize;
                        if src_pos < 0 {
                            return Err(jexception(JID_ARRAY_INDEX, Some(&format!("arraycopy: source index {} out of bounds for {}[{}]", src_pos, elements(sc), slen))));
                        }
                        if dst_pos < 0 {
                            return Err(jexception(JID_ARRAY_INDEX, Some(&format!("arraycopy: destination index {} out of bounds for {}[{}]", dst_pos, elements(dc), dlen))));
                        }
                        if length < 0 {
                            return Err(jexception(JID_ARRAY_INDEX, Some(&format!("arraycopy: length {} is negative", length))));
                        }
                        let last_src = (length as u32).wrapping_add(src_pos as u32);
                        let last_dst = (length as u32).wrapping_add(dst_pos as u32);
                        if last_src as usize > slen {
                            return Err(jexception(JID_ARRAY_INDEX, Some(&format!("arraycopy: last source index {} out of bounds for {}[{}]", last_src, elements(sc), slen))));
                        }
                        if last_dst as usize > dlen {
                            return Err(jexception(JID_ARRAY_INDEX, Some(&format!("arraycopy: last destination index {} out of bounds for {}[{}]", last_dst, elements(dc), dlen))));
                        }
                        if length == 0 {
                            return Ok(());
                        }
                        jarraycopy_data(s, src_pos as usize, d, dst_pos as usize, length as usize, sc, dc)
                    }
                    """)),
            Map.entry("java/lang/Class.jComponent(I)Ljava/lang/Class;", new Native("jnative_class_component", """
                    /// getComponentType: an array's component's class object, null for any other type.
                    #[allow(dead_code)]
                    fn jnative_class_component(c: i32) -> JR<Ref> {
                        let c = c as u32;
                        if (1..=8).contains(&c) {
                            return Ok(jclass_object(jclass_primitive(b"ZBCSIJFD"[(c - 1) as usize] as i32)));
                        }
                        let comp = jclass_component(c);
                        Ok(if comp == 0 { None } else { jclass_object(comp) })
                    }
                    """)),
            Map.entry("java/util/Arrays.newArrayLike([Ljava/lang/Object;I)[Ljava/lang/Object;", new Native("jnative_array_like", """
                    /// A new array of a's class (a String[] for a String[]), of this length, all null; the length isn't negative.
                    #[allow(dead_code)]
                    fn jnative_array_like(a: &Ref, length: i32) -> JR<Ref> {
                        jnewarray(jobj(a)?.class, b'A', length)
                    }
                    """)));

    /** The key of an array's clone, which arrays alone select (`JarRust.arraySelects`). */
    static final String ARRAY_CLONE = "[.clone()Ljava/lang/Object;";

    /** The natives that read Unicode's tables (`unicode.rs`, which build.sh writes from the JDK that builds the tool). */
    static final java.util.Set<String> UNICODE_NATIVES = java.util.Set.of("jnative_char_type", "jnative_char_lower", "jnative_char_upper", "jnative_char_property",
            "jnative_char_digit", "jnative_char_lower_text", "jnative_char_upper_text");

    /** The tables, and how the natives look things up in them. */
    static String unicodeText() {
        try (java.io.InputStream in = Library.class.getResourceAsStream("unicode.rs")) {
            if (in == null) throw new IllegalStateException("the tool was built without its Unicode tables (build.sh writes them)");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8) + """

                    /// A code point's entry in a sorted table of (code point, value); the code point itself when none.
                    #[allow(dead_code)]
                    fn juni_map(t: &[(u32, u32)], cp: i32) -> i32 {
                        match t.binary_search_by_key(&(cp as u32), |e| e.0) {
                            Ok(i) => t[i].1 as i32,
                            Err(_) => cp,
                        }
                    }

                    /// The value of the run a code point (0 to 0x10FFFF) is in, in a table of the runs' first code points.
                    #[allow(dead_code)]
                    fn juni_run(t: &[(u32, u8)], cp: i32) -> i32 {
                        let i = t.partition_point(|e| e.0 <= cp as u32);
                        t[i - 1].1 as i32
                    }

                    #[allow(dead_code)]
                    fn juni_text(t: &[(u32, &[u16])], cp: i32) -> Ref {
                        match t.binary_search_by_key(&(cp as u32), |e| e.0) {
                            Ok(i) => jstring_of(t[i].1),
                            Err(_) => None,
                        }
                    }
                    """;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The natives that read the locales' number formats (`numbers.rs`, which build.sh writes from the JDK that builds the tool). */
    static final java.util.Set<String> NUMBER_NATIVES = java.util.Set.of("jnative_number_default_key", "jnative_number_data", "jnative_path_charset");

    /**
     * The tables, how a key is looked up in them, and how the JDK's default format locale is made from the environment
     * on Linux, as observed (2026-11-23, Java 21 and 25, glibc 2.44): every category glibc's setlocale(LC_ALL, "")
     * sets must load, or all are "C"; the format locale is LC_CTYPE's, each of its parts LC_MESSAGES's where it has none.
     */
    static String numbersText() {
        try (java.io.InputStream in = Library.class.getResourceAsStream("numbers.rs")) {
            if (in == null) throw new IllegalStateException("the tool was built without its number formats (build.sh writes them)");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8) + """

                    /// A key's record (JNUM_RECORDS); its language's where the key isn't kept, has no script and its country is
                    /// an ISO one or none. None where the model has none (record 0).
                    #[allow(dead_code)]
                    fn jnum_data(key: &str) -> Option<&'static str> {
                        let found = |k: &str| JNUM_LOCALES.binary_search_by(|e| e.0.cmp(k)).ok().map(|i| JNUM_RECORDS[JNUM_LOCALES[i].1 as usize]);
                        let record = match found(key) {
                            Some(r) => r,
                            None => {
                                let mut parts = key.splitn(3, '_');
                                let (language, script, country) = (parts.next()?, parts.next()?, parts.next()?);
                                if !script.is_empty() || (!country.is_empty() && JNUM_COUNTRIES.binary_search(&country).is_err()) {
                                    return None;
                                }
                                found(&format!("{}__", language))?
                            }
                        };
                        if record.is_empty() { None } else { Some(record) }
                    }

                    /// The categories glibc's setlocale(LC_ALL, "") sets.
                    #[allow(dead_code)]
                    const JNUM_CATEGORIES: [&str; 12] = ["LC_CTYPE", "LC_NUMERIC", "LC_TIME", "LC_COLLATE", "LC_MONETARY", "LC_MESSAGES",
                        "LC_PAPER", "LC_NAME", "LC_ADDRESS", "LC_TELEPHONE", "LC_MEASUREMENT", "LC_IDENTIFICATION"];

                    /// The charset the JDK gives a path's bytes: 1 for UTF-8, 0 for another, 2 where it can't be told. On Linux,
                    /// LC_CTYPE's codeset as glibc loads it ("C" and "POSIX" ASCII; a name without its codeset can't be told).
                    #[allow(dead_code)]
                    fn jnum_charset() -> i32 {
                        if cfg!(target_os = "macos") {
                            return 1;
                        }
                        let Ok((ctype, _)) = jnum_names() else { return 2 };
                        if ctype == "C" || ctype == "POSIX" {
                            return 0;
                        }
                        match jnum_explode(&ctype).1.map(jnum_normalize).as_deref() {
                            Some("utf8") => 1,
                            Some(_) => 0,
                            None => 2,
                        }
                    }

                    /// The JDK's format locale (language, script, country), or why it can't be told.
                    #[allow(dead_code)]
                    fn jnum_default() -> Result<(String, String, String), String> {
                        let (ctype, messages) = jnum_names()?;
                        let (f, d) = (jnum_parse(&ctype)?, jnum_parse(&messages)?);
                        let pick = |a: &str, b: &str| if a.is_empty() { b.to_string() } else { a.to_string() };
                        Ok((pick(&f.0, &d.0), pick(&f.1, &d.1), pick(&f.2, &d.2)))
                    }

                    /// The names setlocale gives LC_CTYPE and LC_MESSAGES on Linux: the environment's where every category's
                    /// locale loads, else "C" both; or why it can't be told.
                    #[allow(dead_code)]
                    fn jnum_names() -> Result<(String, String), String> {
                        if !cfg!(target_os = "linux") {
                            return Err("the system's locale is read on Linux only".to_string());
                        }
                        if std::env::var_os("LOCPATH").is_some() {
                            return Err("LOCPATH is set".to_string());
                        }
                        let var = |n: &str| -> Result<Option<String>, String> {
                            match std::env::var_os(n) {
                                None => Ok(None),
                                Some(v) if v.is_empty() => Ok(None),
                                Some(v) => v.into_string().map(Some).map_err(|_| format!("{} isn't UTF-8", n)),
                            }
                        };
                        let name = |category: &str| -> Result<String, String> {
                            Ok(var("LC_ALL")?.or(var(category)?).or(var("LANG")?).unwrap_or_else(|| "C".to_string()))
                        };
                        let archive = jnum_archive()?;
                        let aliases = jnum_aliases();
                        let mut loaded = true;
                        for category in JNUM_CATEGORIES {
                            if !jnum_loads(&name(category)?, &archive, &aliases)? {
                                loaded = false;
                                break;
                            }
                        }
                        Ok(if loaded { (name("LC_CTYPE")?, name("LC_MESSAGES")?) } else { ("C".to_string(), "C".to_string()) })
                    }

                    /// A locale name's parts: language and territory, codeset, modifier.
                    #[allow(dead_code)]
                    fn jnum_explode(name: &str) -> (&str, Option<&str>, Option<&str>) {
                        let (base, modifier) = match name.split_once('@') {
                            Some((b, m)) => (b, Some(m)),
                            None => (name, None),
                        };
                        match base.split_once('.') {
                            Some((lt, c)) => (lt, Some(c), modifier),
                            None => (base, None, modifier),
                        }
                    }

                    /// glibc's normalized codeset: its letters lowered and digits, "iso" before digits alone.
                    #[allow(dead_code)]
                    fn jnum_normalize(codeset: &str) -> String {
                        let s: String = codeset.chars().filter(|c| c.is_ascii_alphanumeric()).map(|c| c.to_ascii_lowercase()).collect();
                        if !s.is_empty() && s.chars().all(|c| c.is_ascii_digit()) { format!("iso{}", s) } else { s }
                    }

                    #[allow(dead_code)]
                    fn jnum_join(lt: &str, codeset: Option<&str>, modifier: Option<&str>) -> String {
                        let mut s = lt.to_string();
                        if let Some(c) = codeset {
                            s.push('.');
                            s.push_str(c);
                        }
                        if let Some(m) = modifier {
                            s.push('@');
                            s.push_str(m);
                        }
                        s
                    }

                    /// Whether glibc loads a locale: in its archive (by the name with its codeset normalized) or a folder of
                    /// /usr/lib/locale by that name. Where only a less precise one is installed, glibc would load it if its
                    /// codeset matched, which isn't read here: why it can't be told.
                    #[allow(dead_code)]
                    fn jnum_loads(name: &str, archive: &[String], aliases: &[String]) -> Result<bool, String> {
                        if name == "C" || name == "POSIX" {
                            return Ok(true);
                        }
                        if name.contains('/') {
                            return Err(format!("the locale {} is a path", name));
                        }
                        if aliases.iter().any(|a| a == name) {
                            return Err(format!("the locale {} is an alias", name));
                        }
                        let (lt, codeset, modifier) = jnum_explode(name);
                        let normalized = codeset.map(jnum_normalize);
                        let installed = |n: &str| archive.iter().any(|a| a == n) || std::path::Path::new("/usr/lib/locale").join(n).is_dir();
                        if installed(&jnum_join(lt, normalized.as_deref(), modifier)) || installed(name) {
                            return Ok(true);
                        }
                        if lt == "C" || lt == "POSIX" {
                            return Err(format!("whether glibc has {} built in can't be told", name));
                        }
                        let language = lt.split('_').next().unwrap_or(lt);
                        for l in [lt, language] {
                            for c in [codeset, normalized.as_deref(), None] {
                                for m in [modifier, None] {
                                    let less = jnum_join(l, c, m);
                                    if less != name && installed(&less) {
                                        return Err(format!("only {}, less precise than {}, is installed", less, name));
                                    }
                                }
                            }
                        }
                        Ok(false)
                    }

                    /// The names in glibc's locale archive (its header, the names' hash table); none without one.
                    #[allow(dead_code)]
                    fn jnum_archive() -> Result<Vec<String>, String> {
                        use std::io::{Read, Seek, SeekFrom};
                        let Ok(mut file) = std::fs::File::open("/usr/lib/locale/locale-archive") else { return Ok(Vec::new()) };
                        // Up to length bytes from offset (fewer at the end of the file).
                        let mut read = |offset: u64, length: usize| -> Option<Vec<u8>> {
                            let mut bytes = Vec::new();
                            file.seek(SeekFrom::Start(offset)).ok()?;
                            (&mut file).take(length as u64).read_to_end(&mut bytes).ok()?;
                            Some(bytes)
                        };
                        let unreadable = || "glibc's locale archive isn't one this reads".to_string();
                        let header = read(0, 56).filter(|h| h.len() == 56).ok_or_else(unreadable)?;
                        let word = |b: &[u8], i: usize| u32::from_ne_bytes([b[i], b[i + 1], b[i + 2], b[i + 3]]);
                        if word(&header, 0) != 0xde020109 {
                            return Err(unreadable());
                        }
                        let (table, size) = (word(&header, 8) as u64, word(&header, 16) as usize);
                        if size > 1 << 20 {
                            return Err(unreadable());
                        }
                        let entries = read(table, size * 12).filter(|e| e.len() == size * 12).ok_or_else(unreadable)?;
                        let mut names = Vec::new();
                        for i in 0..size {
                            let at = word(&entries, i * 12 + 4) as u64;
                            if at == 0 {
                                continue;
                            }
                            let text = read(at, 256).ok_or_else(unreadable)?;
                            let end = text.iter().position(|&b| b == 0).ok_or_else(unreadable)?;
                            names.push(String::from_utf8_lossy(&text[..end]).into_owned());
                        }
                        Ok(names)
                    }

                    /// The aliases glibc may read (locale.alias): a locale named by one isn't followed.
                    #[allow(dead_code)]
                    fn jnum_aliases() -> Vec<String> {
                        let mut out = Vec::new();
                        for path in ["/usr/share/locale/locale.alias", "/etc/locale.alias"] {
                            if let Ok(text) = std::fs::read_to_string(path) {
                                for line in text.lines() {
                                    let line = line.trim();
                                    if line.is_empty() || line.starts_with('#') {
                                        continue;
                                    }
                                    if let Some(alias) = line.split_whitespace().next() {
                                        out.push(alias.to_string());
                                    }
                                }
                            }
                        }
                        out
                    }

                    /// The JDK's locale of a name setlocale gives (observed): "C" and "POSIX" are en_US, C.UTF-8 is English
                    /// alone; else language_TERRITORY, the old codes iw, ji and in as Locale makes them, @latin the Latin
                    /// script, @euro and @valencia nothing. Other names aren't followed.
                    #[allow(dead_code)]
                    fn jnum_parse(name: &str) -> Result<(String, String, String), String> {
                        if name == "C" || name == "POSIX" {
                            return Ok(("en".to_string(), String::new(), "US".to_string()));
                        }
                        let (lt, codeset, modifier) = jnum_explode(name);
                        if lt == "C" {
                            return if modifier.is_none() && codeset.map(jnum_normalize).as_deref() == Some("utf8") {
                                Ok(("en".to_string(), String::new(), String::new()))
                            } else {
                                Err(format!("the JDK's locale for {} isn't known here", name))
                            };
                        }
                        let unknown = || format!("the JDK's locale for {} isn't known here", name);
                        let (language, territory) = lt.split_once('_').ok_or_else(unknown)?;
                        if !(2..=3).contains(&language.len()) || !language.bytes().all(|b| b.is_ascii_lowercase()) {
                            return Err(unknown());
                        }
                        if territory.len() != 2 || !territory.bytes().all(|b| b.is_ascii_uppercase()) {
                            return Err(unknown());
                        }
                        let script = match modifier {
                            None | Some("euro") | Some("valencia") => "",
                            Some("latin") => "Latn",
                            Some(_) => return Err(unknown()),
                        };
                        let language = match language {
                            "iw" => "he",
                            "ji" => "yi",
                            "in" => "id",
                            l => l,
                        };
                        Ok((language.to_string(), script.to_string(), territory.to_string()))
                    }
                    """;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    /** The native that reads the system's time zone, whose module (localtime.rs, which build.sh puts beside this class) is written with it. */
    static final String LOCAL_TIME = "jnative_local_offset";

    static String localTimeText() {
        try (java.io.InputStream in = Library.class.getResourceAsStream("localtime.rs")) {
            if (in == null) throw new IllegalStateException("the tool was built without its time zones' reader (build.sh copies localtime.rs)");
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    static Native nativeOf(JarRust.Id id) {
        return NATIVE_IDS.get(id);
    }

    /** NATIVES by its keys read once: asked of every call, round after round. */
    private static final Map<JarRust.Id, Native> NATIVE_IDS = new java.util.HashMap<>();

    static {
        NATIVES.forEach((key, made) -> {
            int paren = key.indexOf('('), dot = key.lastIndexOf('.', paren);
            NATIVE_IDS.put(new JarRust.Id(key.substring(0, dot), key.substring(dot + 1, paren), key.substring(paren)), made);
        });
    }

    /**
     * The model's methods a native calls back (`{CALL0}`, `{CALL1}` in its text, each the function translated from
     * it): Thread.start's native runs the new thread's run through one.
     */
    static final Map<String, List<JarRust.Id>> NATIVE_CALLS = Map.of(
            "jnative_thread_start", List.of(new JarRust.Id("java/lang/Thread", "jRunThread", "(Ljava/lang/Thread;)V")),
            "jnative_thread_current", List.of(new JarRust.Id("java/lang/Thread", "jForeign", "()Ljava/lang/Thread;")));

    static List<JarRust.Id> callsOf(JarRust.Id id) {
        Native n = nativeOf(id);
        return n == null ? List.of() : NATIVE_CALLS.getOrDefault(n.name(), List.of());
    }

    /** The exceptions the runtime throws itself, by the name of the constant that holds each one's class id. */
    static final Map<String, String> THROWN = new TreeMap<>(Map.ofEntries(
            Map.entry("JID_NULL_POINTER", "java/lang/NullPointerException"),
            Map.entry("JID_ARITHMETIC", "java/lang/ArithmeticException"),
            Map.entry("JID_ARRAY_INDEX", "java/lang/ArrayIndexOutOfBoundsException"),
            Map.entry("JID_NEGATIVE_SIZE", "java/lang/NegativeArraySizeException"),
            Map.entry("JID_ARRAY_STORE", "java/lang/ArrayStoreException"),
            Map.entry("JID_CLASS_CAST", "java/lang/ClassCastException"),
            Map.entry("JID_INITIALIZER", "java/lang/ExceptionInInitializerError"),
            Map.entry("JID_NO_CLASS", "java/lang/NoClassDefFoundError"),
            Map.entry("JID_CLASS_NOT_FOUND", "java/lang/ClassNotFoundException"),
            Map.entry("JID_RUNTIME", "java/lang/RuntimeException"),
            Map.entry("JID_ILLEGAL_MONITOR", "java/lang/IllegalMonitorStateException"),
            Map.entry("JID_ILLEGAL_ARGUMENT", "java/lang/IllegalArgumentException"),
            Map.entry("JID_UNSUPPORTED", "java/lang/UnsupportedOperationException")));

    /** Java's Double.toString and Float.toString, from Rust's shortest digits (the same digits: the shortest that read back, the closest of those). */
    static final String NUMBER_TEXT = """

            /// The shortest digits of a finite, non-zero value and its decimal exponent: 1234.5 is ("12345", 3).
            #[allow(dead_code)]
            fn jdigits(s: String) -> (String, i32) {
                let (mantissa, exponent) = s.split_once('e').unwrap();
                let digits: String = mantissa.chars().filter(|c| c.is_ascii_digit()).collect();
                let digits = digits.trim_end_matches('0').to_string();
                (if digits.is_empty() { "0".to_string() } else { digits }, exponent.parse::<i32>().unwrap())
            }

            /// Between two shortest decimals as close to the value as each other (the value is their midpoint), Java takes
            /// the one whose last digit is even, where both read back as the value.
            #[allow(dead_code)]
            fn jeven(digits: String, exponent: i32, exact: String, reads_back: &dyn Fn(&str, i32) -> bool) -> (String, i32) {
                let (exact_digits, exact_exponent) = jdigits(exact);
                let n = digits.len();
                if exact_exponent != exponent || exact_digits.len() != n + 1 || !exact_digits.ends_with('5') {
                    return (digits, exponent);
                }
                let low = exact_digits[..n].to_string();
                let mut high: Vec<u8> = low.clone().into_bytes();
                let mut i = high.len();
                loop {
                    if i == 0 {
                        return (digits, exponent);
                    }
                    i -= 1;
                    if high[i] == b'9' {
                        high[i] = b'0';
                    } else {
                        high[i] += 1;
                        break;
                    }
                }
                let high = String::from_utf8(high).unwrap();
                for candidate in [&low, &high] {
                    let even = (candidate.as_bytes()[n - 1] - b'0') % 2 == 0;
                    if even && reads_back(candidate, exponent) {
                        return (candidate.trim_end_matches('0').to_string().max("0".to_string()), exponent);
                    }
                }
                (digits, exponent)
            }

            /// Java's layout of those digits: plain between 10^-3 and 10^7, else d.dddE±n; one digit at least after the point.
            #[allow(dead_code)]
            fn jlayout(negative: bool, digits: &str, exponent: i32) -> String {
                let mut out = String::new();
                if negative {
                    out.push('-');
                }
                if (-3..7).contains(&exponent) {
                    if exponent < 0 {
                        out.push_str("0.");
                        for _ in 0..(-exponent - 1) {
                            out.push('0');
                        }
                        out.push_str(digits);
                    } else {
                        let whole = (exponent + 1) as usize;
                        if digits.len() <= whole {
                            out.push_str(digits);
                            for _ in digits.len()..whole {
                                out.push('0');
                            }
                            out.push_str(".0");
                        } else {
                            out.push_str(&digits[..whole]);
                            out.push('.');
                            out.push_str(&digits[whole..]);
                        }
                    }
                } else {
                    out.push_str(&digits[..1]);
                    out.push('.');
                    out.push_str(if digits.len() > 1 { &digits[1..] } else { "0" });
                    out.push('E');
                    out.push_str(&exponent.to_string());
                }
                out
            }

            #[allow(dead_code)]
            fn jdouble_text(d: f64) -> String {
                if d.is_nan() {
                    return "NaN".to_string();
                }
                if d.is_infinite() {
                    return if d > 0.0 { "Infinity" } else { "-Infinity" }.to_string();
                }
                if d == 0.0 {
                    return if d.is_sign_negative() { "-0.0" } else { "0.0" }.to_string();
                }
                let (mut digits, mut exponent) = jdigits(format!("{:e}", d.abs()));
                // One digit is written as the closest of two (the JDK's rule: Double.MIN_VALUE is 4.9E-324).
                if digits.len() == 1 {
                    (digits, exponent) = jdigits(format!("{:.1e}", d.abs()));
                }
                let v = d.abs();
                (digits, exponent) = jeven(digits, exponent, format!("{:.800e}", v), &|ds: &str, e: i32| {
                    format!("{}.{}e{}", &ds[..1], if ds.len() > 1 { &ds[1..] } else { "0" }, e).parse::<f64>().map(|x| x == v).unwrap_or(false)
                });
                jlayout(d < 0.0, &digits, exponent)
            }

            #[allow(dead_code)]
            fn jfloat_text(f: f32) -> String {
                if f.is_nan() {
                    return "NaN".to_string();
                }
                if f.is_infinite() {
                    return if f > 0.0 { "Infinity" } else { "-Infinity" }.to_string();
                }
                if f == 0.0 {
                    return if f.is_sign_negative() { "-0.0" } else { "0.0" }.to_string();
                }
                let (mut digits, mut exponent) = jdigits(format!("{:e}", f.abs()));
                // One digit is written as the closest of two (the JDK's rule: Double.MIN_VALUE is 4.9E-324).
                if digits.len() == 1 {
                    (digits, exponent) = jdigits(format!("{:.1e}", f.abs()));
                }
                let v = f.abs();
                (digits, exponent) = jeven(digits, exponent, format!("{:.200e}", v), &|ds: &str, e: i32| {
                    format!("{}.{}e{}", &ds[..1], if ds.len() > 1 { &ds[1..] } else { "0" }, e).parse::<f32>().map(|x| x == v).unwrap_or(false)
                });
                jlayout(f < 0.0, &digits, exponent)
            }
            """;

    static List<String> thrownClasses() {
        return List.copyOf(THROWN.values());
    }
}
