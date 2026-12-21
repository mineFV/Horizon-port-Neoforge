package horizonneo.probe;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongArrays;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongListIterator;
import it.unimi.dsi.fastutil.longs.LongLists;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * fastutil's LongArrayList, as Mekanism's logistical transporters keep their paths in one, and as DoubleListProbe asks
 * DoubleArrayList: its array's growth, errors and their texts, boxed methods, iterators, equality, hash, order and texts,
 * with the longs' extremes among them; and LongLists.unmodifiable over it (what it answers, the changes it refuses).
 * Its spliterator, streams and sorting aren't asked: the stand-in refuses them.
 */
final class LongListProbe {
    private LongListProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return IntListProbe.t(call);
    }

    static String grown(LongArrayList l) {
        return l + "/" + l.elements().length;
    }

    static LongArrayList of(long... values) {
        LongArrayList l = new LongArrayList();
        for (long v : values) l.add(v);
        return l;
    }

    static void run() {
        p("long list made", () -> grown(new LongArrayList()) + " " + grown(new LongArrayList(0)) + " " + grown(new LongArrayList(7)) + " " + t(() -> new LongArrayList(-3))
                + " " + grown(new LongArrayList(List.of(45L, 50L, -625L))) + " " + grown(new LongArrayList(of(1, 2))) + " " + grown(new LongArrayList(new ArrayList<Long>()))
                + " " + grown(new LongArrayList((LongList) of(3, 4, 5))));
        p("long list empty arrays", () -> (new LongArrayList().elements() == LongArrays.DEFAULT_EMPTY_ARRAY) + " " + (new LongArrayList(0).elements() == LongArrays.EMPTY_ARRAY)
                + " " + (new LongArrayList().toLongArray() == LongArrays.EMPTY_ARRAY) + " " + (new LongArrayList(List.of()).elements() == LongArrays.EMPTY_ARRAY));
        for (int start : new int[] {-1, 0, 1, 3, 10, 11}) {
            p("long list grows " + start, () -> {
                LongArrayList l = start < 0 ? new LongArrayList() : new LongArrayList(start);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 40; i++) {
                    l.add(i * 5L);
                    b.append(l.elements().length).append(',');
                }
                return b;
            });
            p("long list capacity " + start, () -> {
                LongArrayList l = start < 0 ? new LongArrayList() : new LongArrayList(start);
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
                l.add(0, 775);
                b.append(grown(l));
                return b;
            });
        }
        p("long list index errors", () -> {
            LongArrayList l = of(1, 2, 3);
            return t(() -> l.getLong(3)) + " | " + t(() -> l.getLong(-1)) + " | " + t(() -> l.set(3, 0)) + " | " + t(() -> l.set(-1, 0)) + " | " + t(() -> l.removeLong(3)) + " | "
                    + t(() -> l.removeLong(-2)) + " | " + t(() -> {
                        l.add(4, 0);
                        return l;
                    }) + " | " + t(() -> {
                        l.add(-1, 0);
                        return l;
                    }) + " | " + t(() -> l.listIterator(4)) + " | " + t(() -> l.listIterator(-1)) + " | " + t(() -> l.get(5)) + " | " + t(() -> l.remove(7)) + " | "
                    + t(() -> l.subList(2, 1)) + " | " + (l.subList(0, 3) == l) + " | " + t(() -> new LongArrayList().popLong()) + " | "
                    + t(() -> new LongArrayList().topLong()) + " | " + t(() -> l.peekLong(3)) + " | " + t(() -> new LongArrayList().getFirst()) + " | " + l.getFirst() + " | " + l;
        });
        p("long list boxed", () -> {
            LongArrayList l = of(5, -2, 725, 5, 0);
            StringBuilder b = new StringBuilder();
            b.append(l.get(0)).append(' ').append(l.set(1, Long.valueOf(9))).append(' ').append(l.add(Long.valueOf(4))).append(' ').append(l.remove(0)).append(' ').append(l);
            l.add(1, Long.valueOf(6));
            b.append(' ').append(l).append(' ').append(l.remove((Object) 5L)).append(l.remove((Object) 42L)).append(l.remove((Object) null)).append(' ').append(t(() -> l.remove((Object) "x")));
            b.append(' ').append(l.contains(725)).append(l.contains((Object) 725L)).append(l.contains((Object) null)).append(l.contains((Object) 8L)).append(' ').append(t(() -> l.contains((Object) 7)));
            b.append(' ').append(l.indexOf((Object) 725L)).append(l.lastIndexOf((Object) 4L)).append(' ').append(t(() -> l.indexOf((Object) null))).append(' ').append(t(() -> l.indexOf((Object) 4)));
            b.append(' ').append(t(() -> l.add((Long) null))).append(' ').append(java.util.Arrays.toString(l.toArray())).append(' ').append(java.util.Arrays.toString(l.toLongArray()));
            l.push(35);
            b.append(' ').append(l).append(l.popLong()).append(l.topLong()).append(l.peekLong(1)).append(' ').append(l.pop()).append(l.top()).append(l.peek(0)).append(' ').append(l);
            return b;
        });
        p("long list extremes", () -> {
            LongArrayList l = of(0, -1, Long.MIN_VALUE, Long.MAX_VALUE, 1L << 32, -(1L << 32), 0xFFFFFFFFL);
            StringBuilder b = new StringBuilder();
            b.append(l).append(' ').append(l.indexOf(-1)).append(l.indexOf(Long.MIN_VALUE)).append(l.indexOf(0xFFFFFFFFL)).append(l.lastIndexOf(1L << 32)).append(' ').append(l.hashCode());
            b.append(' ').append(of(Long.MIN_VALUE).hashCode()).append(' ').append(of(-1).hashCode()).append(' ').append(of(1L << 32).hashCode()).append(' ').append(List.of(Long.MIN_VALUE, -1L).hashCode());
            b.append(' ').append(of(Long.MIN_VALUE).compareTo(of(Long.MAX_VALUE))).append(of(-1).compareTo(of(0))).append(of(0).compareTo(List.of(Long.MIN_VALUE)));
            b.append(' ').append(of(5).equals(List.of(5L))).append(List.of(5L).equals(of(5))).append(of(5).equals(List.of(5))).append(of(5).equals(of(5)));
            b.append(' ').append(l.rem(Long.MAX_VALUE)).append(l.rem(12)).append(' ').append(l);
            b.append(' ').append(HashCommon.long2int(Long.MIN_VALUE)).append(' ').append(HashCommon.long2int(-1)).append(' ').append(HashCommon.long2int(0x123456789L));
            return b;
        });
        p("long list iterator", () -> {
            LongArrayList l = new LongArrayList();
            for (int i = 0; i < 12; i++) l.add(i * i - 20L);
            StringBuilder b = new StringBuilder();
            LongListIterator it = l.listIterator(3);
            b.append(it.nextIndex()).append(it.previousIndex()).append(it.previousLong()).append(it.nextLong()).append(it.nextLong()).append(' ');
            it.remove();
            b.append(t(() -> {
                it.remove();
                return "no";
            })).append(' ');
            it.add(100);
            b.append(t(() -> {
                it.set(1);
                return "no";
            })).append(' ').append(it.nextLong()).append(' ');
            it.set(-5);
            b.append(it.skip(3)).append(it.back(2)).append(' ').append(it.nextIndex()).append(' ');
            it.remove();
            b.append(l).append(' ').append(it.skip(100)).append(it.hasNext()).append(' ').append(t(() -> it.nextLong())).append(' ').append(it.back(100)).append(it.hasPrevious());
            b.append(' ').append(t(() -> it.previousLong())).append(' ').append(t(() -> it.skip(-1))).append(' ').append(t(() -> it.back(-1)));
            LongListIterator e = l.listIterator(2);
            StringBuilder rest = new StringBuilder();
            e.forEachRemaining((long x) -> rest.append(x).append(','));
            e.remove();
            LongListIterator f = l.iterator();
            f.nextLong();
            f.forEachRemaining((Long x) -> rest.append('<').append(x).append('>'));
            b.append(' ').append(rest).append(' ').append(l).append(' ').append(f.hasNext());
            LongIterator g = l.iterator();
            b.append(' ').append(g.skip(2)).append(g.next()).append(' ').append(t(() -> g.skip(-1)));
            java.util.Iterator<Long> h = l.iterator();
            while (h.hasNext()) if (h.next() > 0) h.remove();
            b.append(' ').append(l);
            return b;
        });
        p("long list bulk", () -> {
            LongArrayList l = of(1, 2, 3, 4, 5, 6);
            StringBuilder b = new StringBuilder();
            b.append(l.addAll(List.of(7L, 8L))).append(l.addAll(new LongArrayList())).append(l.addAll(new ArrayList<Long>())).append(' ').append(grown(l));
            b.append(' ').append(l.addAll(2, of(-1, -2))).append(' ').append(grown(l)).append(' ').append(l.addAll(0, List.of(9L))).append(' ').append(l);
            b.append(' ').append(l.addAll((LongList) of(10, 11))).append(' ').append(grown(l));
            b.append(' ').append(l.removeAll(List.of(1L, 9L, 100L))).append(l.removeAll(of(2, 2))).append(l.removeAll(List.of())).append(' ').append(l);
            b.append(' ').append(l.retainAll(List.of(-1L, 3L, 4L, 5L, 6L, 7L, 8L))).append(l.retainAll(of(3, 4, 5, 6, 7, 8, 9))).append(' ').append(l);
            b.append(' ').append(l.containsAll(List.of(3L, 4L))).append(l.containsAll(of(3, 10))).append(l.containsAll(List.of())).append(' ').append(t(() -> l.containsAll(List.of("x"))));
            b.append(' ').append(l.removeIf((Long x) -> x == 4)).append(l.removeIf((java.util.function.LongPredicate) x -> x > 7)).append(' ').append(l);
            b.append(' ').append(java.util.Arrays.toString(l.toArray(new long[1]))).append(' ').append(java.util.Arrays.toString(l.toArray(new long[] {9, 9, 9, 9, 9, 9, 9})));
            l.clear();
            b.append(' ').append(grown(l)).append(l.isEmpty()).append(l.size());
            return b;
        });
        p("long list texts", () -> {
            LongArrayList a = of(3, -15, 4), c = of(3, -15, 4, 1), d = of(3, 0);
            List<Long> boxed = List.of(3L, -15L, 4L);
            return a + " " + new LongArrayList() + " " + a.hashCode() + " " + boxed.hashCode() + " " + new LongArrayList().hashCode() + " " + a.equals(boxed) + boxed.equals(a)
                    + a.equals(of(3, -15, 4)) + a.equals(c) + a.equals(new ArrayList<>(boxed)) + a.equals(List.of(3, -15, 4)) + a.equals("x") + a.equals((Object) null) + " "
                    + a.compareTo(c) + c.compareTo(a) + a.compareTo(d) + d.compareTo(a) + a.compareTo(a) + a.compareTo(boxed) + a.compareTo(List.of(3L, -15L)) + new LongArrayList().compareTo(List.of());
        });
        p("long list unmodifiable", () -> {
            LongArrayList l = of(7, -3, 7, 12);
            LongList u = LongLists.unmodifiable(l);
            StringBuilder b = new StringBuilder();
            b.append(u).append(' ').append(u.getLong(1)).append(u.get(3)).append(u.size()).append(u.isEmpty()).append(u.indexOf(7)).append(u.lastIndexOf(7)).append(u.indexOf((Object) 12L));
            b.append(u.contains(-3)).append(u.contains((Object) 4L)).append(' ').append(u.hashCode() == l.hashCode()).append(u.equals(l)).append(l.equals(u)).append(u.equals(u))
                    .append(u.equals(of(7, -3, 7, 12))).append(u.equals(List.of(7L, -3L, 7L, 12L))).append(u.equals(of(7))).append(' ').append(u.compareTo(of(7, -3, 8)));
            b.append(' ').append(u instanceof java.util.RandomAccess).append(LongLists.unmodifiable(LongLists.unmodifiable(l)) instanceof java.util.RandomAccess).append(' ').append(u.getFirst());
            b.append(' ').append(t(() -> u.add(1))).append(" | ").append(t(() -> u.set(0, 1))).append(" | ").append(t(() -> u.removeLong(0))).append(" | ").append(t(() -> u.rem(7)))
                    .append(" | ").append(t(() -> u.remove((Object) 7L))).append(" | ").append(t(() -> {
                        u.clear();
                        return "no";
                    })).append(" | ").append(t(() -> u.addAll(List.of(1L)))).append(" | ").append(t(() -> u.addAll(0, of(1)))).append(" | ").append(t(() -> {
                        u.add(0, 5);
                        return "no";
                    })).append(" | ").append(t(() -> u.remove(0)));
            LongListIterator i = u.listIterator(1);
            b.append(' ').append(i.nextLong()).append(i.previousIndex()).append(i.hasPrevious()).append(' ').append(t(() -> {
                i.remove();
                return "no";
            })).append(" | ").append(t(() -> {
                i.set(3);
                return "no";
            })).append(" | ").append(t(() -> {
                i.add(3);
                return "no";
            }));
            LongIterator j = u.iterator();
            StringBuilder seen = new StringBuilder();
            while (j.hasNext()) seen.append(j.nextLong()).append(',');
            b.append(' ').append(seen).append(' ').append(java.util.Arrays.toString(u.toLongArray())).append(' ').append(u.subList(0, 4));
            l.add(99);
            b.append(' ').append(u).append(u.size());
            return b;
        });
    }
}
