package java.util.stream;

import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.Iterator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/**
 * The model of java.util.stream.Collectors. Concurrent map collectors (groupingByConcurrent, toConcurrentMap)
 * are not modelled.
 */
public final class Collectors {
    private Collectors() {}

    private static final Set<Collector.Characteristics> CHARS_NONE = Collections.emptySet();
    private static final Set<Collector.Characteristics> CHARS_ID =
            Collections.unmodifiableSet(EnumSet.of(Collector.Characteristics.IDENTITY_FINISH));
    private static final Set<Collector.Characteristics> CHARS_UNORDERED =
            Collections.unmodifiableSet(EnumSet.of(Collector.Characteristics.UNORDERED));
    private static final Set<Collector.Characteristics> CHARS_UNORDERED_ID =
            Collections.unmodifiableSet(EnumSet.of(Collector.Characteristics.UNORDERED, Collector.Characteristics.IDENTITY_FINISH));

    /** Plain collector implementation holding its four functions and characteristics set. */
    static final class PlainCollector<T, A, R> implements Collector<T, A, R> {
        private final Supplier<A> supplier;
        private final BiConsumer<A, T> accumulator;
        private final BinaryOperator<A> combiner;
        private final Function<A, R> finisher;
        private final Set<Collector.Characteristics> characteristics;

        PlainCollector(Supplier<A> supplier,
                       BiConsumer<A, T> accumulator,
                       BinaryOperator<A> combiner,
                       Function<A, R> finisher,
                       Set<Collector.Characteristics> characteristics) {
            this.supplier = supplier;
            this.accumulator = accumulator;
            this.combiner = combiner;
            this.finisher = finisher;
            this.characteristics = characteristics;
        }

        @Override
        public Supplier<A> supplier() {
            return supplier;
        }

        @Override
        public BiConsumer<A, T> accumulator() {
            return accumulator;
        }

        @Override
        public BinaryOperator<A> combiner() {
            return combiner;
        }

        @Override
        public Function<A, R> finisher() {
            return finisher;
        }

        @Override
        public Set<Collector.Characteristics> characteristics() {
            return characteristics;
        }
    }

    @SuppressWarnings("unchecked")
    private static <I, R> Function<I, R> identityCast() {
        return i -> (R) i;
    }

    private static IllegalStateException duplicateKey(Object k, Object u, Object v) {
        return new IllegalStateException("Duplicate key " + k + " (attempted merging values " + u + " and " + v + ")");
    }

    // ---- collections ----

    public static <T, C extends Collection<T>> Collector<T, ?, C> toCollection(Supplier<C> collectionFactory) {
        return new PlainCollector<>(collectionFactory, Collection::add, (left, right) -> {
            left.addAll(right);
            return left;
        }, Function.identity(), CHARS_ID);
    }

    public static <T> Collector<T, ?, List<T>> toList() {
        return new PlainCollector<>(ArrayList::new, List::add, (left, right) -> {
            left.addAll(right);
            return left;
        }, Function.identity(), CHARS_ID);
    }

    public static <T> Collector<T, ?, List<T>> toUnmodifiableList() {
        return new PlainCollector<T, List<T>, List<T>>(ArrayList::new, List::add, (left, right) -> {
            left.addAll(right);
            return left;
        }, List::copyOf, CHARS_NONE);
    }

    public static <T> Collector<T, ?, Set<T>> toSet() {
        return new PlainCollector<>(HashSet::new, Set::add, (left, right) -> {
            if (left.size() < right.size()) {
                right.addAll(left);
                return right;
            }
            left.addAll(right);
            return left;
        }, Function.identity(), CHARS_UNORDERED_ID);
    }

    public static <T> Collector<T, ?, Set<T>> toUnmodifiableSet() {
        return new PlainCollector<T, Set<T>, Set<T>>(HashSet::new, Set::add, (left, right) -> {
            if (left.size() < right.size()) {
                right.addAll(left);
                return right;
            }
            left.addAll(right);
            return left;
        }, Set::copyOf, CHARS_UNORDERED);
    }

    // ---- joining ----

    public static Collector<CharSequence, ?, String> joining() {
        return new PlainCollector<>(StringBuilder::new, StringBuilder::append, (left, right) -> {
            left.append(right);
            return left;
        }, StringBuilder::toString, CHARS_NONE);
    }

