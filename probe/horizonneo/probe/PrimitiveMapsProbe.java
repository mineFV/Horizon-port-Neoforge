package horizonneo.probe;

import it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntMaps;
import it.unimi.dsi.fastutil.longs.Long2DoubleMap;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.Supplier;

/**
 * fastutil's maps of primitives that Mekanism's logistical transporters use: Long2DoubleOpenHashMap and
 * Long2LongOpenHashMap (their path finder's scores and steps: put, get, getOrDefault, and what doesn't depend on the
 * table), and Int2IntLinkedOpenHashMap (the slots of a stack a transporter takes: its order, fast iterator, entries).
 */
final class PrimitiveMapsProbe {
    private PrimitiveMapsProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return IntListProbe.t(call);
    }

    static void run() {
        p("long to double map", () -> {
            Long2DoubleOpenHashMap m = new Long2DoubleOpenHashMap();
            StringBuilder b = new StringBuilder();
            b.append(m.size()).append(m.isEmpty()).append(' ').append(m.get(5)).append(m.containsKey(5)).append(m.defaultReturnValue()).append(m.remove(5)).append(' ');
            b.append(m.put(5, 1.5)).append(m.put(5, -2.25)).append(m.get(5)).append(m.put(0, 7)).append(m.put(Long.MIN_VALUE, Double.NaN)).append(m.put(-1, -0.0)).append(' ');
            b.append(m.size()).append(m.containsKey(0)).append(m.get(Long.MIN_VALUE)).append(m.get(-1)).append(m.getOrDefault(-1, 3)).append(m.getOrDefault(77, 3)).append(' ');
            b.append(m.applyAsDouble(5)).append(m.applyAsDouble(6)).append(' ').append(m.putIfAbsent(5, 9)).append(m.putIfAbsent(6, 9)).append(m.get(6)).append(' ');
            b.append(m.get((Object) 5L)).append(m.get((Object) 8L)).append(m.get((Object) null)).append(m.containsKey((Object) 0L)).append(m.containsKey((Object) null)).append(' ')
                    .append(t(() -> m.get((Object) 5))).append(' ').append(m.put(Long.valueOf(8), Double.valueOf(4.5))).append(m.put(Long.valueOf(8), Double.valueOf(5.5))).append(' ')
                    .append(m.remove((Object) 8L)).append(m.remove((Object) 8L)).append(m.getOrDefault((Object) 6L, 1.0)).append(m.getOrDefault((Object) 66L, 1.0)).append(' ');
            m.defaultReturnValue(Double.NaN);
            b.append(m.get(99)).append(m.remove(99)).append(m.put(98, 1)).append(m.getOrDefault(99, 2)).append(m.getOrDefault(Long.MIN_VALUE, 2)).append(' ');
            b.append(m.remove(0)).append(m.remove(0)).append(m.size()).append(' ');
            m.clear();
            b.append(m.size()).append(m.isEmpty()).append(m.get(5)).append(m.containsKey(5));
            Long2DoubleMap asMap = new Long2DoubleOpenHashMap(10);
            asMap.put(3, 4);
            b.append(' ').append(asMap.get(3)).append(asMap.getOrDefault(4, -1)).append(' ').append(t(() -> new Long2DoubleOpenHashMap(-1)));
            return b;
        });
        p("long to long map", () -> {
            Long2LongOpenHashMap m = new Long2LongOpenHashMap();
            StringBuilder b = new StringBuilder();
            b.append(m.size()).append(m.isEmpty()).append(' ').append(m.get(5)).append(m.containsKey(5)).append(m.defaultReturnValue()).append(m.remove(5)).append(' ');
            b.append(m.put(5, 15)).append(m.put(5, -22)).append(m.get(5)).append(m.put(0, 7)).append(m.put(Long.MIN_VALUE, Long.MAX_VALUE)).append(m.put(-1, 0)).append(' ');
            b.append(m.size()).append(m.containsKey(0)).append(m.get(Long.MIN_VALUE)).append(m.get(-1)).append(m.getOrDefault(-1, 3)).append(m.getOrDefault(77, 3)).append(' ');
            b.append(m.applyAsLong(5)).append(m.applyAsLong(6)).append(' ').append(m.putIfAbsent(5, 9)).append(m.putIfAbsent(6, 9)).append(m.get(6)).append(' ');
            b.append(m.get((Object) 5L)).append(m.get((Object) 8L)).append(m.get((Object) null)).append(m.containsKey((Object) 0L)).append(' ').append(t(() -> m.get((Object) 5)))
                    .append(' ').append(m.put(Long.valueOf(8), Long.valueOf(45))).append(m.put(Long.valueOf(8), Long.valueOf(55))).append(m.remove((Object) 8L)).append(m.remove((Object) 8L)).append(' ');
            m.defaultReturnValue(-1);
            b.append(m.get(99)).append(m.remove(99)).append(m.put(98, 1)).append(m.getOrDefault(99, 2)).append(m.getOrDefault(-1, 2)).append(' ');
            Long2LongMap asMap = m;
            b.append(asMap.put(-1, 4)).append(asMap.getOrDefault(-1, 2)).append(asMap.getOrDefault(-2, 2)).append(' ');
            m.clear();
            b.append(m.size()).append(m.isEmpty()).append(m.get(5));
            return b;
        });
        p("int to int linked map", () -> {
            Int2IntLinkedOpenHashMap m = new Int2IntLinkedOpenHashMap();
            StringBuilder b = new StringBuilder();
            b.append(m).append(m.size()).append(m.isEmpty()).append(m.hashCode()).append(' ').append(m.get(3)).append(m.containsKey(3)).append(m.remove(3)).append(m.comparator()).append(' ');
            for (int k : new int[] {5, -3, 0, 17, 1 << 20, -1, 8}) b.append(m.put(k, k * 10 + 1));
            b.append(' ').append(m).append(' ').append(m.put(0, 99)).append(m.put(5, 55)).append(' ').append(m).append(' ').append(m.remove(17)).append(m.put(17, 170)).append(' ').append(m);
            b.append(' ').append(m.hashCode()).append(m.containsValue(55)).append(m.containsValue(56)).append(m.getOrDefault(-3, 7)).append(m.getOrDefault(4, 7)).append(m.putIfAbsent(4, 40)).append(m.putIfAbsent(4, 41));
            b.append(' ').append(m.get((Object) 4)).append(m.get((Object) 6)).append(m.containsKey((Object) 4)).append(m.put(Integer.valueOf(6), Integer.valueOf(60))).append(m.remove((Object) 6)).append(m.remove((Object) 6));
            ObjectIterator<Int2IntMap.Entry> fast = Int2IntMaps.fastIterator(m);
            StringBuilder order = new StringBuilder();
            Int2IntMap.Entry first = null;
            boolean same = true;
            while (fast.hasNext()) {
                Int2IntMap.Entry e = fast.next();
                if (first == null) first = e;
                else same &= e == first;
                order.append(e.getIntKey()).append(':').append(e.getIntValue()).append(',');
                if (e.getIntKey() == -3) e.setValue(-33);
                if (e.getIntKey() == 0) fast.remove();
            }
            b.append(' ').append(order).append(same).append(' ').append(m).append(' ').append(t(() -> {
                fast.remove();
                return "twice";
            }));
            ObjectIterator<Int2IntMap.Entry> plain = m.int2IntEntrySet().iterator();
            Int2IntMap.Entry a = plain.next(), c = plain.next();
            b.append(' ').append(a == c).append(a).append(' ').append(c).append(a.hashCode()).append(' ').append(a.getKey()).append(a.getValue()).append(' ').append(a.setValue(Integer.valueOf(50)))
                    .append(a.setValue(52)).append(' ').append(a.equals(java.util.Map.entry(5, 52))).append(a.equals(java.util.Map.entry(5, 53))).append(a.equals("x")).append(' ').append(t(() -> a.equals(java.util.Map.entry("5", 52))));
            plain.remove();
            b.append(' ').append(m).append(m.size()).append(' ').append(m.int2IntEntrySet().size()).append(m.int2IntEntrySet() == m.int2IntEntrySet()).append(m.entrySet().size());
            m.defaultReturnValue(-7);
            b.append(' ').append(m.get(1000)).append(m.remove(1000)).append(m.put(1000, 1)).append(m.getOrDefault(1001, 2));
            m.int2IntEntrySet().clear();
            b.append(' ').append(m).append(m.isEmpty()).append(m.hashCode());
            m.put(1, 2);
            m.clear();
            b.append(' ').append(m.size()).append(m.put(1, 3)).append(m);
            return b;
        });
    }
}
