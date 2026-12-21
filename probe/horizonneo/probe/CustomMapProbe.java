package horizonneo.probe;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidStackLinkedSet;

/**
 * fastutil's Object2ObjectOpenCustomHashMap with a strategy that writes down each call it is asked, in order: the map's
 * answers and what it asked, after puts and removals, growing and shrinking, the null key (a key the strategy finds equal
 * to null), removals while iterating (one wrapping past the table's end among them), its views and entries, copies. And
 * the game's strategies Mekanism keys its caches by (ItemStackLinkedSet.TYPE_AND_TAG, read by reflection: NeoForge's
 * access transformer makes it public; FluidStackLinkedSet.TYPE_AND_COMPONENTS): what they answer, in a server.
 */
final class CustomMapProbe {
    private CustomMapProbe() {}

    /**
     * Strings compared without case ("" and "-" taken for null, as null is), each call written down. A key's hash is
     * the digits after a '#' in it, else its first letter's in lower case: keys collide on purpose. Compared with case
     * when told to, so that the table can hold two keys the strategy then finds equal.
     */
    static final class Logged implements Hash.Strategy<String> {
        final StringBuilder log = new StringBuilder();
        boolean withCase;

        static boolean nullish(String s) {
            return s == null || s.isEmpty() || s.equals("-");
        }

        @Override
        public int hashCode(String s) {
            log.append('h').append(s).append(';');
            if (nullish(s)) return 0;
            int at = s.indexOf('#');
            if (at < 0) return Character.toLowerCase(s.charAt(0)) * 7;
            int h = 0;
            for (int i = at + 1; i < s.length() && Character.isDigit(s.charAt(i)); i++) h = h * 10 + s.charAt(i) - '0';
            return h;
        }

        @Override
        public boolean equals(String a, String b) {
            log.append('e').append(a).append(',').append(b).append(';');
            if (nullish(a) || nullish(b)) return nullish(a) && nullish(b);
            return withCase ? a.equals(b) : a.equalsIgnoreCase(b);
        }

        /** What was asked since the last time, whole. */
        String take() {
            String s = log.toString();
            log.setLength(0);
            return s;
        }

