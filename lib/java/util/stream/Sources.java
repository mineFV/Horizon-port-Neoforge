package java.util.stream;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleUnaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.function.LongSupplier;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Source spliterators and stream builders shared by Stream, IntStream, LongStream and DoubleStream. */
final class Sources {
    private Sources() {}

    // ---- single-element spliterators ----

    static final class SingleRefSpliterator<T> implements Spliterator<T> {
        private final T value;
        private boolean consumed;

        SingleRefSpliterator(T value) {
            this.value = value;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (consumed) return false;
            consumed = true;
            action.accept(value);
            return true;
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return consumed ? 0L : 1L;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED | Spliterator.IMMUTABLE;
        }
    }

    static final class SingleIntSpliterator implements Spliterator.OfInt {
        private final int value;
        private boolean consumed;

        SingleIntSpliterator(int value) {
            this.value = value;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (consumed) return false;
            consumed = true;
            action.accept(value);
            return true;
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return consumed ? 0L : 1L;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED | Spliterator.IMMUTABLE;
        }
    }

    static final class SingleLongSpliterator implements Spliterator.OfLong {
        private final long value;
        private boolean consumed;

        SingleLongSpliterator(long value) {
            this.value = value;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (consumed) return false;
            consumed = true;
            action.accept(value);
            return true;
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return consumed ? 0L : 1L;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED | Spliterator.IMMUTABLE;
        }
    }

    static final class SingleDoubleSpliterator implements Spliterator.OfDouble {
        private final double value;
        private boolean consumed;

        SingleDoubleSpliterator(double value) {
            this.value = value;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (consumed) return false;
            consumed = true;
            action.accept(value);
            return true;
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return consumed ? 0L : 1L;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED | Spliterator.IMMUTABLE;
        }
    }

    // ---- iterate spliterators ----

    static final class RefIterateSpliterator<T> extends Spliterators.AbstractSpliterator<T> {
        private final Predicate<? super T> hasNext;
        private final UnaryOperator<T> next;
        private T prev;
        private boolean started;
        private boolean finished;

        RefIterateSpliterator(T seed, Predicate<? super T> hasNext, UnaryOperator<T> next) {
            super(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.IMMUTABLE);
            this.prev = seed;
            this.hasNext = hasNext;
            this.next = next;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (finished) return false;
            T value;
            if (!started) {
                started = true;
                value = prev;
            } else {
                value = next.apply(prev);
            }
            if (hasNext != null && !hasNext.test(value)) {
                finished = true;
                prev = null;
                return false;
            }
            prev = value;
            action.accept(value);
            return true;
        }
    }

    static final class IntIterateSpliterator extends Spliterators.AbstractIntSpliterator {
        private final IntPredicate hasNext;
        private final IntUnaryOperator next;
        private int prev;
        private boolean started;
        private boolean finished;

        IntIterateSpliterator(int seed, IntPredicate hasNext, IntUnaryOperator next) {
            super(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.prev = seed;
            this.hasNext = hasNext;
            this.next = next;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (finished) return false;
            int value;
            if (!started) {
                started = true;
                value = prev;
            } else {
                value = next.applyAsInt(prev);
            }
            if (hasNext != null && !hasNext.test(value)) {
                finished = true;
                return false;
            }
            prev = value;
            action.accept(value);
            return true;
        }
    }

    static final class LongIterateSpliterator extends Spliterators.AbstractLongSpliterator {
        private final LongPredicate hasNext;
        private final LongUnaryOperator next;
        private long prev;
        private boolean started;
        private boolean finished;

        LongIterateSpliterator(long seed, LongPredicate hasNext, LongUnaryOperator next) {
            super(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.prev = seed;
            this.hasNext = hasNext;
            this.next = next;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (finished) return false;
            long value;
            if (!started) {
                started = true;
                value = prev;
            } else {
                value = next.applyAsLong(prev);
            }
            if (hasNext != null && !hasNext.test(value)) {
                finished = true;
                return false;
            }
            prev = value;
            action.accept(value);
            return true;
        }
    }

