package java.util.stream;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.LongConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;
import java.util.function.ToLongFunction;

/** Reference stream implementation: stages chain push takers from terminal operation back to source. */
class RefFlow<T> extends StageState<T, Stream<T>> implements Stream<T> {
    RefFlow(StreamControl control, StageState<?, ?> up, int flags, boolean shortCircuit) {
        super(control, up, flags, shortCircuit);
    }

    @SuppressWarnings("unchecked")
    static <X> Takers.ObjTaker<X> asObj(Takers.BaseTaker t) {
        return (Takers.ObjTaker<X>) t;
    }

    static <T> RefFlow<T> fromSpliterator(Spliterator<T> sp, boolean parallel) {
        int f = sp.characteristics() & STREAM_FLAGS;
        if ((f & Spliterator.SORTED) != 0 && sp.getComparator() != null) f &= ~Spliterator.SORTED;
        return new Source<>(new StreamControl(parallel), sp, f);
    }

    static <T> RefFlow<T> fromSupplier(Supplier<? extends Spliterator<T>> supplier, int chars, boolean parallel) {
        return new SupplierSource<>(new StreamControl(parallel), supplier, chars & STREAM_FLAGS);
    }

    // ---- root sources ----

    private static final class Source<T> extends RefFlow<T> {
        private final Spliterator<T> src;

        Source(StreamControl control, Spliterator<T> src, int flags) {
            super(control, null, flags, false);
            this.src = src;
        }

        @Override
        void bindSource() {}

        @Override
        long sourceExactSize() {
            return src.getExactSizeIfKnown();
        }

        @Override
        long sourceEstimateSize() {
            return src.estimateSize();
        }

        @Override
        void driveSource(Takers.BaseTaker entry, boolean mayStop) {
            Takers.ObjTaker<T> t = asObj(entry);
            if (mayStop) {
                while (!t.stopped() && src.tryAdvance(t)) {}
            } else {
                src.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return src.tryAdvance(asObj(entry));
        }

        @Override
        public Spliterator<T> spliterator() {
            claimForTerminal();
            return src;
        }
    }

    private static final class SupplierSource<T> extends RefFlow<T> {
        private final Supplier<? extends Spliterator<T>> supplier;
        private Spliterator<T> bound;

        SupplierSource(StreamControl control, Supplier<? extends Spliterator<T>> supplier, int flags) {
            super(control, null, flags, false);
            this.supplier = supplier;
        }

        private Spliterator<T> bind() {
            if (bound == null) bound = supplier.get();
            return bound;
        }

        @Override
        void bindSource() {
            bind();
        }

        @Override
        long sourceExactSize() {
            return bind().getExactSizeIfKnown();
        }

        @Override
        long sourceEstimateSize() {
            return bind().estimateSize();
        }

        @Override
        void driveSource(Takers.BaseTaker entry, boolean mayStop) {
            Takers.ObjTaker<T> t = asObj(entry);
            Spliterator<T> sp = bind();
            if (mayStop) {
                while (!t.stopped() && sp.tryAdvance(t)) {}
            } else {
                sp.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return bind().tryAdvance(asObj(entry));
        }

        @Override
        public Spliterator<T> spliterator() {
            claimForTerminal();
            return new Sources.LazyRefSpliterator<>(supplier);
        }
    }

    // ---- intermediate operations ----

    @Override
    public Stream<T> unordered() {
        if (!isOrdered()) return this;
        claimForLink();
        return new RefFlow<>(control, this, flags & ~Spliterator.ORDERED, shortCircuit);
    }

