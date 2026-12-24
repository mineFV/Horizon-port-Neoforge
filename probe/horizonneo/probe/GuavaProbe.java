package horizonneo.probe;

import com.google.common.collect.ImmutableList;

/** Guava's immutable lists, as a mod builds them: elements, null refused, changes refused, equality, hashes, texts, errors. */
final class GuavaProbe {
    private GuavaProbe() {}

    static void run() {
        maps();
        int[] sizes = {0, 1, 2, 5, 9};
        for (int n : sizes) {
            p("guava list " + n, () -> {
                ImmutableList.Builder<String> b = ImmutableList.builder();
                for (int i = 0; i < n; i++) b.add("e" + (i % 3));
                ImmutableList<String> l = b.build();
                java.util.List<String> same = new java.util.ArrayList<>(l);
                StringBuilder r = new StringBuilder().append(l).append(' ').append(l.size()).append(' ').append(l.hashCode()).append(' ').append(l.equals(same)).append(' ')
                        .append(same.equals(l)).append(' ').append(l.indexOf("e1")).append(' ').append(l.lastIndexOf("e1")).append(' ').append(l.contains("e2")).append(' ')
                        .append(l.contains(null)).append(' ').append(l.indexOf(null)).append(' ').append(l.isEmpty()).append(' ').append(java.util.Arrays.toString(l.toArray()))
                        .append(' ').append(l.asList() == l).append(' ').append(l.equals(java.util.Set.copyOf(same)));
                for (java.util.function.Supplier<Object> change : java.util.List.<java.util.function.Supplier<Object>>of(() -> l.add("x"), () -> l.remove("e0"), () -> {
                    l.clear();
                    return null;
                }, () -> l.set(0, "y"), () -> l.remove(0), () -> l.get(n), () -> l.get(-1), () -> l.subList(0, n + 1), () -> l.subList(1, 0), () -> l.subList(-1, 0), () -> {
                    java.util.Iterator<String> it = l.iterator();
                    if (it.hasNext()) it.next();
                    it.remove();
                    return null;
                }, () -> l.subList(0, Math.min(2, n)), () -> l.listIterator(n + 1))) {
                    try {
                        r.append(" | ").append(change.get());
                    } catch (RuntimeException e) {
                        r.append(" | ").append(e.getClass().getSimpleName()).append(' ').append(e.getMessage());
                    }
                }
                StringBuilder walk = new StringBuilder();
                for (String s : l) walk.append(s);
                return r.append(" | ").append(walk);
            });
        }
        p("guava list null", () -> {
            try {
                return ImmutableList.<String>builder().add("a").add((String) null).build();
            } catch (NullPointerException e) {
                return "NullPointerException " + e.getMessage();
            }
        });
        p("guava list adds", () -> ImmutableList.<String>builder().add("a", "b").addAll(java.util.List.of("c", "d")).addAll(java.util.List.of("e").iterator()).build());
        // Several elements at once are checked before any is added; one by one, those before a null are added.
        p("guava list adds null", () -> {
            ImmutableList.Builder<String> b = ImmutableList.builder();
            StringBuilder r = new StringBuilder();
            for (Runnable add : new Runnable[] {() -> b.add("a", null, "c"), () -> b.addAll(java.util.Arrays.asList("d", null, "f")),
                    () -> b.addAll(java.util.Arrays.asList("g", null).iterator()), () -> b.addAll((Iterable<String>) null)}) {
                try {
                    add.run();
                    r.append("added; ");
                } catch (NullPointerException e) {
                    r.append("NullPointerException ").append(e.getMessage() != null && e.getMessage().startsWith("Cannot ") ? "" : e.getMessage()).append("; ");
                }
            }
            return r.append(b.build());
        });
        sets();
        tables();
        multimaps();
        multimapViews();
        concats();
    }