    static final class DoubleIterateSpliterator extends Spliterators.AbstractDoubleSpliterator {
        private final DoublePredicate hasNext;
        private final DoubleUnaryOperator next;
        private double prev;
        private boolean started;
        private boolean finished;

        DoubleIterateSpliterator(double seed, DoublePredicate hasNext, DoubleUnaryOperator next) {
            super(Long.MAX_VALUE, Spliterator.ORDERED | Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.prev = seed;
            this.hasNext = hasNext;
            this.next = next;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (finished) return false;
            double value;
            if (!started) {
                started = true;
                value = prev;
            } else {
                value = next.applyAsDouble(prev);
            }
            if (hasNext != null && !hasNext.test(value)) {
                finished = true;
                return false;
            }
            prev = value;
            action.accept(value);
            return true;
        }
    }

    // ---- generate spliterators ----

    static final class RefGenerateSpliterator<T> extends Spliterators.AbstractSpliterator<T> {
        private final Supplier<? extends T> supplier;

        RefGenerateSpliterator(Supplier<? extends T> supplier) {
            super(Long.MAX_VALUE, Spliterator.IMMUTABLE);
            this.supplier = supplier;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            action.accept(supplier.get());
            return true;
        }
    }

    static final class IntGenerateSpliterator extends Spliterators.AbstractIntSpliterator {
        private final IntSupplier supplier;

        IntGenerateSpliterator(IntSupplier supplier) {
            super(Long.MAX_VALUE, Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.supplier = supplier;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            action.accept(supplier.getAsInt());
            return true;
        }
    }

    static final class LongGenerateSpliterator extends Spliterators.AbstractLongSpliterator {
        private final LongSupplier supplier;

        LongGenerateSpliterator(LongSupplier supplier) {
            super(Long.MAX_VALUE, Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.supplier = supplier;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            action.accept(supplier.getAsLong());
            return true;
        }
    }

    static final class DoubleGenerateSpliterator extends Spliterators.AbstractDoubleSpliterator {
        private final DoubleSupplier supplier;

        DoubleGenerateSpliterator(DoubleSupplier supplier) {
            super(Long.MAX_VALUE, Spliterator.IMMUTABLE | Spliterator.NONNULL);
            this.supplier = supplier;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            action.accept(supplier.getAsDouble());
            return true;
        }
    }

    // ---- range spliterators ----

    static final class IntRangeSpliterator implements Spliterator.OfInt {
        private int cur;
        private final int last;
        private boolean done;

        IntRangeSpliterator(int first, int last) {
            this.cur = first;
            this.last = last;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (done) return false;
            int v = cur;
            if (v == last) done = true;
            else cur = v + 1;
            action.accept(v);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            if (done) return;
            done = true;
            int v = cur;
            int end = last;
            while (true) {
                action.accept(v);
                if (v == end) break;
                v++;
            }
        }

        @Override
        public Spliterator.OfInt trySplit() {
            if (done) return null;
            long count = (long) last - (long) cur + 1L;
            if (count <= 1L) return null;
            int mid = (int) (cur + (count >>> 1) - 1L);
            int lo = cur;
            cur = mid + 1;
            return new IntRangeSpliterator(lo, mid);
        }

        @Override
        public long estimateSize() {
            return done ? 0L : (long) last - (long) cur + 1L;
        }

        @Override
        public int characteristics() {
            return Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED
                    | Spliterator.IMMUTABLE | Spliterator.NONNULL | Spliterator.DISTINCT | Spliterator.SORTED;
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            return null;
        }
    }

    static final class LongRangeSpliterator implements Spliterator.OfLong {
        private long cur;
        private final long last;
        private boolean done;
        private final boolean sized;

        LongRangeSpliterator(long first, long last) {
            this.cur = first;
            this.last = last;
            long diff = last - first;
            this.sized = diff >= 0L && diff < Long.MAX_VALUE;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (done) return false;
            long v = cur;
            if (v == last) done = true;
            else cur = v + 1L;
            action.accept(v);
            return true;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            if (done) return;
            done = true;
            long v = cur;
            long end = last;
            while (true) {
                action.accept(v);
                if (v == end) break;
                v++;
            }
        }

