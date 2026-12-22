package horizonneo.probe;

import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectSpliterator;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

/**
 * fastutil's ObjectArraySet (its order, growth, removals, iterator, spliterator, arrays, of's checks, equality, clone)
 * and its set by identity, ReferenceOpenHashSet, beside the object set of keys whose hash is their identity's.
 */
final class ObjectSetsProbe {
    private ObjectSetsProbe() {}

    /** A subclass that reads the array, to see its length. */
    static final class Peeked extends ObjectArraySet<Object> {
        Peeked(int capacity) {
            super(capacity);
        }

        Peeked() {}

        String state() {
            return size + "/" + a.length + Arrays.toString(a);
        }
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    static void run() {
        arrays();
        references();
    }

    private static void arrays() {
        p("object array set made", () -> {
            StringBuilder b = new StringBuilder();
            b.append(new ObjectArraySet<>()).append(new ObjectArraySet<>(0)).append(new ObjectArraySet<>(5)).append(' ');
            b.append(new ObjectArraySet<String>(new Object[] {"c", "a", "b"})).append(new ObjectArraySet<String>(new Object[] {"c", "a", "b"}, 2)).append(new ObjectArraySet<String>(new Object[] {"x", "x"}, 0)).append(' ');
            b.append(t(() -> new ObjectArraySet<String>(new Object[] {"a", "b"}, 3))).append(' ');
            b.append(t(() -> new ObjectArraySet<String>(new Object[] {"a", null}, 2))).append(' ');
            String negative;
            try {
                new ObjectArraySet<String>(-1);
                negative = "none";
            } catch (NegativeArraySizeException e) {
                negative = "negative";
            }
            return b.append(negative);
        });
        p("object array set grows", () -> {
            StringBuilder b = new StringBuilder();
            Peeked s = new Peeked();
            b.append(s.state()).append(' ');
            for (int i = 0; i < 9; i++) b.append(s.add(i % 2 == 0 ? "k" + i : (Object) i)).append(' ').append(s.state()).append(' ');
            b.append(s.add(new String("k4"))).append(s.add(5)).append(s.add(5L)).append(s.add(null)).append(s.add(null)).append(' ').append(s.state());
            Peeked c = new Peeked(3);
            for (int i = 0; i < 5; i++) c.add(-i);
            return b.append(' ').append(c.state());
        });
        p("object array set removes", () -> {
            StringBuilder b = new StringBuilder();
            Peeked s = new Peeked(4);
            for (int i = 1; i <= 8; i++) s.add(i == 5 ? null : "e" + i);
            b.append(s.remove("e4")).append(s.state()).append(' ');
            b.append(s.remove(new String("e1"))).append(s.state()).append(' ');
            b.append(s.remove(null)).append(s.remove(null)).append(s.state()).append(' ');
            b.append(s.remove("e8")).append(s.remove("e9")).append(s.remove(3)).append(s.state()).append(' ');
            b.append(s.contains("e3")).append(s.contains("e4")).append(s.contains(null)).append(' ');
            s.clear();
            b.append(s.state()).append(s.contains("e3")).append(s.isEmpty()).append(s.size()).append(' ');
            s.add("x");
            s.add("y");
            b.append(s.state()).append(s.isEmpty()).append(' ');
            b.append(s.removeIf("y"::equals)).append(s).append(s.removeIf("z"::equals)).append(s.state()).append(' ');
            s.addAll(List.of("a", "x", "b", "c"));
            b.append(s.retainAll(List.of("c", "x"))).append(s.state()).append(s.removeAll(List.of("q", "x"))).append(s.state()).append(s.addAll(List.of("c")));
            return b;
        });
        p("object array set iterator", () -> {
            StringBuilder b = new StringBuilder();
            Peeked s = new Peeked(3);
            for (int i = 0; i < 6; i++) s.add("e" + i);
            ObjectIterator<Object> i = s.iterator();
            while (i.hasNext()) b.append(i.next()).append(',');
            b.append(t(i::next)).append(' ');
            i = s.iterator();
            int k = 0;
            while (i.hasNext()) {
                Object e = i.next();
                if (k++ % 2 == 0) i.remove();
                else b.append(e).append(';');
            }
            b.append(s.state()).append(' ');
            ObjectArraySet<Integer> o = new ObjectArraySet<>(new Object[] {1, 2, 3, 4, 5, 6, 7});
            ObjectIterator<Integer> j = o.iterator();
            b.append(j.skip(2)).append(j.next()).append(j.skip(0)).append(j.skip(10)).append(j.hasNext()).append(t(() -> j.skip(-3))).append(' ');
            ObjectIterator<Integer> m = o.iterator();
            m.next();
            m.remove();
            b.append(m.next()).append(o).append(' ');
            StringBuilder each = new StringBuilder();
            o.forEach(v -> each.append(v).append('.'));
            ObjectIterator<Integer> n = o.iterator();
            n.next();
            n.forEachRemaining(v -> each.append(v).append(';'));
            return b.append(each).append(' ').append(o.iterator().next());
        });
        p("object array set spliterator", () -> {
            StringBuilder b = new StringBuilder();
            ObjectArraySet<Integer> s = new ObjectArraySet<>(new Object[] {1, 2, 3, 4, 5, 6, 7});
            ObjectSpliterator<Integer> i = s.spliterator();
            b.append(i.characteristics()).append(' ').append(i.estimateSize()).append(i.getExactSizeIfKnown()).append(' ');
            s.add(8);
            b.append(i.estimateSize()).append(i.tryAdvance(b::append)).append(' ');
            java.util.Spliterator<Integer> first = i.trySplit();
            b.append(first.estimateSize()).append('/').append(i.estimateSize()).append(' ');
            s.add(9);
            b.append(first.estimateSize()).append('/').append(i.estimateSize()).append(' ');
            java.util.Spliterator<Integer> less = first.trySplit();
            b.append(less == null).append(' ');
            first.forEachRemaining(v -> b.append(v).append(','));
            b.append(first.tryAdvance(v -> b.append("no"))).append(' ');
            java.util.Spliterator<Integer> half = i.trySplit();
            half.forEachRemaining(v -> b.append(v).append('.'));
            i.forEachRemaining(v -> b.append(v).append(';'));
            b.append(i.estimateSize()).append(' ');
            b.append(new ObjectArraySet<>().spliterator().trySplit()).append(new ObjectArraySet<>().spliterator().estimateSize()).append(' ');
            return b.append(s.stream().map(v -> v * 2).toList()).append(s.stream().filter(v -> v > 6).count());
        });
        p("object array set arrays", () -> {
            StringBuilder b = new StringBuilder();
            ObjectArraySet<String> e = new ObjectArraySet<>(4);
            b.append(e.toArray() == it.unimi.dsi.fastutil.objects.ObjectArrays.EMPTY_ARRAY).append(e.toArray((Object[]) null).length).append(' ');
            ObjectArraySet<String> s = new ObjectArraySet<>(new Object[] {"a", "b", "c", null, null}, 3);
            b.append(Arrays.toString(s.toArray())).append(s.toArray().getClass().getSimpleName()).append(Arrays.toString(s.toArray((Object[]) null)));
            String[] small = s.toArray(new String[1]);
            b.append(small.getClass().getSimpleName()).append(Arrays.toString(small));
            Object[] big = {"9", "9", "9", "9", "9"};
            b.append(s.toArray(big) == big).append(Arrays.toString(big)).append(Arrays.toString(s.toArray(new CharSequence[3])));
            return b.append(t(() -> s.toArray(new Integer[1])).startsWith("ArrayStoreException"));
        });
        p("object array set of", () -> {
            StringBuilder b = new StringBuilder();
            b.append(ObjectArraySet.of()).append(ObjectArraySet.of("a")).append(ObjectArraySet.of("a", "b")).append(ObjectArraySet.of("c", "a", "b")).append(ObjectArraySet.of((Object) null)).append(' ');
            b.append(t(() -> ObjectArraySet.of("a", new String("a")))).append(' ').append(t(() -> ObjectArraySet.of(null, null))).append(' ');
            b.append(t(() -> ObjectArraySet.of("a", "b", "a"))).append(' ').append(t(() -> ObjectArraySet.of(4, 5, 6, 5, 4))).append(' ').append(t(() -> ObjectArraySet.of(null, 1, null))).append(' ');
            b.append(ObjectArraySet.ofUnchecked()).append(ObjectArraySet.ofUnchecked("a", "a", "b")).append(ObjectArraySet.ofUnchecked("a", "a", "b").size());
            String[] given = {"x", "y"};
            ObjectArraySet<String> shared = ObjectArraySet.ofUnchecked(given);
            given[0] = "z";
            return b.append(shared).append(shared.add("w")).append(given[0]).append(shared);
        });
        p("object array set from collections", () -> {
            StringBuilder b = new StringBuilder();
            b.append(new ObjectArraySet<>(new ArrayList<>(List.of("d", "e", "d", "f")))).append(' ');
            ObjectOpenHashSet<Integer> h = new ObjectOpenHashSet<>();
            for (int i = 0; i < 12; i++) h.add(i * 37 - 100);
            b.append(new ObjectArraySet<>(h)).append(new ObjectArraySet<>((it.unimi.dsi.fastutil.objects.ObjectCollection<Integer>) h)).append(' ');
            b.append(new ObjectArraySet<>((java.util.Set<String>) new java.util.TreeSet<>(List.of("n", "m", "o")))).append(' ');
            return b.append(new ObjectArraySet<>((java.util.Collection<Integer>) new java.util.LinkedHashSet<>(List.of(2, 8, 2))));
        });
        p("object array set equality", () -> {
            StringBuilder b = new StringBuilder();
            ObjectArraySet<Object> s = ObjectArraySet.of("a", "b", null);
            ObjectArraySet<Object> r = ObjectArraySet.of(null, "b", "a");
            ObjectOpenHashSet<Object> h = new ObjectOpenHashSet<>(s);
            b.append(s.equals(r)).append(s.equals(h)).append(h.equals(s)).append(s.equals(new java.util.HashSet<>(s))).append(s.equals(new ArrayList<>(s))).append(s.equals(null)).append(' ');
            b.append(s.hashCode()).append(' ').append(r.hashCode()).append(' ').append(new ObjectArraySet<>().hashCode()).append(' ');
            b.append(s.containsAll(r)).append(s.containsAll(List.of("a", "c"))).append(' ');
            ObjectArraySet<String> u = ObjectArraySet.ofUnchecked("a", "a");
            b.append(u.equals(ObjectArraySet.of("a", "b"))).append(u.hashCode()).append(' ');
            ObjectArraySet<Object> self = new ObjectArraySet<>();
            self.add("in");
            self.add(self);
            return b.append(self);
        });
        p("object array set clone", () -> {
            StringBuilder b = new StringBuilder();
            ObjectArraySet<String> s = new ObjectArraySet<>(6);
            s.add("a");
            s.add("b");
            ObjectArraySet<String> c = s.clone();
            c.add("c");
            s.remove("a");
            b.append(s).append(c).append(c.getClass().getSimpleName()).append(' ');
            ObjectArraySet<String> e = new ObjectArraySet<>(), ec = e.clone();
            ec.add("d");
            return b.append(e).append(ec);
        });
    }

