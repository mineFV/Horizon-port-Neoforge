package horizonneo.probe;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMap;
import it.unimi.dsi.fastutil.objects.Object2IntSortedMaps;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSortedSet;
import it.unimi.dsi.fastutil.objects.ObjectSortedSets;
import java.util.AbstractMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * fastutil's maps to ints (Mekanism's digital miner keeps its overflow in a linked one, viewed unmodifiable in its
 * OverflowAware component, empty or not; its formulaic assemblicator counts its stock in one): the linked map's order
 * through puts, removals (each slot shifted back with its value, its links following it), growing and shrinking tables,
 * its merges and computes, the null key, its entries each way (a new entry object each, or one reused), removals through
 * its iterators, its entries' values set through them; its equality, hash and text; the empty maps and the unmodifiable
 * views, sorted or not.
 */
@SuppressWarnings({"deprecation", "unchecked", "rawtypes"})
final class Object2IntProbe {
    private Object2IntProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    /** What a map is: its text, size, hash, first and last keys, and its entries backwards. */
    static String shown(Object2IntSortedMap<?> m) {
        StringBuilder b = new StringBuilder().append(m).append(' ').append(m.size()).append(' ').append(m.hashCode()).append(' ').append(t(m::firstKey)).append(' ').append(t(m::lastKey)).append(" <");
        ObjectBidirectionalIterator<? extends Object2IntMap.Entry<?>> i = m.object2IntEntrySet().iterator();
        while (i.hasNext()) i.next();
        while (i.hasPrevious()) b.append(i.previous()).append(',');
        return b.append('>').toString();
    }

    static FastutilProbe.Keyed k(int hash, String name) {
        return new FastutilProbe.Keyed(hash, name);
    }

    static void run() {
        linked();
        entries();
        views();
    }

