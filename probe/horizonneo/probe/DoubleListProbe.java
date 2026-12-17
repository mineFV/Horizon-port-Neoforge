package horizonneo.probe;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleArrays;
import it.unimi.dsi.fastutil.doubles.DoubleIterator;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * fastutil's DoubleArrayList, as Mekanism's heat capacitors use it and as IntListProbe asks IntArrayList: its array's
 * growth, errors and their texts, boxed methods, iterators, equality, hash, order and texts, with NaN, -0.0 and a NaN
 * of other bits among the doubles. Its spliterator, streams and sorting aren't asked: the stand-in refuses them.
 */
final class DoubleListProbe {
    private DoubleListProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return IntListProbe.t(call);
    }

    static String grown(DoubleArrayList l) {
        return l + "/" + l.elements().length;
    }

    static DoubleArrayList of(double... values) {
        DoubleArrayList l = new DoubleArrayList();
        for (double v : values) l.add(v);
        return l;
    }

    static final double OTHER_NAN = Double.longBitsToDouble(0x7ff8000000000123L);

    static void run() {
        p("double list made", () -> grown(new DoubleArrayList()) + " " + grown(new DoubleArrayList(0)) + " " + grown(new DoubleArrayList(7)) + " " + t(() -> new DoubleArrayList(-3))
                + " " + grown(new DoubleArrayList(List.of(4.5, 5.0, -6.25))) + " " + grown(new DoubleArrayList(of(1, 2))) + " " + grown(new DoubleArrayList(new ArrayList<Double>())));
        p("double list empty arrays", () -> (new DoubleArrayList().elements() == DoubleArrays.DEFAULT_EMPTY_ARRAY) + " " + (new DoubleArrayList(0).elements() == DoubleArrays.EMPTY_ARRAY)
                + " " + (new DoubleArrayList().toDoubleArray() == DoubleArrays.EMPTY_ARRAY) + " " + (new DoubleArrayList(List.of()).elements() == DoubleArrays.EMPTY_ARRAY));
        for (int start : new int[] {-1, 0, 1, 3, 10, 11}) {
            p("double list grows " + start, () -> {
                DoubleArrayList l = start < 0 ? new DoubleArrayList() : new DoubleArrayList(start);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 40; i++) {
                    l.add(i * 0.5);
                    b.append(l.elements().length).append(',');
                }
                return b;
            });
            p("double list capacity " + start, () -> {
                DoubleArrayList l = start < 0 ? new DoubleArrayList() : new DoubleArrayList(start);
                StringBuilder b = new StringBuilder();
                l.ensureCapacity(5);
                b.append(l.elements().length).append(',');
                l.ensureCapacity(12);
                b.append(l.elements().length).append(',');
                l.add(1);
                l.add(2);
                l.trim(1);
                b.append(l.elements().length).append(',');
                l.trim();
                b.append(l.elements().length).append(',');
                l.size(6);
                b.append(grown(l)).append(',');
                l.size(1);
                b.append(grown(l)).append(',');
                l.add(0, 77.5);
                b.append(grown(l));
                return b;
            });
        }
        p("double list index errors", () -> {
            DoubleArrayList l = of(1, 2, 3);
            return t(() -> l.getDouble(3)) + " | " + t(() -> l.getDouble(-1)) + " | " + t(() -> l.set(3, 0)) + " | " + t(() -> l.set(-1, 0)) + " | " + t(() -> l.removeDouble(3)) + " | "
                    + t(() -> l.removeDouble(-2)) + " | " + t(() -> {
                        l.add(4, 0);
                        return l;
                    }) + " | " + t(() -> {
                        l.add(-1, 0);
                        return l;
                    }) + " | " + t(() -> l.listIterator(4)) + " | " + t(() -> l.listIterator(-1)) + " | " + t(() -> l.get(5)) + " | " + t(() -> l.remove(7)) + " | "
                    + t(() -> l.subList(2, 1)) + " | " + (l.subList(0, 3) == l) + " | " + t(() -> new DoubleArrayList().popDouble()) + " | "
                    + t(() -> new DoubleArrayList().topDouble()) + " | " + t(() -> l.peekDouble(3)) + " | " + l;
        });
        p("double list boxed", () -> {
            DoubleArrayList l = of(5, -2, 7.25, 5, 0);
            StringBuilder b = new StringBuilder();
            b.append(l.get(0)).append(' ').append(l.set(1, Double.valueOf(9))).append(' ').append(l.add(Double.valueOf(4))).append(' ').append(l.remove(0)).append(' ').append(l);
            l.add(1, Double.valueOf(6));
            b.append(' ').append(l).append(' ').append(l.remove((Object) 5.0)).append(l.remove((Object) 42.0)).append(l.remove((Object) null)).append(' ').append(t(() -> l.remove((Object) "x")));
            b.append(' ').append(l.contains(7.25)).append(l.contains((Object) 7.25)).append(l.contains((Object) null)).append(l.contains((Object) 8.0)).append(' ').append(t(() -> l.contains((Object) 7)));
            b.append(' ').append(l.indexOf((Object) 7.25)).append(l.lastIndexOf((Object) 4.0)).append(' ').append(t(() -> l.indexOf((Object) null)));
            b.append(' ').append(t(() -> l.add((Double) null))).append(' ').append(java.util.Arrays.toString(l.toArray())).append(' ').append(java.util.Arrays.toString(l.toDoubleArray()));
            l.push(3.5);
            b.append(' ').append(l).append(l.popDouble()).append(l.topDouble()).append(l.peekDouble(1)).append(' ').append(l.pop()).append(l.top()).append(l.peek(0)).append(' ').append(l);
            return b;
        });
        p("double list odd doubles", () -> {
            DoubleArrayList l = of(0.0, -0.0, Double.NaN, OTHER_NAN, 1e-310, Double.POSITIVE_INFINITY);
            StringBuilder b = new StringBuilder();
            b.append(l).append(' ').append(l.indexOf(-0.0)).append(l.indexOf(0.0)).append(l.indexOf(Double.NaN)).append(l.indexOf(OTHER_NAN)).append(l.lastIndexOf(Double.NaN));
            b.append(' ').append(l.contains(Double.NaN)).append(l.contains((Object) Double.NaN)).append(l.contains(-0.0)).append(' ').append(l.hashCode());
            b.append(' ').append(of(Double.NaN).equals(of(Double.NaN))).append(of(Double.NaN).equals(List.of(Double.NaN))).append(of(0.0).equals(of(-0.0))).append(of(0.0).equals(List.of(-0.0)));
            DoubleList asList = of(Double.NaN);
            List<Double> boxed = new ArrayList<>(List.of(Double.NaN));
            b.append(asList.equals(boxed)).append(boxed.equals(asList)).append(' ').append(of(OTHER_NAN).hashCode()).append(' ').append(of(Double.NaN).hashCode()).append(' ').append(of(-0.0).hashCode());
            b.append(' ').append(of(0.0).compareTo(of(-0.0))).append(of(Double.NaN).compareTo(of(1))).append(of(1).compareTo(List.of(Double.NaN)));
            b.append(' ').append(l.rem(Double.NaN)).append(l.rem(-0.0)).append(' ').append(l);
            b.append(' ').append(HashCommon.double2int(OTHER_NAN)).append(' ').append(HashCommon.double2int(-0.0)).append(' ').append(HashCommon.double2int(1.5));
            return b;
        });
        p("double list iterator", () -> {
            DoubleArrayList l = new DoubleArrayList();
            for (int i = 0; i < 12; i++) l.add(i * i - 20.5);
            StringBuilder b = new StringBuilder();
            DoubleListIterator it = l.listIterator(3);
            b.append(it.nextIndex()).append(it.previousIndex()).append(it.previousDouble()).append(it.nextDouble()).append(it.nextDouble()).append(' ');
            it.remove();
            b.append(t(() -> {
                it.remove();
                return "no";
            })).append(' ');
            it.add(100);
            b.append(t(() -> {
                it.set(1);
                return "no";
            })).append(' ').append(it.nextDouble()).append(' ');
            it.set(-5);
            b.append(it.skip(3)).append(it.back(2)).append(' ').append(it.nextIndex()).append(' ');
            it.remove();
            b.append(l).append(' ').append(it.skip(100)).append(it.hasNext()).append(' ').append(t(() -> it.nextDouble())).append(' ').append(it.back(100)).append(it.hasPrevious());
            b.append(' ').append(t(() -> it.previousDouble())).append(' ').append(t(() -> it.skip(-1))).append(' ').append(t(() -> it.back(-1)));
            DoubleListIterator e = l.listIterator(2);
            StringBuilder rest = new StringBuilder();
            e.forEachRemaining((double x) -> rest.append(x).append(','));
            e.remove();
            DoubleListIterator f = l.iterator();
            f.nextDouble();
            f.forEachRemaining((Double x) -> rest.append('<').append(x).append('>'));
            b.append(' ').append(rest).append(' ').append(l).append(' ').append(f.hasNext());
            DoubleIterator g = l.iterator();
            b.append(' ').append(g.skip(2)).append(g.next()).append(' ').append(t(() -> g.skip(-1)));
            java.util.Iterator<Double> h = l.iterator();
            while (h.hasNext()) if (h.next() > 0) h.remove();
            b.append(' ').append(l);
            return b;
        });
        p("double list bulk", () -> {
            DoubleArrayList l = of(1, 2, 3, 4, 5, 6);
            StringBuilder b = new StringBuilder();
            b.append(l.addAll(List.of(7.0, 8.0))).append(l.addAll(new DoubleArrayList())).append(l.addAll(new ArrayList<Double>())).append(' ').append(grown(l));
            b.append(' ').append(l.addAll(2, of(-1, -2))).append(' ').append(grown(l)).append(' ').append(l.addAll(0, List.of(9.0))).append(' ').append(l);
            b.append(' ').append(l.removeAll(List.of(1.0, 9.0, 100.0))).append(l.removeAll(of(2, 2))).append(l.removeAll(List.of())).append(' ').append(l);
            b.append(' ').append(l.retainAll(List.of(-1.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0))).append(l.retainAll(of(3, 4, 5, 6, 7, 8, 9))).append(' ').append(l);
            b.append(' ').append(l.containsAll(List.of(3.0, 4.0))).append(l.containsAll(of(3, 10))).append(l.containsAll(List.of())).append(' ').append(t(() -> l.containsAll(List.of("x"))));
            b.append(' ').append(l.removeIf((Double x) -> x == 4)).append(l.removeIf((java.util.function.DoublePredicate) x -> x > 7)).append(' ').append(l);
            b.append(' ').append(java.util.Arrays.toString(l.toArray(new double[1]))).append(' ').append(java.util.Arrays.toString(l.toArray(new double[] {9, 9, 9, 9, 9, 9, 9})));
            l.clear();
            b.append(' ').append(grown(l)).append(l.isEmpty()).append(l.size());
            return b;
        });
        p("double list texts", () -> {
            DoubleArrayList a = of(3, -1.5, 4), c = of(3, -1.5, 4, 1), d = of(3, 0);
            List<Double> boxed = List.of(3.0, -1.5, 4.0);
            return a + " " + new DoubleArrayList() + " " + a.hashCode() + " " + boxed.hashCode() + " " + new DoubleArrayList().hashCode() + " " + a.equals(boxed) + boxed.equals(a)
                    + a.equals(of(3, -1.5, 4)) + a.equals(c) + a.equals(new ArrayList<>(boxed)) + a.equals(List.of(3f, -1.5f, 4f)) + a.equals("x") + a.equals((Object) null) + " "
                    + a.compareTo(c) + c.compareTo(a) + a.compareTo(d) + d.compareTo(a) + a.compareTo(a) + a.compareTo(boxed) + a.compareTo(List.of(3.0, -1.5)) + new DoubleArrayList().compareTo(List.of());
        });
    }
}
