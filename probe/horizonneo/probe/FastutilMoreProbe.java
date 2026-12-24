package horizonneo.probe;

import it.unimi.dsi.fastutil.bytes.Byte2IntArrayMap;
import it.unimi.dsi.fastutil.bytes.Byte2IntMap;
import it.unimi.dsi.fastutil.bytes.Byte2IntMaps;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectMap;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectMaps;
import it.unimi.dsi.fastutil.bytes.Byte2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteArraySet;
import it.unimi.dsi.fastutil.bytes.ByteIterator;
import it.unimi.dsi.fastutil.bytes.ByteListIterator;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import it.unimi.dsi.fastutil.ints.Int2IntArrayMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleArrayMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongBidirectionalIterator;
import it.unimi.dsi.fastutil.longs.LongRBTreeSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import it.unimi.dsi.fastutil.longs.LongSortedSet;
import it.unimi.dsi.fastutil.objects.Object2BooleanArrayMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator;
import it.unimi.dsi.fastutil.objects.ObjectIntImmutablePair;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import it.unimi.dsi.fastutil.objects.Reference2BooleanMap;
import it.unimi.dsi.fastutil.objects.Reference2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2LongArrayMap;
import it.unimi.dsi.fastutil.objects.Reference2LongMaps;
import it.unimi.dsi.fastutil.shorts.ShortConsumer;
import it.unimi.dsi.fastutil.shorts.ShortUnaryOperator;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

/**
 * More of fastutil's families, each beside its sisters (Mekanism's QIO moves its items by bytes and counts them by object, its miner keeps
 * its blocks by identity, what is where of a chunk in sorted maps): the same calls at random on each, what each gives back and leaves, its
 * iterators both ways and what is removed through them; and Guava's memoized supplier and custom table. A map by identity is asked in
 * the test's own order: its own follows objects' identity hashes, which no two runs share.
 */
@SuppressWarnings({"deprecation", "unchecked", "rawtypes"})
final class FastutilMoreProbe {
    private FastutilMoreProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    static final String[] WORDS = {"a", "b", "aa", "bb", "Aa", "BB", "", "iron", "gold", "osmium", "tin", "lead", null, "uranium", "x", "y"};

    static void run() {
        views();
        for (int seed = 0; seed < 6; seed++) {
            Random r = new Random(seed);
            objectsToInts("o2i open " + seed, new Object2IntOpenHashMap<>(), r);
            objectsToInts("o2i array " + seed, new Object2IntArrayMap<>(), r);
            booleans(seed, r);
            references(seed, r);
            bytes(seed, r);
            ints(seed, r);
            doubles(seed, r);
            sorted(seed, r);
            byteLists(seed, r);
            lists(seed, r);
        }
        small();
        guava();
    }

