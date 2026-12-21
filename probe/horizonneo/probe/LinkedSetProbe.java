package horizonneo.probe;

import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.function.Supplier;

/**
 * fastutil's linked open hash set (Mekanism's fluidic plenisher keeps its nodes in one: added, gone through in order,
 * removed by removeAll): its order through additions, removals (each slot shifted back and its links following it),
 * growing and shrinking tables, both ways through its iterator, removals through the iterator, the null element; and
 * the open sets' clones, which keep their smallest table.
 */
final class LinkedSetProbe {
    private LinkedSetProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    /** What a set is: its text, size, hash, first and last, and its elements each way. */
    static String shown(ObjectLinkedOpenHashSet<?> s) {
        StringBuilder b = new StringBuilder().append(s).append(' ').append(s.size()).append(' ').append(s.hashCode()).append(' ').append(t(s::first)).append(' ').append(t(s::last)).append(" <");
        ObjectListIterator<?> i = s.iterator();
        while (i.hasNext()) i.next();
        while (i.hasPrevious()) b.append(i.previous()).append(',');
        return b.append('>').toString();
    }

    /** Keys whose hashes collide in a small table, so that removals shift them back. */
    static FastutilProbe.Keyed k(int hash, String name) {
        return new FastutilProbe.Keyed(hash, name);
    }