    /** The object set's element for a set by identity's: null as it is. */
    private static Object same(Object k) {
        return FastutilProbe.same(k);
    }

    /** Whether the two sets read the same: text, both ways of going through it, hash, size. */
    private static String alike(ReferenceOpenHashSet<Object> r, ObjectOpenHashSet<Object> o) {
        StringBuilder re = new StringBuilder(), oe = new StringBuilder(), rn = new StringBuilder(), on = new StringBuilder();
        r.forEach(k -> re.append(k).append('|'));
        o.forEach(k -> oe.append(k).append('|'));
        for (Object k : r) rn.append(k).append('|');
        for (Object k : o) on.append(k).append('|');
        return r.toString().equals(o.toString()) + " " + re.toString().equals(oe.toString()) + " " + rn.toString().equals(on.toString()) + " " + re.toString().equals(rn.toString()) + " "
                + (r.hashCode() == o.hashCode()) + " " + r.size() + " " + o.size();
    }

    private static void references() {
        for (int n : new int[] {0, 1, 5, 13, 25, 100, 300}) {
            p("reference set " + n, () -> {
                ReferenceOpenHashSet<Object> r = new ReferenceOpenHashSet<>();
                ObjectOpenHashSet<Object> o = new ObjectOpenHashSet<>();
                Object[] keys = new Object[n];
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < n; i++) {
                    keys[i] = new String("k" + i % 7);
                    b.append(r.add(keys[i])).append(o.add(same(keys[i])));
                }
                b.append(' ').append(alike(r, o));
                for (int i = 0; i < n; i += 3) b.append(r.remove(keys[i])).append(o.remove(same(keys[i]))).append(r.remove(keys[i]));
                b.append(' ').append(alike(r, o)).append(' ').append(r.contains(new String("k1"))).append(r.remove(new String("k1")));
                if (n > 2) b.append(r.contains(keys[2])).append(r.add(keys[2])).append(r.contains(keys[0]));
                return b;
            });
        }
        p("reference set shrink", () -> {
            ReferenceOpenHashSet<Object> r = new ReferenceOpenHashSet<>(4);
            ObjectOpenHashSet<Object> o = new ObjectOpenHashSet<>(4);
            Object[] keys = new Object[200];
            for (int i = 0; i < keys.length; i++) {
                keys[i] = new Object();
                r.add(keys[i]);
                o.add(same(keys[i]));
            }
            String grown = alike(r, o);
            for (int i = 0; i < keys.length - 3; i++) {
                r.remove(keys[i]);
                o.remove(same(keys[i]));
            }
            String shrunk = alike(r, o);
            boolean trimmed = r.trim();
            o.trim();
            String after = alike(r, o);
            r.ensureCapacity(500);
            o.ensureCapacity(500);
            return grown + " | " + shrunk + " | " + trimmed + after + " | " + alike(r, o);
        });
        for (int every : new int[] {2, 3, 5}) {
            p("reference set iterator remove " + every, () -> {
                ReferenceOpenHashSet<Object> r = new ReferenceOpenHashSet<>();
                ObjectOpenHashSet<Object> o = new ObjectOpenHashSet<>();
                for (int i = 0; i < 60; i++) {
                    Object k = i % 10 == 0 ? null : new String("k" + i % 9);
                    r.add(k);
                    o.add(same(k));
                }
                StringBuilder rs = new StringBuilder(), os = new StringBuilder();
                int k = 0;
                for (ObjectIterator<Object> it = r.iterator(); it.hasNext();) {
                    rs.append(it.next()).append(',');
                    if (k++ % every == 0) it.remove();
                }
                k = 0;
                for (ObjectIterator<Object> it = o.iterator(); it.hasNext();) {
                    os.append(it.next()).append(',');
                    if (k++ % every == 0) it.remove();
                }
                return rs.toString().equals(os.toString()) + " " + alike(r, o) + " " + r.contains(null);
            });
        }
        p("reference set null and more", () -> {
            Object a = new String("a"), b2 = new String("b"), c = new String("c");
            ReferenceOpenHashSet<Object> s = new ReferenceOpenHashSet<>();
            StringBuilder b = new StringBuilder();
            b.append(s.isEmpty()).append(s.add(null)).append(s.add(null)).append(s.contains(null)).append(s).append(s.remove(null)).append(s.remove(null)).append(s.isEmpty()).append(s.size()).append(' ');
            b.append(s.add(a)).append(s.add(a)).append(s.add(new String("a"))).append(s.size()).append(s).append(s.contains("a")).append(s.contains(a)).append(' ');
            s.clear();
            b.append(s).append(s.size()).append(s.contains(a)).append(' ');
            b.append(s.addAll(Arrays.asList(a, b2, a, null))).append(s.size()).append(s.containsAll(Arrays.asList(null, a, b2))).append(s.containsAll(List.of(new String("a")))).append(' ');
            b.append(s.retainAll(new ReferenceOpenHashSet<>(new Object[] {a, c}))).append(s.size()).append(s.contains(a)).append(s.contains(b2)).append(' ');
            b.append(s.removeAll(List.of(a))).append(s.isEmpty()).append(' ');
            ObjectIterator<Object> i = s.iterator();
            b.append(t(i::next)).append(t(() -> {
                new ReferenceOpenHashSet<>(List.of("x")).iterator().remove();
                return "no";
            })).append(' ');
            b.append(t(() -> new ReferenceOpenHashSet<>(4, 1.5f))).append(' ').append(t(() -> new ReferenceOpenHashSet<>(-1)));
            return b;
        });
        p("reference set made", () -> {
            Object a = new String("a"), b2 = new String("b"), c = new String("c");
            StringBuilder b = new StringBuilder();
            b.append(ReferenceOpenHashSet.of()).append(ReferenceOpenHashSet.of(a)).append(ReferenceOpenHashSet.of(a, b2).size()).append(ReferenceOpenHashSet.of(a, b2, c).size()).append(ReferenceOpenHashSet.of(a, b2, c, new String("a")).size()).append(' ');
            b.append(t(() -> ReferenceOpenHashSet.of(a, a))).append(' ').append(t(() -> ReferenceOpenHashSet.of(a, b2, a))).append(' ').append(t(() -> ReferenceOpenHashSet.of(a, b2, c, b2))).append(' ');
            b.append(new ReferenceOpenHashSet<>(new Object[] {a, a, b2}).size()).append(new ReferenceOpenHashSet<>(new Object[] {a, b2, c, c}, 1, 3).size()).append(new ReferenceOpenHashSet<>(List.of(a, b2).iterator()).size()).append(' ');
            b.append(t(() -> new ReferenceOpenHashSet<>(new Object[] {a}, -1, 1))).append(' ').append(t(() -> new ReferenceOpenHashSet<>(new Object[] {a}, 0, -1))).append(' ').append(t(() -> new ReferenceOpenHashSet<>(new Object[] {a}, 0, 2)));
            return b;
        });
        p("reference set equality and clone", () -> {
            Object a = new String("a"), b2 = new String("b");
            ReferenceOpenHashSet<Object> s = ReferenceOpenHashSet.of(a, b2), same = ReferenceOpenHashSet.of(b2, a), other = ReferenceOpenHashSet.of(a, new String("b"));
            StringBuilder b = new StringBuilder();
            b.append(s.equals(same)).append(s.hashCode() == same.hashCode()).append(s.equals(other)).append(s.equals(java.util.Set.of(a, b2))).append(s.equals(java.util.Set.of(a, "b"))).append(s.equals(List.of(a, b2))).append(java.util.Set.of(a, "b").equals(s)).append(' ');
            b.append(s.hashCode() == System.identityHashCode(a) + System.identityHashCode(b2)).append(' ');
            ReferenceOpenHashSet<Object> c = s.clone();
            c.remove(a);
            b.append(c).append(s.size()).append(c.size()).append(' ');
            return b.append(s.stream().filter(k -> k == a).count()).append(s.spliterator().estimateSize()).append(s.toArray().length).append(s.toArray(new Object[0]).length);
        });
    }
}