        /** What was asked since the last time, as its length and String's hash (long logs). */
        String digest() {
            String s = take();
            return s.length() + ":" + s.hashCode();
        }
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    static void run() {
        int[] counts = {0, 1, 5, 13, 25, 40, 100};
        for (int n : counts) {
            p("custom map puts " + n, () -> {
                Logged s = new Logged();
                Object2ObjectOpenCustomHashMap<String, String> m = new Object2ObjectOpenCustomHashMap<>(s);
                for (int i = 0; i < n; i++) m.put((i % 3 == 0 ? "K" : "k") + "#" + (i * 37 % 23) + "x" + i, "v" + i);
                String puts = s.digest();
                for (int i = 0; i < n; i += 4) m.remove("k#" + (i * 37 % 23) + "X" + i);
                String removes = s.digest();
                StringBuilder b = new StringBuilder().append(m).append(' ').append(m.size()).append(' ').append(m.keySet()).append(' ').append(m.values());
                b.append(' ').append(s.digest()).append(' ').append(m.hashCode()).append(' ').append(s.digest());
                b.append(' ').append(m.get("K#0X0")).append(' ').append(m.get("k#14x1")).append(' ').append(m.containsKey("k#5x2")).append(' ').append(m.containsValue("v3"));
                return b.append(' ').append(s.digest()).append(' ').append(puts).append(' ').append(removes);
            });
        }
        p("custom map null key", () -> {
            Logged s = new Logged();
            Object2ObjectOpenCustomHashMap<String, String> m = new Object2ObjectOpenCustomHashMap<>(s);
            m.defaultReturnValue("none");
            StringBuilder b = new StringBuilder();
            b.append(m.put("", "e")).append(' ').append(s.take()).append(' ').append(m.put(null, "n")).append(' ').append(s.take()).append(' ').append(m.put("a", "1")).append(' ').append(s.take());
            b.append(' ').append(m.get("-")).append(' ').append(s.take()).append(' ').append(m.containsKey(null)).append(' ').append(m.keySet()).append(' ').append(s.take());
            b.append(' ').append(m.getOrDefault(null, "d")).append(' ').append(m.getOrDefault("z", "d")).append(' ').append(s.take());
            b.append(' ').append(m.remove("-", "x")).append(' ').append(m.remove(null, "n")).append(' ').append(m.size()).append(' ').append(s.take());
            b.append(' ').append(m.put("-", "m")).append(' ').append(m.keySet()).append(' ').append(m.remove("")).append(' ').append(m.remove("")).append(' ').append(s.take());
            b.append(' ').append(m.put(null, "q")).append(' ').append(m.computeIfPresent("", (k, v) -> null)).append(' ').append(m.containsKey("-")).append(' ').append(s.take());
            b.append(' ').append(m.compute("", (k, v) -> k + "c" + v)).append(' ').append(m.compute(null, (k, v) -> null)).append(' ').append(m.merge("-", "g", String::concat)).append(' ').append(s.take());
            b.append(' ').append(m.merge(null, "h", (x, y) -> null)).append(' ').append(m).append(' ').append(m.hashCode()).append(' ').append(s.take());
            return b;
        });
        p("custom map same keys", () -> {
            Logged s = new Logged();
            Object2ObjectOpenCustomHashMap<String, String> m = new Object2ObjectOpenCustomHashMap<>(4, s);
            StringBuilder b = new StringBuilder();
            b.append(m.put("Ab", "1")).append(' ').append(m.put("aB", "2")).append(' ').append(m).append(' ').append(s.take());
            b.append(' ').append(m.get("AB")).append(' ').append(m.putIfAbsent("ab", "3")).append(' ').append(m.putIfAbsent("ac", "4")).append(' ').append(s.take());
            b.append(' ').append(m.remove("AC", "x")).append(' ').append(m.remove("AC", "4")).append(' ').append(m.replace("AB", "2", "5")).append(' ').append(m.replace("AB", "2", "6")).append(' ').append(s.take());
            b.append(' ').append(m.replace("zz", "7")).append(' ').append(m.replace("aB", "8")).append(' ').append(m.computeIfAbsent("Zz", k -> k + "!")).append(' ').append(m.computeIfAbsent("zZ", k -> k + "?")).append(' ').append(s.take());
            b.append(' ').append(m.computeIfPresent("ZZ", (k, v) -> k + v)).append(' ').append(m.computeIfPresent("ab", (k, v) -> null)).append(' ').append(m.computeIfPresent("q", (k, v) -> "r")).append(' ').append(s.take());
            b.append(' ').append(m.compute("Q", (k, v) -> k + v)).append(' ').append(m.compute("q", (k, v) -> v + k)).append(' ').append(m.merge("q", "+", String::concat)).append(' ').append(m.merge("Y", "y", String::concat)).append(' ').append(s.take());
            b.append(' ').append(m.merge("y", "-", (x, y) -> null)).append(' ').append(m).append(' ').append(m.size()).append(' ').append(s.take());
            return b;
        });
        p("custom map matches going on", () -> {
            Logged s = new Logged();
            s.withCase = true;
            Object2ObjectOpenCustomHashMap<String, String> m = new Object2ObjectOpenCustomHashMap<>(s);
            for (String k : new String[] {"x#4", "X#4", "x#5", "X#5", "y#4"}) m.put(k, k.toUpperCase());
            s.take();
            s.withCase = false;
            StringBuilder b = new StringBuilder();
            b.append(m.remove("x#4", "X#4")).append(' ').append(m).append(' ').append(s.take());
            b.append(' ').append(m.remove("x#4", "x")).append(' ').append(s.take());
            Object2ObjectMap.FastEntrySet<String, String> es = m.object2ObjectEntrySet();
            b.append(' ').append(es.contains(java.util.Map.entry("x#5", "X#5"))).append(' ').append(es.contains(java.util.Map.entry("X#5", "x"))).append(' ').append(s.take());
            b.append(' ').append(es.remove(java.util.Map.entry("X#5", "X#5"))).append(' ').append(es.remove(java.util.Map.entry("y#4", "Y#4"))).append(' ').append(m).append(' ').append(s.take());
            b.append(' ').append(es.remove(java.util.Map.entry("x#5", "nope"))).append(' ').append(es.remove("x#5")).append(' ').append(m.get("X#5")).append(' ').append(s.take());
            return b;
        });
        p("custom map iterating", () -> {
            Logged s = new Logged();
            Object2ObjectOpenCustomHashMap<String, Integer> m = new Object2ObjectOpenCustomHashMap<>(s);
            for (int i = 0; i < 30; i++) m.put((i % 5 == 0 ? "c#3" : "c#" + i * 17) + "_" + i, i);
            m.put(null, -1);
            s.take();
            StringBuilder b = new StringBuilder();
            for (var e : m.object2ObjectEntrySet()) b.append(e).append(' ');
            b.append(s.take());
            int k = 0;
            for (ObjectIterator<Object2ObjectMap.Entry<String, Integer>> it = m.object2ObjectEntrySet().iterator(); it.hasNext();) {
                var e = it.next();
                if (k++ % 3 == 0) it.remove();
                else e.setValue(e.getValue() * 10);
            }
            b.append("| ").append(m).append(' ').append(m.size()).append(' ').append(s.take());
            k = 0;
            for (ObjectIterator<Object2ObjectMap.Entry<String, Integer>> it = m.object2ObjectEntrySet().fastIterator(); it.hasNext();) {
                var e = it.next();
                if (k++ % 2 == 0) it.remove();
            }
            b.append("| ").append(m).append(' ').append(s.take());
            k = 0;
            for (var it = m.keySet().iterator(); it.hasNext();) {
                String x = it.next();
                if (k++ % 2 == 1) it.remove();
                b.append(x).append(',');
            }
            b.append(' ').append(m).append(' ').append(s.take());
            for (var it = m.values().iterator(); it.hasNext();) if (it.next() % 20 == 0) it.remove();
            b.append(' ').append(m).append(' ').append(s.take());
            b.append(' ').append(m.keySet().contains("C#3_5")).append(' ').append(m.keySet().remove("c#3_5")).append(' ').append(m.keySet().remove("c#3_5")).append(' ').append(m.values().contains(110)).append(' ').append(s.take());
            m.object2ObjectEntrySet().fastForEach(e -> b.append(e.getKey()).append('='));
            m.forEach((x, y) -> b.append(y).append(';'));
            m.keySet().forEach(x -> b.append(x).append(':'));
            m.values().forEach(x -> b.append(x).append('.'));
            return b.append(' ').append(s.take());
        });
        p("custom map wrapping", () -> {
            Logged s = new Logged();
            int h = 0;
            while ((HashCommon.mix(h) & 31) != 29) h++;
            int start = h;
            Object2ObjectOpenCustomHashMap<String, Integer> m = new Object2ObjectOpenCustomHashMap<>(16, s);
            for (int i = 0; i < 9; i++) m.put("w" + i + "#" + start, i);
            for (int i = 0; i < 4; i++) m.put("v" + i, 100 + i);
            s.take();
            StringBuilder b = new StringBuilder().append(start).append(' ').append(m).append(' ');
            int k = 0;
            for (var it = m.keySet().iterator(); it.hasNext();) {
                String x = it.next();
                b.append(x).append(',');
                if (k++ % 2 == 0) it.remove();
            }
            b.append(' ').append(m).append(' ').append(m.size()).append(' ').append(s.take());
            Object2ObjectOpenCustomHashMap<String, Integer> n = new Object2ObjectOpenCustomHashMap<>(16, s);
            for (int i = 0; i < 12; i++) n.put("u" + i + "#" + start, i);
            s.take();
            for (ObjectIterator<Object2ObjectMap.Entry<String, Integer>> it = n.object2ObjectEntrySet().iterator(); it.hasNext();) {
                var e = it.next();
                b.append(e.getKey()).append(',');
                if (e.getValue() < 6) it.remove();
            }
            b.append(' ').append(n).append(' ').append(s.take()).append(' ').append(t(() -> {
                var it = n.keySet().iterator();
                it.remove();
                return "removed";
            }));
            return b;
        });
        p("custom map entries", () -> {
            Logged s = new Logged();
            Object2ObjectOpenCustomHashMap<String, String> m = new Object2ObjectOpenCustomHashMap<>(s);
            m.put("Ka", "1");
            m.put("", "2");
            m.put("kb", null);
            s.take();
            StringBuilder b = new StringBuilder();
            for (var e : m.object2ObjectEntrySet()) {
                b.append(e.getKey()).append(' ').append(e.hashCode()).append(' ').append(e.equals(java.util.Map.entry(e.getKey() == null ? "-" : e.getKey().toUpperCase(), e.getValue() == null ? "0" : e.getValue())));
                b.append(' ').append(e.equals(new java.util.AbstractMap.SimpleEntry<>(e.getKey() == null ? null : e.getKey().toLowerCase(), e.getValue()))).append(' ').append(e.equals("x")).append(' ').append(s.take()).append(' ');
            }
            var es = m.object2ObjectEntrySet();
            b.append(es.contains(new java.util.AbstractMap.SimpleEntry<>("-", "2"))).append(' ').append(es.contains(new java.util.AbstractMap.SimpleEntry<>(null, "3"))).append(' ').append(es.contains(new java.util.AbstractMap.SimpleEntry<>("KB", null))).append(' ').append(s.take());
            b.append(' ').append(es.remove(new java.util.AbstractMap.SimpleEntry<>(null, "2"))).append(' ').append(es.remove(new java.util.AbstractMap.SimpleEntry<>("ka", "1"))).append(' ').append(es.size()).append(' ').append(m).append(' ').append(s.take());
            b.append(' ').append(m.equals(new java.util.HashMap<>(m))).append(' ').append(s.take()).append(' ').append(new java.util.HashMap<>(m).equals(m)).append(' ').append(s.take());
            java.util.Map<String, String> other = new java.util.HashMap<>();
            other.put("KB", null);
            b.append(' ').append(m.equals(other)).append(' ').append(other.equals(m)).append(' ').append(s.take()).append(' ').append(m.hashCode()).append(' ').append(s.take());
            es.clear();
            return b.append(' ').append(m).append(' ').append(m.isEmpty()).append(' ').append(s.take());
        });
        p("custom map shrinking", () -> {
            Logged s = new Logged();
            Object2ObjectOpenCustomHashMap<String, Integer> m = new Object2ObjectOpenCustomHashMap<>(s);
            for (int i = 0; i < 100; i++) m.put("s#" + i * 7 + "_" + i, i);
            String grown = s.digest();
            for (int i = 0; i < 96; i++) m.remove("S#" + i * 7 + "_" + i);
            StringBuilder b = new StringBuilder().append(grown).append(' ').append(s.digest()).append(' ').append(m).append(' ');
            Object2ObjectOpenCustomHashMap<String, Integer> big = new Object2ObjectOpenCustomHashMap<>(100, s);
            for (int i = 0; i < 100; i++) big.put("s#" + i * 7 + "_" + i, i);
            for (int i = 0; i < 96; i++) big.remove("S#" + i * 7 + "_" + i, i);
            b.append(s.digest()).append(' ').append(big).append(' ').append(big.trim()).append(' ').append(big).append(' ').append(s.take());
            big.ensureCapacity(50);
            b.append(' ').append(big).append(' ').append(s.digest()).append(' ').append(big.trim(1)).append(' ').append(big).append(' ').append(s.digest());
            big.clear();
            return b.append(' ').append(big).append(' ').append(big.size());
        });
        p("custom map made", () -> {
            Logged s = new Logged();
            StringBuilder b = new StringBuilder();
            java.util.Map<String, Integer> src = new java.util.TreeMap<>(java.util.Map.of("x", 1, "Y", 2, "z", 3, "", 4));
            Object2ObjectOpenCustomHashMap<String, Integer> m = new Object2ObjectOpenCustomHashMap<>(src, s);
            b.append(m).append(' ').append(s.take()).append(' ').append(m.strategy() == s);
            Object2ObjectOpenCustomHashMap<String, Integer> half = new Object2ObjectOpenCustomHashMap<>(src, .5f, s);
            b.append(' ').append(half).append(' ').append(s.take());
            Object2ObjectOpenCustomHashMap<String, Integer> c = m.clone();
            c.put("w", 0);
            c.put("X", 9);
            b.append(' ').append(m).append(' ').append(c).append(' ').append(c.strategy() == s).append(' ').append(s.take());
            Object2ObjectOpenCustomHashMap<String, Integer> o = new Object2ObjectOpenCustomHashMap<>(c, s);
            b.append(' ').append(o).append(' ').append(s.take());
            Object2ObjectOpenCustomHashMap<String, Integer> f = new Object2ObjectOpenCustomHashMap<>(c, .25f, s);
            f.putAll(src);
            b.append(' ').append(f).append(' ').append(s.take());
            Object2ObjectOpenCustomHashMap<String, Integer> a = new Object2ObjectOpenCustomHashMap<>(new String[] {"p", "P", "q"}, new Integer[] {7, 8, 9}, s);
            b.append(' ').append(a).append(' ').append(s.take()).append(' ').append(new Object2ObjectOpenCustomHashMap<>(new String[] {"r"}, new Integer[] {1}, .9f, s)).append(' ').append(s.take());
            b.append(' ').append(t(() -> new Object2ObjectOpenCustomHashMap<String, Integer>(new String[] {"r"}, new Integer[] {1, 2}, s)));
            b.append(' ').append(t(() -> new Object2ObjectOpenCustomHashMap<String, Integer>(0, 0f, s))).append(' ').append(t(() -> new Object2ObjectOpenCustomHashMap<String, Integer>(0, 1f, s)));
            b.append(' ').append(t(() -> new Object2ObjectOpenCustomHashMap<String, Integer>(-1, .5f, s))).append(' ').append(t(() -> new Object2ObjectOpenCustomHashMap<String, Integer>(-1, s)));
            Object2ObjectOpenCustomHashMap<String, Integer> big = new Object2ObjectOpenCustomHashMap<>(s);
            for (int i = 0; i < 20; i++) big.put("b#" + i, i);
            s.take();
            Object2ObjectOpenCustomHashMap<String, Integer> fast = new Object2ObjectOpenCustomHashMap<>(0, .5f, s);
            fast.putAll(big);
            b.append(' ').append(fast).append(' ').append(s.digest());
            Object2ObjectOpenCustomHashMap<String, Integer> slow = new Object2ObjectOpenCustomHashMap<>(3, .9f, s);
            slow.putAll(big);
            b.append(' ').append(slow).append(' ').append(s.digest());
            Object2ObjectOpenCustomHashMap<String, Integer> without = new Object2ObjectOpenCustomHashMap<>(null);
            b.append(' ').append(t(() -> without.put("x", 1))).append(' ').append(t(() -> without.get("x"))).append(' ').append(without.isEmpty()).append(' ').append(without.strategy());
            return b;
        });
    }