    public static Collector<CharSequence, ?, String> joining(CharSequence delimiter) {
        return joining(delimiter, "", "");
    }

    public static Collector<CharSequence, ?, String> joining(CharSequence delimiter, CharSequence prefix, CharSequence suffix) {
        return new PlainCollector<>(
                () -> new StringJoiner(delimiter, prefix, suffix),
                StringJoiner::add,
                StringJoiner::merge,
                StringJoiner::toString,
                CHARS_NONE);
    }

    // ---- adapters ----

    public static <T, U, A, R> Collector<T, ?, R> mapping(Function<? super T, ? extends U> mapper,
                                                          Collector<? super U, A, R> downstream) {
        BiConsumer<A, ? super U> downAcc = downstream.accumulator();
        return new PlainCollector<>(
                downstream.supplier(),
                (acc, t) -> downAcc.accept(acc, mapper.apply(t)),
                downstream.combiner(),
                downstream.finisher(),
                downstream.characteristics());
    }

    public static <T, U, A, R> Collector<T, ?, R> flatMapping(Function<? super T, ? extends Stream<? extends U>> mapper,
                                                              Collector<? super U, A, R> downstream) {
        BiConsumer<A, ? super U> downAcc = downstream.accumulator();
        return new PlainCollector<>(
                downstream.supplier(),
                (acc, t) -> {
                    try (Stream<? extends U> inner = mapper.apply(t)) {
                        if (inner != null) {
                            inner.sequential().forEach(u -> downAcc.accept(acc, u));
                        }
                    }
                },
                downstream.combiner(),
                downstream.finisher(),
                downstream.characteristics());
    }

    public static <T, A, R> Collector<T, ?, R> filtering(Predicate<? super T> predicate,
                                                         Collector<? super T, A, R> downstream) {
        BiConsumer<A, ? super T> downAcc = downstream.accumulator();
        return new PlainCollector<>(
                downstream.supplier(),
                (acc, t) -> {
                    if (predicate.test(t)) downAcc.accept(acc, t);
                },
                downstream.combiner(),
                downstream.finisher(),
                downstream.characteristics());
    }

    public static <T, A, R, RR> Collector<T, A, RR> collectingAndThen(Collector<T, A, R> downstream,
                                                                      Function<R, RR> finisher) {
        Set<Collector.Characteristics> chars = downstream.characteristics();
        if (chars.contains(Collector.Characteristics.IDENTITY_FINISH)) {
            if (chars.size() == 1) {
                chars = CHARS_NONE;
            } else {
                EnumSet<Collector.Characteristics> copy = EnumSet.copyOf(chars);
                copy.remove(Collector.Characteristics.IDENTITY_FINISH);
                chars = Collections.unmodifiableSet(copy);
            }
        }
        return new PlainCollector<>(
                downstream.supplier(),
                downstream.accumulator(),
                downstream.combiner(),
                downstream.finisher().andThen(finisher),
                chars);
    }

    // ---- numeric and reducing collectors ----

    public static <T> Collector<T, ?, Long> counting() {
        return new PlainCollector<>(
                () -> new long[1],
                (a, t) -> a[0]++,
                (a, b) -> {
                    a[0] += b[0];
                    return a;
                },
                a -> a[0],
                CHARS_NONE);
    }

    public static <T> Collector<T, ?, Optional<T>> minBy(Comparator<? super T> comparator) {
        return reducing(BinaryOperator.minBy(comparator));
    }

    public static <T> Collector<T, ?, Optional<T>> maxBy(Comparator<? super T> comparator) {
        return reducing(BinaryOperator.maxBy(comparator));
    }

