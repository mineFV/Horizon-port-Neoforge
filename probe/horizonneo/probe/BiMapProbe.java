package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Guava's HashBiMap: what each change gives, both ways round, its order, what it refuses, its views and what an iteration may do. */
final class BiMapProbe {
    private BiMapProbe() {}

    private static String tried(Supplier<Object> what) {
        try {
            return String.valueOf(what.get());
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName() + ":" + e.getMessage();
        }
    }

    private static String state(BiMap<String, Integer> m) {
        return m + "/" + m.inverse() + " " + m.keySet() + m.values() + m.inverse().values() + m.size() + " " + m.hashCode() + " " + m.inverse().hashCode();
    }

    /** One change of a map of a few keys and values, so that they meet. */
    private static String change(BiMap<String, Integer> m, java.util.Random random) {
        String k = random.nextInt(12) == 0 ? null : "k" + random.nextInt(9);
        Integer v = random.nextInt(12) == 0 ? null : random.nextInt(9);
        return switch (random.nextInt(14)) {
            case 0, 1, 2 -> "put " + k + v + tried(() -> m.put(k, v));
            case 3, 4 -> "force " + k + v + tried(() -> m.forcePut(k, v));
            case 5 -> "remove " + k + tried(() -> m.remove(k));
            case 6 -> "inverse put " + v + k + tried(() -> m.inverse().put(v, k));
            case 7, 8 -> "inverse force " + v + k + tried(() -> m.inverse().forcePut(v, k));
            case 9 -> "inverse remove " + v + tried(() -> m.inverse().remove(v));
            case 10 -> "sides " + m.keySet().remove(k) + m.values().remove(v) + m.containsKey(k) + m.containsValue(v) + m.inverse().containsKey(v) + m.get(k) + m.inverse().get(v);
            case 11 -> "walked " + tried(() -> {
                Iterator<Map.Entry<String, Integer>> i = m.entrySet().iterator();
                Object set = null;
                for (int n = random.nextInt(4); n > 0 && i.hasNext(); n--) {
                    Map.Entry<String, Integer> e = i.next();
                    if (n == 1) set = tried(() -> e.setValue(v)) + e + e.hashCode();
                    if (n == 2) i.remove();
                }
                return set + "" + i.hasNext();
            });
            case 12 -> "walked back " + tried(() -> {
                Iterator<Map.Entry<Integer, String>> i = m.inverse().entrySet().iterator();
                Object set = null;
                for (int n = random.nextInt(4); n > 0 && i.hasNext(); n--) {
                    Map.Entry<Integer, String> e = i.next();
                    if (n == 1) set = tried(() -> e.setValue(k)) + e;
                    if (n == 3) i.remove();
                }
                return set + "" + i.hasNext();
            });
            default -> "entries " + (k != null && v != null ? "" + m.entrySet().contains(Map.entry(k, v)) + m.entrySet().remove(Map.entry(k, v)) : "") + m.entrySet() + m.equals(new LinkedHashMap<>(m));
        };
    }

    static void run() {
        for (int seed = 0; seed < 40; seed++) {
            int s = seed;
            p("guava bimap " + seed, () -> {
                java.util.Random random = new java.util.Random(s);
                BiMap<String, Integer> m = s % 3 == 0 ? HashBiMap.create() : HashBiMap.create(s);
                StringBuilder all = new StringBuilder();
                List<Object> shown = new ArrayList<>();
                for (int i = 0; i < 120; i++) {
                    String one = change(m, random);
                    all.append(one).append(' ').append(state(m)).append('\n');
                    if (i % 60 == s % 60) shown.add(one + " " + m);
                }
                return all.toString().hashCode() + " " + shown + " " + state(m);
            });
        }
        p("guava bimap made", () -> {
            Map<String, Integer> from = new LinkedHashMap<>();
            for (int i = 20; i > 0; i--) from.put("k" + i, i * 7 % 23);
            BiMap<String, Integer> m = HashBiMap.create(from);
            List<Object> out = new ArrayList<>(List.of(m, m.inverse(), m.equals(from), from.equals(m), m.inverse().inverse() == m, m.inverse() == m.inverse(), m.isEmpty()));
            m.replaceAll((k, v) -> v + 100);
            out.add(m.toString());
            m.inverse().replaceAll((v, k) -> k + "!");
            out.add(m.toString());
            out.add(tried(() -> {
                m.replaceAll((k, v) -> 1);
                return m;
            }));
            out.add(m.toString());
            m.putAll(Map.of("one", 555));
            out.add(m.toString());
            m.inverse().clear();
            out.add(m + " " + m.isEmpty());
            return out;
        });
        p("guava bimap refusals", () -> {
            BiMap<String, Integer> m = HashBiMap.create();
            m.put("a", 1);
            m.put("b", 2);
            Iterator<String> i = m.keySet().iterator();
            i.next();
            m.put("c", 3);
            return tried(() -> HashBiMap.create(-1)) + " " + tried(i::next) + " " + tried(() -> {
                Iterator<Integer> j = m.values().iterator();
                j.remove();
                return j;
            }) + " " + tried(() -> {
                Iterator<Integer> j = m.values().iterator();
                while (j.hasNext()) j.next();
                return j.next();
            });
        });
    }
}