    static void objectsToInts(String key, Object2IntMap<String> m, Random r) {
        p(key, () -> {
            StringBuilder b = new StringBuilder();
            if (r.nextBoolean()) m.defaultReturnValue(-7);
            for (int n = 0; n < 60; n++) {
                String k = WORDS[r.nextInt(WORDS.length)];
                int v = r.nextInt(9) - 3;
                switch (r.nextInt(9)) {
                    case 0, 1, 2 -> b.append(m.put(k, v));
                    case 3 -> b.append(m.removeInt(k));
                    case 4 -> b.append(m.mergeInt(k, v, Integer::sum));
                    case 5 -> b.append(m.getOrDefault(k, 99)).append(m.containsKey(k)).append(m.containsValue(v));
                    case 6 -> b.append(m.computeIfAbsent(k, (java.util.function.ToIntFunction<String>) x -> x == null ? 0 : x.length()));
                    case 7 -> b.append(m.computeInt(k, (x, o) -> o == null ? Integer.valueOf(1) : o > 3 ? null : Integer.valueOf(o + 1)));
                    default -> b.append(m.getInt(k)).append(m.putIfAbsent(k, v)).append(m.remove(k, v)).append(m.replace(k, v));
                }
                b.append(' ');
            }
            return b.append(m).append(' ').append(m.size()).append(' ').append(m.hashCode()).append(' ').append(m.keySet()).append(m.values());
        });
        p(key + " through", () -> {
            StringBuilder b = new StringBuilder();
            for (Object2IntMap.Entry<String> e : m.object2IntEntrySet()) b.append(e).append(e.hashCode()).append(',');
            ObjectIterator<Object2IntMap.Entry<String>> i = ((Object2IntMap.FastEntrySet<String>) m.object2IntEntrySet()).fastIterator();
            for (int n = 0; i.hasNext(); n++) {
                Object2IntMap.Entry<String> e = i.next();
                b.append(e.getKey()).append(e.getIntValue()).append(';');
                if (n % 3 == 1) i.remove();
            }
            b.append(m).append(m.equals(new HashMap<>(m))).append(new HashMap<>(m).equals(m)).append(m.keySet().contains("iron")).append(m.keySet().remove("a")).append(m.values().contains(1));
            Object2IntMap<String> copy = m instanceof Object2IntOpenHashMap<String> o ? new Object2IntOpenHashMap<>(o) : new Object2IntArrayMap<>(m);
            m.clear();
            return b.append(copy).append(copy.equals(m)).append(m.isEmpty()).append(t(() -> m.object2IntEntrySet().iterator().next()));
        });
    }