    public static <T> Collector<T, ?, Integer> summingInt(ToIntFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new int[1],
                (a, t) -> a[0] += mapper.applyAsInt(t),
                (a, b) -> {
                    a[0] += b[0];
                    return a;
                },
                a -> a[0],
                CHARS_NONE);
    }

    public static <T> Collector<T, ?, Long> summingLong(ToLongFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new long[1],
                (a, t) -> a[0] += mapper.applyAsLong(t),
                (a, b) -> {
                    a[0] += b[0];
                    return a;
                },
                a -> a[0],
                CHARS_NONE);
    }

    private static void addKahan(double[] state, double value) {
        double y = value - state[1];
        double s = state[0] + y;
        state[1] = (s - state[0]) - y;
        state[0] = s;
    }

    private static double finishKahan(double[] state, int plainIndex) {
        double total = state[0] - state[1];
        return (Double.isNaN(total) && Double.isInfinite(state[plainIndex])) ? state[plainIndex] : total;
    }

    public static <T> Collector<T, ?, Double> summingDouble(ToDoubleFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new double[3],
                (a, t) -> {
                    double v = mapper.applyAsDouble(t);
                    addKahan(a, v);
                    a[2] += v;
                },
                (a, b) -> {
                    addKahan(a, b[0]);
                    addKahan(a, -b[1]);
                    a[2] += b[2];
                    return a;
                },
                a -> finishKahan(a, 2),
                CHARS_NONE);
    }

    public static <T> Collector<T, ?, Double> averagingInt(ToIntFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new long[2],
                (a, t) -> {
                    a[0] += mapper.applyAsInt(t);
                    a[1]++;
                },
                (a, b) -> {
                    a[0] += b[0];
                    a[1] += b[1];
                    return a;
                },
                a -> a[1] == 0L ? 0.0d : (double) a[0] / a[1],
                CHARS_NONE);
    }

    public static <T> Collector<T, ?, Double> averagingLong(ToLongFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new long[2],
                (a, t) -> {
                    a[0] += mapper.applyAsLong(t);
                    a[1]++;
                },
                (a, b) -> {
                    a[0] += b[0];
                    a[1] += b[1];
                    return a;
                },
                a -> a[1] == 0L ? 0.0d : (double) a[0] / a[1],
                CHARS_NONE);
    }

    public static <T> Collector<T, ?, Double> averagingDouble(ToDoubleFunction<? super T> mapper) {
        return new PlainCollector<>(
                () -> new double[4],
                (a, t) -> {
                    double v = mapper.applyAsDouble(t);
                    addKahan(a, v);
                    a[2]++;
                    a[3] += v;
                },
                (a, b) -> {
                    addKahan(a, b[0]);
                    addKahan(a, -b[1]);
                    a[2] += b[2];
                    a[3] += b[3];
                    return a;
                },
                a -> a[2] == 0.0d ? 0.0d : finishKahan(a, 3) / a[2],
                CHARS_NONE);
    }

    @SuppressWarnings("unchecked")
    public static <T> Collector<T, ?, T> reducing(T identity, BinaryOperator<T> op) {
        return new PlainCollector<>(
                () -> new Object[] {identity},
                (a, t) -> a[0] = op.apply((T) a[0], t),
                (a, b) -> {
                    a[0] = op.apply((T) a[0], (T) b[0]);
                    return a;
                },
                a -> (T) a[0],
                CHARS_NONE);
    }

    private static final class OptionalHold<T> {
        T value;
        boolean present;
    }

    public static <T> Collector<T, ?, Optional<T>> reducing(BinaryOperator<T> op) {
        return new PlainCollector<>(
                OptionalHold<T>::new,
                (h, t) -> {
                    if (h.present) {
                        h.value = op.apply(h.value, t);
                    } else {
                        h.value = t;
                        h.present = true;
                    }
                },
                (a, b) -> {
                    if (b.present) {
                        if (a.present) a.value = op.apply(a.value, b.value);
                        else {
                            a.value = b.value;
                            a.present = true;
                        }
                    }
                    return a;
                },
                h -> Optional.ofNullable(h.value),
                CHARS_NONE);
    }

    @SuppressWarnings("unchecked")
    public static <T, U> Collector<T, ?, U> reducing(U identity, Function<? super T, ? extends U> mapper, BinaryOperator<U> op) {
        return new PlainCollector<>(
                () -> new Object[] {identity},
                (a, t) -> a[0] = op.apply((U) a[0], mapper.apply(t)),
                (a, b) -> {
                    a[0] = op.apply((U) a[0], (U) b[0]);
                    return a;
                },
                a -> (U) a[0],
                CHARS_NONE);
    }

    // ---- grouping and partitioning ----

    public static <T, K> Collector<T, ?, Map<K, List<T>>> groupingBy(Function<? super T, ? extends K> classifier) {
        return groupingBy(classifier, toList());
    }

    public static <T, K, A, D> Collector<T, ?, Map<K, D>> groupingBy(Function<? super T, ? extends K> classifier,
                                                                     Collector<? super T, A, D> downstream) {
        return groupingBy(classifier, HashMap::new, downstream);
    }

    @SuppressWarnings("unchecked")
    public static <T, K, D, A, M extends Map<K, D>> Collector<T, ?, M> groupingBy(Function<? super T, ? extends K> classifier,
                                                                                   Supplier<M> mapFactory,
                                                                                   Collector<? super T, A, D> downstream) {
        Supplier<A> downSupplier = downstream.supplier();
        BiConsumer<A, ? super T> downAcc = downstream.accumulator();
        BinaryOperator<A> downComb = downstream.combiner();
        BiConsumer<Map<K, A>, T> acc = (map, t) -> {
            K key = Objects.requireNonNull(classifier.apply(t), "element cannot be mapped to a null key");
            A box = map.computeIfAbsent(key, k -> downSupplier.get());
            downAcc.accept(box, t);
        };
        BinaryOperator<Map<K, A>> comb = (left, right) -> {
            for (Map.Entry<K, A> entry : right.entrySet()) {
                left.merge(entry.getKey(), entry.getValue(), downComb);
            }
            return left;
        };
        Supplier<Map<K, A>> sup = (Supplier<Map<K, A>>) (Supplier<?>) mapFactory;
        if (downstream.characteristics().contains(Collector.Characteristics.IDENTITY_FINISH)) {
            return new PlainCollector<>(sup, acc, comb, identityCast(), CHARS_ID);
        }
        Function<A, D> downFin = downstream.finisher();
        Function<Map<K, A>, M> fin = map -> {
            Map<K, Object> raw = (Map<K, Object>) map;
            raw.replaceAll((k, v) -> downFin.apply((A) v));
            return (M) raw;
        };
        return new PlainCollector<>(sup, acc, comb, fin, CHARS_NONE);
    }

    /** Two-slot unmodifiable map returned by partitioningBy (keys false then true). */
    private static final class PartitionMap<E> extends AbstractMap<Boolean, E> {
        final E forTrue;
        final E forFalse;

        PartitionMap(E forTrue, E forFalse) {
            this.forTrue = forTrue;
            this.forFalse = forFalse;
        }

        @Override
        public Set<Map.Entry<Boolean, E>> entrySet() {
            return new AbstractSet<>() {
                @Override
                public Iterator<Map.Entry<Boolean, E>> iterator() {
                    return new Iterator<>() {
                        private int step;

                        @Override
                        public boolean hasNext() {
                            return step < 2;
                        }

                        @Override
                        public Map.Entry<Boolean, E> next() {
                            if (step == 0) {
                                step = 1;
                                return new SimpleImmutableEntry<>(Boolean.FALSE, forFalse);
                            }
                            if (step == 1) {
                                step = 2;
                                return new SimpleImmutableEntry<>(Boolean.TRUE, forTrue);
                            }
                            throw new NoSuchElementException();
                        }
                    };
                }

                @Override
                public int size() {
                    return 2;
                }
            };
        }
    }

    public static <T> Collector<T, ?, Map<Boolean, List<T>>> partitioningBy(Predicate<? super T> predicate) {
        return partitioningBy(predicate, toList());
    }

    @SuppressWarnings("unchecked")
    public static <T, D, A> Collector<T, ?, Map<Boolean, D>> partitioningBy(Predicate<? super T> predicate,
                                                                            Collector<? super T, A, D> downstream) {
        BiConsumer<A, ? super T> downAcc = downstream.accumulator();
        BinaryOperator<A> downComb = downstream.combiner();
        Supplier<PartitionMap<A>> sup = () -> new PartitionMap<>(downstream.supplier().get(), downstream.supplier().get());
        BiConsumer<PartitionMap<A>, T> acc = (p, t) -> downAcc.accept(predicate.test(t) ? p.forTrue : p.forFalse, t);
        BinaryOperator<PartitionMap<A>> comb = (a, b) -> new PartitionMap<>(downComb.apply(a.forTrue, b.forTrue), downComb.apply(a.forFalse, b.forFalse));
        if (downstream.characteristics().contains(Collector.Characteristics.IDENTITY_FINISH)) {
            return new PlainCollector<>(sup, acc, comb, identityCast(), CHARS_ID);
        }
        Function<A, D> downFin = downstream.finisher();
        return new PlainCollector<>(sup, acc, comb, p -> new PartitionMap<>(downFin.apply(p.forTrue), downFin.apply(p.forFalse)), CHARS_NONE);
    }

    // ---- map collectors ----

    private static <K, V, M extends Map<K, V>> BinaryOperator<M> uniqueMapCombiner() {
        return (left, right) -> {
            for (Map.Entry<K, V> e : right.entrySet()) {
                K k = e.getKey();
                V v = Objects.requireNonNull(e.getValue());
                V prev = left.putIfAbsent(k, v);
                if (prev != null) throw duplicateKey(k, prev, v);
            }
            return left;
        };
    }

    private static <K, V, M extends Map<K, V>> BinaryOperator<M> mergingMapCombiner(BinaryOperator<V> mergeFunction) {
        return (left, right) -> {
            for (Map.Entry<K, V> e : right.entrySet()) {
                left.merge(e.getKey(), e.getValue(), mergeFunction);
            }
            return left;
        };
    }

    public static <T, K, U> Collector<T, ?, Map<K, U>> toMap(Function<? super T, ? extends K> keyMapper,
                                                             Function<? super T, ? extends U> valueMapper) {
        return new PlainCollector<>(
                HashMap::new,
                (map, t) -> {
                    K k = keyMapper.apply(t);
                    U v = Objects.requireNonNull(valueMapper.apply(t));
                    U prev = map.putIfAbsent(k, v);
                    if (prev != null) throw duplicateKey(k, prev, v);
                },
                uniqueMapCombiner(),
                Function.identity(),
                CHARS_ID);
    }

    public static <T, K, U> Collector<T, ?, Map<K, U>> toUnmodifiableMap(Function<? super T, ? extends K> keyMapper,
                                                                         Function<? super T, ? extends U> valueMapper) {
        Objects.requireNonNull(keyMapper, "keyMapper");
        Objects.requireNonNull(valueMapper, "valueMapper");
        return new PlainCollector<>(
                HashMap<K, U>::new,
                (map, t) -> {
                    K k = Objects.requireNonNull(keyMapper.apply(t));
                    U v = Objects.requireNonNull(valueMapper.apply(t));
                    U prev = map.putIfAbsent(k, v);
                    if (prev != null) throw duplicateKey(k, prev, v);
                },
                uniqueMapCombiner(),
                Map::copyOf,
                CHARS_NONE);
    }

    public static <T, K, U> Collector<T, ?, Map<K, U>> toMap(Function<? super T, ? extends K> keyMapper,
                                                             Function<? super T, ? extends U> valueMapper,
                                                             BinaryOperator<U> mergeFunction) {
        return toMap(keyMapper, valueMapper, mergeFunction, HashMap::new);
    }

    public static <T, K, U> Collector<T, ?, Map<K, U>> toUnmodifiableMap(Function<? super T, ? extends K> keyMapper,
                                                                         Function<? super T, ? extends U> valueMapper,
                                                                         BinaryOperator<U> mergeFunction) {
        Objects.requireNonNull(keyMapper, "keyMapper");
        Objects.requireNonNull(valueMapper, "valueMapper");
        Objects.requireNonNull(mergeFunction, "mergeFunction");
        return new PlainCollector<>(
                HashMap<K, U>::new,
                (map, t) -> {
                    K k = Objects.requireNonNull(keyMapper.apply(t));
                    U v = Objects.requireNonNull(valueMapper.apply(t));
                    map.merge(k, v, mergeFunction);
                },
                mergingMapCombiner(mergeFunction),
                Map::copyOf,
                CHARS_NONE);
    }

    public static <T, K, U, M extends Map<K, U>> Collector<T, ?, M> toMap(Function<? super T, ? extends K> keyMapper,
                                                                          Function<? super T, ? extends U> valueMapper,
                                                                          BinaryOperator<U> mergeFunction,
                                                                          Supplier<M> mapFactory) {
        return new PlainCollector<>(
                mapFactory,
                (map, t) -> map.merge(keyMapper.apply(t), valueMapper.apply(t), mergeFunction),
                mergingMapCombiner(mergeFunction),
                Function.identity(),
                CHARS_ID);
    }

    // ---- summarizing ----

    public static <T> Collector<T, ?, IntSummaryStatistics> summarizingInt(ToIntFunction<? super T> mapper) {
        return new PlainCollector<>(
                IntSummaryStatistics::new,
                (s, t) -> s.accept(mapper.applyAsInt(t)),
                (a, b) -> {
                    a.combine(b);
                    return a;
                },
                Function.identity(),
                CHARS_ID);
    }

    public static <T> Collector<T, ?, LongSummaryStatistics> summarizingLong(ToLongFunction<? super T> mapper) {
        return new PlainCollector<>(
                LongSummaryStatistics::new,
                (s, t) -> s.accept(mapper.applyAsLong(t)),
                (a, b) -> {
                    a.combine(b);
                    return a;
                },
                Function.identity(),
                CHARS_ID);
    }

    public static <T> Collector<T, ?, DoubleSummaryStatistics> summarizingDouble(ToDoubleFunction<? super T> mapper) {
        return new PlainCollector<>(
                DoubleSummaryStatistics::new,
                (s, t) -> s.accept(mapper.applyAsDouble(t)),
                (a, b) -> {
                    a.combine(b);
                    return a;
                },
                Function.identity(),
                CHARS_ID);
    }

    // ---- teeing ----

    private static final class TeePair<A1, A2> {
        A1 first;
        A2 second;

        TeePair(A1 first, A2 second) {
            this.first = first;
            this.second = second;
        }
    }

    public static <T, R1, R2, R> Collector<T, ?, R> teeing(Collector<? super T, ?, R1> downstream1,
                                                           Collector<? super T, ?, R2> downstream2,
                                                           BiFunction<? super R1, ? super R2, R> merger) {
        return teeingTyped(downstream1, downstream2, merger);
    }

    private static <T, A1, A2, R1, R2, R> Collector<T, ?, R> teeingTyped(Collector<? super T, A1, R1> d1,
                                                                         Collector<? super T, A2, R2> d2,
                                                                         BiFunction<? super R1, ? super R2, R> merger) {
        Objects.requireNonNull(d1, "downstream1");
        Objects.requireNonNull(d2, "downstream2");
        Objects.requireNonNull(merger, "merger");

        Supplier<A1> sup1 = Objects.requireNonNull(d1.supplier(), "downstream1 supplier");
        Supplier<A2> sup2 = Objects.requireNonNull(d2.supplier(), "downstream2 supplier");
        BiConsumer<A1, ? super T> acc1 = Objects.requireNonNull(d1.accumulator(), "downstream1 accumulator");
        BiConsumer<A2, ? super T> acc2 = Objects.requireNonNull(d2.accumulator(), "downstream2 accumulator");
        BinaryOperator<A1> comb1 = Objects.requireNonNull(d1.combiner(), "downstream1 combiner");
        BinaryOperator<A2> comb2 = Objects.requireNonNull(d2.combiner(), "downstream2 combiner");
        Function<A1, R1> fin1 = Objects.requireNonNull(d1.finisher(), "downstream1 finisher");
        Function<A2, R2> fin2 = Objects.requireNonNull(d2.finisher(), "downstream2 finisher");

        Set<Collector.Characteristics> c1 = d1.characteristics();
        Set<Collector.Characteristics> c2 = d2.characteristics();
        EnumSet<Collector.Characteristics> common = EnumSet.noneOf(Collector.Characteristics.class);
        if (c1.contains(Collector.Characteristics.UNORDERED) && c2.contains(Collector.Characteristics.UNORDERED)) {
            common.add(Collector.Characteristics.UNORDERED);
        }
        if (c1.contains(Collector.Characteristics.CONCURRENT) && c2.contains(Collector.Characteristics.CONCURRENT)) {
            common.add(Collector.Characteristics.CONCURRENT);
        }
        Set<Collector.Characteristics> chars = common.isEmpty() ? CHARS_NONE : Collections.unmodifiableSet(common);

        return new PlainCollector<>(
                () -> new TeePair<>(sup1.get(), sup2.get()),
                (pair, t) -> {
                    acc1.accept(pair.first, t);
                    acc2.accept(pair.second, t);
                },
                (left, right) -> {
                    left.first = comb1.apply(left.first, right.first);
                    left.second = comb2.apply(left.second, right.second);
                    return left;
                },
                pair -> merger.apply(fin1.apply(pair.first), fin2.apply(pair.second)),
                chars);
    }
}
