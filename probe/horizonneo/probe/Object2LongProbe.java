package horizonneo.probe;

import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongSortedMap;
import it.unimi.dsi.fastutil.objects.Object2LongSortedMaps;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSets;
import java.util.AbstractMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * fastutil's maps to longs, as Object2IntProbe asks its maps to ints (Mekanism's QIO counts its items in an open one, a drive's contents
 * in a linked one, viewed unmodifiable): the linked map's order through puts, removals, growing and shrinking tables, its merges and
 * computes, the null key, its entries each way, removals through its iterators; its equality, hash and text; the empty maps and the
 * unmodifiable views, sorted or not. And the open map's, its keys and values gone through too, its copies, its loads.
 */
@SuppressWarnings({"deprecation", "unchecked", "rawtypes"})
final class Object2LongProbe {
    private Object2LongProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    /** What a map is: its text, size, hash, first and last keys, and its entries backwards. */
    static String shown(Object2LongSortedMap<?> m) {
        StringBuilder b = new StringBuilder().append(m).append(' ').append(m.size()).append(' ').append(m.hashCode()).append(' ').append(t(m::firstKey)).append(' ').append(t(m::lastKey)).append(" <");
        ObjectBidirectionalIterator<? extends Object2LongMap.Entry<?>> i = m.object2LongEntrySet().iterator();
        while (i.hasNext()) i.next();
        while (i.hasPrevious()) b.append(i.previous()).append(',');
        return b.append('>').toString();
    }

    static FastutilProbe.Keyed k(int hash, String name) {
        return new FastutilProbe.Keyed(hash, name);
    }

    static void run() {
        open();
        linked();
        entries();
        views();
    }

    /** What an open map is: its text, size, hash, its entries, keys and values in their order. */
    static String shown(Object2LongOpenHashMap<?> m) {
        StringBuilder b = new StringBuilder().append(m).append(' ').append(m.size()).append(' ').append(m.hashCode()).append(" <");
        for (Object2LongMap.Entry<?> e : m.object2LongEntrySet()) b.append(e.getKey()).append('=').append(e.getLongValue()).append(',');
        b.append("> ").append(m.keySet()).append(' ').append(m.values());
        return b.toString();
    }