        @Override
        public Spliterator.OfLong trySplit() {
            if (done || cur == last) return null;
            long half = ((last - cur) >>> 1);
            long mid = cur + half;
            long lo = cur;
            cur = mid + 1L;
            return new LongRangeSpliterator(lo, mid);
        }

        @Override
        public long estimateSize() {
            if (done) return 0L;
            long diff = last - cur;
            return (diff >= 0L && diff < Long.MAX_VALUE) ? diff + 1L : Long.MAX_VALUE;
        }

        @Override
        public int characteristics() {
            int base = Spliterator.ORDERED | Spliterator.IMMUTABLE | Spliterator.NONNULL | Spliterator.DISTINCT | Spliterator.SORTED;
            return sized ? (base | Spliterator.SIZED | Spliterator.SUBSIZED) : base;
        }

        @Override
        public Comparator<? super Long> getComparator() {
            return null;
        }
    }

    // ---- concat spliterators ----

    private static boolean concatUnsized(Spliterator<?> a, Spliterator<?> b) {
        if ((a.characteristics() & b.characteristics() & Spliterator.SIZED) == 0) return true;
        return a.estimateSize() + b.estimateSize() < 0L;
    }

    static final class RefConcatSpliterator<T> implements Spliterator<T> {
        private final Spliterator<? extends T> first;
        private final Spliterator<? extends T> second;
        private final boolean unsized;
        private boolean onFirst = true;

        RefConcatSpliterator(Spliterator<? extends T> first, Spliterator<? extends T> second) {
            this.first = first;
            this.second = second;
            this.unsized = concatUnsized(first, second);
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                if (first.tryAdvance(action)) return true;
                onFirst = false;
            }
            return second.tryAdvance(action);
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                onFirst = false;
                first.forEachRemaining(action);
            }
            second.forEachRemaining(action);
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            if (onFirst) {
                long sum = first.estimateSize() + second.estimateSize();
                return sum >= 0L ? sum : Long.MAX_VALUE;
            }
            return second.estimateSize();
        }

        @Override
        public int characteristics() {
            int drop = Spliterator.DISTINCT | Spliterator.SORTED | (unsized ? (Spliterator.SIZED | Spliterator.SUBSIZED) : 0);
            return (first.characteristics() & second.characteristics()) & ~drop;
        }
    }

    static final class IntConcatSpliterator implements Spliterator.OfInt {
        private final Spliterator.OfInt first;
        private final Spliterator.OfInt second;
        private final boolean unsized;
        private boolean onFirst = true;

        IntConcatSpliterator(Spliterator.OfInt first, Spliterator.OfInt second) {
            this.first = first;
            this.second = second;
            this.unsized = concatUnsized(first, second);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                if (first.tryAdvance(action)) return true;
                onFirst = false;
            }
            return second.tryAdvance(action);
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                onFirst = false;
                first.forEachRemaining(action);
            }
            second.forEachRemaining(action);
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            if (onFirst) {
                long sum = first.estimateSize() + second.estimateSize();
                return sum >= 0L ? sum : Long.MAX_VALUE;
            }
            return second.estimateSize();
        }

        @Override
        public int characteristics() {
            int drop = Spliterator.DISTINCT | Spliterator.SORTED | (unsized ? (Spliterator.SIZED | Spliterator.SUBSIZED) : 0);
            return (first.characteristics() & second.characteristics()) & ~drop;
        }
    }

    static final class LongConcatSpliterator implements Spliterator.OfLong {
        private final Spliterator.OfLong first;
        private final Spliterator.OfLong second;
        private final boolean unsized;
        private boolean onFirst = true;

        LongConcatSpliterator(Spliterator.OfLong first, Spliterator.OfLong second) {
            this.first = first;
            this.second = second;
            this.unsized = concatUnsized(first, second);
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                if (first.tryAdvance(action)) return true;
                onFirst = false;
            }
            return second.tryAdvance(action);
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                onFirst = false;
                first.forEachRemaining(action);
            }
            second.forEachRemaining(action);
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            if (onFirst) {
                long sum = first.estimateSize() + second.estimateSize();
                return sum >= 0L ? sum : Long.MAX_VALUE;
            }
            return second.estimateSize();
        }

