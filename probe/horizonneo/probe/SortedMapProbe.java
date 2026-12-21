package horizonneo.probe;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectRBTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import java.util.function.Supplier;

/**
 * fastutil's Int2ObjectRBTreeMap: its order, what each method gives back, its entries (nodes set in place, kept while
 * others go), its entry set and its iterators from a key both ways, removing through them; what Mekanism's multiblocks
 * do with one (Structure, StructureHelper).
 */
final class SortedMapProbe {
    private SortedMapProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    /** A map from a run of keys, each mapped to its text. */
    static Int2ObjectRBTreeMap<String> of(int... keys) {
        Int2ObjectRBTreeMap<String> m = new Int2ObjectRBTreeMap<>();
        for (int k : keys) m.put(k, "v" + k);
        return m;
    }

    /** What an iterator gives going on, then going back, with its indices, until each way ends. */
    static String walk(ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> i, boolean forward) {
        StringBuilder b = new StringBuilder();
        b.append(i.hasPrevious()).append(i.hasNext()).append(' ');
        if (i instanceof java.util.ListIterator<?> l) b.append(l.previousIndex()).append('/').append(l.nextIndex()).append(' ');
        for (int n = 0; n < 12 && (forward ? i.hasNext() : i.hasPrevious()); n++) {
            b.append(forward ? i.next() : i.previous()).append(' ');
        }
        if (i instanceof java.util.ListIterator<?> l) b.append(l.previousIndex()).append('/').append(l.nextIndex()).append(' ');
        b.append(t(() -> forward ? i.next() : i.previous()));
        return b.toString();
    }

    static String keys(Int2ObjectRBTreeMap<String> m) {
        StringBuilder b = new StringBuilder().append(m.size()).append(':');
        for (Int2ObjectMap.Entry<String> e : m.int2ObjectEntrySet()) b.append(e.getIntKey()).append(',');
        ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> back = m.int2ObjectEntrySet().iterator(m.int2ObjectEntrySet().isEmpty() ? new Int2ObjectRBTreeMap.BasicEntry<>(0, "") : m.int2ObjectEntrySet().last());
        b.append(" back");
        if (back.hasNext()) b.append(" past ").append(back.next().getIntKey()).append(back.previous().getIntKey());
        while (back.hasPrevious()) b.append(' ').append(back.previous().getIntKey());
        return b.toString();
    }