    static void open() {
        p("o2l open empty", () -> {
            Object2LongOpenHashMap<String> m = new Object2LongOpenHashMap<>();
            return shown(m) + " " + m.isEmpty() + " " + m.getLong("a") + m.defaultReturnValue() + m.containsKey(null) + m.containsValue(0) + m.removeLong("a") + m.get("a") + m.getOrDefault("a", 7) + m.applyAsLong("b")
                    + " " + m.equals(new java.util.HashMap<String, Long>()) + " " + t(() -> m.object2LongEntrySet().iterator().next()) + " " + t(() -> m.values().iterator().nextLong()) + " " + t(() -> new Object2LongOpenHashMap<String>(-1)) + " " + t(() -> new Object2LongOpenHashMap<String>(4, 1f));
        });
        p("o2l open put", () -> {
            Object2LongOpenHashMap<String> m = new Object2LongOpenHashMap<>();
            StringBuilder b = new StringBuilder();
            String[] keys = {"q", "w", "e", "r", null, "w", "t", "q", "y", null};
            for (int i = 0; i < keys.length; i++) b.append(m.put(keys[i], (long) i * 10_000_000_019L + 1)).append(',');
            b.append(' ').append(shown(m)).append(' ').append(m.getLong("e")).append(m.getLong(null)).append(m.containsKey("t")).append(m.containsKey("z")).append(m.containsKey(null)).append(m.containsValue(61)).append(m.containsValue(20_000_000_039L));
            b.append(' ').append(m.removeLong(null)).append(m.removeLong(null)).append(m.removeLong("e")).append(m.removeLong("e")).append(' ').append(shown(m));
            m.defaultReturnValue(-5);
            b.append(' ').append(m.getLong("z")).append(m.removeLong("z")).append(m.put("u", 3)).append(m.getOrDefault("z", 8)).append(m.get("z")).append(m.get("u")).append(m.addTo("u", 4)).append(m.addTo("v", 4)).append(m.addTo(null, 1)).append(m.addTo(null, 1)).append(' ').append(shown(m));
            Map<String, Long> boxed = m;
            b.append(' ').append(boxed.put("k", 6L)).append(boxed.put("k", 7L)).append(boxed.get("k")).append(boxed.remove("k")).append(boxed.remove("k")).append(boxed.putIfAbsent("l", 2L)).append(boxed.merge("l", 3L, Long::sum)).append(boxed.containsValue(5L)).append(boxed.containsValue(null));
            b.append(boxed.compute("l", (s, v) -> v * 2)).append(boxed.computeIfAbsent("n", s -> 11L)).append(boxed.computeIfPresent("n", (s, v) -> null)).append(boxed.replace("l", 0L)).append(boxed.replace("l", 0L, 9L)).append(boxed.remove("l", 0L)).append(boxed.getOrDefault("o", 1L)).append(' ').append(shown(m));
            return b;
        });
        p("o2l open merge", () -> {
            Object2LongOpenHashMap<String> m = new Object2LongOpenHashMap<>();
            it.unimi.dsi.fastutil.longs.LongBinaryOperator sum = (a, c) -> a + c;
            java.util.function.LongBinaryOperator times = (a, c) -> a * c;
            StringBuilder b = new StringBuilder();
            b.append(m.mergeLong("a", 5, sum)).append(m.mergeLong("a", 7, sum)).append(m.mergeLong("b", 3, times)).append(m.mergeLong("b", 4, times)).append(m.mergeLong("b", 4, (x, y) -> x - y)).append(' ').append(shown(m));
            b.append(' ').append(m.merge("a", 1, (x, y) -> null)).append(m.merge("c", 2, (x, y) -> x + y)).append(m.merge("c", 2, (x, y) -> x * 10 + y)).append(m.putIfAbsent("d", 9)).append(m.putIfAbsent("d", 8)).append(m.replace("d", 1)).append(m.replace("z", 1));
            b.append(m.replace("d", 2, 3)).append(m.replace("d", 1, 3)).append(m.remove("d", 2)).append(m.remove("d", 3)).append(m.computeIfAbsent("f", (String s) -> s.length() + 40)).append(m.computeIfAbsent("f", (String s) -> 99L));
            b.append(m.computeLongIfAbsent("g", s -> 5L)).append(m.computeLongIfPresent("f", (s, v) -> v + 1)).append(m.computeLongIfPresent("h", (s, v) -> 1L)).append(m.computeLong("h", (s, v) -> v == null ? 70L : v + 1)).append(m.computeLong("h", (s, v) -> v + 1)).append(m.computeLong("b", (s, v) -> null)).append(m.computeLong("i", (s, v) -> null));
            Object2LongOpenHashMap<String> partial = new Object2LongOpenHashMap<>();
            partial.put("j", 4);
            b.append(m.computeIfAbsent("j", partial)).append(m.computeIfAbsent("k", partial)).append(m.computeLongIfAbsentPartial("k", partial)).append(m.containsKey("k")).append(' ').append(t(() -> m.mergeLong("j", 1, (java.util.function.LongBinaryOperator) null))).append(' ').append(shown(m));
            b.append(' ').append(m.merge(null, 2, (x, y) -> x + y)).append(m.merge(null, 2, (x, y) -> null)).append(m.computeLong(null, (s, v) -> 8L)).append(m.computeLongIfPresent(null, (s, v) -> null)).append(' ').append(shown(m));
            return b;
        });
        p("o2l open entries", () -> {
            Object2LongOpenHashMap<String> m = new Object2LongOpenHashMap<>();
            for (String s : new String[] {"x", "y", "z", null}) m.put(s, s == null ? -1 : s.charAt(0));
            Object2LongMap.FastEntrySet<String> es = m.object2LongEntrySet();
            Object2LongMap.Entry<String> e = es.iterator().next();
            StringBuilder b = new StringBuilder().append(e).append(e.hashCode()).append(e.getValue()).append(e.setValue(12)).append(e.setValue(Long.valueOf(1L << 40))).append(e).append(e.hashCode()).append(m.getLong(e.getKey()));
            b.append(' ').append(e.equals(new AbstractMap.SimpleEntry<>(e.getKey(), 1L << 40))).append(e.equals(new AbstractMap.SimpleEntry<>(e.getKey(), 1L))).append(e.equals("x")).append(t(() -> e.equals(new AbstractMap.SimpleEntry<>(e.getKey(), 1))));
            b.append(' ').append(es.contains(new AbstractMap.SimpleEntry<>("y", 121L))).append(es.contains(new AbstractMap.SimpleEntry<>("y", 1L))).append(es.contains(new AbstractMap.SimpleEntry<>("y", 121))).append(es.contains(new AbstractMap.SimpleEntry<>("q", 121L))).append(es.contains("y"));
            b.append(' ').append(es.remove(new AbstractMap.SimpleEntry<>("y", 1L))).append(es.remove(new AbstractMap.SimpleEntry<>("y", 121L))).append(es.remove(new AbstractMap.SimpleEntry<>(null, -1L))).append(es.remove("x")).append(' ').append(shown(m)).append(es).append(es.size()).append(es.hashCode());
            var f = es.fastIterator();
            Object2LongMap.Entry<String> one = f.next();
            b.append(' ').append(one == f.next()).append(f.hasNext()).append(t(f::next)).append(' ').append(Object2LongMaps.fastIterator(m).next());
            int[] n = {0};
            es.fastForEach(x -> n[0] += x.getKey().length());
            m.forEach((k, v) -> n[0] += k.length() * 10);
            m.keySet().forEach(k -> n[0] += k.length() * 100);
            long[] sums = {0};
            m.values().forEach((long v) -> sums[0] += v);
            b.append(' ').append(n[0]).append(' ').append(sums[0]).append(m.values().longStream().sum()).append(m.values().contains(122L)).append(m.values().size()).append(m.keySet().contains("z")).append(m.keySet().remove("z")).append(m.keySet().remove("z")).append(' ').append(shown(m));
            b.append(' ').append(t(() -> m.values().add(1L))).append(m.values().rem(1L << 40)).append(' ').append(shown(m));
            m.values().clear();
            return b.append(' ').append(shown(m));
        });
        p("o2l open copies", () -> {
            Object2LongOpenHashMap<String> m = new Object2LongOpenHashMap<>(Map.of("a", 1L));
            for (int i = 0; i < 40; i++) m.put("k" + i, i * 3L);
            Object2LongOpenHashMap<String> c = m.clone(), same = new Object2LongOpenHashMap<>((Object2LongMap<String>) m), low = new Object2LongOpenHashMap<>((Map<String, Long>) m, 0.4f), arrays = new Object2LongOpenHashMap<>(new String[] {"p", "q", "p"}, new long[] {1, 2, 3});
            c.put("k1", 0);
            c.removeLong("k2");
            StringBuilder b = new StringBuilder().append(shown(m)).append(' ').append(shown(c)).append(' ').append(shown(same)).append(' ').append(shown(low)).append(' ').append(shown(arrays)).append(' ');
            b.append(m.equals(c)).append(m.equals(same)).append(low.equals(m)).append(m.equals(new java.util.HashMap<>(m))).append(new java.util.HashMap<>(m).equals(m)).append(m.hashCode() == new java.util.HashMap<>(m).hashCode());
            low.putAll(Map.of("a", 5L));
            low.putAll(arrays);
            low.ensureCapacity(300);
            same.trim();
            same.trim(1000);
            b.append(' ').append(shown(low)).append(' ').append(shown(same)).append(' ').append(t(() -> new Object2LongOpenHashMap<>(new String[1], new long[2])));
            m.clear();
            return b.append(' ').append(shown(m)).append(m.put("k9", 1)).append(shown(m));
        });
        p("o2l open shuffled", () -> {
            java.util.Random random = new java.util.Random(64);
            Object2LongOpenHashMap<Object> m = new Object2LongOpenHashMap<>();
            Object[] keys = new Object[90];
            for (int i = 1; i < keys.length; i++) keys[i] = i % 3 == 0 ? Integer.valueOf(i * 7) : k(i % 11 * 16 + i % 2, "k" + i);
            long h = 17;
            for (int step = 0; step < 12000; step++) {
                Object e = keys[random.nextInt(step % 4000 < 2000 ? keys.length : 12)];
                long v = (random.nextInt(50) - 10) * (step % 3 == 0 ? 0x1_0000_0001L : 1), r = 0;
                int op = random.nextInt(15);
                if (op < 5) r = m.put(e, v);
                else if (op < 7) r = m.removeLong(e);
                else if (op == 7) r = m.mergeLong(e, v, (java.util.function.LongBinaryOperator) (x, y) -> x + y);
                else if (op == 8) r = m.addTo(e, v);
                else if (op == 9) r = m.merge(e, v, (x, y) -> x + y > 30 ? null : x + y);
                else if (op == 10 || op == 11) {
                    ObjectIterator<Object2LongMap.Entry<Object>> i = op == 10 ? m.object2LongEntrySet().fastIterator() : m.object2LongEntrySet().iterator();
                    while (i.hasNext()) {
                        Object2LongMap.Entry<Object> x = i.next();
                        h = h * 31 + x.getLongValue();
                        if (step % 40 < 20 && x.getLongValue() % 5 == 0) i.remove();
                        else if (x.getLongValue() % 7 == 0) x.setValue(x.getLongValue() + 1);
                        r++;
                    }
                } else if (op == 12) {
                    it.unimi.dsi.fastutil.longs.LongIterator i = m.values().iterator();
                    while (i.hasNext()) if (i.nextLong() % 11 == 0) i.remove();
                } else if (op == 13) {
                    ObjectIterator<Object> i = m.keySet().iterator();
                    while (i.hasNext()) h = h * 31 + (i.next() instanceof Integer n ? n : 5);
                } else r = m.getLong(e) + (m.containsKey(e) ? 1000 : 0);
                h = h * 31 + r + m.size();
                if (step % 500 == 0) h = h * 31 + m.hashCode() + shown(m).hashCode();
            }
            return h + " " + shown(m);
        });
    }