    static void linked() {
        p("o2i linked empty", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            return shown(m) + " " + m.isEmpty() + " " + m.getInt("a") + " " + m.defaultReturnValue() + " " + m.containsKey(null) + m.containsKey("a") + m.containsValue(0) + " " + m.comparator()
                    + " " + m.removeInt("a") + " " + t(m::removeFirstInt) + " " + t(m::removeLastInt) + " " + m.object2IntEntrySet().size() + " " + t(() -> m.object2IntEntrySet().first())
                    + " " + m.object2IntEntrySet().iterator().hasNext() + " " + t(() -> m.object2IntEntrySet().iterator().next()) + " " + m.equals(new java.util.HashMap<String, Integer>()) + " " + m.get("a") + " " + m.getOrDefault("a", 7);
        });
        p("o2i linked put", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder();
            String[] keys = {"q", "w", "e", "r", "w", "t", "q", "y"};
            for (int i = 0; i < keys.length; i++) b.append(m.put(keys[i], i * 10 + 1)).append(',');
            b.append(' ').append(shown(m)).append(' ').append(m.getInt("e")).append(m.getInt("z")).append(' ').append(m.containsKey("t")).append(m.containsKey("z")).append(m.containsValue(61)).append(m.containsValue(11));
            b.append(' ').append(m.getOrDefault("w", -1)).append(m.getOrDefault("z", -1)).append(' ').append(m.removeInt("e")).append(m.removeInt("e")).append(' ').append(shown(m));
            m.defaultReturnValue(-5);
            b.append(' ').append(m.getInt("z")).append(m.removeInt("z")).append(m.put("u", 3)).append(m.getOrDefault("z", 8)).append(m.get("z")).append(m.get("u")).append(' ').append(shown(m));
            return b;
        });
        p("o2i linked merge", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            it.unimi.dsi.fastutil.ints.IntBinaryOperator sum = (a, c) -> a + c;
            java.util.function.IntBinaryOperator times = (a, c) -> a * c;
            StringBuilder b = new StringBuilder();
            b.append(m.mergeInt("a", 5, sum)).append(m.mergeInt("a", 7, sum)).append(m.mergeInt("b", 3, times)).append(m.mergeInt("b", 4, times)).append(' ').append(shown(m));
            b.append(' ').append(m.merge("a", 1, (x, y) -> null)).append(m.merge("c", 2, (x, y) -> x + y)).append(m.merge("c", 2, (x, y) -> x * 10 + y)).append(' ').append(shown(m));
            b.append(' ').append(m.addTo("c", 5)).append(m.addTo("d", 5)).append(m.putIfAbsent("d", 9)).append(m.putIfAbsent("e", 9)).append(m.replace("e", 1)).append(m.replace("z", 1));
            b.append(m.replace("e", 2, 3)).append(m.replace("e", 1, 3)).append(m.remove("e", 2)).append(m.remove("e", 3)).append(' ').append(shown(m));
            b.append(' ').append(m.computeIfAbsent("f", (String s) -> s.length() + 40)).append(m.computeIfAbsent("f", (String s) -> 99)).append(m.computeIntIfPresent("f", (s, v) -> v + 1)).append(m.computeIntIfPresent("g", (s, v) -> 1));
            b.append(m.computeInt("g", (s, v) -> v == null ? 70 : v + 1)).append(m.computeInt("g", (s, v) -> v + 1)).append(m.computeInt("b", (s, v) -> null)).append(m.computeIntIfPresent("g", (s, v) -> null)).append(' ').append(shown(m));
            Object2IntMap.Entry<String> e = m.object2IntEntrySet().first();
            Object2IntLinkedOpenHashMap<String> partial = new Object2IntLinkedOpenHashMap<>();
            partial.put("h", 4);
            b.append(' ').append(m.computeIfAbsent("h", partial)).append(m.computeIfAbsent("i", partial)).append(m.containsKey("i")).append(' ').append(e).append(' ').append(t(() -> m.mergeInt("j", 1, (java.util.function.IntBinaryOperator) null)));
            Map<String, Integer> boxed = m;
            b.append(' ').append(boxed.put("k", 6)).append(boxed.put("k", 7)).append(boxed.get("k")).append(boxed.remove("k")).append(boxed.remove("k")).append(boxed.putIfAbsent("l", 2)).append(boxed.merge("l", 3, Integer::sum));
            b.append(boxed.compute("l", (s, v) -> v * 2)).append(boxed.computeIfAbsent("n", s -> 11)).append(boxed.computeIfPresent("n", (s, v) -> null)).append(boxed.replace("l", 0)).append(boxed.remove("l", 0)).append(' ').append(shown(m));
            return b;
        });
        p("o2i linked null", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder().append(m.put("a", 1)).append(m.put(null, 2)).append(m.put("b", 3)).append(m.put(null, 4)).append(' ').append(shown(m)).append(' ').append(m.containsKey(null)).append(m.getInt(null)).append(m.containsValue(4));
            b.append(' ').append(m.removeInt(null)).append(m.removeInt(null)).append(' ').append(shown(m)).append(' ').append(m.put(null, 5)).append(' ').append(shown(m));
            b.append(' ').append(m.removeLastInt()).append(' ').append(shown(m)).append(' ').append(m.addTo(null, 6)).append(m.addTo(null, 6)).append(m.removeFirstInt()).append(m.removeFirstInt()).append(' ').append(shown(m));
            b.append(' ').append(m.merge(null, 2, (x, y) -> x + y)).append(m.merge(null, 2, (x, y) -> null)).append(m.computeInt(null, (s, v) -> 8)).append(m.computeIntIfPresent(null, (s, v) -> null)).append(' ').append(shown(m));
            b.append(' ').append(m.put(null, 9)).append(m.object2IntEntrySet().contains(new AbstractMap.SimpleEntry<String, Integer>(null, 9))).append(m.object2IntEntrySet().contains(new AbstractMap.SimpleEntry<String, Integer>(null, 8)));
            it.unimi.dsi.fastutil.objects.ObjectListIterator<?> i = (it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) m.object2IntEntrySet().iterator(m.object2IntEntrySet().last());
            b.append(i.hasNext()).append(i.hasPrevious()).append(i.previous()).append(i.nextIndex()).append(' ').append(m.hashCode()).append(m.remove(null, 8)).append(m.remove(null, 9)).append(' ').append(shown(m));
            b.append(' ').append(m.put(null, 1)).append(m.object2IntEntrySet().remove(new AbstractMap.SimpleEntry<String, Integer>(null, 2))).append(m.object2IntEntrySet().remove(new AbstractMap.SimpleEntry<String, Integer>(null, 1))).append(' ').append(shown(m));
            return b;
        });
        p("o2i linked collisions", () -> {
            Object2IntLinkedOpenHashMap<FastutilProbe.Keyed> m = new Object2IntLinkedOpenHashMap<>();
            FastutilProbe.Keyed[] keys = new FastutilProbe.Keyed[12];
            for (int i = 0; i < keys.length; i++) keys[i] = k(i % 3 == 0 ? 7 : i % 3 == 1 ? 23 : 16 * i + 7, "k" + i);
            for (int i = 0; i < keys.length; i++) m.put(keys[i], 100 + i);
            StringBuilder b = new StringBuilder().append(shown(m));
            for (int i : new int[] {0, 4, 9, 1, 11, 6}) b.append(" -").append(i).append(m.removeInt(keys[i])).append(' ').append(shown(m));
            for (int i : new int[] {0, 9, 1}) b.append(" +").append(i).append(m.put(keys[i], i)).append(' ').append(shown(m));
            for (int i = 0; i < keys.length; i++) b.append(m.getInt(keys[i])).append(',');
            b.append(' ').append(m.remove(keys[3], 3)).append(m.remove(keys[3], 103)).append(m.object2IntEntrySet().remove(new AbstractMap.SimpleEntry<>(keys[5], 1))).append(m.object2IntEntrySet().remove(new AbstractMap.SimpleEntry<>(keys[5], 105)));
            b.append(m.object2IntEntrySet().contains(new AbstractMap.SimpleEntry<>(keys[7], 107))).append(m.object2IntEntrySet().contains(new AbstractMap.SimpleEntry<>(keys[7], 7))).append(' ').append(shown(m));
            return b;
        });
        p("o2i linked grow shrink", () -> {
            Object2IntLinkedOpenHashMap<Integer> m = new Object2IntLinkedOpenHashMap<>();
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 200; i++) m.put(Integer.valueOf(i * 37 % 211), i);
            b.append(shown(m).length()).append(' ').append(m.hashCode()).append(' ');
            for (int i = 0; i < 190; i++) m.removeInt(i * 37 % 211);
            b.append(shown(m)).append(' ');
            for (int i = 0; i < 4; i++) b.append(m.removeFirstInt()).append(m.removeLastInt()).append(',');
            for (int i = 0; i < 40; i++) m.addTo(i % 13, i);
            return b.append(' ').append(shown(m));
        });
        p("o2i linked iterator", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            for (String s : new String[] {"a", "b", "c", "d", "e"}) m.put(s, s.charAt(0));
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> i = m.object2IntEntrySet().iterator();
            it.unimi.dsi.fastutil.objects.ObjectListIterator<Object2IntMap.Entry<String>> li = (it.unimi.dsi.fastutil.objects.ObjectListIterator<Object2IntMap.Entry<String>>) i;
            StringBuilder b = new StringBuilder().append(t(i::previous)).append(li.nextIndex()).append(li.previousIndex()).append(' ').append(i.next()).append(i.next()).append(i.previous()).append(li.nextIndex()).append(li.previousIndex());
            Object2IntMap.Entry<String> held = i.next();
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
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> j = m.object2IntEntrySet().iterator(m.object2IntEntrySet().first());
            b.append(' ').append(j.next()).append(j.previous()).append(j.previous());
            Object2IntLinkedOpenHashMap<String> other = new Object2IntLinkedOpenHashMap<>();
            other.put("z", 1);
            b.append(' ').append(t(() -> m.object2IntEntrySet().iterator(other.object2IntEntrySet().first()).hasNext())).append(' ').append(t(() -> new Object2IntLinkedOpenHashMap<String>().object2IntEntrySet().iterator(other.object2IntEntrySet().first())));
            int[] seen = {0};
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> r = m.object2IntEntrySet().iterator();
            r.next();
            r.forEachRemaining(x -> seen[0] += x.getIntValue());
            b.append(' ').append(seen[0]).append(r.hasNext()).append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) r).nextIndex()).append(r.previous());
            return b;
        });
        p("o2i linked fast iterator", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            for (String s : new String[] {"a", "b", "c", "d", "e", "f"}) m.put(s, s.charAt(0) - 'a');
            Object2IntSortedMap.FastSortedEntrySet<String> es = (Object2IntSortedMap.FastSortedEntrySet<String>) m.object2IntEntrySet();
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> f = es.fastIterator();
            Object2IntMap.Entry<String> e1 = f.next(), e2 = f.next();
            StringBuilder b = new StringBuilder().append(e1 == e2).append(e1).append(' ');
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> s = es.iterator();
            Object2IntMap.Entry<String> s1 = s.next(), s2 = s.next();
            b.append(s1 == s2).append(s1).append(s2).append(' ');
            while (f.hasNext()) {
                Object2IntMap.Entry<String> e = f.next();
                if (e.getIntValue() % 2 == 0) f.remove();
                else e.setValue(e.getIntValue() * 100);
            }
            b.append(shown(m)).append(' ').append(t(() -> {
                f.remove();
                return "again";
            })).append(' ');
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> from = es.fastIterator(es.first());
            b.append(from.hasPrevious()).append(from.next()).append(from.previous()).append(from.previous()).append(' ');
            ObjectIterator<Object2IntMap.Entry<String>> mapsFast = Object2IntMaps.fastIterator(m);
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> sortedFast = Object2IntSortedMaps.fastIterator(m);
            b.append(mapsFast.next() == mapsFast.next()).append(sortedFast.next() == sortedFast.next()).append(' ');
            StringBuilder each = new StringBuilder();
            java.util.List<Object2IntMap.Entry<String>> got = new java.util.ArrayList<>();
            Object2IntMaps.fastForEach(m, e -> {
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
        p("o2i linked iterator remove", () -> {
            Object2IntLinkedOpenHashMap<FastutilProbe.Keyed> m = new Object2IntLinkedOpenHashMap<>();
            for (int i = 0; i < 10; i++) m.put(k(i % 2 == 0 ? 3 : 19 + 16 * i, "r" + i), i);
            StringBuilder b = new StringBuilder().append(shown(m));
            ObjectBidirectionalIterator<Object2IntMap.Entry<FastutilProbe.Keyed>> i = m.object2IntEntrySet().iterator();
            int at = 0;
            while (i.hasNext()) {
                Object2IntMap.Entry<FastutilProbe.Keyed> e = i.next();
                if (at++ % 3 != 1) {
                    String was = e.toString();
                    i.remove();
                    b.append(" -").append(was).append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) i).nextIndex()).append(i.hasNext() ? "" : "end");
                }
            }
            b.append(' ').append(shown(m));
            for (Object2IntMap.Entry<FastutilProbe.Keyed> e : m.object2IntEntrySet()) b.append(m.getInt(e.getKey()));
            ObjectBidirectionalIterator<Object2IntMap.Entry<FastutilProbe.Keyed>> back = m.object2IntEntrySet().iterator();
            while (back.hasNext()) back.next();
            back.previous();
            back.remove();
            b.append(' ').append(shown(m)).append(' ').append(((it.unimi.dsi.fastutil.objects.ObjectListIterator<?>) back).nextIndex()).append(back.hasPrevious());
            ObjectBidirectionalIterator<Object2IntMap.Entry<FastutilProbe.Keyed>> f = ((Object2IntSortedMap.FastSortedEntrySet<FastutilProbe.Keyed>) m.object2IntEntrySet()).fastIterator();
            while (f.hasNext()) {
                f.next();
                f.remove();
            }
            return b.append(' ').append(shown(m)).append(m.isEmpty());
        });
    }

    static void entries() {
        p("o2i entries", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("x", 1);
            m.put("y", 2);
            m.put(null, 3);
            ObjectSortedSet<Object2IntMap.Entry<String>> es = m.object2IntEntrySet();
            Object2IntMap.Entry<String> e = es.first();
            StringBuilder b = new StringBuilder().append(e).append(e.getKey()).append(e.getIntValue()).append(e.getValue()).append(e.setValue(10)).append(e.setValue(Integer.valueOf(11))).append(e.hashCode()).append(' ').append(shown(m));
            b.append(' ').append(e.equals(new AbstractMap.SimpleEntry<>("x", 11))).append(e.equals(new AbstractMap.SimpleEntry<>("x", 10))).append(new AbstractMap.SimpleEntry<>("x", 11).equals(e)).append(e.equals("x"));
            Object2IntMap.Entry<String> last = es.last();
            b.append(' ').append(last).append(last.hashCode()).append(' ').append(es.contains(new AbstractMap.SimpleEntry<>("y", 2))).append(es.contains(new AbstractMap.SimpleEntry<>("y", 3))).append(es.contains(new AbstractMap.SimpleEntry<>("y", (Integer) null)))
                    .append(es.contains(new AbstractMap.SimpleEntry<>("y", 2L))).append(es.contains("y")).append(es.remove(new AbstractMap.SimpleEntry<>("y", 2L))).append(es.remove("y"));
            b.append(' ').append(es).append(es.hashCode()).append(es.size()).append(es.comparator()).append(' ').append(es.equals(java.util.Set.of(new AbstractMap.SimpleEntry<>("x", 11), new AbstractMap.SimpleEntry<>("y", 2), new AbstractMap.SimpleEntry<>((String) null, 3))));
            b.append(' ').append(t(() -> es.subSet(e, last))).append(t(() -> es.headSet(e))).append(t(() -> es.tailSet(e))).append(' ').append(m.entrySet() == (Object) es).append(m.entrySet().size());
            it.unimi.dsi.fastutil.objects.ObjectIntPair<String> pair = (it.unimi.dsi.fastutil.objects.ObjectIntPair<String>) es.first();
            b.append(' ').append(pair.left()).append(pair.rightInt()).append(pair.right()).append(pair.right(12) == pair).append(m.getInt("x"));
            es.clear();
            b.append(' ').append(shown(m)).append(es.isEmpty()).append(t(es::first)).append(t(es::last));
            return b;
        });
        p("o2i equality", () -> {
            Object2IntLinkedOpenHashMap<String> a = new Object2IntLinkedOpenHashMap<>(), c = new Object2IntLinkedOpenHashMap<>();
            a.put("x", 1);
            a.put("y", 2);
            a.put("z", 3);
            c.put("z", 3);
            c.put("x", 1);
            c.put("y", 2);
            java.util.HashMap<String, Integer> h = new java.util.HashMap<>(Map.of("x", 1, "y", 2, "z", 3));
            java.util.HashMap<String, Long> l = new java.util.HashMap<>(Map.of("x", 1L, "y", 2L, "z", 3L));
            StringBuilder b = new StringBuilder().append(a.equals(c)).append(a.equals(h)).append(h.equals(a)).append(a.equals(l)).append(a.equals(Map.of("x", 1))).append(a.equals("x")).append(a.equals(a));
            b.append(' ').append(a.hashCode() == c.hashCode()).append(a.hashCode() == h.hashCode()).append(a.hashCode()).append(' ').append(a).append(c);
            a.put("w", 0);
            c.put("w", 1);
            b.append(' ').append(a.equals(c)).append(a.hashCode() - c.hashCode());
            Object2IntLinkedOpenHashMap<Object> self = new Object2IntLinkedOpenHashMap<>();
            self.put("s", 5);
            self.put(self, 6);
            return b.append(' ').append(self).append(' ').append(self.hashCode()).append(' ').append(self.size());
        });
        p("o2i linked clone", () -> {
            Object2IntLinkedOpenHashMap<Integer> m = new Object2IntLinkedOpenHashMap<>(100);
            for (int i = 0; i < 90; i++) m.put(Integer.valueOf(i * 13), i);
            m.defaultReturnValue(-2);
            Object2IntLinkedOpenHashMap<Integer> c = m.clone();
            for (int i = 0; i < 85; i++) c.removeInt(i * 13);
            c.put(Integer.valueOf(5), 50);
            c.put(Integer.valueOf(-5), -50);
            m.put(Integer.valueOf(1000), 1);
            Object2IntMap.Entry<Integer> ce = c.object2IntEntrySet().first();
            ce.setValue(77);
            return shown(m).length() + " " + shown(c) + " " + (c.getClass() == m.getClass()) + " " + c.getInt(1) + " " + m.getInt(85 * 13) + " " + c.object2IntEntrySet().size() + m.object2IntEntrySet().size() + " " + (c.object2IntEntrySet() != m.object2IntEntrySet());
        });
        p("o2i linked made", () -> {
            java.util.LinkedHashMap<String, Integer> source = new java.util.LinkedHashMap<>();
            source.put("b", 2);
            source.put("a", 1);
            source.put("c", 3);
            Object2IntLinkedOpenHashMap<String> fromMap = new Object2IntLinkedOpenHashMap<>(source);
            Object2IntLinkedOpenHashMap<String> fromFast = new Object2IntLinkedOpenHashMap<>((Object2IntMap<String>) fromMap);
            StringBuilder b = new StringBuilder().append(shown(fromMap)).append(' ').append(shown(fromFast)).append(' ').append(shown(new Object2IntLinkedOpenHashMap<>(source, 0.5f)));
            b.append(' ').append(t(() -> new Object2IntLinkedOpenHashMap<String>(4, 1f))).append(' ').append(t(() -> new Object2IntLinkedOpenHashMap<String>(4, 0f))).append(' ').append(t(() -> new Object2IntLinkedOpenHashMap<String>(-1)));
            java.util.HashMap<String, Integer> nulls = new java.util.HashMap<>();
            nulls.put("n", null);
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("q", 9);
            b.append(' ').append(t(() -> {
                m.putAll(nulls);
                return "put";
            })).append(' ').append(shown(m));
            m.putAll(source);
            m.putAll(fromFast);
            Object2IntLinkedOpenHashMap<String> big = new Object2IntLinkedOpenHashMap<>(2, 0.9f);
            for (int i = 0; i < 30; i++) big.put("e" + i, i);
            m.putAll(big);
            Object2IntLinkedOpenHashMap<String> half = new Object2IntLinkedOpenHashMap<>(2, 0.25f);
            half.putAll(big);
            half.ensureCapacity(500);
            b.append(' ').append(shown(m).length()).append(' ').append(m.hashCode()).append(' ').append(shown(half).length()).append(half.hashCode());
            return b;
        });
        p("o2i shuffled", () -> {
            java.util.Random random = new java.util.Random(36);
            Object2IntLinkedOpenHashMap<Integer> m = new Object2IntLinkedOpenHashMap<>();
            it.unimi.dsi.fastutil.ints.IntBinaryOperator sum = (a, c) -> a + c;
            long h = 17;
            for (int step = 0; step < 8000; step++) {
                Integer e = random.nextInt(97);
                int v = random.nextInt(50) - 10;
                int op = random.nextInt(14);
                int r;
                if (op < 4) r = m.put(e, v);
                else if (op < 6) r = m.removeInt(e);
                else if (op == 6) r = m.mergeInt(e, v, sum);
                else if (op == 7) r = m.addTo(e, v);
                else if (op == 8 && !m.isEmpty()) r = m.removeFirstInt();
                else if (op == 9 && !m.isEmpty()) r = m.removeLastInt();
                else if (op == 10) r = m.merge(e, v, (x, y) -> x + y > 30 ? null : x + y);
                else if (op == 11) {
                    ObjectBidirectionalIterator<Object2IntMap.Entry<Integer>> i = ((Object2IntSortedMap.FastSortedEntrySet<Integer>) m.object2IntEntrySet()).fastIterator();
                    r = 0;
                    while (i.hasNext()) {
                        Object2IntMap.Entry<Integer> x = i.next();
                        if (x.getIntValue() % 5 == 0) i.remove();
                        else if (x.getIntValue() % 7 == 0) x.setValue(x.getIntValue() + 1);
                        r++;
                    }
                } else if (op == 12) r = m.containsValue(v) ? 1 : 0;
                else r = m.getInt(e) + (m.containsKey(e) ? 1000 : 0);
                h = h * 31 + r + m.size();
                if (step % 500 == 0) {
                    for (Object2IntMap.Entry<Integer> x : m.object2IntEntrySet()) h = h * 31 + x.getKey() * 7 + x.getIntValue();
                    h = h * 31 + m.hashCode();
                }
            }
            return h + " " + shown(m);
        });
    }

    static void views() {
        p("o2i empty maps", () -> {
            Object2IntMap<String> e = Object2IntMaps.emptyMap();
            StringBuilder b = new StringBuilder().append(e).append(e.size()).append(e.isEmpty()).append(e.getInt("a")).append(e.containsKey("a")).append(e.containsValue(0)).append(e.getOrDefault("a", 4)).append(e.get("a")).append(e.hashCode()).append(e.defaultReturnValue());
            b.append(' ').append(e.equals(new java.util.HashMap<>())).append(e.equals(Map.of("a", 1))).append(e.equals("")).append(new java.util.HashMap<>().equals(e)).append(e == Object2IntMaps.EMPTY_MAP).append(((Object2IntMaps.EmptyMap<?>) e).clone() == e);
            b.append(' ').append(t(() -> e.put("a", 1))).append(' ').append(t(() -> e.removeInt("a"))).append(' ').append(t(() -> {
                e.defaultReturnValue(3);
                return "set";
            })).append(' ').append(t(() -> {
                e.putAll(Map.of("a", 1));
                return "all";
            })).append(' ').append(t(() -> e.mergeInt("a", 1, (it.unimi.dsi.fastutil.ints.IntBinaryOperator) (x, y) -> x + y))).append(' ').append(t(() -> {
                e.clear();
                return "cleared";
            }));
            b.append(' ').append(e.object2IntEntrySet()).append(e.object2IntEntrySet().size()).append(e.keySet().isEmpty()).append(e.entrySet().isEmpty()).append(Object2IntMaps.fastIterator(e).hasNext());
            int[] calls = {0};
            e.forEach((k, v) -> calls[0]++);
            Object2IntMaps.fastForEach(e, x -> calls[0]++);
            b.append(calls[0]);
            Object2IntSortedMap<String> s = Object2IntSortedMaps.emptyMap();
            b.append(' ').append(s).append(s.comparator()).append(t(s::firstKey)).append(t(s::lastKey)).append(s.headMap("a") == s).append(s.tailMap("a") == s).append(s.subMap("a", "b") == s).append(s == Object2IntSortedMaps.EMPTY_MAP);
            b.append(' ').append(s.object2IntEntrySet() == (Object) ObjectSortedSets.EMPTY_SET).append(s.keySet() == (Object) ObjectSortedSets.EMPTY_SET).append(s.entrySet() == (Object) ObjectSortedSets.EMPTY_SET).append(t(() -> s.keySet().first())).append(t(() -> s.object2IntEntrySet().last()));
            b.append(s.keySet().iterator("a").hasPrevious()).append(s.keySet().headSet("a") == (Object) ObjectSortedSets.EMPTY_SET).append(s.keySet().comparator()).append(s.equals(e)).append(e.equals(s)).append(s.hashCode()).append(Object2IntSortedMaps.fastIterator(s).hasNext());
            b.append(' ').append(t(() -> s.put("a", 1))).append(' ').append(ObjectSortedSets.EMPTY_SET).append(ObjectSortedSets.emptySet().size()).append(((ObjectSortedSets.EmptySet<?>) ObjectSortedSets.EMPTY_SET).clone() == ObjectSortedSets.EMPTY_SET);
            return b;
        });
        p("o2i unmodifiable empty", () -> {
            // Mekanism's digital miner, placed: OverflowAware.EMPTY's map put into the miner's own.
            Object2IntSortedMap<String> v = Object2IntSortedMaps.unmodifiable(Object2IntSortedMaps.emptyMap());
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("kept", 1);
            m.clear();
            m.putAll(v);
            StringBuilder b = new StringBuilder().append(shown(m)).append(m.isEmpty()).append(' ').append(v).append(v.size()).append(v.isEmpty()).append(v.hashCode()).append(v.equals(m)).append(m.equals(v)).append(v.equals(v)).append(v.comparator());
            b.append(' ').append(t(v::firstKey)).append(' ').append(v.keySet()).append(v.keySet().size()).append(v.object2IntEntrySet().iterator().hasNext()).append(t(() -> v.object2IntEntrySet().iterator().next())).append(v.headMap("a")).append(v.headMap("a") == v);
            b.append(' ').append(v.object2IntEntrySet() == v.object2IntEntrySet()).append(v.keySet() == v.keySet()).append(v.entrySet() == (Object) v.object2IntEntrySet()).append(Object2IntMaps.fastIterator(v).hasNext()).append(Object2IntSortedMaps.fastIterator(v).hasNext());
            b.append(' ').append(t(() -> v.put("a", 1))).append(' ').append(t(() -> {
                v.clear();
                return "cleared";
            })).append(' ').append(t(() -> v.mergeInt("a", 1, (it.unimi.dsi.fastutil.ints.IntBinaryOperator) (x, y) -> x + y))).append(' ').append(t(() -> v.keySet().remove("a")));
            return b;
        });
        p("o2i unmodifiable", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("a", 1);
            m.put("b", 2);
            m.put("c", 3);
            m.defaultReturnValue(-1);
            Object2IntSortedMap<String> v = Object2IntSortedMaps.unmodifiable(m);
            StringBuilder b = new StringBuilder().append(v).append(v.size()).append(v.getInt("b")).append(v.getInt("z")).append(v.defaultReturnValue()).append(v.containsKey("c")).append(v.containsValue(3)).append(v.getOrDefault("z", 9)).append(v.get("a")).append(v.get("z"));
            b.append(' ').append(v.hashCode() == m.hashCode()).append(v.equals(m)).append(m.equals(v)).append(v.equals(Map.of("a", 1, "b", 2, "c", 3))).append(v.comparator()).append(v.firstKey()).append(v.lastKey()).append(v.isEmpty());
            int[] called = {0};
            it.unimi.dsi.fastutil.ints.IntBinaryOperator counting = (x, y) -> {
                called[0]++;
                return x + y;
            };
            b.append(' ').append(t(() -> v.put("d", 4))).append(' ').append(t(() -> v.removeInt("a"))).append(' ').append(t(() -> v.mergeInt("a", 5, counting))).append(t(() -> v.mergeInt("z", 5, counting))).append(called[0]);
            b.append(' ').append(t(() -> v.merge("a", 5, (x, y) -> x + y))).append(t(() -> v.computeIfAbsent("z", (String s) -> 1))).append(t(() -> v.putIfAbsent("z", 1))).append(t(() -> v.replace("a", 1))).append(t(() -> v.remove("a", 1)));
            b.append(t(() -> ((Map<String, Integer>) v).computeIfAbsent("z", s -> {
                called[0] += 10;
                return 1;
            }))).append(t(() -> ((Map<String, Integer>) v).put("z", 1))).append(t(() -> ((Map<String, Integer>) v).remove("a"))).append(called[0]);
            b.append(' ').append(t(() -> {
                v.clear();
                return "cleared";
            })).append(t(() -> {
                v.defaultReturnValue(0);
                return "set";
            })).append(t(() -> {
                v.putAll(Map.of("q", 1));
                return "all";
            })).append(t(() -> {
                v.replaceAll((k, x) -> x);
                return "replaced";
            }));
            ObjectSortedSet<Object2IntMap.Entry<String>> es = v.object2IntEntrySet();
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> i = es.iterator();
            Object2IntMap.Entry<String> first = i.next();
            b.append(' ').append(es).append(es.size()).append(es.first()).append(es.last()).append(es.contains(new AbstractMap.SimpleEntry<>("b", 2))).append(es == v.object2IntEntrySet()).append(es.equals(m.object2IntEntrySet())).append(es.hashCode() == m.object2IntEntrySet().hashCode());
            b.append(' ').append(t(() -> es.remove(first))).append(t(() -> es.add(first))).append(t(() -> {
                es.clear();
                return "cleared";
            })).append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ').append(i.next()).append(i.previous()).append(i.previous()).append(i.hasPrevious());
            b.append(' ').append(first.setValue(10)).append(m.getInt("a")).append(v.getInt("a")).append(' ').append(es.iterator(es.last()).previous());
            ObjectIterator<Object2IntMap.Entry<String>> fast = Object2IntMaps.fastIterator(v);
            ObjectBidirectionalIterator<Object2IntMap.Entry<String>> sortedFast = Object2IntSortedMaps.fastIterator(v);
            b.append(' ').append(fast.next() == fast.next()).append(sortedFast.next() == sortedFast.next()).append(t(() -> es.subSet(first, first))).append(' ').append(t(() -> v.headMap("b")));
            StringBuilder each = new StringBuilder();
            v.forEach((k, x) -> each.append(k).append(x));
            Object2IntMaps.fastForEach(v, x -> each.append(x));
            b.append(' ').append(each);
            m.put("d", 4);
            m.removeInt("b");
            b.append(' ').append(v).append(es).append(v.size()).append(v.lastKey());
            return b;
        });
        p("o2i unmodifiable map", () -> {
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("a", 1);
            m.put("b", 2);
            Object2IntMap<String> v = Object2IntMaps.unmodifiable(m);
            it.unimi.dsi.fastutil.objects.ObjectSet<Object2IntMap.Entry<String>> es = v.object2IntEntrySet();
            ObjectIterator<Object2IntMap.Entry<String>> i = es.iterator();
            StringBuilder b = new StringBuilder().append(v).append(es).append(v.size()).append(v.getInt("a")).append(v.equals(m)).append(m.equals(v)).append(v.hashCode() == m.hashCode()).append(es == v.object2IntEntrySet()).append(v.entrySet() == (Object) es);
            b.append(' ').append(i.next()).append(t(() -> {
                i.remove();
                return "removed";
            })).append(i.next()).append(i.hasNext()).append(t(i::next)).append(i instanceof ObjectBidirectionalIterator).append(' ').append(t(() -> v.put("c", 3))).append(t(() -> es.remove(es.iterator().next())));
            StringBuilder each = new StringBuilder();
            i.forEachRemaining(x -> each.append(x));
            es.forEach(x -> each.append(x.getKey()));
            b.append(' ').append(each).append(es.containsAll(m.object2IntEntrySet())).append(es.toArray().length).append(t(() -> es.removeIf(x -> false))).append(t(() -> es.retainAll(java.util.List.of()))).append(t(() -> es.addAll(java.util.List.of())));
            Object2IntMap<String> e = Object2IntMaps.unmodifiable(Object2IntMaps.emptyMap());
            b.append(' ').append(e).append(e.keySet()).append(e.keySet().isEmpty()).append(e.object2IntEntrySet().isEmpty()).append(e.equals(Map.of())).append(e.hashCode());
            return b;
        });
        p("o2i functions", () -> {
            it.unimi.dsi.fastutil.objects.Object2IntFunction<String> f = it.unimi.dsi.fastutil.objects.Object2IntFunctions.EMPTY_FUNCTION;
            Object2IntLinkedOpenHashMap<String> m = new Object2IntLinkedOpenHashMap<>();
            m.put("a", 4);
            it.unimi.dsi.fastutil.objects.Object2IntFunction<String> u = it.unimi.dsi.fastutil.objects.Object2IntFunctions.unmodifiable(m);
            StringBuilder b = new StringBuilder().append(f).append(f.getInt("a")).append(f.containsKey("a")).append(f.size()).append(f.hashCode()).append(f.equals(Object2IntMaps.EMPTY_MAP)).append(f.equals(m)).append(f.getOrDefault("a", 3)).append(f.applyAsInt("a"));
            b.append(' ').append(t(() -> {
                f.defaultReturnValue(1);
                return "set";
            })).append(t(() -> f.put("a", 1))).append(t(() -> f.removeInt("a")));
            b.append(' ').append(u).append(u.getInt("a")).append(u.getInt("b")).append(u.containsKey("a")).append(u.size()).append(u.equals(m)).append(u.hashCode() == m.hashCode()).append(u.get("a")).append(u.getOrDefault("b", 7)).append(u.getOrDefault("b", Integer.valueOf(8))).append(u.applyAsInt("a"));
            b.append(' ').append(t(() -> u.put("b", 1))).append(t(() -> u.removeInt("a"))).append(t(() -> u.put("b", Integer.valueOf(1)))).append(t(() -> u.remove("a"))).append(t(() -> {
                u.clear();
                return "cleared";
            })).append(t(() -> it.unimi.dsi.fastutil.objects.Object2IntFunctions.unmodifiable(null)));
            return b;
        });
    }
}