    static void run() {
        p("tree map put", () -> {
            Int2ObjectRBTreeMap<String> m = new Int2ObjectRBTreeMap<>();
            StringBuilder b = new StringBuilder().append(m).append(m.isEmpty()).append(m.size()).append(' ');
            int[] keys = {5, -3, 12, 0, 5, Integer.MAX_VALUE, Integer.MIN_VALUE, 7, -3, 100, -100, 6};
            for (int k : keys) b.append(m.put(k, "v" + k + "." + m.size())).append(' ');
            b.append(m).append(' ').append(m.size()).append(m.isEmpty());
            return b;
        });
        p("tree map get", () -> {
            Int2ObjectRBTreeMap<String> m = of(4, 2, 9, -1);
            StringBuilder b = new StringBuilder();
            for (int k = -2; k <= 10; k++) b.append(m.get(k)).append(m.containsKey(k) ? '+' : '-').append(' ');
            b.append(m.get(Integer.valueOf(9))).append(m.get((Object) null)).append(t(() -> m.get((Object) "9"))).append(' ');
            b.append(m.containsValue("v9")).append(m.containsValue("v3")).append(m.containsValue(null)).append(' ');
            m.put(3, null);
            b.append(m.containsValue(null)).append(m.get(3)).append(m.containsKey(3)).append(' ');
            b.append(m.getOrDefault(3, "d")).append(m.getOrDefault(30, "d"));
            return b;
        });
        p("tree map remove", () -> {
            Int2ObjectRBTreeMap<String> m = of(8, 3, 10, 1, 6, 14, 4, 7, 13);
            StringBuilder b = new StringBuilder();
            for (int k : new int[] {6, 6, 8, 2, 1, 14, 3, 10, 7, 4, 13, 0}) b.append(m.remove(k)).append(' ').append(keys(m)).append(" | ");
            return b;
        });
        p("tree map first last", () -> {
            Int2ObjectRBTreeMap<String> m = new Int2ObjectRBTreeMap<>();
            StringBuilder b = new StringBuilder();
            b.append(t(() -> m.firstIntKey())).append(' ').append(t(() -> m.lastIntKey())).append(' ');
            b.append(t(() -> m.firstKey())).append(' ').append(m.int2ObjectEntrySet().first()).append(m.int2ObjectEntrySet().last()).append(' ');
            m.put(3, "c");
            m.put(-8, "a");
            m.put(20, "z");
            b.append(m.firstIntKey()).append(m.lastIntKey()).append(m.firstKey()).append(m.lastKey()).append(' ');
            b.append(m.int2ObjectEntrySet().first()).append(' ').append(m.int2ObjectEntrySet().last()).append(' ');
            b.append(m.comparator()).append(' ').append(m.int2ObjectEntrySet().comparator() != null);
            b.append(m.int2ObjectEntrySet().comparator().compare(m.int2ObjectEntrySet().first(), m.int2ObjectEntrySet().last()));
            return b;
        });
        p("tree map entries", () -> {
            Int2ObjectRBTreeMap<String> m = of(2, 9, 5);
            ObjectSortedSet<Int2ObjectMap.Entry<String>> s = m.int2ObjectEntrySet();
            StringBuilder b = new StringBuilder().append(s).append(' ').append(s.size()).append(' ');
            Int2ObjectMap.Entry<String> five = s.iterator(new Int2ObjectRBTreeMap.BasicEntry<>(4, "")).next();
            b.append(five).append(' ').append(five.hashCode()).append(' ').append(five.getKey()).append(five.getIntKey()).append(' ');
            b.append(five.setValue("w5")).append(m.get(5)).append(' ').append(five).append(' ');
            b.append(five.equals(new Int2ObjectRBTreeMap.BasicEntry<>(5, "w5"))).append(five.equals(new Int2ObjectRBTreeMap.BasicEntry<>(5, "v5")));
            b.append(five.equals(java.util.Map.entry(5, "w5"))).append(five.equals("5")).append(t(() -> five.equals(java.util.Map.entry("5", "w5")))).append(' ');
            b.append(s.contains(new Int2ObjectRBTreeMap.BasicEntry<>(5, "w5"))).append(s.contains(new Int2ObjectRBTreeMap.BasicEntry<>(5, "v5")));
            b.append(s.contains(java.util.Map.entry(9, "v9"))).append(s.contains(java.util.Map.entry("9", "v9"))).append(s.contains(null)).append(s.contains("x"));
            b.append(s.contains(new java.util.AbstractMap.SimpleEntry<Integer, String>(null, "v9"))).append(' ');
            b.append(s.remove(java.util.Map.entry(9, "v8"))).append(s.remove(java.util.Map.entry(9, "v9"))).append(s.remove("9")).append(s.remove(java.util.Map.entry(30, "v30"))).append(' ');
            b.append(m).append(' ').append(s.size()).append(m.int2ObjectEntrySet() == s).append(m.entrySet() == (Object) s).append(' ');
            m.put(1, "v1");
            m.put(7, "v7");
            b.append(five).append(' ').append(m.get(5)).append(' ').append(s);
            m.clear();
            b.append(' ').append(m.int2ObjectEntrySet() == s).append(s.size()).append(s).append(m.int2ObjectEntrySet().size());
            return b;
        });
        p("tree map nodes kept", () -> {
            Int2ObjectRBTreeMap<String> m = of(50, 25, 75, 12, 37, 62, 87, 6, 18, 31, 43, 56, 68, 81, 93);
            java.util.List<Int2ObjectMap.Entry<String>> held = new java.util.ArrayList<>(m.int2ObjectEntrySet());
            StringBuilder b = new StringBuilder();
            for (int k : new int[] {50, 25, 75, 37}) m.remove(k);
            for (Int2ObjectMap.Entry<String> e : held) b.append(e).append(' ');
            b.append(m);
            // 50 went (the root, with two children); 31 stays: setting a value through each.
            Int2ObjectMap.Entry<String> gone = held.get(7), kept = held.get(4);
            b.append(' ').append(gone.setValue("x50")).append(m.get(50)).append(m.containsKey(50));
            b.append(' ').append(kept.setValue("x31")).append(m.get(31));
            b.append(' ').append(m.put(50, "n50")).append(' ').append(kept).append(' ').append(gone).append(' ').append(m.get(50));
            return b;
        });
        p("tree map iterator from", () -> {
            Int2ObjectRBTreeMap<String> m = of(10, 20, 30, 40);
            StringBuilder b = new StringBuilder();
            for (int from : new int[] {Integer.MIN_VALUE, 5, 10, 15, 20, 30, 35, 40, 45, Integer.MAX_VALUE}) {
                b.append(from).append(": ").append(walk(m.int2ObjectEntrySet().iterator(new Int2ObjectRBTreeMap.BasicEntry<>(from, "")), true)).append(" ; ");
                b.append(walk(m.int2ObjectEntrySet().iterator(new Int2ObjectRBTreeMap.BasicEntry<>(from, "")), false)).append(" | ");
            }
            Int2ObjectRBTreeMap<String> empty = new Int2ObjectRBTreeMap<>();
            b.append(walk(empty.int2ObjectEntrySet().iterator(new Int2ObjectRBTreeMap.BasicEntry<>(3, "")), true)).append(' ');
            b.append(walk(empty.int2ObjectEntrySet().iterator(), false)).append(' ');
            b.append(walk(m.int2ObjectEntrySet().iterator(), true)).append(' ').append(walk(m.int2ObjectEntrySet().iterator(), false));
            return b;
        });
        p("tree map iterator turns", () -> {
            Int2ObjectRBTreeMap<String> m = of(1, 2, 3, 4, 5);
            ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> i = m.int2ObjectEntrySet().iterator(new Int2ObjectRBTreeMap.BasicEntry<>(3, ""));
            java.util.ListIterator<?> l = (java.util.ListIterator<?>) i;
            StringBuilder b = new StringBuilder();
            for (char c : "nnpppnpnnnpppppn".toCharArray()) {
                b.append(c).append(t(() -> c == 'n' ? i.next() : i.previous())).append(l.previousIndex()).append('/').append(l.nextIndex()).append(' ');
            }
            ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> j = m.int2ObjectEntrySet().iterator();
            b.append(j.skip(2)).append(j.next()).append(j.back(10)).append(j.hasPrevious()).append(j.skip(10)).append(j.hasNext()).append(j.back(2)).append(j.next());
            return b;
        });
        p("tree map iterator remove", () -> {
            StringBuilder b = new StringBuilder();
            Int2ObjectRBTreeMap<String> m = of(1, 2, 3, 4, 5, 6, 7);
            ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> i = m.int2ObjectEntrySet().iterator();
            java.util.ListIterator<?> l = (java.util.ListIterator<?>) i;
            b.append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ');
            b.append(i.next()).append(i.next());
            i.remove();
            b.append(' ').append(l.previousIndex()).append('/').append(l.nextIndex()).append(' ').append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ');
            b.append(i.next()).append(i.previous()).append(i.previous());
            i.remove();
            b.append(' ').append(l.previousIndex()).append('/').append(l.nextIndex()).append(' ').append(i.hasPrevious()).append(i.next()).append(' ').append(keys(m)).append(' ');
            ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> k = m.int2ObjectEntrySet().iterator(new Int2ObjectRBTreeMap.BasicEntry<>(9, ""));
            while (k.hasPrevious()) {
                Int2ObjectMap.Entry<String> e = k.previous();
                if (e.getIntKey() % 2 == 1) k.remove();
            }
            b.append(keys(m)).append(' ');
            ObjectIterator<Int2ObjectMap.Entry<String>> f = Int2ObjectMaps.fastIterator(m);
            while (f.hasNext()) b.append(f.next()).append(',');
            Int2ObjectRBTreeMap<String> all = of(9, 8, 7);
            for (ObjectIterator<Int2ObjectMap.Entry<String>> a = all.int2ObjectEntrySet().iterator(); a.hasNext();) {
                a.next();
                a.remove();
            }
            b.append(' ').append(keys(all)).append(all.isEmpty()).append(all.int2ObjectEntrySet().first());
            return b;
        });
        p("tree map default value", () -> {
            Int2ObjectRBTreeMap<String> m = of(1, 2);
            m.defaultReturnValue("none");
            StringBuilder b = new StringBuilder().append(m.defaultReturnValue()).append(' ');
            b.append(m.get(5)).append(m.remove(5)).append(m.put(5, "v5")).append(m.put(5, "w5")).append(m.remove(5)).append(' ');
            b.append(m.get((Object) 5)).append(m.remove((Object) 1)).append(m.remove((Object) 1)).append(' ');
            b.append(m.computeIfAbsent(7, (java.util.function.IntFunction<String>) k -> "c" + k)).append(m.computeIfAbsent(7, (java.util.function.IntFunction<String>) k -> "d" + k)).append(m.putIfAbsent(8, "p8")).append(m.putIfAbsent(8, "q8"));
            b.append(' ').append(m);
            return b;
        });
        p("tree map equality", () -> {
            Int2ObjectRBTreeMap<String> m = of(3, 1, 2);
            java.util.Map<Integer, String> h = new java.util.HashMap<>();
            h.put(1, "v1");
            h.put(2, "v2");
            h.put(3, "v3");
            StringBuilder b = new StringBuilder().append(m.equals(h)).append(h.equals(m)).append(m.hashCode() == h.hashCode()).append(m.hashCode()).append(' ');
            h.put(3, "x");
            b.append(m.equals(h)).append(m.equals(of(1, 2, 3))).append(m.equals(of(1, 2))).append(' ');
            b.append(m.int2ObjectEntrySet().equals(of(1, 2, 3).int2ObjectEntrySet())).append(m.int2ObjectEntrySet().hashCode());
            return b;
        });
        p("tree map planes", () -> {
            // Mekanism's StructureHelper: the planes of an axis by their coordinate, the first and last, and each one
            // below the last walked back from it.
            java.util.Map<String, Int2ObjectSortedMap<String>> axes = new java.util.HashMap<>();
            StringBuilder b = new StringBuilder();
            int[][] planes = {{64, 0}, {70, 0}, {66, 0}, {65, 1}, {69, 1}, {67, 2}, {64, 2}, {68, 0}};
            for (int[] p : planes) {
                String axis = "xyz".substring(p[1], p[1] + 1);
                Int2ObjectSortedMap<String> map = axes.computeIfAbsent(axis, a -> new Int2ObjectRBTreeMap<>());
                String old = map.get(p[0]);
                map.put(p[0], old == null ? axis + p[0] : old + "+");
            }
            for (String axis : new String[] {"x", "y", "z"}) {
                Int2ObjectSortedMap<String> map = axes.get(axis);
                ObjectSortedSet<Int2ObjectMap.Entry<String>> s = map.int2ObjectEntrySet();
                Int2ObjectMap.Entry<String> first = s.first(), last = s.last();
                b.append(axis).append(' ').append(first).append(' ').append(last).append(' ');
                ObjectBidirectionalIterator<Int2ObjectMap.Entry<String>> i = s.iterator(last);
                while (i.hasPrevious()) b.append(i.previous().getIntKey()).append(',');
                b.append(map.isEmpty()).append(map.remove(first.getIntKey())).append(map.size()).append(" | ");
            }
            return b;
        });
        p("tree map shuffled", () -> {
            // A long run of puts and removals on a few keys, so that every shape of the tree is met: the order and
            // what each call gives back, hashed.
            Int2ObjectRBTreeMap<String> m = new Int2ObjectRBTreeMap<>();
            java.util.Random r = new java.util.Random(34);
            long h = 17;
            for (int n = 0; n < 4000; n++) {
                int k = r.nextInt(64) - 20;
                Object back = r.nextInt(3) == 0 ? m.remove(k) : m.put(k, "v" + n);
                h = h * 31 + String.valueOf(back).hashCode();
                if (n % 97 == 0) h = h * 31 + keys(m).hashCode();
            }
            return h + " " + keys(m);
        });
        it.unimi.dsi.fastutil.longs.Long2ObjectMap<String> e = it.unimi.dsi.fastutil.longs.Long2ObjectMaps.emptyMap();
        p("long map empty", () -> e + " " + e.size() + " " + e.isEmpty() + " " + (e == (Object) it.unimi.dsi.fastutil.longs.Long2ObjectMaps.emptyMap()) + " "
                + (e == (Object) it.unimi.dsi.fastutil.longs.Long2ObjectMaps.EMPTY_MAP) + " " + e.getClass().getName());
        p("long map empty get", () -> e.get(3L) + " " + e.get((Object) 3L) + " " + t(() -> e.get("x")) + " " + t(() -> e.get(null)) + " " + e.getOrDefault(3L, "d") + " " + e.getOrDefault((Object) 3L, "o") + " "
                + t(() -> e.getOrDefault("x", "o")) + " " + e.containsKey(3L) + " " + e.containsKey((Object) 3L) + " " + t(() -> e.containsKey("x")) + " " + t(() -> e.containsKey(null)) + " " + e.containsValue(null) + " "
                + e.containsValue("v") + " " + e.defaultReturnValue());
        p("long map empty change", () -> t(() -> {
            e.defaultReturnValue("x");
            return "set";
        }) + " " + t(() -> e.put(1L, "a")) + " " + t(() -> e.put((Long) 1L, "a")) + " " + t(() -> e.remove(1L)) + " " + t(() -> e.remove((Object) 1L)) + " " + t(() -> {
            e.putAll(java.util.Map.of(1L, "a"));
            return "all";
        }) + " " + t(() -> {
            e.putAll(java.util.Map.of());
            return "none";
        }) + " " + t(() -> {
            e.clear();
            return "cleared";
        }));
        p("long map empty views", () -> t(() -> e.long2ObjectEntrySet()) + " " + t(() -> e.long2ObjectEntrySet().size()) + " " + t(() -> e.values()) + " "
                + t(() -> e.long2ObjectEntrySet() == (Object) e.values()) + " " + t(() -> e.long2ObjectEntrySet() == (Object) it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET) + " "
                + t(() -> e.values() == (Object) it.unimi.dsi.fastutil.objects.ObjectSets.EMPTY_SET) + " " + t(() -> e.entrySet().isEmpty()));
        p("long map empty equality", () -> e.hashCode() + " " + e.equals(new java.util.HashMap<>()) + " " + e.equals(java.util.Map.of(1, 2)) + " " + e.equals(new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>())
                + " " + e.equals(java.util.List.of()) + " " + e.equals(null) + " " + new it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap<>().equals(e) + " " + new java.util.HashMap<>().equals(e) + " "
                + t(() -> ((it.unimi.dsi.fastutil.longs.Long2ObjectMaps.EmptyMap<?>) e).clone() == (Object) e));
        p("long map empty iterate", () -> {
            int[] ran = {0};
            String a = t(() -> {
                e.forEach((k, v) -> ran[0]++);
                return "each";
            });
            String b = t(() -> {
                e.long2ObjectEntrySet().forEach(x -> ran[0]++);
                return "entries";
            });
            String c = t(() -> {
                it.unimi.dsi.fastutil.objects.ObjectIterator<it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<String>> i = it.unimi.dsi.fastutil.longs.Long2ObjectMaps.fastIterator(e);
                return i.hasNext() + " " + t(() -> i.next());
            });
            return a + " " + b + " " + c + " " + ran[0];
        });
        p("long map empty compute", () -> t(() -> e.computeIfAbsent(4L, (java.util.function.LongFunction<String>) k -> null)) + " " + t(() -> e.computeIfAbsent(4L, (java.util.function.LongFunction<String>) k -> "c"))
                + " " + t(() -> e.putIfAbsent(4L, "p")) + " " + t(() -> e.merge(4L, "m", (x, y) -> y)) + " " + t(() -> e.replace(4L, "r")) + " " + t(() -> e.computeIfPresent(4L, (k, v) -> "q")));
    }
}