    @Override
    public Stream<T> filter(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { if (predicate.test(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <R> Stream<R> map(Function<? super T, ? extends R> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<R> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { next.accept(mapper.apply(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream mapToInt(ToIntFunction<? super T> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { next.accept(mapper.applyAsInt(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream mapToLong(ToLongFunction<? super T> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { next.accept(mapper.applyAsLong(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream mapToDouble(ToDoubleFunction<? super T> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { next.accept(mapper.applyAsDouble(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <R> Stream<R> flatMap(Function<? super T, ? extends Stream<? extends R>> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new RefFlow<>(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<R> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    @Override
                    public void accept(T v) {
                        try (Stream<? extends R> inner = mapper.apply(v)) {
                            if (inner != null && !next.stopped()) Takers.driveRefInner(inner, next);
                        }
                    }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream flatMapToInt(Function<? super T, ? extends IntStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override
                    public void accept(T v) {
                        try (IntStream inner = mapper.apply(v)) {
                            if (inner != null && !next.stopped()) Takers.driveIntInner(inner, next);
                        }
                    }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream flatMapToLong(Function<? super T, ? extends LongStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override
                    public void accept(T v) {
                        try (LongStream inner = mapper.apply(v)) {
                            if (inner != null && !next.stopped()) Takers.driveLongInner(inner, next);
                        }
                    }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream flatMapToDouble(Function<? super T, ? extends DoubleStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override
                    public void accept(T v) {
                        try (DoubleStream inner = mapper.apply(v)) {
                            if (inner != null && !next.stopped()) Takers.driveDoubleInner(inner, next);
                        }
                    }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <R> Stream<R> mapMulti(BiConsumer<? super T, ? super Consumer<R>> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new RefFlow<>(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<R> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream mapMultiToInt(BiConsumer<? super T, ? super IntConsumer> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream mapMultiToLong(BiConsumer<? super T, ? super LongConsumer> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream mapMultiToDouble(BiConsumer<? super T, ? super DoubleConsumer> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> distinct() {
        claimForLink();
        boolean already = isDistinct();
        // Distinct clears SIZED/SUBSIZED even when already DISTINCT (matches JDK peek/count behavior).
        int f = (flags | Spliterator.DISTINCT) & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        if (already) return new RefFlow<>(control, this, f, shortCircuit);
        return new RefFlow<>(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                HashSet<T> seen = new HashSet<>();
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { if (seen.add(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> sorted() {
        claimForLink();
        int f = flags | Spliterator.ORDERED | Spliterator.SORTED;
        if (isNaturalSorted()) return new RefFlow<>(control, this, f, shortCircuit);
        return new RefFlow<>(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                return sortedTaker(asObj(downstream), null);
            }
        };
    }

    @Override
    public Stream<T> sorted(Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator);
        claimForLink();
        int f = (flags | Spliterator.ORDERED) & ~Spliterator.SORTED;
        return new RefFlow<>(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                return sortedTaker(asObj(downstream), comparator);
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static <T> Takers.ObjTaker<T> sortedTaker(Takers.ObjTaker<T> next, Comparator<? super T> comparator) {
        ArrayList<T> all = new ArrayList<>();
        return new Takers.ObjTaker<>() {
            @Override
            public void accept(T v) {
                all.add(v);
            }

            @Override
            public void complete() {
                Object[] arr = all.toArray();
                if (comparator == null) Arrays.sort(arr);
                else Arrays.sort((T[]) arr, comparator);
                for (int i = 0; i < arr.length; i++) {
                    if (next.stopped()) break;
                    next.accept((T) arr[i]);
                }
                next.complete();
            }
        };
    }

    @Override
    public Stream<T> peek(Consumer<? super T> action) {
        Objects.requireNonNull(action);
        claimForLink();
        return new RefFlow<>(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    @Override public void accept(T v) { action.accept(v); next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> limit(long maxSize) {
        if (maxSize < 0L) throw new IllegalArgumentException(Long.toString(maxSize));
        claimForLink();
        return new RefFlow<>(control, this, flags, true) {
            @Override
            long adjustSize(long srcSize) {
                return Math.min(up.adjustSize(srcSize), maxSize);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    private long rem = maxSize;
                    @Override public void accept(T v) { if (rem > 0L) { rem--; next.accept(v); } }
                    @Override public boolean stopped() { return rem <= 0L || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> skip(long n) {
        if (n < 0L) throw new IllegalArgumentException(Long.toString(n));
        if (n == 0L) return this;
        claimForLink();
        return new RefFlow<>(control, this, flags, shortCircuit) {
            @Override
            long adjustSize(long srcSize) {
                return Math.max(0L, up.adjustSize(srcSize) - n);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    private long left = n;
                    @Override public void accept(T v) { if (left > 0L) left--; else next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> takeWhile(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), true) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    private boolean taking = true;
                    @Override public void accept(T v) { if (taking && (taking = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return !taking || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<T> dropWhile(Predicate<? super T> predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<T> next = asObj(downstream);
                return new Takers.ObjTaker<T>() {
                    private boolean dropping = true;
                    @Override public void accept(T v) { if (!dropping || !(dropping = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    // ---- terminal operations ----

    @Override
    public Spliterator<T> spliterator() {
        claimForTerminal();
        return new Takers.RefStepper<>(this);
    }

    @Override
    public Iterator<T> iterator() {
        return Spliterators.iterator(spliterator());
    }

    @Override
    public void forEach(Consumer<? super T> action) {
        Objects.requireNonNull(action);
        claimForTerminal();
        run(Takers.ofObj(action), false);
    }

    @Override
    public void forEachOrdered(Consumer<? super T> action) {
        forEach(action);
    }

    @Override
    public Object[] toArray() {
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) {
            if (known >= MAX_ARRAY_SIZE) throw new IllegalArgumentException("Stream size exceeds max array size");
            Object[][] box = {new Object[(int) known]};
            int[] idx = {0};
            run(Takers.ofObj(v -> {
                if (idx[0] == box[0].length) box[0] = Arrays.copyOf(box[0], box[0].length == 0 ? 8 : box[0].length * 2);
                box[0][idx[0]++] = v;
            }), false);
            return idx[0] == box[0].length ? box[0] : Arrays.copyOf(box[0], idx[0]);
        }
        ArrayList<Object> buf = new ArrayList<>();
        run(Takers.ofObj(buf::add), false);
        return buf.toArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <A> A[] toArray(IntFunction<A[]> generator) {
        Objects.requireNonNull(generator);
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) {
            if (known >= MAX_ARRAY_SIZE) throw new IllegalArgumentException("Stream size exceeds max array size");
            int size = (int) known;
            A[] out = generator.apply(size);
            if (out.length != size) {
                throw new IllegalStateException("Begin size " + size + " is not equal to fixed size " + out.length);
            }
            int[] idx = {0};
            run(Takers.ofObj(v -> out[idx[0]++] = (A) v), false);
            return out;
        }
        ArrayList<Object> buf = new ArrayList<>();
        run(Takers.ofObj(buf::add), false);
        int count = buf.size();
        A[] out = generator.apply(count);
        if (out.length < count) throw new IndexOutOfBoundsException("does not fit");
        System.arraycopy(buf.toArray(), 0, out, 0, count);
        return out;
    }

    @SuppressWarnings("unchecked")
    @Override
    public T reduce(T identity, BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator);
        claimForTerminal();
        Object[] acc = {identity};
        run(Takers.ofObj((T v) -> acc[0] = accumulator.apply((T) acc[0], v)), false);
        return (T) acc[0];
    }

    @SuppressWarnings("unchecked")
    @Override
    public Optional<T> reduce(BinaryOperator<T> accumulator) {
        Objects.requireNonNull(accumulator);
        claimForTerminal();
        boolean[] found = {false};
        Object[] acc = {null};
        run(Takers.ofObj((T v) -> {
            if (!found[0]) {
                found[0] = true;
                acc[0] = v;
            } else {
                acc[0] = accumulator.apply((T) acc[0], v);
            }
        }), false);
        return found[0] ? Optional.of((T) acc[0]) : Optional.empty();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <U> U reduce(U identity, BiFunction<U, ? super T, U> accumulator, BinaryOperator<U> combiner) {
        Objects.requireNonNull(accumulator);
        Objects.requireNonNull(combiner);
        claimForTerminal();
        Object[] acc = {identity};
        run(Takers.ofObj((T v) -> acc[0] = accumulator.apply((U) acc[0], v)), false);
        return (U) acc[0];
    }

    @Override
    public <R> R collect(Supplier<R> supplier, BiConsumer<R, ? super T> accumulator, BiConsumer<R, R> combiner) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(accumulator);
        Objects.requireNonNull(combiner);
        claimForTerminal();
        R box = supplier.get();
        run(Takers.ofObj((T v) -> accumulator.accept(box, v)), false);
        return box;
    }

    @SuppressWarnings("unchecked")
    @Override
    public <R, A> R collect(Collector<? super T, A, R> collector) {
        Objects.requireNonNull(collector);
        claimForTerminal();
        A box = collector.supplier().get();
        BiConsumer<A, ? super T> acc = collector.accumulator();
        run(Takers.ofObj((T v) -> acc.accept(box, v)), false);
        return collector.characteristics().contains(Collector.Characteristics.IDENTITY_FINISH)
                ? (R) box
                : collector.finisher().apply(box);
    }

    @Override
    public Optional<T> min(Comparator<? super T> comparator) {
        return reduce(BinaryOperator.minBy(comparator));
    }

    @Override
    public Optional<T> max(Comparator<? super T> comparator) {
        return reduce(BinaryOperator.maxBy(comparator));
    }

    @Override
    public long count() {
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) return known;
        long[] total = {0L};
        run(Takers.ofObj(v -> total[0]++), false);
        return total[0];
    }

    private boolean match(Predicate<? super T> predicate, boolean stopOn, boolean resultOnStop) {
        Objects.requireNonNull(predicate);
        claimForTerminal();
        boolean[] done = {false};
        boolean[] result = {!resultOnStop};
        run(new Takers.ObjTaker<T>() {
            @Override
            public void accept(T v) {
                if (!done[0] && predicate.test(v) == stopOn) {
                    done[0] = true;
                    result[0] = resultOnStop;
                }
            }

            @Override
            public boolean stopped() {
                return done[0];
            }
        }, true);
        return result[0];
    }

    @Override
    public boolean anyMatch(Predicate<? super T> predicate) {
        return match(predicate, true, true);
    }

    @Override
    public boolean allMatch(Predicate<? super T> predicate) {
        return match(predicate, false, false);
    }

    @Override
    public boolean noneMatch(Predicate<? super T> predicate) {
        return match(predicate, true, false);
    }

    @Override
    public Optional<T> findFirst() {
        claimForTerminal();
        boolean[] found = {false};
        Object[] first = {null};
        run(new Takers.ObjTaker<T>() {
            @Override
            public void accept(T v) {
                if (!found[0]) {
                    found[0] = true;
                    first[0] = v;
                }
            }

            @Override
            public boolean stopped() {
                return found[0];
            }
        }, true);
        @SuppressWarnings("unchecked")
        T val = (T) first[0];
        return found[0] ? Optional.of(val) : Optional.empty();
    }

    @Override
    public Optional<T> findAny() {
        return findFirst();
    }
}