    static void linked() {
        p("o2l linked empty", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            return shown(m) + " " + m.isEmpty() + " " + m.getLong("a") + " " + m.defaultReturnValue() + " " + m.containsKey(null) + m.containsKey("a") + m.containsValue(0) + " " + m.comparator()
                    + " " + m.removeLong("a") + " " + t(m::removeFirstLong) + " " + t(m::removeLastLong) + " " + m.object2LongEntrySet().size() + " " + t(() -> m.object2LongEntrySet().first())
                    + " " + m.object2LongEntrySet().iterator().hasNext() + " " + t(() -> m.object2LongEntrySet().iterator().next()) + " " + m.equals(new java.util.HashMap<String, Long>()) + " " + m.get("a") + " " + m.getOrDefault("a", 7);
        });
        p("o2l linked put", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder();
            String[] keys = {"q", "w", "e", "r", "w", "t", "q", "y"};
            for (int i = 0; i < keys.length; i++) b.append(m.put(keys[i], i * 10 + 1)).append(',');
            b.append(' ').append(shown(m)).append(' ').append(m.getLong("e")).append(m.getLong("z")).append(' ').append(m.containsKey("t")).append(m.containsKey("z")).append(m.containsValue(61)).append(m.containsValue(11));
            b.append(' ').append(m.getOrDefault("w", -1)).append(m.getOrDefault("z", -1)).append(' ').append(m.removeLong("e")).append(m.removeLong("e")).append(' ').append(shown(m));
            m.defaultReturnValue(-5);
            b.append(' ').append(m.getLong("z")).append(m.removeLong("z")).append(m.put("u", 3)).append(m.getOrDefault("z", 8)).append(m.get("z")).append(m.get("u")).append(' ').append(shown(m));
            return b;
        });
        p("o2l linked merge", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            it.unimi.dsi.fastutil.longs.LongBinaryOperator sum = (a, c) -> a + c;
            java.util.function.LongBinaryOperator times = (a, c) -> a * c;
            StringBuilder b = new StringBuilder();
            b.append(m.mergeLong("a", 5, sum)).append(m.mergeLong("a", 7, sum)).append(m.mergeLong("b", 3, times)).append(m.mergeLong("b", 4, times)).append(' ').append(shown(m));
            b.append(' ').append(m.merge("a", 1, (x, y) -> null)).append(m.merge("c", 2, (x, y) -> x + y)).append(m.merge("c", 2, (x, y) -> x * 10 + y)).append(' ').append(shown(m));
            b.append(' ').append(m.addTo("c", 5)).append(m.addTo("d", 5)).append(m.putIfAbsent("d", 9)).append(m.putIfAbsent("e", 9)).append(m.replace("e", 1)).append(m.replace("z", 1));
            b.append(m.replace("e", 2, 3)).append(m.replace("e", 1, 3)).append(m.remove("e", 2)).append(m.remove("e", 3)).append(' ').append(shown(m));
            b.append(' ').append(m.computeIfAbsent("f", (String s) -> s.length() + 40)).append(m.computeIfAbsent("f", (String s) -> 99L)).append(m.computeLongIfPresent("f", (s, v) -> v + 1)).append(m.computeLongIfPresent("g", (s, v) -> 1L));
            b.append(m.computeLong("g", (s, v) -> v == null ? 70L : v + 1)).append(m.computeLong("g", (s, v) -> v + 1)).append(m.computeLong("b", (s, v) -> null)).append(m.computeLongIfPresent("g", (s, v) -> null)).append(' ').append(shown(m));
            Object2LongMap.Entry<String> e = m.object2LongEntrySet().first();
            Object2LongLinkedOpenHashMap<String> partial = new Object2LongLinkedOpenHashMap<>();
            partial.put("h", 4);
            b.append(' ').append(m.computeIfAbsent("h", partial)).append(m.computeIfAbsent("i", partial)).append(m.containsKey("i")).append(' ').append(e).append(' ').append(t(() -> m.mergeLong("j", 1, (java.util.function.LongBinaryOperator) null)));
            Map<String, Long> boxed = m;
            b.append(' ').append(boxed.put("k", 6L)).append(boxed.put("k", 7L)).append(boxed.get("k")).append(boxed.remove("k")).append(boxed.remove("k")).append(boxed.putIfAbsent("l", 2L)).append(boxed.merge("l", 3L, Long::sum));
            b.append(boxed.compute("l", (s, v) -> v * 2)).append(boxed.computeIfAbsent("n", s -> 11L)).append(boxed.computeIfPresent("n", (s, v) -> null)).append(boxed.replace("l", 0L)).append(boxed.remove("l", 0L)).append(' ').append(shown(m));
            return b;
        });
        p("o2l linked null", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder().append(m.put("a", 1)).append(m.put(null, 2)).append(m.put("b", 3)).append(m.put(null, 4)).append(' ').append(shown(m)).append(' ').append(m.containsKey(null)).append(m.getLong(null)).append(m.containsValue(4));
            b.append(' ').append(m.removeLong(null)).append(m.removeLong(null)).append(' ').append(shown(m)).append(' ').append(m.put(null, 5)).append(' ').append(shown(m));
            b.append(' ').append(m.removeLastLong()).append(' ').append(shown(m)).append(' ').append(m.addTo(null, 6)).append(m.addTo(null, 6)).append(m.removeFirstLong()).append(m.removeFirstLong()).append(' ').append(shown(m));
            b.append(' ').append(m.merge(null, 2, (x, y) -> x + y)).append(m.merge(null, 2, (x, y) -> null)).append(m.computeLong(null, (s, v) -> 8L)).append(m.computeLongIfPresent(null, (s, v) -> null)).append(' ').append(shown(m));
            b.append(' ').append(m.put(null, 9)).append(m.object2LongEntrySet().contains(new AbstractMap.SimpleEntry<String, Long>(null, 9L))).append(m.object2LongEntrySet().contains(new AbstractMap.SimpleEntry<String, Long>(null, 8L)));
            it.unimi.dsi.fastutil.objects.ObjectListIterator<?> i = (it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) m.object2LongEntrySet().iterator(m.object2LongEntrySet().last());
            b.append(i.hasNext()).append(i.hasPrevious()).append(i.previous()).append(i.nextIndex()).append(' ').append(m.hashCode()).append(m.remove(null, 8)).append(m.remove(null, 9)).append(' ').append(shown(m));
            b.append(' ').append(m.put(null, 1)).append(m.object2LongEntrySet().remove(new AbstractMap.SimpleEntry<String, Long>(null, 2L))).append(m.object2LongEntrySet().remove(new AbstractMap.SimpleEntry<String, Long>(null, 1L))).append(' ').append(shown(m));
            return b;
        });
        p("o2l linked collisions", () -> {
            Object2LongLinkedOpenHashMap<FastutilProbe.Keyed> m = new Object2LongLinkedOpenHashMap<>();
            FastutilProbe.Keyed[] keys = new FastutilProbe.Keyed[12];
            for (int i = 0; i < keys.length; i++) keys[i] = k(i % 3 == 0 ? 7 : i % 3 == 1 ? 23 : 16 * i + 7, "k" + i);
            for (int i = 0; i < keys.length; i++) m.put(keys[i], 100 + i);
            StringBuilder b = new StringBuilder().append(shown(m));
            for (int i : new int[] {0, 4, 9, 1, 11, 6}) b.append(" -").append(i).append(m.removeLong(keys[i])).append(' ').append(shown(m));
            for (int i : new int[] {0, 9, 1}) b.append(" +").append(i).append(m.put(keys[i], i)).append(' ').append(shown(m));
            for (int i = 0; i < keys.length; i++) b.append(m.getLong(keys[i])).append(',');
            b.append(' ').append(m.remove(keys[3], 3)).append(m.remove(keys[3], 103)).append(m.object2LongEntrySet().remove(new AbstractMap.SimpleEntry<>(keys[5], 1L))).append(m.object2LongEntrySet().remove(new AbstractMap.SimpleEntry<>(keys[5], 105L)));
            b.append(m.object2LongEntrySet().contains(new AbstractMap.SimpleEntry<>(keys[7], 107L))).append(m.object2LongEntrySet().contains(new AbstractMap.SimpleEntry<>(keys[7], 7L))).append(' ').append(shown(m));
            return b;
        });
        p("o2l linked grow shrink", () -> {
            Object2LongLinkedOpenHashMap<Integer> m = new Object2LongLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 200; i++) m.put(Integer.valueOf(i * 37 % 211), i);
            b.append(shown(m).length()).append(' ').append(m.hashCode()).append(' ');
            for (int i = 0; i < 190; i++) m.removeLong(i * 37 % 211);
            b.append(shown(m)).append(' ');
            for (int i = 0; i < 4; i++) b.append(m.removeFirstLong()).append(m.removeLastLong()).append(',');
            for (int i = 0; i < 40; i++) m.addTo(i % 13, i);
            return b.append(' ').append(shown(m));
        });
        p("o2l linked iterator", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            for (String s : new String[] {"a", "b", "c", "d", "e"}) m.put(s, s.charAt(0));
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> i = m.object2LongEntrySet().iterator();
            it.unimi.dsi.fastutil.objects.ObjectListIterator<Object2LongMap.Entry<String>> li = (it.unimi.dsi.fastutil.objects.ObjectListIterator<Object2LongMap.Entry<String>>) i;
            StringBuilder b = new StringBuilder().append(t(i::previous)).append(li.nextIndex()).append(li.previousIndex()).append(' ').append(i.next()).append(i.next()).append(i.previous()).append(li.nextIndex()).append(li.previousIndex());
            Object2LongMap.Entry<String> held = i.next();
            b.append(' ').append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ').append(t(() -> {
                i.remove();
                return "again";
            })).append(' ').append(t(held::getKey)).append(' ').append(shown(m)).append(' ').append(i.next()).append(li.nextIndex());
            b.append(' ').append(t(() -> {
                li.set(held);
                return "set";
            })).append(t(() -> {
                li.add(held);
                return "add";
            })).append(' ').append(li.skip(1)).append(li.back(7)).append(li.nextIndex());
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> j = m.object2LongEntrySet().iterator(m.object2LongEntrySet().first());
            b.append(' ').append(j.next()).append(j.previous()).append(j.previous());
            Object2LongLinkedOpenHashMap<String> other = new Object2LongLinkedOpenHashMap<>();
            other.put("z", 1);
            b.append(' ').append(t(() -> m.object2LongEntrySet().iterator(other.object2LongEntrySet().first()).hasNext())).append(' ').append(t(() -> new Object2LongLinkedOpenHashMap<String>().object2LongEntrySet().iterator(other.object2LongEntrySet().first())));
            int[] seen = {0};
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> r = m.object2LongEntrySet().iterator();
            r.next();
            r.forEachRemaining(x -> seen[0] += x.getLongValue());
            b.append(' ').append(seen[0]).append(r.hasNext()).append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) r).nextIndex()).append(r.previous());
            return b;
        });
        p("o2l linked fast iterator", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            for (String s : new String[] {"a", "b", "c", "d", "e", "f"}) m.put(s, s.charAt(0) - 'a');
            Object2LongSortedMap.FastSortedEntrySet<String> es = (Object2LongSortedMap.FastSortedEntrySet<String>) m.object2LongEntrySet();
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> f = es.fastIterator();
            Object2LongMap.Entry<String> e1 = f.next(), e2 = f.next();
            StringBuilder b = new StringBuilder().append(e1 == e2).append(e1).append(' ');
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> s = es.iterator();
            Object2LongMap.Entry<String> s1 = s.next(), s2 = s.next();
            b.append(s1 == s2).append(s1).append(s2).append(' ');
            while (f.hasNext()) {
                Object2LongMap.Entry<String> e = f.next();
                if (e.getLongValue() % 2 == 0) f.remove();
                else e.setValue(e.getLongValue() * 100);
            }
            b.append(shown(m)).append(' ').append(t(() -> {
                f.remove();
                return "again";
            })).append(' ');
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> from = es.fastIterator(es.first());
            b.append(from.hasPrevious()).append(from.next()).append(from.previous()).append(from.previous()).append(' ');
            ObjectIterator<Object2LongMap.Entry<String>> mapsFast = Object2LongMaps.fastIterator(m);
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> sortedFast = Object2LongSortedMaps.fastIterator(m);
            b.append(mapsFast.next() == mapsFast.next()).append(sortedFast.next() == sortedFast.next()).append(' ');
            StringBuilder each = new StringBuilder();
            java.util.List<Object2LongMap.Entry<String>> got = new java.util.ArrayList<>();
            Object2LongMaps.fastForEach(m, e -> {
                each.append(e);
                got.add(e);
            });
            es.forEach(e -> {
                each.append(e.getKey());
                got.add(e);
            });
            m.forEach((key, v) -> each.append(key).append(v));
            b.append(each).append(' ').append(got.get(0) == got.get(1)).append(got.get(got.size() - 1) == got.get(got.size() - 2));
            return b;
        });
        p("o2l linked iterator remove", () -> {
            Object2LongLinkedOpenHashMap<FastutilProbe.Keyed> m = new Object2LongLinkedOpenHashMap<>();
            for (int i = 0; i < 10; i++) m.put(k(i % 2 == 0 ? 3 : 19 + 16 * i, "r" + i), i);
            StringBuilder b = new StringBuilder().append(shown(m));
            ObjectBidirectionalIterator<Object2LongMap.Entry<FastutilProbe.Keyed>> i = m.object2LongEntrySet().iterator();
            int at = 0;
            while (i.hasNext()) {
                Object2LongMap.Entry<FastutilProbe.Keyed> e = i.next();
                if (at++ % 3 != 1) {
                    String was = e.toString();
                    i.remove();
                    b.append(" -").append(was).append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) i).nextIndex()).append(i.hasNext() ? "" : "end");
                }
            }
            b.append(' ').append(shown(m));
            for (Object2LongMap.Entry<FastutilProbe.Keyed> e : m.object2LongEntrySet()) b.append(m.getLong(e.getKey()));
            ObjectBidirectionalIterator<Object2LongMap.Entry<FastutilProbe.Keyed>> back = m.object2LongEntrySet().iterator();
            while (back.hasNext()) back.next();
            back.previous();
            back.remove();
            b.append(' ').append(shown(m)).append(' ').append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) back).nextIndex()).append(back.hasPrevious());
            ObjectBidirectionalIterator<Object2LongMap.Entry<FastutilProbe.Keyed>> f = ((Object2LongSortedMap.FastSortedEntrySet<FastutilProbe.Keyed>) m.object2LongEntrySet()).fastIterator();
            while (f.hasNext()) {
                f.next();
                f.remove();
            }
            return b.append(' ').append(shown(m)).append(m.isEmpty());
        });
    }

    static void entries() {
        p("o2l entries", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("x", 1);
            m.put("y", 2);
            m.put(null, 3);
            ObjectSortedSet<Object2LongMap.Entry<String>> es = m.object2LongEntrySet();
            Object2LongMap.Entry<String> e = es.first();
            StringBuilder b = new StringBuilder().append(e).append(e.getKey()).append(e.getLongValue()).append(e.getValue()).append(e.setValue(10)).append(e.setValue(Integer.valueOf(11))).append(e.hashCode()).append(' ').append(shown(m));
            b.append(' ').append(e.equals(new AbstractMap.SimpleEntry<>("x", 11L))).append(e.equals(new AbstractMap.SimpleEntry<>("x", 10L))).append(new AbstractMap.SimpleEntry<>("x", 11L).equals(e)).append(e.equals("x"));
            Object2LongMap.Entry<String> last = es.last();
            b.append(' ').append(last).append(last.hashCode()).append(' ').append(es.contains(new AbstractMap.SimpleEntry<>("y", 2L))).append(es.contains(new AbstractMap.SimpleEntry<>("y", 3L))).append(es.contains(new AbstractMap.SimpleEntry<>("y", (Integer) null)))
                    .append(es.contains(new AbstractMap.SimpleEntry<>("y", 2L))).append(es.contains("y")).append(es.remove(new AbstractMap.SimpleEntry<>("y", 2L))).append(es.remove("y"));
            b.append(' ').append(es).append(es.hashCode()).append(es.size()).append(es.comparator()).append(' ').append(es.equals(java.util.Set.of(new AbstractMap.SimpleEntry<>("x", 11L), new AbstractMap.SimpleEntry<>("y", 2L), new AbstractMap.SimpleEntry<>((String) null, 3L))));
            b.append(' ').append(t(() -> es.subSet(e, last))).append(t(() -> es.headSet(e))).append(t(() -> es.tailSet(e))).append(' ').append(m.entrySet() == (Object) es).append(m.entrySet().size());
            it.unimi.dsi.fastutil.objects.ObjectLongPair<String> pair = (it.unimi.dsi.fastutil.objects.ObjectLongPair<String>) es.first();
            b.append(' ').append(pair.left()).append(pair.rightLong()).append(pair.right()).append(pair.right(12) == pair).append(m.getLong("x"));
            es.clear();
            b.append(' ').append(shown(m)).append(es.isEmpty()).append(t(es::first)).append(t(es::last));
            return b;
        });
        p("o2l equality", () -> {
            Object2LongLinkedOpenHashMap<String> a = new Object2LongLinkedOpenHashMap<>(), c = new Object2LongLinkedOpenHashMap<>();
            a.put("x", 1);
            a.put("y", 2);
            a.put("z", 3);
            c.put("z", 3);
            c.put("x", 1);
            c.put("y", 2);
            java.util.HashMap<String, Long> h = new java.util.HashMap<>(Map.of("x", 1L, "y", 2L, "z", 3L));
            java.util.HashMap<String, Long> l = new java.util.HashMap<>(Map.of("x", 1L, "y", 2L, "z", 3L));
            StringBuilder b = new StringBuilder().append(a.equals(c)).append(a.equals(h)).append(h.equals(a)).append(a.equals(l)).append(a.equals(Map.of("x", 1))).append(a.equals("x")).append(a.equals(a));
            b.append(' ').append(a.hashCode() == c.hashCode()).append(a.hashCode() == h.hashCode()).append(a.hashCode()).append(' ').append(a).append(c);
            a.put("w", 0);
            c.put("w", 1);
            b.append(' ').append(a.equals(c)).append(a.hashCode() - c.hashCode());
            Object2LongLinkedOpenHashMap<Object> self = new Object2LongLinkedOpenHashMap<>();
            self.put("s", 5);
            self.put(self, 6);
            return b.append(' ').append(self).append(' ').append(self.hashCode()).append(' ').append(self.size());
        });
        p("o2l linked clone", () -> {
            Object2LongLinkedOpenHashMap<Integer> m = new Object2LongLinkedOpenHashMap<>(100);
            for (int i = 0; i < 90; i++) m.put(Integer.valueOf(i * 13), i);
            m.defaultReturnValue(-2);
            Object2LongLinkedOpenHashMap<Integer> c = m.clone();
            for (int i = 0; i < 85; i++) c.removeLong(i * 13);
            c.put(Integer.valueOf(5), 50);
            c.put(Integer.valueOf(-5), -50);
            m.put(Integer.valueOf(1000), 1);
            Object2LongMap.Entry<Integer> ce = c.object2LongEntrySet().first();
            ce.setValue(77);
            return shown(m).length() + " " + shown(c) + " " + (c.getClass() == m.getClass()) + " " + c.getLong(1) + " " + m.getLong(85 * 13) + " " + c.object2LongEntrySet().size() + m.object2LongEntrySet().size() + " " + (c.object2LongEntrySet() != m.object2LongEntrySet());
        });
        p("o2l linked made", () -> {
            java.util.LinkedHashMap<String, Long> source = new java.util.LinkedHashMap<>();
            source.put("b", 2L);
            source.put("a", 1L);
            source.put("c", 3L);
            Object2LongLinkedOpenHashMap<String> fromMap = new Object2LongLinkedOpenHashMap<>(source);
            Object2LongLinkedOpenHashMap<String> fromFast = new Object2LongLinkedOpenHashMap<>((Object2LongMap<String>) fromMap);
            StringBuilder b = new StringBuilder().append(shown(fromMap)).append(' ').append(shown(fromFast)).append(' ').append(shown(new Object2LongLinkedOpenHashMap<>(source, 0.5f)));
            b.append(' ').append(t(() -> new Object2LongLinkedOpenHashMap<String>(4, 1f))).append(' ').append(t(() -> new Object2LongLinkedOpenHashMap<String>(4, 0f))).append(' ').append(t(() -> new Object2LongLinkedOpenHashMap<String>(-1)));
            java.util.HashMap<String, Long> nulls = new java.util.HashMap<>();
            nulls.put("n", null);
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("q", 9);
            b.append(' ').append(t(() -> {
                m.putAll(nulls);
                return "put";
            })).append(' ').append(shown(m));
            m.putAll(source);
            m.putAll(fromFast);
            Object2LongLinkedOpenHashMap<String> big = new Object2LongLinkedOpenHashMap<>(2, 0.9f);
            for (int i = 0; i < 30; i++) big.put("e" + i, i);
            m.putAll(big);
            Object2LongLinkedOpenHashMap<String> half = new Object2LongLinkedOpenHashMap<>(2, 0.25f);
            half.putAll(big);
            half.ensureCapacity(500);
            b.append(' ').append(shown(m).length()).append(' ').append(m.hashCode()).append(' ').append(shown(half).length()).append(half.hashCode());
            return b;
        });
        p("o2l shuffled", () -> {
            java.util.Random random = new java.util.Random(36);
            Object2LongLinkedOpenHashMap<Integer> m = new Object2LongLinkedOpenHashMap<>();
            it.unimi.dsi.fastutil.longs.LongBinaryOperator sum = (a, c) -> a + c;
            long h = 17;
            for (int step = 0; step < 8000; step++) {
                Integer e = random.nextInt(97);
                long v = (random.nextInt(50) - 10) * (step % 3 == 0 ? 0x1_0000_0001L : 1);
                int op = random.nextInt(14);
                long r;
                if (op < 4) r = m.put(e, v);
                else if (op < 6) r = m.removeLong(e);
                else if (op == 6) r = m.mergeLong(e, v, sum);
                else if (op == 7) r = m.addTo(e, v);
                else if (op == 8 && !m.isEmpty()) r = m.removeFirstLong();
                else if (op == 9 && !m.isEmpty()) r = m.removeLastLong();
                else if (op == 10) r = m.merge(e, v, (x, y) -> x + y > 30 ? null : x + y);
                else if (op == 11) {
                    ObjectBidirectionalIterator<Object2LongMap.Entry<Integer>> i = ((Object2LongSortedMap.FastSortedEntrySet<Integer>) m.object2LongEntrySet()).fastIterator();
                    r = 0;
                    while (i.hasNext()) {
                        Object2LongMap.Entry<Integer> x = i.next();
                        if (x.getLongValue() % 5 == 0) i.remove();
                        else if (x.getLongValue() % 7 == 0) x.setValue(x.getLongValue() + 1);
                        r++;
                    }
                } else if (op == 12) r = m.containsValue(v) ? 1 : 0;
                else r = m.getLong(e) + (m.containsKey(e) ? 1000 : 0);
                h = h * 31 + r + m.size();
                if (step % 500 == 0) {
                    for (Object2LongMap.Entry<Integer> x : m.object2LongEntrySet()) h = h * 31 + x.getKey() * 7 + x.getLongValue();
                    h = h * 31 + m.hashCode();
                }
            }
            return h + " " + shown(m);
        });
    }

    static void views() {
        p("o2l empty maps", () -> {
            Object2LongMap<String> e = Object2LongMaps.emptyMap();
            StringBuilder b = new StringBuilder().append(e).append(e.size()).append(e.isEmpty()).append(e.getLong("a")).append(e.containsKey("a")).append(e.containsValue(0)).append(e.getOrDefault("a", 4)).append(e.get("a")).append(e.hashCode()).append(e.defaultReturnValue());
            b.append(' ').append(e.equals(new java.util.HashMap<>())).append(e.equals(Map.of("a", 1L))).append(e.equals("")).append(new java.util.HashMap<>().equals(e)).append(e == Object2LongMaps.EMPTY_MAP).append(((Object2LongMaps.EmptyMap<?>) e).clone() == e);
            b.append(' ').append(t(() -> e.put("a", 1))).append(' ').append(t(() -> e.removeLong("a"))).append(' ').append(t(() -> {
                e.defaultReturnValue(3);
                return "set";
            })).append(' ').append(t(() -> {
                e.putAll(Map.of("a", 1L));
                return "all";
            })).append(' ').append(t(() -> e.mergeLong("a", 1, (it.unimi.dsi.fastutil.longs.LongBinaryOperator) (x, y) -> x + y))).append(' ').append(t(() -> {
                e.clear();
                return "cleared";
            }));
            b.append(' ').append(e.object2LongEntrySet()).append(e.object2LongEntrySet().size()).append(e.keySet().isEmpty()).append(e.entrySet().isEmpty()).append(Object2LongMaps.fastIterator(e).hasNext());
            int[] calls = {0};
            e.forEach((k, v) -> calls[0]++);
            Object2LongMaps.fastForEach(e, x -> calls[0]++);
            b.append(calls[0]);
            Object2LongSortedMap<String> s = Object2LongSortedMaps.emptyMap();
            b.append(' ').append(s).append(s.comparator()).append(t(s::firstKey)).append(t(s::lastKey)).append(s.headMap("a") == s).append(s.tailMap("a") == s).append(s.subMap("a", "b") == s).append(s == Object2LongSortedMaps.EMPTY_MAP);
            b.append(' ').append(s.object2LongEntrySet() == (Object) ObjectSortedSets.EMPTY_SET).append(s.keySet() == (Object) ObjectSortedSets.EMPTY_SET).append(s.entrySet() == (Object) ObjectSortedSets.EMPTY_SET).append(t(() -> s.keySet().first())).append(t(() -> s.object2LongEntrySet().last()));
            b.append(s.keySet().iterator("a").hasPrevious()).append(s.keySet().headSet("a") == (Object) ObjectSortedSets.EMPTY_SET).append(s.keySet().comparator()).append(s.equals(e)).append(e.equals(s)).append(s.hashCode()).append(Object2LongSortedMaps.fastIterator(s).hasNext());
            b.append(' ').append(t(() -> s.put("a", 1))).append(' ').append(ObjectSortedSets.EMPTY_SET).append(ObjectSortedSets.emptySet().size()).append(((ObjectSortedSets.EmptySet<?>) ObjectSortedSets.EMPTY_SET).clone() == ObjectSortedSets.EMPTY_SET);
            return b;
        });
        p("o2l unmodifiable empty", () -> {
            // Mekanism's digital miner, placed: OverflowAware.EMPTY's map put into the miner's own.
            Object2LongSortedMap<String> v = Object2LongSortedMaps.unmodifiable(Object2LongSortedMaps.emptyMap());
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("kept", 1);
            m.clear();
            m.putAll(v);
            StringBuilder b = new StringBuilder().append(shown(m)).append(m.isEmpty()).append(' ').append(v).append(v.size()).append(v.isEmpty()).append(v.hashCode()).append(v.equals(m)).append(m.equals(v)).append(v.equals(v)).append(v.comparator());
            b.append(' ').append(t(v::firstKey)).append(' ').append(v.keySet()).append(v.keySet().size()).append(v.object2LongEntrySet().iterator().hasNext()).append(t(() -> v.object2LongEntrySet().iterator().next())).append(v.headMap("a")).append(v.headMap("a") == v);
            b.append(' ').append(v.object2LongEntrySet() == v.object2LongEntrySet()).append(v.keySet() == v.keySet()).append(v.entrySet() == (Object) v.object2LongEntrySet()).append(Object2LongMaps.fastIterator(v).hasNext()).append(Object2LongSortedMaps.fastIterator(v).hasNext());
            b.append(' ').append(t(() -> v.put("a", 1))).append(' ').append(t(() -> {
                v.clear();
                return "cleared";
            })).append(' ').append(t(() -> v.mergeLong("a", 1, (it.unimi.dsi.fastutil.longs.LongBinaryOperator) (x, y) -> x + y))).append(' ').append(t(() -> v.keySet().remove("a")));
            return b;
        });
        p("o2l unmodifiable", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("a", 1);
            m.put("b", 2);
            m.put("c", 3);
            m.defaultReturnValue(-1);
            Object2LongSortedMap<String> v = Object2LongSortedMaps.unmodifiable(m);
            StringBuilder b = new StringBuilder().append(v).append(v.size()).append(v.getLong("b")).append(v.getLong("z")).append(v.defaultReturnValue()).append(v.containsKey("c")).append(v.containsValue(3)).append(v.getOrDefault("z", 9)).append(v.get("a")).append(v.get("z"));
            b.append(' ').append(v.hashCode() == m.hashCode()).append(v.equals(m)).append(m.equals(v)).append(v.equals(Map.of("a", 1, "b", 2, "c", 3))).append(v.comparator()).append(v.firstKey()).append(v.lastKey()).append(v.isEmpty());
            int[] called = {0};
            it.unimi.dsi.fastutil.longs.LongBinaryOperator counting = (x, y) -> {
                called[0]++;
                return x + y;
            };
            b.append(' ').append(t(() -> v.put("d", 4))).append(' ').append(t(() -> v.removeLong("a"))).append(' ').append(t(() -> v.mergeLong("a", 5, counting))).append(t(() -> v.mergeLong("z", 5, counting))).append(called[0]);
            b.append(' ').append(t(() -> v.merge("a", 5, (x, y) -> x + y))).append(t(() -> v.computeIfAbsent("z", (String s) -> 1))).append(t(() -> v.putIfAbsent("z", 1))).append(t(() -> v.replace("a", 1))).append(t(() -> v.remove("a", 1)));
            b.append(t(() -> ((Map<String, Long>) v).computeIfAbsent("z", s -> {
                called[0] += 10;
                return 1L;
            }))).append(t(() -> ((Map<String, Long>) v).put("z", 1L))).append(t(() -> ((Map<String, Long>) v).remove("a"))).append(called[0]);
            b.append(' ').append(t(() -> {
                v.clear();
                return "cleared";
            })).append(t(() -> {
                v.defaultReturnValue(0);
                return "set";
            })).append(t(() -> {
                v.putAll(Map.of("q", 1L));
                return "all";
            })).append(t(() -> {
                v.replaceAll((k, x) -> x);
                return "replaced";
            }));
            ObjectSortedSet<Object2LongMap.Entry<String>> es = v.object2LongEntrySet();
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> i = es.iterator();
            Object2LongMap.Entry<String> first = i.next();
            b.append(' ').append(es).append(es.size()).append(es.first()).append(es.last()).append(es.contains(new AbstractMap.SimpleEntry<>("b", 2L))).append(es == v.object2LongEntrySet()).append(es.equals(m.object2LongEntrySet())).append(es.hashCode() == m.object2LongEntrySet().hashCode());
            b.append(' ').append(t(() -> es.remove(first))).append(t(() -> es.add(first))).append(t(() -> {
                es.clear();
                return "cleared";
            })).append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ').append(i.next()).append(i.previous()).append(i.previous()).append(i.hasPrevious());
            b.append(' ').append(first.setValue(10)).append(m.getLong("a")).append(v.getLong("a")).append(' ').append(es.iterator(es.last()).previous());
            ObjectIterator<Object2LongMap.Entry<String>> fast = Object2LongMaps.fastIterator(v);
            ObjectBidirectionalIterator<Object2LongMap.Entry<String>> sortedFast = Object2LongSortedMaps.fastIterator(v);
            b.append(' ').append(fast.next() == fast.next()).append(sortedFast.next() == sortedFast.next()).append(t(() -> es.subSet(first, first))).append(' ').append(t(() -> v.headMap("b")));
            StringBuilder each = new StringBuilder();
            v.forEach((k, x) -> each.append(k).append(x));
            Object2LongMaps.fastForEach(v, x -> each.append(x));
            b.append(' ').append(each);
            m.put("d", 4);
            m.removeLong("b");
            b.append(' ').append(v).append(es).append(v.size()).append(v.lastKey());
            return b;
        });
        p("o2l unmodifiable map", () -> {
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("a", 1);
            m.put("b", 2);
            Object2LongMap<String> v = Object2LongMaps.unmodifiable(m);
            it.unimi.dsi.fastutil.objects.ObjectSet<Object2LongMap.Entry<String>> es = v.object2LongEntrySet();
            ObjectIterator<Object2LongMap.Entry<String>> i = es.iterator();
            StringBuilder b = new StringBuilder().append(v).append(es).append(v.size()).append(v.getLong("a")).append(v.equals(m)).append(m.equals(v)).append(v.hashCode() == m.hashCode()).append(es == v.object2LongEntrySet()).append(v.entrySet() == (Object) es);
            b.append(' ').append(i.next()).append(t(() -> {
                i.remove();
                return "removed";
            })).append(i.next()).append(i.hasNext()).append(t(i::next)).append(i instanceof ObjectBidirectionalIterator).append(' ').append(t(() -> v.put("c", 3))).append(t(() -> es.remove(es.iterator().next())));
            StringBuilder each = new StringBuilder();
            i.forEachRemaining(x -> each.append(x));
            es.forEach(x -> each.append(x.getKey()));
            b.append(' ').append(each).append(es.containsAll(m.object2LongEntrySet())).append(es.toArray().length).append(t(() -> es.removeIf(x -> false))).append(t(() -> es.retainAll(java.util.List.of()))).append(t(() -> es.addAll(java.util.List.of())));
            Object2LongMap<String> e = Object2LongMaps.unmodifiable(Object2LongMaps.emptyMap());
            b.append(' ').append(e).append(e.keySet()).append(e.keySet().isEmpty()).append(e.object2LongEntrySet().isEmpty()).append(e.equals(Map.of())).append(e.hashCode());
            return b;
        });
        p("o2l functions", () -> {
            it.unimi.dsi.fastutil.objects.Object2LongFunction<String> f = it.unimi.dsi.fastutil.objects.Object2LongFunctions.EMPTY_FUNCTION;
            Object2LongLinkedOpenHashMap<String> m = new Object2LongLinkedOpenHashMap<>();
            m.put("a", 4);
            it.unimi.dsi.fastutil.objects.Object2LongFunction<String> u = it.unimi.dsi.fastutil.objects.Object2LongFunctions.unmodifiable(m);
            StringBuilder b = new StringBuilder().append(f).append(f.getLong("a")).append(f.containsKey("a")).append(f.size()).append(f.hashCode()).append(f.equals(Object2LongMaps.EMPTY_MAP)).append(f.equals(m)).append(f.getOrDefault("a", 3)).append(f.applyAsLong("a"));
            b.append(' ').append(t(() -> {
                f.defaultReturnValue(1);
                return "set";
            })).append(t(() -> f.put("a", 1))).append(t(() -> f.removeLong("a")));
            b.append(' ').append(u).append(u.getLong("a")).append(u.getLong("b")).append(u.containsKey("a")).append(u.size()).append(u.equals(m)).append(u.hashCode() == m.hashCode()).append(u.get("a")).append(u.getOrDefault("b", 7)).append(u.getOrDefault("b", Integer.valueOf(8))).append(u.applyAsLong("a"));
            b.append(' ').append(t(() -> u.put("b", 1))).append(t(() -> u.removeLong("a"))).append(t(() -> u.put("b", Integer.valueOf(1)))).append(t(() -> u.remove("a"))).append(t(() -> {
                u.clear();
                return "cleared";
            })).append(t(() -> it.unimi.dsi.fastutil.objects.Object2LongFunctions.unmodifiable(null)));
            return b;
        });
    }
}