    /** An immutable set as a mod builds one (Mekanism's modules by item): the first of equal elements kept, in order. */
    static void sets() {
        for (int n : new int[] {0, 1, 2, 7, 40}) {
            p("guava set " + n, () -> {
                com.google.common.collect.ImmutableSet.Builder<Object> b = com.google.common.collect.ImmutableSet.builder();
                for (int i = 0; i < n; i++) b.add("e" + i * 7 % 11).add(i % 5 * 16);
                com.google.common.collect.ImmutableSet<Object> set = b.build();
                java.util.Set<Object> same = new java.util.HashSet<>(set);
                StringBuilder r = new StringBuilder().append(set).append(' ').append(set.size()).append(' ').append(set.hashCode()).append(' ').append(set.equals(same)).append(same.equals(set))
                        .append(set.equals(java.util.List.copyOf(set))).append(set.contains("e7")).append(set.contains(16)).append(set.contains(17)).append(set.contains(null)).append(set.isEmpty())
                        .append(' ').append(set.asList()).append(java.util.Arrays.toString(set.toArray())).append(set.equals(b.add("more").build())).append(b.build().size())
                        .append(com.google.common.collect.ImmutableSet.copyOf(set) == set).append(com.google.common.collect.ImmutableSet.copyOf(same).equals(set))
                        .append(com.google.common.collect.ImmutableSet.copyOf(set.iterator())).append(com.google.common.collect.ImmutableSet.copyOf(set.toArray()));
                for (java.util.function.Supplier<Object> change : java.util.List.<java.util.function.Supplier<Object>>of(() -> set.add("x"), () -> set.remove("e0"), () -> set.removeIf(x -> true), () -> {
                    set.clear();
                    return null;
                }, () -> {
                    java.util.Iterator<Object> it = set.iterator();
                    if (it.hasNext()) it.next();
                    it.remove();
                    return null;
                })) {
                    try {
                        r.append(" | ").append(change.get());
                    } catch (RuntimeException e) {
                        r.append(" | ").append(e.getClass().getSimpleName()).append(' ').append(e.getMessage());
                    }
                }
                return r;
            });
        }
        // Of two equal elements the first is kept; which one is asked whether it equals the other shows in who answers.
        p("guava set equal ones", () -> {
            StringBuilder asked = new StringBuilder();
            record Named(int hash, String name, StringBuilder asked) {
                @Override
                public int hashCode() {
                    return hash;
                }

                @Override
                public boolean equals(Object other) {
                    asked.append(name);
                    return other instanceof Named n && n.hash == hash;
                }

                @Override
                public String toString() {
                    return name;
                }
            }
            com.google.common.collect.ImmutableSet<Named> set = com.google.common.collect.ImmutableSet.<Named>builder().add(new Named(3, "a", asked)).add(new Named(5, "b", asked)).build();
            asked.append(set.contains(new Named(3, "c", asked))).append(set.contains(new Named(5, "d", asked))).append(set.contains(new Named(7, "e", asked)));
            return asked.append(com.google.common.collect.ImmutableSet.of(new Named(3, "f", asked), new Named(5, "g", asked), new Named(3, "h", asked)).size());
        });
        p("guava set of", () -> {
            StringBuilder r = new StringBuilder().append(com.google.common.collect.ImmutableSet.of()).append(com.google.common.collect.ImmutableSet.of("a"))
                    .append(com.google.common.collect.ImmutableSet.of("b", "a")).append(com.google.common.collect.ImmutableSet.of("b", "a", "b")).append(com.google.common.collect.ImmutableSet.of("d", "c", "b", "a"))
                    .append(com.google.common.collect.ImmutableSet.of("e", "d", "c", "b", "a")).append(com.google.common.collect.ImmutableSet.of("e", "d", "c", "b", "a", "z", "y", "e"));
            for (java.util.function.Supplier<Object> make : java.util.List.<java.util.function.Supplier<Object>>of(() -> com.google.common.collect.ImmutableSet.of((String) null),
                    () -> com.google.common.collect.ImmutableSet.of("a", null), () -> com.google.common.collect.ImmutableSet.copyOf(java.util.Arrays.asList("a", "b", null)),
                    () -> com.google.common.collect.ImmutableSet.copyOf(java.util.Arrays.asList("a", null).iterator()), () -> com.google.common.collect.ImmutableSet.builder().add((Object) null),
                    () -> com.google.common.collect.ImmutableSet.builder().add("a", null), () -> com.google.common.collect.ImmutableSet.builder().addAll((Iterable<String>) null))) {
                try {
                    r.append(" | ").append(make.get());
                } catch (NullPointerException e) {
                    r.append(" | NullPointerException ").append(e.getMessage() != null && e.getMessage().startsWith("Cannot ") ? "" : e.getMessage());
                }
            }
            return r;
        });
    }