        @Override
        public int characteristics() {
            int drop = Spliterator.DISTINCT | Spliterator.SORTED | (unsized ? (Spliterator.SIZED | Spliterator.SUBSIZED) : 0);
            return (first.characteristics() & second.characteristics()) & ~drop;
        }
    }

    static final class DoubleConcatSpliterator implements Spliterator.OfDouble {
        private final Spliterator.OfDouble first;
        private final Spliterator.OfDouble second;
        private final boolean unsized;
        private boolean onFirst = true;

        DoubleConcatSpliterator(Spliterator.OfDouble first, Spliterator.OfDouble second) {
            this.first = first;
            this.second = second;
            this.unsized = concatUnsized(first, second);
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                if (first.tryAdvance(action)) return true;
                onFirst = false;
            }
            return second.tryAdvance(action);
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (onFirst) {
                onFirst = false;
                first.forEachRemaining(action);
            }
            second.forEachRemaining(action);
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            if (onFirst) {
                long sum = first.estimateSize() + second.estimateSize();
                return sum >= 0L ? sum : Long.MAX_VALUE;
            }
            return second.estimateSize();
        }

        @Override
        public int characteristics() {
            int drop = Spliterator.DISTINCT | Spliterator.SORTED | (unsized ? (Spliterator.SIZED | Spliterator.SUBSIZED) : 0);
            return (first.characteristics() & second.characteristics()) & ~drop;
        }
    }

    // ---- builders ----

    static final class RefBuilder<T> implements Stream.Builder<T> {
        private Object[] items = new Object[8];
        private int count;
        private boolean built;

        @Override
        public void accept(T t) {
            if (built) throw new IllegalStateException();
            if (count == items.length) items = Arrays.copyOf(items, items.length * 2);
            items[count++] = t;
        }

        @Override
        public Stream<T> build() {
            if (built) throw new IllegalStateException();
            built = true;
            int extra = count <= 1 ? (Spliterator.ORDERED | Spliterator.IMMUTABLE) : Spliterator.ORDERED;
            return StreamSupport.stream(Spliterators.spliterator(items, 0, count, extra), false);
        }
    }

    static final class IntBuilder implements IntStream.Builder {
        private int[] items = new int[8];
        private int count;
        private boolean built;

        @Override
        public void accept(int t) {
            if (built) throw new IllegalStateException();
            if (count == items.length) items = Arrays.copyOf(items, items.length * 2);
            items[count++] = t;
        }

        @Override
        public IntStream build() {
            if (built) throw new IllegalStateException();
            built = true;
            int extra = count <= 1 ? (Spliterator.ORDERED | Spliterator.IMMUTABLE) : Spliterator.ORDERED;
            return StreamSupport.intStream(Spliterators.spliterator(items, 0, count, extra), false);
        }
    }

    static final class LongBuilder implements LongStream.Builder {
        private long[] items = new long[8];
        private int count;
        private boolean built;

        @Override
        public void accept(long t) {
            if (built) throw new IllegalStateException();
            if (count == items.length) items = Arrays.copyOf(items, items.length * 2);
            items[count++] = t;
        }

        @Override
        public LongStream build() {
            if (built) throw new IllegalStateException();
            built = true;
            int extra = count <= 1 ? (Spliterator.ORDERED | Spliterator.IMMUTABLE) : Spliterator.ORDERED;
            return StreamSupport.longStream(Spliterators.spliterator(items, 0, count, extra), false);
        }
    }

    static final class DoubleBuilder implements DoubleStream.Builder {
        private double[] items = new double[8];
        private int count;
        private boolean built;

        @Override
        public void accept(double t) {
            if (built) throw new IllegalStateException();
            if (count == items.length) items = Arrays.copyOf(items, items.length * 2);
            items[count++] = t;
        }

        @Override
        public DoubleStream build() {
            if (built) throw new IllegalStateException();
            built = true;
            int extra = count <= 1 ? (Spliterator.ORDERED | Spliterator.IMMUTABLE) : Spliterator.ORDERED;
            return StreamSupport.doubleStream(Spliterators.spliterator(items, 0, count, extra), false);
        }
    }

    // ---- lazy supplier spliterators (used when spliterator() is called directly on a supplier-backed source) ----

    static final class LazyRefSpliterator<T> implements Spliterator<T> {
        private final Supplier<? extends Spliterator<T>> supplier;
        private Spliterator<T> delegate;

        LazyRefSpliterator(Supplier<? extends Spliterator<T>> supplier) {
            this.supplier = supplier;
        }

        private Spliterator<T> get() {
            if (delegate == null) delegate = supplier.get();
            return delegate;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            return get().tryAdvance(action);
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            get().forEachRemaining(action);
        }

        @Override
        public Spliterator<T> trySplit() {
            return get().trySplit();
        }

        @Override
        public long estimateSize() {
            return get().estimateSize();
        }

        @Override
        public int characteristics() {
            return get().characteristics();
        }

        @Override
        public Comparator<? super T> getComparator() {
            return get().getComparator();
        }
    }

    static final class LazyIntSpliterator implements Spliterator.OfInt {
        private final Supplier<? extends Spliterator.OfInt> supplier;
        private Spliterator.OfInt delegate;

        LazyIntSpliterator(Supplier<? extends Spliterator.OfInt> supplier) {
            this.supplier = supplier;
        }

        private Spliterator.OfInt get() {
            if (delegate == null) delegate = supplier.get();
            return delegate;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            return get().tryAdvance(action);
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            get().forEachRemaining(action);
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return get().trySplit();
        }

        @Override
        public long estimateSize() {
            return get().estimateSize();
        }

        @Override
        public int characteristics() {
            return get().characteristics();
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            return get().getComparator();
        }
    }

    static final class LazyLongSpliterator implements Spliterator.OfLong {
        private final Supplier<? extends Spliterator.OfLong> supplier;
        private Spliterator.OfLong delegate;

        LazyLongSpliterator(Supplier<? extends Spliterator.OfLong> supplier) {
            this.supplier = supplier;
        }

        private Spliterator.OfLong get() {
            if (delegate == null) delegate = supplier.get();
            return delegate;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            return get().tryAdvance(action);
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            get().forEachRemaining(action);
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return get().trySplit();
        }

        @Override
        public long estimateSize() {
            return get().estimateSize();
        }

        @Override
        public int characteristics() {
            return get().characteristics();
        }

        @Override
        public Comparator<? super Long> getComparator() {
            return get().getComparator();
        }
    }

    static final class LazyDoubleSpliterator implements Spliterator.OfDouble {
        private final Supplier<? extends Spliterator.OfDouble> supplier;
        private Spliterator.OfDouble delegate;

        LazyDoubleSpliterator(Supplier<? extends Spliterator.OfDouble> supplier) {
            this.supplier = supplier;
        }

        private Spliterator.OfDouble get() {
            if (delegate == null) delegate = supplier.get();
            return delegate;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            return get().tryAdvance(action);
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            get().forEachRemaining(action);
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return get().trySplit();
        }

        @Override
        public long estimateSize() {
            return get().estimateSize();
        }

        @Override
        public int characteristics() {
            return get().characteristics();
        }

        @Override
        public Comparator<? super Double> getComparator() {
            return get().getComparator();
        }
    }

    // ---- default takeWhile/dropWhile spliterators (used only by custom interface implementations) ----

    static final class RefTakeWhileSpliterator<T> implements Spliterator<T>, Consumer<T> {
        private final Spliterator<T> src;
        private final Predicate<? super T> pred;
        private boolean done;
        private T latest;

        RefTakeWhileSpliterator(Spliterator<T> src, Predicate<? super T> pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(T t) {
            latest = t;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (done) return false;
            if (src.tryAdvance(this) && pred.test(latest)) {
                T v = latest;
                latest = null;
                action.accept(v);
                return true;
            }
            done = true;
            latest = null;
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return done ? 0L : src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super T> getComparator() {
            return src.getComparator();
        }
    }

    static final class RefDropWhileSpliterator<T> implements Spliterator<T>, Consumer<T> {
        private final Spliterator<T> src;
        private final Predicate<? super T> pred;
        private boolean dropping = true;
        private T latest;

        RefDropWhileSpliterator(Spliterator<T> src, Predicate<? super T> pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(T t) {
            latest = t;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (!dropping) return src.tryAdvance(action);
            while (src.tryAdvance(this)) {
                T v = latest;
                latest = null;
                if (!pred.test(v)) {
                    dropping = false;
                    action.accept(v);
                    return true;
                }
            }
            dropping = false;
            return false;
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super T> getComparator() {
            return src.getComparator();
        }
    }

    static final class IntTakeWhileSpliterator implements Spliterator.OfInt, IntConsumer {
        private final Spliterator.OfInt src;
        private final IntPredicate pred;
        private boolean done;
        private int latest;

        IntTakeWhileSpliterator(Spliterator.OfInt src, IntPredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(int v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (done) return false;
            if (src.tryAdvance(this) && pred.test(latest)) {
                action.accept(latest);
                return true;
            }
            done = true;
            return false;
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return done ? 0L : src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            return src.getComparator();
        }
    }

    static final class IntDropWhileSpliterator implements Spliterator.OfInt, IntConsumer {
        private final Spliterator.OfInt src;
        private final IntPredicate pred;
        private boolean dropping = true;
        private int latest;

        IntDropWhileSpliterator(Spliterator.OfInt src, IntPredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(int v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (!dropping) return src.tryAdvance(action);
            while (src.tryAdvance(this)) {
                if (!pred.test(latest)) {
                    dropping = false;
                    action.accept(latest);
                    return true;
                }
            }
            dropping = false;
            return false;
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            return src.getComparator();
        }
    }

    static final class LongTakeWhileSpliterator implements Spliterator.OfLong, LongConsumer {
        private final Spliterator.OfLong src;
        private final LongPredicate pred;
        private boolean done;
        private long latest;

        LongTakeWhileSpliterator(Spliterator.OfLong src, LongPredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(long v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (done) return false;
            if (src.tryAdvance(this) && pred.test(latest)) {
                action.accept(latest);
                return true;
            }
            done = true;
            return false;
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return done ? 0L : src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Long> getComparator() {
            return src.getComparator();
        }
    }

    static final class LongDropWhileSpliterator implements Spliterator.OfLong, LongConsumer {
        private final Spliterator.OfLong src;
        private final LongPredicate pred;
        private boolean dropping = true;
        private long latest;

        LongDropWhileSpliterator(Spliterator.OfLong src, LongPredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(long v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (!dropping) return src.tryAdvance(action);
            while (src.tryAdvance(this)) {
                if (!pred.test(latest)) {
                    dropping = false;
                    action.accept(latest);
                    return true;
                }
            }
            dropping = false;
            return false;
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Long> getComparator() {
            return src.getComparator();
        }
    }

    static final class DoubleTakeWhileSpliterator implements Spliterator.OfDouble, DoubleConsumer {
        private final Spliterator.OfDouble src;
        private final DoublePredicate pred;
        private boolean done;
        private double latest;

        DoubleTakeWhileSpliterator(Spliterator.OfDouble src, DoublePredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(double v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (done) return false;
            if (src.tryAdvance(this) && pred.test(latest)) {
                action.accept(latest);
                return true;
            }
            done = true;
            return false;
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return done ? 0L : src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Double> getComparator() {
            return src.getComparator();
        }
    }

    static final class DoubleDropWhileSpliterator implements Spliterator.OfDouble, DoubleConsumer {
        private final Spliterator.OfDouble src;
        private final DoublePredicate pred;
        private boolean dropping = true;
        private double latest;

        DoubleDropWhileSpliterator(Spliterator.OfDouble src, DoublePredicate pred) {
            this.src = src;
            this.pred = pred;
        }

        @Override
        public void accept(double v) {
            latest = v;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (!dropping) return src.tryAdvance(action);
            while (src.tryAdvance(this)) {
                if (!pred.test(latest)) {
                    dropping = false;
                    action.accept(latest);
                    return true;
                }
            }
            dropping = false;
            return false;
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return src.estimateSize();
        }

        @Override
        public int characteristics() {
            return src.characteristics() & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Comparator<? super Double> getComparator() {
            return src.getComparator();
        }
    }
}