    static void run() {
        p("linked set empty", () -> shown(new ObjectLinkedOpenHashSet<String>()) + " " + new ObjectLinkedOpenHashSet<String>().isEmpty() + " " + new ObjectLinkedOpenHashSet<String>().comparator()
                + " " + t(() -> new ObjectLinkedOpenHashSet<String>().removeFirst()) + " " + t(() -> new ObjectLinkedOpenHashSet<String>().iterator().next()));
        p("linked set add", () -> {
            ObjectLinkedOpenHashSet<String> s = new ObjectLinkedOpenHashSet<>();
            StringBuilder b = new StringBuilder();
            for (String e : new String[] {"q", "w", "e", "r", "w", "t", "q", "y"}) b.append(s.add(e));
            return b + " " + shown(s) + " " + s.contains("e") + s.contains("z") + s.contains(null) + " " + s.get("r") + " " + s.get("z") + " " + s.addOrGet("t") + s.addOrGet("u") + " " + shown(s);
        });
        p("linked set null", () -> {
            ObjectLinkedOpenHashSet<String> s = new ObjectLinkedOpenHashSet<>();
            StringBuilder b = new StringBuilder().append(s.add("a")).append(s.add(null)).append(s.add("b")).append(s.add(null)).append(' ').append(shown(s)).append(' ').append(s.contains(null)).append(s.get(null));
            b.append(' ').append(s.remove(null)).append(s.remove(null)).append(' ').append(shown(s)).append(' ').append(s.add(null)).append(' ').append(shown(s));
            b.append(' ').append(s.removeLast()).append(' ').append(shown(s)).append(' ').append(s.add(null)).append(s.removeFirst()).append(s.removeFirst()).append(' ').append(shown(s));
            b.append(' ').append(t(() -> s.iterator(null).hasPrevious())).append(' ').append(s.add(null)).append(' ');
            ObjectListIterator<String> i = s.iterator(null);
            b.append(i.hasNext()).append(i.hasPrevious()).append(t(i::next)).append(i.previousIndex()).append(i.nextIndex());
            return b;
        });
        p("linked set collisions", () -> {
            ObjectLinkedOpenHashSet<FastutilProbe.Keyed> s = new ObjectLinkedOpenHashSet<>();
            FastutilProbe.Keyed[] keys = new FastutilProbe.Keyed[12];
            for (int i = 0; i < keys.length; i++) keys[i] = k(i % 3 == 0 ? 7 : i % 3 == 1 ? 23 : 16 * i + 7, "k" + i);
            for (FastutilProbe.Keyed key : keys) s.add(key);
            StringBuilder b = new StringBuilder().append(shown(s));
            for (int i : new int[] {0, 4, 9, 1, 11, 6}) b.append(" -").append(i).append(s.remove(keys[i])).append(' ').append(shown(s));
            for (int i : new int[] {0, 9, 1}) b.append(" +").append(i).append(s.add(keys[i])).append(' ').append(shown(s));
            return b;
        });
        p("linked set grow shrink", () -> {
            ObjectLinkedOpenHashSet<Integer> s = new ObjectLinkedOpenHashSet<>();
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 200; i++) s.add(i * 37 % 211);
            b.append(shown(s)).append(' ');
            for (int i = 0; i < 190; i++) s.remove(i * 37 % 211);
            b.append(shown(s)).append(' ');
            for (int i = 0; i < 6; i++) b.append(s.removeFirst()).append(s.removeLast()).append(',');
            return b.append(' ').append(shown(s));
        });
        p("linked set iterator", () -> {
            ObjectLinkedOpenHashSet<String> s = new ObjectLinkedOpenHashSet<>(java.util.List.of("a", "b", "c", "d", "e"));
            ObjectListIterator<String> i = s.iterator();
            StringBuilder b = new StringBuilder().append(t(i::previous)).append(i.nextIndex()).append(i.previousIndex()).append(' ').append(i.next()).append(i.next()).append(i.previous()).append(i.nextIndex()).append(i.previousIndex());
            b.append(' ').append(t(() -> {
                i.remove();
                return "removed";
            })).append(' ').append(t(() -> {
                i.remove();
                return "again";
            })).append(' ').append(shown(s)).append(' ').append(i.next()).append(i.nextIndex());
            ObjectListIterator<String> j = s.iterator("c");
            b.append(' ').append(j.nextIndex()).append(j.previousIndex()).append(j.next()).append(j.previous()).append(j.previous());
            ObjectListIterator<String> last = s.iterator("e");
            b.append(' ').append(last.hasNext()).append(last.nextIndex()).append(last.previous()).append(' ').append(t(() -> s.iterator("z"))).append(' ').append(t(() -> new ObjectLinkedOpenHashSet<String>().iterator("z")));
            int[] seen = {0};
            ObjectListIterator<String> r = s.iterator();
            r.next();
            r.forEachRemaining(x -> seen[0]++);
            b.append(' ').append(seen[0]).append(r.hasNext()).append(r.nextIndex()).append(r.previous());
            return b;
        });
        p("linked set iterator remove", () -> {
            ObjectLinkedOpenHashSet<FastutilProbe.Keyed> s = new ObjectLinkedOpenHashSet<>();
            for (int i = 0; i < 10; i++) s.add(k(i % 2 == 0 ? 3 : 19 + 16 * i, "r" + i));
            StringBuilder b = new StringBuilder().append(shown(s));
            ObjectListIterator<FastutilProbe.Keyed> i = s.iterator();
            int at = 0;
            while (i.hasNext()) {
                FastutilProbe.Keyed key = i.next();
                if (at++ % 3 != 1) {
                    i.remove();
                    b.append(" -").append(key.name()).append(i.nextIndex()).append(i.hasNext() ? "" : "end");
                }
            }
            b.append(' ').append(shown(s));
            ObjectListIterator<FastutilProbe.Keyed> back = s.iterator();
            while (back.hasNext()) back.next();
            back.previous();
            back.remove();
            return b.append(' ').append(shown(s)).append(' ').append(back.nextIndex()).append(back.hasPrevious());
        });
        p("linked set remove all", () -> {
            ObjectLinkedOpenHashSet<Integer> s = new ObjectLinkedOpenHashSet<>();
            for (int i = 0; i < 60; i++) s.add(i * 7 % 61);
            java.util.Set<Integer> gone = new java.util.HashSet<>();
            for (int i = 0; i < 60; i += 4) gone.add(i);
            StringBuilder b = new StringBuilder().append(s.removeAll(gone)).append(' ').append(shown(s)).append(' ').append(s.removeAll(gone)).append(' ');
            b.append(s.addAll(java.util.List.of(4, 100, 8, 101, 4))).append(' ').append(shown(s)).append(' ').append(s.retainAll(java.util.List.of(100, 3, 101, 17))).append(' ').append(shown(s));
            return b;
        });
        p("linked set equality", () -> {
            ObjectLinkedOpenHashSet<String> a = new ObjectLinkedOpenHashSet<>(java.util.List.of("x", "y", "z")), c = new ObjectLinkedOpenHashSet<>(java.util.List.of("z", "x", "y"));
            return a.equals(c) + " " + a.equals(java.util.Set.of("x", "y", "z")) + " " + java.util.Set.of("x", "y", "z").equals(a) + " " + a.equals(java.util.List.of("x", "y", "z")) + " " + (a.hashCode() == c.hashCode()) + " " + a + c;
        });
        p("linked set clear", () -> {
            ObjectLinkedOpenHashSet<String> s = new ObjectLinkedOpenHashSet<>(java.util.List.of("a", "b", "c"));
            s.clear();
            StringBuilder b = new StringBuilder().append(shown(s)).append(' ');
            s.add("d");
            s.add("a");
            return b.append(shown(s)).append(' ').append(s.removeFirst()).append(s.removeFirst()).append(' ').append(t(s::removeLast));
        });
        p("linked set clone", () -> {
            ObjectLinkedOpenHashSet<Integer> s = new ObjectLinkedOpenHashSet<>(100);
            for (int i = 0; i < 90; i++) s.add(i * 13);
            ObjectLinkedOpenHashSet<Integer> c = s.clone();
            for (int i = 0; i < 85; i++) c.remove(i * 13);
            c.add(5);
            c.add(-5);
            return shown(s).length() + " " + shown(c) + " " + (c.getClass() == s.getClass());
        });
        p("linked set made", () -> shown(new ObjectLinkedOpenHashSet<>(java.util.List.of("b", "a", "c"))) + " " + shown(new ObjectLinkedOpenHashSet<>(java.util.List.of("b", "a", "c").iterator()))
                + " " + shown(new ObjectLinkedOpenHashSet<>(new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>(java.util.List.of("b", "a", "c")))) + " " + t(() -> new ObjectLinkedOpenHashSet<String>(4, 1f)) + " " + t(() -> new ObjectLinkedOpenHashSet<String>(-1)));
        p("linked set each", () -> {
            ObjectLinkedOpenHashSet<String> s = new ObjectLinkedOpenHashSet<>(java.util.List.of("m", "n", "o"));
            StringBuilder b = new StringBuilder();
            s.forEach(b::append);
            return b + " " + t(() -> s.tailSet("m")) + " " + t(() -> s.headSet("m")) + " " + t(() -> s.subSet("m", "o")) + " " + s.getFirst() + s.getLast();
        });
        p("linked set shuffled", () -> {
            java.util.Random random = new java.util.Random(35);
            ObjectLinkedOpenHashSet<Integer> s = new ObjectLinkedOpenHashSet<>();
            long h = 17;
            for (int step = 0; step < 6000; step++) {
                int e = random.nextInt(97);
                int op = random.nextInt(10);
                boolean r;
                if (op < 5) r = s.add(e);
                else if (op < 8) r = s.remove(e);
                else if (op == 8 && !s.isEmpty()) r = s.removeFirst() % 2 == 0;
                else r = s.contains(e);
                h = h * 31 + (r ? 1 : 0) + s.size();
                if (step % 500 == 0) {
                    for (Integer x : s) h = h * 31 + x;
                }
            }
            return h + " " + shown(s);
        });
        // The open sets' and maps' clones keep their smallest table, as Object.clone keeps fastutil's: an order once most of
        // a clone is removed.
        p("open set clone", () -> {
            it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<Integer> s = new it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<>(100);
            for (int i = 0; i < 90; i++) s.add(i * 13);
            it.unimi.dsi.fastutil.objects.ObjectOpenHashSet<Integer> c = s.clone();
            for (int i = 0; i < 85; i++) c.remove(i * 13);
            it.unimi.dsi.fastutil.ints.IntOpenHashSet is = new it.unimi.dsi.fastutil.ints.IntOpenHashSet(100);
            for (int i = 0; i < 90; i++) is.add(i * 13);
            it.unimi.dsi.fastutil.ints.IntOpenHashSet ic = is.clone();
            for (int i = 0; i < 85; i++) ic.remove(i * 13);
            it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<Integer, String> m = new it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<>(100);
            for (int i = 0; i < 90; i++) m.put(i * 13, "v");
            it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap<Integer, String> mc = m.clone();
            for (int i = 0; i < 85; i++) mc.remove(i * 13);
            return c + " " + ic + " " + mc.keySet();
        });
    }
}