    /** 31 to the power of one more than the low byte of the type's identity hash: a change's weight in a components' hash. */
    static int weight(Object type) {
        int w = 31;
        for (int i = System.identityHashCode(type) & 0xFF; i > 0; i--) w *= 31;
        return w;
    }

    /** A prototype's hash with each change of the patch weighed in. */
    static int patched(int prototype, net.minecraft.core.component.DataComponentPatch patch) {
        int h = prototype;
        for (var e : patch.entrySet()) h += e.getValue().hashCode() * weight(e.getKey());
        return h;
    }

    /**
     * Which of the laws a stack's hash keeps (identity hashes differ from run to run, so the laws are compared, not the
     * numbers): a, hashItemAndComponents of its item's and components' hashes; b, its components' hash as its
     * prototype's with each change weighed in; c, its prototype's as each component's type's identity hash xor its
     * value's, summed; e, an empty stack's components the empty map.
     */
    static String itemLaws(ItemStack s) {
        net.minecraft.core.component.DataComponentMap proto = s.getItem().components();
        int sum = 0;
        for (var tc : proto) sum += System.identityHashCode(tc.type()) ^ tc.value().hashCode();
        return (ItemStack.hashItemAndComponents(s) == 31 * (31 + s.getItem().hashCode()) + s.getComponents().hashCode() ? "a" : "-")
                + (s.getComponents().hashCode() == patched(proto.hashCode(), s.getComponentsPatch()) ? "b" : "-")
                + (proto.hashCode() == sum ? "c" : "-") + (s.getComponents() == net.minecraft.core.component.DataComponentMap.EMPTY ? "e" : "-");
    }

