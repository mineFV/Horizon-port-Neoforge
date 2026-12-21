package horizonneo.probe;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntArraySet;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.ints.IntIterator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Arrays;
import java.util.function.Supplier;

/** fastutil's IntArraySet: its order, growth, removals, iterator, arrays, of's checks, equality and clone. */
final class IntArraySetProbe {
    private IntArraySetProbe() {}

    /** A subclass that reads the array, to see its length. */
    static final class Peeked extends IntArraySet {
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
        p("int array set made", () -> {
            StringBuilder b = new StringBuilder();
            b.append(new IntArraySet()).append(new IntArraySet(0)).append(new IntArraySet(5)).append(' ');
            b.append(new IntArraySet(new int[] {3, 1, 2})).append(new IntArraySet(new int[] {3, 1, 2}, 2)).append(new IntArraySet(new int[] {7, 7}, 0)).append(' ');
            b.append(t(() -> new IntArraySet(new int[] {1, 2}, 3))).append(' ');
            b.append(t(() -> new IntArraySet(new int[] {1, 2}, 2))).append(' ');
            String negative;
            try {
                new IntArraySet(-1);
                negative = "none";
            } catch (NegativeArraySizeException e) {
                negative = "negative";
            }
            return b.append(negative);
        });
        p("int array set grows", () -> {
            StringBuilder b = new StringBuilder();
            Peeked s = new Peeked();
            b.append(s.state()).append(' ');
            for (int i = 0; i < 9; i++) {
                b.append(s.add(i * 3 - 4)).append(' ').append(s.state()).append(' ');
            }
            b.append(s.add(-4)).append(s.add(20)).append(s.add(21)).append(' ').append(s.state());
            Peeked c = new Peeked(3);
            for (int i = 0; i < 5; i++) c.add(-i);
            return b.append(' ').append(c.state());
        });
        p("int array set removes", () -> {
            StringBuilder b = new StringBuilder();
            Peeked s = new Peeked(4);
            for (int i = 1; i <= 8; i++) s.add(i * 10);
            b.append(s.remove(40)).append(s.state()).append(' ');
            b.append(s.remove(10)).append(s.state()).append(' ');
            b.append(s.remove(80)).append(s.state()).append(' ');
            b.append(s.remove(99)).append(s.rem(20)).append(s.state()).append(' ');
            b.append(s.contains(30)).append(s.contains(20)).append(s.contains(0)).append(' ');
            s.clear();
            b.append(s.state()).append(s.contains(30)).append(s.isEmpty()).append(s.size()).append(' ');
            s.add(5);
            s.add(6);
            b.append(s.state()).append(s.isEmpty());
            b.append(' ').append(s.removeIf((java.util.function.IntPredicate) v -> v == 6)).append(s).append(s.removeIf((java.util.function.IntPredicate) v -> v > 100));
            return b;
        });
        p("int array set iterator", () -> {
            StringBuilder b = new StringBuilder();
            IntArraySet s = new IntArraySet(new int[] {5, -1, 8, 2, 9, 4});
            IntIterator i = s.iterator();
            while (i.hasNext()) b.append(i.nextInt()).append(',');
            b.append(t(i::nextInt)).append(' ');
            i = s.iterator();
            while (i.hasNext()) {
                if (i.nextInt() % 2 == 0) i.remove();
            }
            b.append(s).append(' ');
            IntArraySet k = new IntArraySet(new int[] {1, 2, 3, 4, 5, 6, 7});
            IntIterator j = k.iterator();
            b.append(j.skip(2)).append(j.nextInt()).append(j.skip(0)).append(j.skip(10)).append(j.hasNext()).append(t(() -> j.skip(-3))).append(' ');
            IntIterator m = k.iterator();
            m.nextInt();
            m.remove();
            b.append(m.nextInt()).append(k).append(' ');
            StringBuilder each = new StringBuilder();
            k.forEach((java.util.function.IntConsumer) v -> each.append(v).append('.'));
            IntIterator n = k.iterator();
            n.nextInt();
            n.forEachRemaining((java.util.function.IntConsumer) v -> each.append(v).append(';'));
            return b.append(each).append(' ').append(k.iterator().next());
        });
        p("int array set arrays", () -> {
            StringBuilder b = new StringBuilder();
            IntArraySet e = new IntArraySet(4);
            b.append(e.toIntArray() == IntArrays.EMPTY_ARRAY).append(e.toArray((int[]) null).length).append(' ');
            IntArraySet s = new IntArraySet(new int[] {4, 5, 6, 0, 0}, 3);
            b.append(Arrays.toString(s.toIntArray())).append(Arrays.toString(s.toArray((int[]) null))).append(Arrays.toString(s.toArray(new int[1])));
            int[] big = {9, 9, 9, 9, 9};
            b.append(s.toArray(big) == big).append(Arrays.toString(big)).append(Arrays.toString(s.toIntArray(new int[] {1, 1, 1, 1})));
            Object[] boxed = s.toArray();
            return b.append(Arrays.toString(boxed)).append(boxed.getClass().getSimpleName()).append(Arrays.toString(s.toArray(new Integer[0])));
        });
        p("int array set of", () -> {
            StringBuilder b = new StringBuilder();
            b.append(IntArraySet.of()).append(IntArraySet.of(5)).append(IntArraySet.of(1, 2)).append(IntArraySet.of(3, 1, 2)).append(' ');
            b.append(t(() -> IntArraySet.of(1, 1))).append(' ');
            b.append(t(() -> IntArraySet.of(1, 2, 1))).append(' ');
            b.append(t(() -> IntArraySet.of(4, 5, 6, 5, 4))).append(' ');
            b.append(t(() -> IntArraySet.of(3, 3, 3, 3))).append(' ');
            b.append(IntArraySet.ofUnchecked()).append(IntArraySet.ofUnchecked(1, 1, 2)).append(IntArraySet.ofUnchecked(1, 1, 2).size());
            int[] given = {7, 8};
            IntArraySet shared = IntArraySet.ofUnchecked(given);
            given[0] = 70;
            return b.append(shared).append(shared.add(9)).append(given[0]).append(shared);
        });
        p("int array set from collections", () -> {
            StringBuilder b = new StringBuilder();
            b.append(new IntArraySet(IntArrayList.of(1, 2, 2, 3, 1))).append(' ');
            b.append(new IntArraySet(new java.util.ArrayList<>(java.util.List.of(4, 5, 4, 6)))).append(' ');
            IntOpenHashSet h = new IntOpenHashSet();
            for (int i = 0; i < 12; i++) h.add(i * 37 - 100);
            b.append(new IntArraySet(h)).append(' ');
            b.append(new IntArraySet((java.util.Set<Integer>) new java.util.TreeSet<>(java.util.List.of(9, -3, 4)))).append(' ');
            b.append(new IntArraySet((java.util.Collection<Integer>) new java.util.LinkedHashSet<>(java.util.List.of(2, 8, 2))));
            return b;
        });
        p("int array set equality", () -> {
            StringBuilder b = new StringBuilder();
            IntArraySet s = IntArraySet.of(1, 2, 3);
            IntArraySet r = IntArraySet.of(3, 2, 1);
            IntOpenHashSet h = new IntOpenHashSet();
            h.add(2);
            h.add(3);
            h.add(1);
            b.append(s.equals(r)).append(s.equals(h)).append(h.equals(s)).append(s.equals(new java.util.HashSet<>(java.util.List.of(1, 2, 3)))).append(s.equals(java.util.List.of(1, 2, 3))).append(' ');
            b.append(s.hashCode()).append(' ').append(r.hashCode()).append(' ').append(new IntArraySet().hashCode()).append(' ');
            b.append(s.containsAll(r)).append(s.containsAll(java.util.List.of(1, 4))).append(s.contains((Object) 2)).append(t(() -> s.contains((Object) "2")));
            IntArraySet u = IntArraySet.ofUnchecked(1, 1);
            return b.append(' ').append(u.equals(IntArraySet.of(1, 2))).append(u.hashCode());
        });
        p("int array set clone", () -> {
            StringBuilder b = new StringBuilder();
            IntArraySet s = new IntArraySet(6);
            s.add(1);
            s.add(2);
            IntArraySet c = s.clone();
            c.add(3);
            s.remove(1);
            b.append(s).append(c).append(c.getClass().getSimpleName()).append(' ');
            IntArraySet e = new IntArraySet();
            IntArraySet ec = e.clone();
            ec.add(4);
            return b.append(e).append(ec);
        });
    }
}