    /** What is seen of a multimap through its keys, a key's values, all its values and its pairs (Mekanism's QIO keeps its items by tag in two), changed through them: a hundred random changes, what each says and what is left. */
    private static void multimapViews() {
        for (int seed = 0; seed < 6; seed++) {
            int with = seed;
            p("multimap views " + seed, () -> {
                java.util.Random random = new java.util.Random(with);
                com.google.common.collect.SetMultimap<String, String> m = with % 2 == 0 ? com.google.common.collect.HashMultimap.create() : com.google.common.collect.LinkedHashMultimap.create();
                java.util.Set<String> keys = m.keySet(), of = m.get("k1");
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 100; i++) {
                    String k = "k" + random.nextInt(5), v = "v" + random.nextInt(6);
                    int what = random.nextInt(12);
                    Object said;
                    try {
                        said = switch (what) {
                            case 0, 1, 2, 3 -> m.put(k, v);
                            case 4 -> m.remove(k, v);
                            case 5 -> m.removeAll(k);
                            case 6 -> keys.remove(k);
                            case 7 -> of.add(v);
                            case 8 -> of.remove(v);
                            case 9 -> {
                                java.util.Iterator<String> it = keys.iterator();
                                if (!it.hasNext()) yield "none";
                                String first = it.next();
                                it.remove();
                                yield first;
                            }
                            case 10 -> {
                                java.util.Iterator<String> it = m.get(k).iterator();
                                if (!it.hasNext()) yield "none";
                                String first = it.next();
                                it.remove();
                                yield first + it.hasNext();
                            }
                            default -> m.get(k).addAll(java.util.List.of(v, "w"));
                        };
                    } catch (RuntimeException e) {
                        said = e.getClass().getSimpleName();
                    }
                    b.append(what).append(said).append(m.size()).append(keys.size()).append(of.size()).append(keys.contains(k)).append(m).append(' ');
                }
                return b;
            });
        }
        p("multimap pairs", () -> {
            com.google.common.collect.HashMultimap<String, String> m = com.google.common.collect.HashMultimap.create(), n = com.google.common.collect.HashMultimap.create();
            for (String s : new String[] {"a1", "a2", "b1", "c3", "c1", "c2", "d9"}) {
                m.put(s.substring(0, 1), s.substring(1));
                n.put(s.substring(0, 1), s.substring(1));
            }
            StringBuilder b = new StringBuilder().append(m.entries()).append(m.values()).append(m.equals(n)).append(m.hashCode() == n.hashCode()).append(m.entries().contains(java.util.Map.entry("b", "1"))).append(m.keySet());
            java.util.Iterator<java.util.Map.Entry<String, String>> pairs = m.entries().iterator();
            while (pairs.hasNext()) if (Integer.parseInt(pairs.next().getValue()) % 2 == 1) pairs.remove();
            b.append(m).append(m.size()).append(m.entries().remove(java.util.Map.entry("a", "2"))).append(m).append(m.values().remove("2")).append(m).append(m.equals(n));
            java.util.Collection<String> gone = n.removeAll("c");
            b.append(gone.size()).append(n);
            try {
                gone.add("x");
            } catch (UnsupportedOperationException e) {
                b.append("fixed");
            }
            n.keySet().retainAll(java.util.Set.of("a"));
            b.append(n).append(n.size());
            n.entries().clear();
            return b.append(n.isEmpty()).append(n.keySet()).append(n.values());
        });
    }

    /**
     * Guava's HashMultimap (Mekanism's transmitters by chunk): pairs put and removed, a key gone with its last value, null
     * keys and values, the order of keys and of a key's values (their hashes chosen so that the tables' sizes show, as
     * they grow), a key's values read through after the multimap changed, its text.
     */
    static void multimaps() {
        p("guava multimap puts", () -> {
            com.google.common.collect.HashMultimap<Object, Object> m = com.google.common.collect.HashMultimap.create();
            StringBuilder b = new StringBuilder().append(m.isEmpty()).append(' ').append(m.size()).append(' ').append(m).append(' ');
            for (int i = 0; i < 40; i++) b.append(m.put(i % 7 * 13, "v" + (i * 5 % 11)) ? '+' : '-');
            b.append(' ').append(m).append(' ').append(m.size()).append(' ').append(m.isEmpty()).append(' ').append(m.containsKey(26)).append(' ').append(m.containsKey(27))
                    .append(' ').append(m.containsValue("v3")).append(' ').append(m.containsValue("v99")).append(' ').append(m.containsEntry(26, "v3"))
                    .append(' ').append(m.containsEntry(26, "v99")).append(' ').append(m.containsEntry(99, "v3"));
            java.util.Set<Object> values = m.get(13);
            b.append(' ').append(values).append(' ').append(values.size()).append(' ').append(values.contains("v5")).append(' ').append(values.isEmpty())
                    .append(' ').append(m.get(99)).append(' ').append(m.get(99).size()).append(' ').append(m.get(99).isEmpty());
            StringBuilder walk = new StringBuilder();
            for (Object v : m.get(0)) walk.append(v).append(',');
            return b.append(' ').append(walk);
        });
        p("guava sets", () -> {
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 40; n++) {
                Integer[] of = new Integer[n];
                for (int i = 0; i < n; i++) of[i] = (i * 37 % 11) * 16 + i;
                java.util.HashSet<Integer> set = com.google.common.collect.Sets.newHashSet(of);
                b.append(set).append(' ');
            }
            return b;
        });
        p("guava cache", () -> {
            int[] loads = {0};
            com.google.common.cache.LoadingCache<String, String> c = com.google.common.cache.CacheBuilder.newBuilder().build(new com.google.common.cache.CacheLoader<String, String>() {
                @Override
                public String load(String key) {
                    return key + ++loads[0];
                }
            });
            String s = c.getUnchecked("a") + c.getUnchecked("a") + c.getUnchecked("b") + c.apply("a") + c.size();
            c.invalidateAll();
            return s + " " + c.size() + c.getUnchecked("a") + c.size() + loads[0];
        });
        p("guava linked multimap", () -> {
            com.google.common.collect.Multimap<Object, Object> m = com.google.common.collect.LinkedHashMultimap.create();
            StringBuilder b = new StringBuilder().append(m.isEmpty()).append(' ').append(m.size()).append(' ').append(m).append(' ').append(m.get("none")).append(' ');
            for (int i = 0; i < 40; i++) b.append(m.put(i % 7 * 13, "v" + (i * 5 % 11)) ? '+' : '-');
            b.append(m.put(null, null) ? '+' : '-').append(m.put(null, null) ? '+' : '-').append(m).append(' ').append(m.size());
            b.append(m.remove(13, "v5")).append(m.remove(13, "v5")).append(m.remove("none", 1));
            for (int i = 0; i < 11; i++) m.remove(26, "v" + i);
            b.append(' ').append(m.containsKey(26)).append(m.containsKey(13)).append(m.containsValue("v5")).append(m.containsEntry(0, "v0")).append(m.containsEntry(0, "v99"));
            m.put(26, "again");
            b.append(m).append(' ').append(m.get(13)).append(m.get(26).size()).append(m.get(0).contains("v0"));
            for (Object v : m.get(39)) b.append(' ').append(v);
            m.clear();
            return b.append(m).append(m.size()).append(m.get(39));
        });
        // Keys 17, 1, 33, 65 share a bin in a table of 16 or 32 and not in one of 64; values 3 and 1, 4 0 8 likewise for 2, 4, 8.
        p("guava multimap orders", () -> {
            com.google.common.collect.HashMultimap<Object, Object> m = com.google.common.collect.HashMultimap.create();
            StringBuilder b = new StringBuilder();
            int[] keys = {17, 1, 33, 65, 49, 5, 21, 97, 129, 81};
            for (int k : keys) {
                m.put(k, 3);
                m.put(k, 1);
                b.append(m).append(' ');
            }
            for (int v : new int[] {4, 0, 8, 12, 16, 2, 6}) {
                m.put(1, v);
                b.append(m.get(1)).append(' ');
            }
            for (int k = 200; k < 230; k++) {
                m.put(k * 32 + 1, "x");
                if (k % 5 == 0) b.append(m).append(' ');
            }
            return b.append(m.size());
        });
        // Keys 9 then 1 share a bin in a table of 8, not in one of 16; 5 then 1 in a table of 4, not 8 (few keys: none grows).
        p("guava multimap first table", () -> {
            com.google.common.collect.HashMultimap<Object, Object> m = com.google.common.collect.HashMultimap.create();
            m.put(9, "a");
            m.put(1, "b");
            String first = m.toString();
            com.google.common.collect.HashMultimap<Object, Object> n = com.google.common.collect.HashMultimap.create();
            n.put(5, "a");
            n.put(1, "b");
            n.put(17, "c");
            n.put(33, "d");
            n.put(49, "e");
            n.put(65, "f");
            return first + " " + n;
        });
        p("guava multimap colliding", () -> {
            com.google.common.collect.HashMultimap<Object, Object> m = com.google.common.collect.HashMultimap.create();
            for (int i = 0; i < 12; i++) m.put(new FastutilProbe.Keyed(i % 3 == 0 ? 7 : i * 64, "k" + i), new FastutilProbe.Keyed(i % 2 == 0 ? 5 : i, "v" + i));
            String before = m.toString();
            m.remove(new FastutilProbe.Keyed(7, "k3"), new FastutilProbe.Keyed(3, "v3"));
            m.remove(new FastutilProbe.Keyed(7, "k0"), new FastutilProbe.Keyed(5, "v0"));
            return before + " | " + m + " " + m.size();
        });
        p("guava multimap removes", () -> {
            com.google.common.collect.HashMultimap<String, String> m = com.google.common.collect.HashMultimap.create();
            for (String pair : new String[] {"a1", "a2", "b1", "c1", "c2", "c3"}) m.put(pair.substring(0, 1), pair);
            StringBuilder b = new StringBuilder().append(m).append(' ');
            b.append(m.remove("a", "a1")).append(m.remove("a", "a1")).append(m.remove("z", "a1")).append(m.remove("b", "b1")).append(m.remove("c", "zz")).append(' ');
            b.append(m).append(' ').append(m.size()).append(' ').append(m.containsKey("b")).append(' ').append(m.get("b")).append(' ').append(m.containsValue("b1"));
            b.append(m.remove("a", "a2")).append(m.remove("c", "c1")).append(m.remove("c", "c2")).append(m.remove("c", "c3")).append(' ').append(m).append(' ')
                    .append(m.size()).append(' ').append(m.isEmpty()).append(' ').append(m.remove(null, null));
            return b;
        });
        p("guava multimap nulls", () -> {
            com.google.common.collect.HashMultimap<String, String> m = com.google.common.collect.HashMultimap.create();
            StringBuilder b = new StringBuilder();
            b.append(m.put(null, "a")).append(m.put("k", null)).append(m.put(null, null)).append(m.put(null, null)).append(' ').append(m).append(' ').append(m.size())
                    .append(' ').append(m.containsKey(null)).append(' ').append(m.containsValue(null)).append(' ').append(m.containsEntry(null, null)).append(' ')
                    .append(m.get(null)).append(' ').append(m.get(null).contains(null)).append(' ').append(m.get("absent").contains(null));
            b.append(m.remove(null, null)).append(m.remove("k", null)).append(' ').append(m).append(' ').append(m.size());
            return b;
        });
        // A key's values asked for before it has any, kept while it loses them all, has them again, and after a clear.
        p("guava multimap views", () -> {
            com.google.common.collect.HashMultimap<String, Object> m = com.google.common.collect.HashMultimap.create();
            java.util.Set<Object> view = m.get("k");
            StringBuilder b = new StringBuilder().append(view).append(view.size()).append(view.isEmpty()).append(' ');
            m.put("k", 1);
            m.put("k", 2);
            b.append(view).append(view.size()).append(view.contains(2)).append(view.equals(java.util.Set.of(1, 2))).append(view.hashCode()).append(' ');
            java.util.Set<Object> held = m.get("k");
            m.remove("k", 1);
            m.remove("k", 2);
            b.append(view).append(held).append(held.size()).append(m.containsKey("k")).append(view.equals(java.util.Set.of())).append(held.hashCode()).append(' ');
            m.put("k", 3);
            b.append(view).append(held).append(held.contains(3)).append(' ');
            m.put("j", 4);
            m.clear();
            b.append(view).append(held).append(m).append(m.size()).append(m.isEmpty()).append(m.get("j")).append(' ');
            m.put("k", 5);
            StringBuilder walk = new StringBuilder();
            for (Object v : held) walk.append(v);
            return b.append(view).append(held).append(walk).append(' ').append(m).append(m.size());
        });
        p("guava multimap changed while iterated", () -> {
            com.google.common.collect.HashMultimap<String, Object> m = com.google.common.collect.HashMultimap.create();
            m.put("k", 1);
            m.put("k", 2);
            java.util.Iterator<Object> it = m.get("k").iterator();
            Object first = it.next();
            m.put("k", 3);
            return first + " " + FastutilProbe.t(() -> it.next()) + " " + m;
        });
    }

    /** Guava's HashBasedTable: cells put, replaced and removed, asked of with null, its views, texts and equality. */
    static void tables() {
        p("guava table", () -> {
            com.google.common.collect.Table<String, Integer, String> t = com.google.common.collect.HashBasedTable.create();
            StringBuilder b = new StringBuilder();
            b.append(t).append(' ').append(t.isEmpty()).append(' ').append(t.size()).append(' ').append(t.getClass().getName()).append(" | ");
            b.append(t.put("b", 2, "x")).append(' ').append(t.put("a", 1, "y")).append(' ').append(t.put("b", 1, "z")).append(' ').append(t.put("b", 2, "w")).append(' ');
            b.append(t.put("c", 3, "v")).append(" | ").append(t).append(' ').append(t.size()).append(' ').append(t.isEmpty()).append(" | ");
            b.append(t.get("b", 2)).append(' ').append(t.get("b", 9)).append(' ').append(t.get("q", 1)).append(' ').append(t.get(null, 1)).append(' ').append(t.get("a", null)).append(" | ");
            b.append(t.contains("a", 1)).append(t.contains("a", 2)).append(t.contains(null, 1)).append(' ').append(t.containsRow("c")).append(t.containsRow("q")).append(t.containsRow(null))
                    .append(' ').append(t.containsColumn(1)).append(t.containsColumn(7)).append(t.containsColumn(null)).append(' ').append(t.containsValue("z")).append(t.containsValue("x"))
                    .append(t.containsValue(null)).append(" | ");
            b.append(t.cellSet()).append(' ').append(t.values()).append(' ').append(t.cellSet() == t.cellSet()).append(t.values() == t.values()).append(' ')
                    .append(t.cellSet().size()).append(' ').append(t.values().size()).append(' ').append(t.cellSet().iterator().next().getClass().getName()).append(" | ");
            com.google.common.collect.Table.Cell<String, Integer, String> first = t.cellSet().iterator().next();
            b.append(first.getRowKey()).append(first.getColumnKey()).append(first.getValue()).append(' ').append(first.hashCode()).append(' ')
                    .append(first.equals(com.google.common.collect.Tables.immutableCell("b", 2, "w"))).append(first.equals(com.google.common.collect.Tables.immutableCell("b", 2, "x")))
                    .append(' ').append(t.cellSet().contains(first)).append(t.cellSet().contains(com.google.common.collect.Tables.immutableCell("b", 2, "x"))).append(t.cellSet().contains("b"))
                    .append(' ').append(t.values().contains("v")).append(t.values().contains("x")).append(" | ");
            b.append(t.hashCode()).append(' ').append(t.equals(t)).append(' ');
            com.google.common.collect.Table<String, Integer, String> u = com.google.common.collect.HashBasedTable.create();
            u.put("c", 3, "v");
            u.put("a", 1, "y");
            u.put("b", 2, "w");
            u.put("b", 1, "z");
            b.append(t.equals(u)).append(u.equals(t)).append(' ').append(t.hashCode() == u.hashCode()).append(' ').append(u).append(' ').append(t.equals("t")).append(" | ");
            b.append(t.remove("a", 1)).append(' ').append(t.remove("a", 1)).append(' ').append(t.remove(null, 1)).append(' ').append(t.remove("b", null)).append(' ').append(t.remove("b", 7))
                    .append(' ').append(t).append(' ').append(t.containsRow("a")).append(' ').append(t.size()).append(" | ");
            java.util.Iterator<String> values = t.values().iterator();
            values.next();
            values.remove();
            b.append(t).append(' ');
            java.util.Iterator<com.google.common.collect.Table.Cell<String, Integer, String>> cells = t.cellSet().iterator();
            while (cells.hasNext()) {
                if (cells.next().getRowKey().equals("b")) cells.remove();
            }
            b.append(t).append(' ').append(t.containsRow("b")).append(' ').append(t.size()).append(" | ");
            t.values().clear();
            b.append(t).append(t.isEmpty());
            t.put("n", 0, "m");
            t.clear();
            b.append(' ').append(t).append(' ').append(t.size());
            return b;
        });
        p("guava table nulls", () -> {
            com.google.common.collect.Table<String, String, String> t = com.google.common.collect.HashBasedTable.create();
            StringBuilder b = new StringBuilder();
            for (String[] args : new String[][] {{null, "c", "v"}, {"r", null, "v"}, {"r", "c", null}}) {
                try {
                    b.append(t.put(args[0], args[1], args[2]));
                } catch (NullPointerException e) {
                    b.append("NPE");
                }
                b.append(' ');
            }
            return b.append(t.size());
        });
        p("guava cells", () -> {
            com.google.common.collect.Table.Cell<String, String, String> c = com.google.common.collect.Tables.immutableCell("r", null, "v");
            return c + " " + c.hashCode() + " " + c.equals(com.google.common.collect.Tables.immutableCell("r", null, "v")) + " " + c.getClass().getName();
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    /** Guava's ImmutableMap: copies in order, refusing null, unchangeable, equal to any map of the same entries. */
    static void maps() {
        java.util.Map<String, Integer> in = new java.util.LinkedHashMap<>();
        in.put("b", 2);
        in.put("a", 1);
        in.put("c", 3);
        p("guava map copy", () -> {
            com.google.common.collect.ImmutableMap<String, Integer> m = com.google.common.collect.ImmutableMap.copyOf(in);
            return m + " " + m.size() + " " + m.get("a") + " " + m.get("z") + " " + m.get(null) + " " + m.containsKey("b") + " " + m.containsKey(null) + " " + m.containsValue(3)
                    + " " + m.isEmpty() + " " + m.keySet() + " " + m.values() + " " + m.entrySet() + " " + m.equals(in) + " " + in.equals(m) + " " + m.equals(new java.util.HashMap<>(in))
                    + " " + (m.hashCode() == in.hashCode()) + " " + m.hashCode() + " " + (com.google.common.collect.ImmutableMap.copyOf(m) == m) + " " + m.getOrDefault("z", 9)
                    + " " + m.equals("x") + " " + m.equals(null);
        });
        p("guava map empty", () -> {
            com.google.common.collect.ImmutableMap<String, Integer> e = com.google.common.collect.ImmutableMap.of();
            return e + " " + e.isEmpty() + " " + (com.google.common.collect.ImmutableMap.copyOf(new java.util.HashMap<String, Integer>()) == e) + " " + e.equals(java.util.Map.of())
                    + " " + e.hashCode() + " " + (com.google.common.collect.ImmutableMap.<String, Integer>of() == e);
        });
        p("guava map one", () -> {
            com.google.common.collect.ImmutableMap<String, Integer> one = com.google.common.collect.ImmutableMap.copyOf(java.util.Map.of("k", 5));
            return one + " " + one.size() + " " + one.get("k") + " " + one.equals(java.util.Map.of("k", 5)) + " " + one.hashCode();
        });
        p("guava map changes", () -> {
            com.google.common.collect.ImmutableMap<String, Integer> m = com.google.common.collect.ImmutableMap.copyOf(in);
            StringBuilder b = new StringBuilder();
            for (Runnable r : new Runnable[] {() -> m.put("d", 4), () -> m.remove("a"), () -> m.putAll(java.util.Map.of("e", 5)), () -> m.clear(), () -> m.keySet().remove("a"),
                    () -> m.values().clear(), () -> m.entrySet().clear()}) {
                try {
                    r.run();
                    b.append("changed; ");
                } catch (RuntimeException e) {
                    b.append(e.getClass().getName()).append(' ').append(e.getMessage()).append("; ");
                }
            }
            return b.append(m);
        });
        p("guava map nulls", () -> {
            StringBuilder b = new StringBuilder();
            java.util.Map<String, Integer> nullValue = new java.util.LinkedHashMap<>();
            nullValue.put("a", 1);
            nullValue.put("n", null);
            java.util.Map<String, Integer> nullKey = new java.util.HashMap<>();
            nullKey.put(null, 3);
            for (java.util.Map<String, Integer> m : java.util.List.of(nullValue, nullKey)) {
                try {
                    b.append(com.google.common.collect.ImmutableMap.copyOf(m)).append("; ");
                } catch (RuntimeException e) {
                    b.append(e.getClass().getName()).append(' ').append(e.getMessage()).append("; ");
                }
            }
            return b;
        });
        p("guava map copied", () -> {
            java.util.Map<String, Integer> source = new java.util.LinkedHashMap<>(in);
            com.google.common.collect.ImmutableMap<String, Integer> m = com.google.common.collect.ImmutableMap.copyOf(source);
            source.put("z", 26);
            return m + " " + m.size();
        });
    }

    /** Two iterables one after the other: walked, changed through, when each is asked for its iterator, its ends. */
    private static void concats() {
        java.util.List<java.util.List<String>> lists = java.util.List.of(java.util.List.of(), java.util.List.of("a"), java.util.List.of("b", "c", "d"));
        for (java.util.List<String> a : lists) {
            for (java.util.List<String> b : lists) {
                p("guava concat " + a + b, () -> {
                    java.util.List<String> first = new java.util.ArrayList<>(a), second = new java.util.ArrayList<>(b);
                    Iterable<String> both = com.google.common.collect.Iterables.concat(first, second);
                    StringBuilder r = new StringBuilder().append(both).append(' ');
                    for (String s : both) r.append(s);
                    java.util.Iterator<String> it = both.iterator();
                    r.append(' ').append(LightProbe.t(() -> {
                        it.remove();
                        return "removed";
                    }));
                    while (it.hasNext()) {
                        String s = it.next();
                        it.hasNext();
                        if (!s.equals("c")) it.remove();
                    }
                    r.append(' ').append(LightProbe.t(it::next)).append(' ').append(first).append(second).append(both).append(' ').append(LightProbe.t(() -> {
                        it.remove();
                        it.remove();
                        return "removed";
                    }));
                    first.add("z");
                    return r.append(' ').append(both).append(' ').append(it.hasNext());
                });
            }
        }
        p("guava concat asks", () -> {
            StringBuilder r = new StringBuilder();
            Iterable<String> one = () -> {
                r.append("one ");
                return java.util.List.of("1").iterator();
            }, two = () -> {
                r.append("two ");
                return java.util.List.of("2").iterator();
            };
            Iterable<String> both = com.google.common.collect.Iterables.concat(one, two);
            r.append("made ");
            java.util.Iterator<String> it = both.iterator();
            r.append("walked ").append(it.hasNext()).append(' ').append(it.next()).append(' ').append(it.next()).append(' ').append(it.hasNext());
            return r.toString();
        });
        p("guava concat null", () -> LightProbe.t(() -> com.google.common.collect.Iterables.concat(null, java.util.List.of())) + " " + LightProbe.t(() -> com.google.common.collect.Iterables.concat(java.util.List.of(), null)));
    }
}