    /**
     * As itemLaws for a fluid's stack: a, by its components' hash; p, by its patch's; b, its components' hash as the
     * empty map's with each change weighed in; e, its components the empty map.
     */
    static String fluidLaws(FluidStack s) {
        int f = 31 * (31 + s.getFluid().hashCode());
        return (FluidStack.hashFluidAndComponents(s) == f + s.getComponents().hashCode() ? "a" : "-")
                + (FluidStack.hashFluidAndComponents(s) == f + s.getComponentsPatch().hashCode() ? "p" : "-")
                + (s.getComponents().hashCode() == patched(net.minecraft.core.component.DataComponentMap.EMPTY.hashCode(), s.getComponentsPatch()) ? "b" : "-")
                + (s.getComponents() == net.minecraft.core.component.DataComponentMap.EMPTY ? "e" : "-");
    }

    /** The game's strategies, in a server: what each answers for stacks made alike in both. */
    @SuppressWarnings("unchecked")
    static void strategies() {
        Hash.Strategy<ItemStack> item;
        try {
            java.lang.reflect.Field f = net.minecraft.world.item.ItemStackLinkedSet.class.getDeclaredField("TYPE_AND_TAG");
            f.setAccessible(true);
            item = (Hash.Strategy<ItemStack>) f.get(null);
        } catch (ReflectiveOperationException e) {
            p("item strategy", () -> e.getClass().getName());
            return;
        }
        Hash.Strategy<ItemStack> items = item;
        p("item strategy", () -> items.getClass().getName());
        ItemStack repaired = new ItemStack(Items.DIAMOND);
        repaired.set(DataComponents.REPAIR_COST, 3);
        ItemStack repairedFive = new ItemStack(Items.DIAMOND, 5);
        repairedFive.set(DataComponents.REPAIR_COST, 3);
        ItemStack twice = new ItemStack(Items.DIAMOND);
        twice.set(DataComponents.REPAIR_COST, 3);
        twice.set(DataComponents.MAX_DAMAGE, 9);
        ItemStack undone = new ItemStack(Items.DIAMOND);
        undone.set(DataComponents.REPAIR_COST, 3);
        undone.remove(DataComponents.REPAIR_COST);
        ItemStack[] stacks = {ItemStack.EMPTY, new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND, 2), new ItemStack(Items.STONE), new ItemStack(Items.AIR, 4),
            new ItemStack(Items.DIAMOND, 0), repaired, repairedFive, twice, undone, new ItemStack(Items.STONE, 64)};
        for (int i = 0; i < stacks.length; i++) {
            ItemStack a = stacks[i];
            StringBuilder row = new StringBuilder();
            for (ItemStack b : stacks) row.append(items.equals(a, b) ? '=' : '.').append(items.hashCode(a) == items.hashCode(b) ? 'h' : '_');
            p("item strategy " + i, () -> row + " " + (items.hashCode(a) == ItemStack.hashItemAndComponents(a)) + " " + t(() -> items.equals(a, null)) + " " + t(() -> items.equals(null, a)));
        }
        ItemStack many = new ItemStack(Items.DIAMOND, 3);
        many.set(DataComponents.DAMAGE, 1);
        many.set(ComponentProbe.LEVEL.get(), 7);
        many.set(DataComponents.FIRE_RESISTANT, net.minecraft.util.Unit.INSTANCE);
        many.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("n"));
        many.remove(DataComponents.RARITY);
        ItemStack back = new ItemStack(Items.STONE);
        back.set(DataComponents.REPAIR_COST, 3);
        back.set(DataComponents.REPAIR_COST, 0);
        back.set(ComponentProbe.UNSAVED.get(), 0);
        ItemStack facing = new ItemStack(Items.STONE, 2);
        facing.set(ComponentProbe.FACING.get(), net.minecraft.core.Direction.NORTH);
        facing.set(DataComponents.MAX_STACK_SIZE, 16);
        p("item hash laws", () -> {
            StringBuilder b = new StringBuilder();
            for (ItemStack s : stacks) b.append(itemLaws(s)).append(' ');
            for (ItemStack s : new ItemStack[] {many, back, facing}) b.append(itemLaws(s)).append(' ');
            return b.append(ItemStack.hashItemAndComponents(back) == ItemStack.hashItemAndComponents(new ItemStack(Items.STONE)));
        });
        p("item strategy null", () -> t(() -> items.equals(null, null)) + " " + t(() -> items.hashCode(null)) + " " + t(() -> ItemStack.hashItemAndComponents(null)));
        p("item strategy map", () -> {
            Object2ObjectOpenCustomHashMap<ItemStack, Integer> m = new Object2ObjectOpenCustomHashMap<>(items);
            for (int i = 0; i < stacks.length; i++) m.putIfAbsent(stacks[i], i);
            StringBuilder b = new StringBuilder().append(m.size());
            for (ItemStack s : stacks) b.append(' ').append(m.get(s));
            b.append(' ').append(m.get(new ItemStack(Items.DIAMOND, 7))).append(' ').append(m.containsKey(new ItemStack(Items.STONE, 5)));
            return b;
        });
        Hash.Strategy<? super FluidStack> fluid = FluidStackLinkedSet.TYPE_AND_COMPONENTS;
        p("fluid strategy", () -> fluid.getClass().getName());
        FluidStack named = new FluidStack(Fluids.WATER, 1000);
        named.set(DataComponents.REPAIR_COST, 3);
        FluidStack namedLess = new FluidStack(Fluids.WATER, 10);
        namedLess.set(DataComponents.REPAIR_COST, 3);
        FluidStack other = new FluidStack(Fluids.WATER, 1000);
        other.set(DataComponents.REPAIR_COST, 4);
        FluidStack[] fluids = {FluidStack.EMPTY, new FluidStack(Fluids.WATER, 1000), new FluidStack(Fluids.WATER, 500), new FluidStack(Fluids.LAVA, 1000), new FluidStack(Fluids.EMPTY, 10),
            new FluidStack(Fluids.WATER, 0), named, namedLess, other};
        for (int i = 0; i < fluids.length; i++) {
            FluidStack a = fluids[i];
            StringBuilder row = new StringBuilder();
            for (FluidStack b : fluids) row.append(fluid.equals(a, b) ? '=' : '.').append(fluid.hashCode(a) == fluid.hashCode(b) ? 'h' : '_');
            p("fluid strategy " + i, () -> row + " " + (fluid.hashCode(a) == FluidStack.hashFluidAndComponents(a)) + " " + t(() -> fluid.equals(a, null)) + " " + t(() -> fluid.equals(null, a)));
        }
        p("fluid hash laws", () -> {
            StringBuilder b = new StringBuilder();
            for (FluidStack s : fluids) b.append(fluidLaws(s)).append(' ');
            return b;
        });
        p("fluid strategy null", () -> t(() -> fluid.equals(null, null)) + " " + t(() -> fluid.hashCode(null)) + " " + t(() -> FluidStack.hashFluidAndComponents(null)));
        p("fluid strategy map", () -> {
            Object2ObjectOpenCustomHashMap<FluidStack, Integer> m = new Object2ObjectOpenCustomHashMap<>(fluid);
            for (int i = 0; i < fluids.length; i++) m.merge(fluids[i], fluids[i].getAmount(), Integer::sum);
            StringBuilder b = new StringBuilder().append(m.size());
            for (FluidStack s : fluids) b.append(' ').append(m.get(s));
            return b.append(' ').append(m.get(new FluidStack(Fluids.LAVA, 1))).append(' ').append(m.keySet().size());
        });
    }
}