    static void booleans(int seed, Random r) {
        p("o2b array " + seed, () -> {
            Object2BooleanArrayMap<String> m = new Object2BooleanArrayMap<>(r.nextInt(3));
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 30; n++) {
                String k = WORDS[r.nextInt(WORDS.length)];
                switch (r.nextInt(4)) {
                    case 0, 1 -> b.append(m.put(k, r.nextBoolean()));
                    case 2 -> b.append(m.removeBoolean(k));
                    default -> b.append(m.getBoolean(k)).append(m.containsKey(k)).append(m.getOrDefault(k, true)).append(m.containsValue(true));
                }
            }
            b.append(m).append(m.size()).append(m.keySet());
            for (Object2BooleanMap.Entry<String> e : m.object2BooleanEntrySet()) b.append(e.getKey()).append(e.getBooleanValue());
            return b;
        });
    }

    static void references(int seed, Random r) {
        String[] keys = {"a", new String("a"), new String("b"), "b", null, "c", new String("c"), "d", "e", "f", "g", "h", "i", "j", "k", "l"};
        p("by identity " + seed, () -> {
            Reference2BooleanOpenHashMap<String> booleans = new Reference2BooleanOpenHashMap<>();
            Reference2IntOpenHashMap<String> ints = new Reference2IntOpenHashMap<>();
            Reference2LongArrayMap<String> longs = new Reference2LongArrayMap<>();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 90; n++) {
                String k = keys[r.nextInt(keys.length)];
                int v = r.nextInt(7);
                switch (r.nextInt(5)) {
                    case 0, 1, 2 -> b.append(booleans.put(k, v > 3)).append(ints.put(k, v)).append(longs.put(k, v));
                    case 3 -> b.append(booleans.removeBoolean(k)).append(ints.removeInt(k)).append(longs.removeLong(k));
                    default -> b.append(ints.mergeInt(k, v, Integer::sum)).append(booleans.containsKey(k)).append(longs.containsKey(k)).append(ints.containsValue(v));
                }
            }
            for (String k : keys) b.append(booleans.getBoolean(k)).append(ints.getInt(k)).append(longs.getLong(k)).append(',');
            b.append(longs).append(booleans.size()).append(ints.size()).append(longs.size());
            int sum = 0;
            for (ObjectIterator<it.unimi.dsi.fastutil.objects.Reference2IntMap.Entry<String>> i = ints.reference2IntEntrySet().iterator(); i.hasNext();) {
                var e = i.next();
                sum += e.getIntValue();
                if (e.getIntValue() % 2 == 0) i.remove();
            }
            int trues = 0;
            for (Reference2BooleanMap.Entry<String> e : booleans.reference2BooleanEntrySet()) if (e.getBooleanValue()) trues++;
            return b.append(' ').append(sum).append(' ').append(ints.size()).append(' ').append(trues).append(ints.keySet().size()).append(ints.keySet().contains(new String("a")));
        });
    }

    static void bytes(int seed, Random r) {
        p("bytes to objects " + seed, () -> {
            Byte2ObjectOpenHashMap<String> m = new Byte2ObjectOpenHashMap<>(r.nextInt(20));
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 120; n++) {
                byte k = (byte) (r.nextInt(40) - 20);
                String v = WORDS[r.nextInt(WORDS.length)];
                switch (r.nextInt(6)) {
                    case 0, 1, 2 -> b.append(m.put(k, v));
                    case 3 -> b.append(m.remove(k));
                    case 4 -> b.append(m.computeIfAbsent(k, (java.util.function.IntFunction<String>) x -> "n" + x));
                    default -> b.append(m.get(k)).append(m.containsKey(k)).append(m.getOrDefault(k, "none")).append(m.containsValue(v));
                }
            }
            b.append(m).append(m.size()).append(' ').append(m.hashCode()).append(m.keySet()).append(m.values());
            int n = 0;
            for (ObjectIterator<Byte2ObjectMap.Entry<String>> i = Byte2ObjectMaps.fastIterator(m); i.hasNext(); n++) {
                Byte2ObjectMap.Entry<String> e = i.next();
                b.append(e.getByteKey()).append(e.getValue()).append(';');
                if (n % 4 == 1) i.remove();
            }
            return b.append(m).append(m.equals(new HashMap<>(m))).append(Byte2ObjectMaps.<String>emptyMap()).append(t(() -> Byte2ObjectMaps.emptyMap().put((byte) 1, "x")));
        });
        p("bytes to ints " + seed, () -> {
            Byte2IntArrayMap m = new Byte2IntArrayMap();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 60; n++) {
                byte k = (byte) (r.nextInt(12) - 6);
                int v = r.nextInt(50) - 9;
                switch (r.nextInt(5)) {
                    case 0, 1, 2 -> b.append(m.put(k, v));
                    case 3 -> b.append(m.remove(k));
                    default -> b.append(m.get(k)).append(m.getOrDefault(k, -1)).append(m.containsKey(k)).append(m.containsValue(v)).append(m.putIfAbsent(k, v));
                }
                b.append(' ');
            }
            b.append(m).append(m.hashCode()).append(m.keySet()).append(m.values());
            for (ObjectIterator<Byte2IntMap.Entry> i = Byte2IntMaps.fastIterator(m); i.hasNext();) {
                Byte2IntMap.Entry e = i.next();
                b.append(e).append(e.hashCode()).append(e.getByteKey()).append(e.getIntValue());
                if (e.getIntValue() % 2 == 0) i.remove();
            }
            return b.append(m).append(m.equals(new Byte2IntArrayMap(m))).append(m.equals(new HashMap<>(m))).append(m.clone());
        });
    }

    static void ints(int seed, Random r) {
        p("ints to ints " + seed, () -> {
            Int2IntArrayMap m = new Int2IntArrayMap(r.nextInt(4));
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 40; n++) {
                int k = r.nextInt(10) - 4, v = r.nextInt(50);
                b.append(r.nextInt(4) == 0 ? m.remove(k) : m.put(k, v)).append(' ');
            }
            for (Int2IntMap.Entry e : m.int2IntEntrySet()) b.append(e);
            return b.append(m).append(m.hashCode()).append(m.keySet()).append(m.values()).append(m.keySet().remove(3)).append(m);
        });
    }

    static void doubles(int seed, Random r) {
        p("longs to doubles " + seed, () -> {
            Long2DoubleArrayMap m = new Long2DoubleArrayMap();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 40; n++) {
                long k = (r.nextInt(9) - 4) * 5_000_000_000L;
                double v = r.nextInt(8) / 4.0 - 1;
                b.append(r.nextInt(5) == 0 ? m.remove(k) : r.nextInt(4) == 0 ? m.merge(k, v, Double::sum) : m.put(k, v)).append(' ');
            }
            for (Long2DoubleMap.Entry e : m.long2DoubleEntrySet()) b.append(e).append(e.hashCode()).append(',');
            return b.append(m).append(m.hashCode()).append(m.keySet()).append(m.values()).append(m.containsValue(0.0)).append(m.containsValue(-0.0));
        });
    }

    static String both(LongBidirectionalIterator i, Random r) {
        StringBuilder b = new StringBuilder("<");
        for (int n = 0; n < 25; n++) {
            if (r.nextBoolean()) b.append(i.hasNext() ? "+" + i.nextLong() : "|");
            else b.append(i.hasPrevious() ? "-" + i.previousLong() : "|");
        }
        return b.append('>').toString();
    }

    static void sorted(int seed, Random r) {
        p("sorted by long " + seed, () -> {
            Long2ObjectAVLTreeMap<String> m = new Long2ObjectAVLTreeMap<>();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 60; n++) {
                long k = (r.nextInt(25) - 12) * 3_000_000_000L;
                String v = WORDS[r.nextInt(WORDS.length)];
                switch (r.nextInt(5)) {
                    case 0, 1, 2 -> b.append(m.put(k, v));
                    case 3 -> b.append(m.remove(k));
                    default -> b.append(m.get(k)).append(m.containsKey(k)).append(m.containsValue(v)).append(m.computeIfAbsent(k, (java.util.function.LongFunction<String>) x -> "n" + x));
                }
            }
            b.append(m).append(m.size()).append(' ').append(m.hashCode()).append(m.firstLongKey()).append(',').append(m.lastLongKey());
            LongSortedSet keys = m.keySet();
            b.append(keys).append(keys.size()).append(keys.contains(0L)).append(keys.firstLong()).append(',').append(keys.lastLong()).append(keys.hashCode()).append(both(keys.iterator(), r)).append(both(keys.iterator(1L), r));
            ObjectBidirectionalIterator<Long2ObjectMap.Entry<String>> i = m.long2ObjectEntrySet().iterator();
            for (int n = 0; i.hasNext(); n++) {
                Long2ObjectMap.Entry<String> e = i.next();
                if (n % 3 == 0) i.remove();
                else if (n % 3 == 1) e.setValue("set" + n);
            }
            while (i.hasPrevious()) b.append(i.previous()).append(';');
            return b.append(m).append(t(() -> keys.iterator().getClass() == null)).append(m.equals(new HashMap<>(m)));
        });
        p("sorted longs " + seed, () -> {
            LongRBTreeSet s = new LongRBTreeSet();
            StringBuilder b = new StringBuilder(t(s::firstLong));
            for (int n = 0; n < 60; n++) {
                long k = (r.nextInt(25) - 12) * 3_000_000_000L;
                b.append(r.nextInt(3) == 0 ? s.remove(k) : s.add(k)).append(s.contains(k + 1));
            }
            b.append(s).append(s.size()).append(' ').append(s.hashCode()).append(s.firstLong()).append(s.lastLong()).append(both(s.iterator(), r)).append(both(s.iterator(-1L), r));
            LongBidirectionalIterator i = s.iterator();
            for (int n = 0; i.hasNext(); n++) {
                i.nextLong();
                if (n % 2 == 0) i.remove();
            }
            b.append(s).append(s.containsAll(new LongArrayList(s))).append(s.equals(new java.util.TreeSet<>(s))).append(s.addAll(new LongArrayList(new long[] {5, 6, 5}))).append(s).append(s.first()).append(s.last());
            s.clear();
            return b.append(s).append(s.isEmpty());
        });
    }

    static void byteLists(int seed, Random r) {
        p("byte lists " + seed, () -> {
            ByteArrayList l = new ByteArrayList();
            ByteArraySet s = new ByteArraySet();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 60; n++) {
                byte k = (byte) (r.nextInt(14) - 7);
                switch (r.nextInt(6)) {
                    case 0, 1 -> b.append(l.add(k)).append(s.add(k));
                    case 2 -> {
                        l.add(r.nextInt(l.size() + 1), k);
                        b.append(s.remove(k));
                    }
                    case 3 -> b.append(l.isEmpty() ? "-" : l.removeByte(r.nextInt(l.size())));
                    case 4 -> b.append(l.rem(k)).append(l.indexOf(k)).append(l.lastIndexOf(k)).append(s.contains(k));
                    default -> b.append(l.isEmpty() ? "-" : l.set(r.nextInt(l.size()), k));
                }
            }
            b.append(l).append(l.size()).append(l.hashCode()).append(s).append(s.size()).append(s.hashCode()).append(s.equals(new ByteArraySet(s)));
            ByteListIterator i = l.iterator();
            for (int n = 0; i.hasNext(); n++) {
                byte k = i.nextByte();
                if (n % 4 == 1) i.remove();
                else if (n % 4 == 2) i.set((byte) (k + 1));
                else if (n % 4 == 3) i.add((byte) 9);
            }
            while (i.hasPrevious()) b.append(i.previousByte()).append(',');
            ByteIterator j = s.iterator();
            while (j.hasNext()) if (j.nextByte() % 2 == 0) j.remove();
            return b.append(l).append(s).append(java.util.Arrays.toString(l.toByteArray())).append(l.equals(new ArrayList<>(l))).append(l.compareTo(new ByteArrayList(new byte[] {1, 2})) > 0).append(t(() -> l.getByte(99)));
        });
    }

    static void lists(int seed, Random r) {
        p("object lists " + seed, () -> {
            ObjectArrayList<String> l = new ObjectArrayList<>();
            List<String> java = new ArrayList<>();
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 50; n++) {
                String k = WORDS[r.nextInt(WORDS.length)];
                int at = r.nextInt(l.size() + 1);
                switch (r.nextInt(5)) {
                    case 0, 1 -> b.append(l.add(k)).append(java.add(k));
                    case 2 -> {
                        l.add(at, k);
                        java.add(at, k);
                    }
                    case 3 -> b.append(l.remove(k)).append(java.remove(k));
                    default -> b.append(l.indexOf(k)).append(l.lastIndexOf(k)).append(l.contains(k));
                }
            }
            b.append(l).append(l.hashCode()).append(l.equals(java)).append(java.equals(l));
            ObjectListIterator<String> i = l.iterator();
            for (int n = 0; i.hasNext(); n++) {
                String k = i.next();
                if (n % 4 == 1) i.remove();
                else if (n % 4 == 2) i.set(k + "!");
                else if (n % 4 == 3) i.add("added");
            }
            while (i.hasPrevious()) b.append(i.nextIndex()).append(i.previous());
            l.push("top");
            return b.append(l).append(l.top()).append(l.pop()).append(l.peek(0)).append(t(() -> l.get(99))).append(new ObjectArrayList<>(java).size());
        });
    }

    static void small() {
        p("longs of nothing", () -> LongSets.EMPTY_SET + " " + LongSets.EMPTY_SET.size() + LongSets.EMPTY_SET.contains(0L) + LongSets.EMPTY_SET.isEmpty() + LongSets.EMPTY_SET.hashCode() + LongSets.EMPTY_SET.equals(new java.util.HashSet<>())
                + t(() -> LongSets.EMPTY_SET.add(1L)) + t(() -> LongSets.EMPTY_SET.remove(1L)) + LongSets.EMPTY_SET.iterator().hasNext() + LongSets.EMPTY_SET.toLongArray().length + LongSets.EMPTY_SET.containsAll(List.of()));
        p("lists of longs", () -> new LongArrayList(new LongArrayList(new long[] {3, 1, 2})) + " " + new LongArrayList((it.unimi.dsi.fastutil.longs.LongList) new LongArrayList(new long[] {4})) + new LongArrayList(new LongRBTreeSet(new LongArrayList(new long[] {3, 1, 2, 1}))));
        p("booleans of nothing", () -> Object2BooleanMaps.emptyMap() + " " + Object2BooleanMaps.emptyMap().size() + Object2BooleanMaps.<String>emptyMap().getBoolean("x") + Object2BooleanMaps.emptyMap().containsKey("x") + Object2BooleanMaps.emptyMap().equals(Map.of())
                + t(() -> Object2BooleanMaps.<String>emptyMap().put("x", true)) + Object2BooleanMaps.emptyMap().keySet() + Object2BooleanMaps.emptyMap().hashCode());
        p("longs by identity of nothing", () -> Reference2LongMaps.emptyMap() + " " + Reference2LongMaps.emptyMap().size() + Reference2LongMaps.<String>emptyMap().getLong("x") + Reference2LongMaps.emptyMap().keySet() + t(() -> Reference2LongMaps.<String>emptyMap().put("x", 1L)));
        p("one boolean by identity", () -> {
            String k = "k";
            Reference2BooleanMap<String> one = Reference2BooleanMaps.singleton(k, true);
            StringBuilder b = new StringBuilder().append(one).append(one.size()).append(one.isEmpty()).append(one.getBoolean(k)).append(one.getBoolean(new String("k"))).append(one.containsKey(k)).append(one.containsKey("x")).append(one.containsValue(true)).append(one.containsValue(false));
            for (Reference2BooleanMap.Entry<String> e : one.reference2BooleanEntrySet()) b.append(e.getKey()).append(e.getBooleanValue());
            return b.append(t(() -> one.put("y", true))).append(t(() -> one.removeBoolean(k)));
        });
        p("an object and an int", () -> {
            ObjectIntImmutablePair<String> a = ObjectIntImmutablePair.of("a", 3), none = new ObjectIntImmutablePair<>(null, 4);
            return a + " " + none + a.hashCode() + none.hashCode() + a.equals(new ObjectIntImmutablePair<>("a", 3)) + a.equals(none) + a.equals(null) + a.equals("a") + a.left() + a.rightInt() + a.right();
        });
        p("consumers", () -> {
            StringBuilder b = new StringBuilder();
            FloatConsumer f = x -> b.append(x).append(' ');
            ShortConsumer s = x -> b.append(x).append(' ');
            for (double d : new double[] {1.5, 0.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 3.5e38, -3.5e38, 1e-60, 3.4028234663852886E38}) b.append(t(() -> {
                f.accept(d);
                return "";
            }));
            for (int i : new int[] {3, -32768, 32767, 32768, -32769}) b.append(t(() -> {
                s.accept(i);
                return "";
            }));
            f.accept(Float.valueOf(2));
            s.accept(Short.valueOf((short) 2));
            f.andThen((FloatConsumer) x -> b.append('f')).accept(1F);
            f.andThen((java.util.function.DoubleConsumer) x -> b.append('d').append(x)).accept(1F);
            s.andThen((ShortConsumer) x -> b.append('s')).accept((short) 1);
            return b;
        });
        p("short operators", () -> ShortUnaryOperator.identity().apply((short) 5) + " " + ShortUnaryOperator.negation().apply((short) -32768) + " " + ShortUnaryOperator.identity().applyAsInt(-32768) + t(() -> ShortUnaryOperator.identity().applyAsInt(40000)) + ShortUnaryOperator.identity().apply(Short.valueOf((short) 9)));
    }

    static void guava() {
        p("memoized", () -> {
            int[] asked = {0};
            com.google.common.base.Supplier<String> s = com.google.common.base.Suppliers.memoize(() -> "given " + ++asked[0]);
            String before = s.toString().replaceAll("\\$\\$.*", "");
            return s.get() + s.get() + asked[0] + s + (com.google.common.base.Suppliers.memoize(s) == s) + before.startsWith("Suppliers.memoize(") + t(() -> com.google.common.base.Suppliers.memoize(null));
        });
        p("memoized nothing, and what throws", () -> {
            int[] asked = {0};
            com.google.common.base.Supplier<String> none = com.google.common.base.Suppliers.memoize(() -> {
                asked[0]++;
                return null;
            }), fails = com.google.common.base.Suppliers.memoize(() -> {
                if (asked[0]++ < 3) throw new IllegalStateException("not yet");
                return "at last";
            });
            return none.get() + none.get() + asked[0] + t(fails::get) + t(fails::get) + t(fails::get) + asked[0];
        });
        p("a table of one's own", () -> {
            com.google.common.collect.Table<String, Integer, String> t = com.google.common.collect.Tables.newCustomTable(new java.util.LinkedHashMap<>(), java.util.LinkedHashMap::new);
            StringBuilder b = new StringBuilder().append(t.put("b", 2, "x")).append(t.put("a", 1, "y")).append(t.put("b", 1, "z")).append(t.put("b", 2, "w"));
            b.append(t).append(t.size()).append(t.get("b", 2)).append(t.contains("a", 2)).append(t.row("b")).append(t.remove("a", 1)).append(t);
            Map<Integer, String> row = t.row("c"), full = t.row("b");
            b.append(row).append(row.size()).append(row.put(5, "new")).append(t).append(row.get(5)).append(row.containsKey(5)).append(row.remove(5)).append(t.containsRow("c")).append(row.isEmpty());
            full.entrySet().removeIf(e -> e.getKey() == 2);
            b.append(t).append(full.hashCode()).append(full.equals(Map.of(1, "z")));
            full.clear();
            b.append(t).append(t(() -> t.row(null)));
            return b.append(t(() -> com.google.common.collect.Tables.newCustomTable(new HashMap<>(Map.of("r", Map.of())), HashMap::new)));
        });
    }

    /** Maps and lists as Java's own interfaces see them: boxed, their keys, values, entries and parts as views. */
    static void views() {
        String[] keys = {"a", "b", "c", "d", null, "e", "f"};
        for (int kind = 0; kind < 4; kind++) {
            java.util.Map<String, Boolean> m = switch (kind) {
                case 0 -> new Reference2BooleanOpenHashMap<>();
                case 1 -> new it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap<>();
                case 2 -> new it.unimi.dsi.fastutil.objects.Reference2BooleanArrayMap<>();
                default -> new Object2BooleanArrayMap<>();
            };
            StringBuilder b = new StringBuilder();
            java.util.Random r = new java.util.Random(5 + kind);
            for (int i = 0; i < 60; i++) {
                String k = keys[r.nextInt(keys.length)];
                boolean v = r.nextBoolean();
                switch (r.nextInt(8)) {
                    case 0, 1 -> b.append(m.put(k, v));
                    case 2 -> b.append(m.get(k));
                    case 3 -> b.append(m.getOrDefault(k, null));
                    case 4 -> b.append(m.remove(k));
                    case 5 -> b.append(m.containsValue((Object) v)).append(m.containsValue(null));
                    case 6 -> b.append(m.values().size()).append(m.values().contains(v));
                    default -> b.append(m.entrySet().contains(java.util.Map.entry("a", v))).append(m.entrySet().contains("x"));
                }
                b.append(' ');
            }
            java.util.Map<String, Boolean> copy = new java.util.HashMap<>(m);
            b.append(m.size()).append(m.equals(copy)).append(copy.equals(m)).append(m.equals(java.util.Map.of("z", true))).append(m.equals("m"));
            m.putAll(java.util.Map.of("g", true));
            b.append(m.get("g")).append(m.entrySet().remove(java.util.Map.entry("g", false))).append(m.entrySet().remove(java.util.Map.entry("g", true))).append(m.containsKey("g"));
            for (java.util.Map.Entry<String, Boolean> e : m.entrySet()) if ("a".equals(e.getKey())) b.append(e.getValue()).append(t(() -> e.setValue(true))).append(m.get("a"));
            java.util.List<String> values = new ArrayList<>();
            for (Boolean v : m.values()) values.add(String.valueOf(v));
            java.util.Collections.sort(values);
            p("boxed booleans " + kind, () -> b + " " + values);
        }
        for (int kind = 0; kind < 2; kind++) {
            java.util.List<String> l = kind == 0 ? new it.unimi.dsi.fastutil.objects.ReferenceArrayList<>() : new it.unimi.dsi.fastutil.objects.ObjectArrayList<>();
            StringBuilder b = new StringBuilder();
            java.util.Random r = new java.util.Random(11);
            String twin = new String("a");
            for (int i = 0; i < 80; i++) {
                String k = r.nextInt(6) == 0 ? twin : keys[r.nextInt(keys.length)];
                int at = r.nextInt(6) - 1;
                switch (r.nextInt(10)) {
                    case 0, 1, 2 -> b.append(l.add(k));
                    case 3 -> b.append(out(() -> {
                        l.add(at, k);
                        return "in";
                    }));
                    case 4 -> b.append(out(() -> l.get(at)));
                    case 5 -> b.append(out(() -> l.remove(at)));
                    case 6 -> b.append(l.remove(k));
                    case 7 -> b.append(l.indexOf(k)).append(l.lastIndexOf(k)).append(l.contains(k));
                    case 8 -> b.append(out(() -> l.set(at, k)));
                    default -> b.append(out(() -> l.subList(at, at + 2).toString()));
                }
                b.append(' ');
            }
            b.append(l).append(l.size()).append(l.equals(new ArrayList<>(l))).append(l.equals(List.of("q")));
            l.addAll(List.of("x", "y", "z"));
            java.util.List<String> part = l.subList(1, 4);
            b.append(part).append(part.remove(0)).append(part.add("n")).append(part.set(0, "m")).append(part.indexOf("n")).append(part.size()).append(l).append(out(() -> l.subList(3, 2))).append(out(() -> part.get(3)));
            it.unimi.dsi.fastutil.objects.ObjectListIterator<String> each = l instanceof it.unimi.dsi.fastutil.objects.ReferenceArrayList<String> own ? own.listIterator(2)
                    : ((it.unimi.dsi.fastutil.objects.ObjectArrayList<String>) l).listIterator(2);
            b.append(each.previous()).append(each.next()).append(each.nextIndex());
            each.remove();
            l.sort(java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder()));
            b.append(l).append(l.removeAll(java.util.Arrays.asList("a", "x"))).append(l).append(l.toArray().length);
            p("a list as Java's " + kind, () -> b.toString());
        }
        it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap<String> linked = new it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap<>();
        for (int i = 0; i < 30; i++) linked.put("k" + (i * 7 % 23), i);
        linked.removeLong("k14");
        p("a linked map's keys and values", () -> linked.keySet() + " " + linked.values() + " " + linked.values().longStream().sum() + " " + linked.keySet().first() + linked.keySet().last() + linked.keySet().contains("k3")
                + linked.keySet().remove("k3") + linked.keySet().remove("k3") + linked.values().contains(5L) + linked.values().size() + " " + linked);
    }

    /** What a call gives, or that it is out of the list: an array's own words for it say how far it has grown. */
    private static String out(Supplier<Object> call) {
        try {
            return String.valueOf(call.get());
        } catch (IndexOutOfBoundsException e) {
            return "out";
        }
    }
}
