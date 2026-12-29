package java.util;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.LongConsumer;

/**
 * The model of java.util.Spliterators: empty spliterators, array-slice spliterators, iterator and collection
 * spliterators, spliterator-to-iterator adapters, and the abstract base classes for custom spliterators.
 */
public final class Spliterators {
    private Spliterators() {}

    private static final int EMPTY_FLAGS = Spliterator.SIZED | Spliterator.SUBSIZED;
    private static final int CHUNK_STEP = 1024;
    private static final int MAX_CHUNK = 1 << 25;

    private static final Spliterator<Object> EMPTY_REF = new EmptyRef<>();
    private static final Spliterator.OfInt EMPTY_INT = new EmptyInt();
    private static final Spliterator.OfLong EMPTY_LONG = new EmptyLong();
    private static final Spliterator.OfDouble EMPTY_DOUBLE = new EmptyDouble();

    @SuppressWarnings("unchecked")
    public static <T> Spliterator<T> emptySpliterator() {
        return (Spliterator<T>) EMPTY_REF;
    }

    public static Spliterator.OfInt emptyIntSpliterator() {
        return EMPTY_INT;
    }

    public static Spliterator.OfLong emptyLongSpliterator() {
        return EMPTY_LONG;
    }

    public static Spliterator.OfDouble emptyDoubleSpliterator() {
        return EMPTY_DOUBLE;
    }

    // ---- array spliterators ----

    private static void verifyBounds(int length, int start, int end) {
        if (start > end) {
            throw new ArrayIndexOutOfBoundsException("origin(" + start + ") > fence(" + end + ")");
        }
        if (start < 0) {
            throw new ArrayIndexOutOfBoundsException("Array index out of range: " + start);
        }
        if (end > length) {
            throw new ArrayIndexOutOfBoundsException("Array index out of range: " + end);
        }
    }

    public static <T> Spliterator<T> spliterator(Object[] array, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        return new RefSlice<>(array, 0, array.length, additionalCharacteristics);
    }

    public static <T> Spliterator<T> spliterator(Object[] array, int fromIndex, int toIndex, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        verifyBounds(array.length, fromIndex, toIndex);
        return new RefSlice<>(array, fromIndex, toIndex, additionalCharacteristics);
    }

    public static Spliterator.OfInt spliterator(int[] array, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        return new IntSlice(array, 0, array.length, additionalCharacteristics);
    }

    public static Spliterator.OfInt spliterator(int[] array, int fromIndex, int toIndex, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        verifyBounds(array.length, fromIndex, toIndex);
        return new IntSlice(array, fromIndex, toIndex, additionalCharacteristics);
    }

    public static Spliterator.OfLong spliterator(long[] array, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        return new LongSlice(array, 0, array.length, additionalCharacteristics);
    }

    public static Spliterator.OfLong spliterator(long[] array, int fromIndex, int toIndex, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        verifyBounds(array.length, fromIndex, toIndex);
        return new LongSlice(array, fromIndex, toIndex, additionalCharacteristics);
    }

    public static Spliterator.OfDouble spliterator(double[] array, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        return new DoubleSlice(array, 0, array.length, additionalCharacteristics);
    }

    public static Spliterator.OfDouble spliterator(double[] array, int fromIndex, int toIndex, int additionalCharacteristics) {
        Objects.requireNonNull(array);
        verifyBounds(array.length, fromIndex, toIndex);
        return new DoubleSlice(array, fromIndex, toIndex, additionalCharacteristics);
    }

    // ---- collection and iterator spliterators ----

    public static <T> Spliterator<T> spliterator(Collection<? extends T> c, int characteristics) {
        return new IterSource<>(Objects.requireNonNull(c), characteristics, true);
    }

    public static <T> Spliterator<T> spliterator(Iterator<? extends T> iterator, long size, int characteristics) {
        return new IterSource<>(Objects.requireNonNull(iterator), size, characteristics);
    }

    public static <T> Spliterator<T> spliteratorUnknownSize(Iterator<? extends T> iterator, int characteristics) {
        return new IterSource<>(Objects.requireNonNull(iterator), characteristics);
    }

    public static Spliterator.OfInt spliterator(PrimitiveIterator.OfInt iterator, long size, int characteristics) {
        return new IntIterSource(Objects.requireNonNull(iterator), size, characteristics);
    }

    public static Spliterator.OfInt spliteratorUnknownSize(PrimitiveIterator.OfInt iterator, int characteristics) {
        return new IntIterSource(Objects.requireNonNull(iterator), characteristics);
    }

    public static Spliterator.OfLong spliterator(PrimitiveIterator.OfLong iterator, long size, int characteristics) {
        return new LongIterSource(Objects.requireNonNull(iterator), size, characteristics);
    }

    public static Spliterator.OfLong spliteratorUnknownSize(PrimitiveIterator.OfLong iterator, int characteristics) {
        return new LongIterSource(Objects.requireNonNull(iterator), characteristics);
    }

    public static Spliterator.OfDouble spliterator(PrimitiveIterator.OfDouble iterator, long size, int characteristics) {
        return new DoubleIterSource(Objects.requireNonNull(iterator), size, characteristics);
    }

    public static Spliterator.OfDouble spliteratorUnknownSize(PrimitiveIterator.OfDouble iterator, int characteristics) {
        return new DoubleIterSource(Objects.requireNonNull(iterator), characteristics);
    }

    // ---- spliterator-to-iterator adapters ----

    public static <T> Iterator<T> iterator(Spliterator<? extends T> spliterator) {
        Objects.requireNonNull(spliterator);
        return new RefIterAdapter<>(spliterator);
    }

    public static PrimitiveIterator.OfInt iterator(Spliterator.OfInt spliterator) {
        Objects.requireNonNull(spliterator);
        return new IntIterAdapter(spliterator);
    }

    public static PrimitiveIterator.OfLong iterator(Spliterator.OfLong spliterator) {
        Objects.requireNonNull(spliterator);
        return new LongIterAdapter(spliterator);
    }

    public static PrimitiveIterator.OfDouble iterator(Spliterator.OfDouble spliterator) {
        Objects.requireNonNull(spliterator);
        return new DoubleIterAdapter(spliterator);
    }

    // ---- empty spliterators ----

    private static final class EmptyRef<T> implements Spliterator<T> {
        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            return false;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return 0L;
        }

        @Override
        public int characteristics() {
            return EMPTY_FLAGS;
        }
    }

    private static final class EmptyInt implements Spliterator.OfInt {
        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            return false;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return 0L;
        }

        @Override
        public int characteristics() {
            return EMPTY_FLAGS;
        }
    }

    private static final class EmptyLong implements Spliterator.OfLong {
        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            return false;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return 0L;
        }

        @Override
        public int characteristics() {
            return EMPTY_FLAGS;
        }
    }

    private static final class EmptyDouble implements Spliterator.OfDouble {
        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            return false;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return 0L;
        }

        @Override
        public int characteristics() {
            return EMPTY_FLAGS;
        }
    }

    // ---- array slice spliterators (sized or unsized for unknown-size batch splits) ----

    private static final class RefSlice<T> implements Spliterator<T> {
        private final Object[] data;
        private int pos;
        private final int limit;
        private final int flags;
        private long est; // -1 when SIZED (exact size is limit - pos)

        RefSlice(Object[] data, int start, int end, int extraFlags) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = extraFlags | Spliterator.SIZED | Spliterator.SUBSIZED;
            this.est = -1L;
        }

        private RefSlice(Object[] data, int start, int end, int exactFlags, long est) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = exactFlags;
            this.est = est;
        }

        static <T> RefSlice<T> unsized(Object[] data, int start, int end, int baseFlags, long est) {
            return new RefSlice<>(data, start, end, baseFlags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), est);
        }

        @Override
        public Spliterator<T> trySplit() {
            int lo = pos;
            int mid = (lo + limit) >>> 1;
            if (lo >= mid) return null;
            pos = mid;
            if (est < 0L) return new RefSlice<>(data, lo, mid, flags);
            long half = est >>> 1;
            est -= half;
            return new RefSlice<>(data, lo, mid, flags, half);
        }

        @SuppressWarnings("unchecked")
        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (pos < limit) {
                action.accept((T) data[pos++]);
                return true;
            }
            return false;
        }

        @SuppressWarnings("unchecked")
        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            Object[] d = data;
            int i = pos, hi = limit;
            pos = hi;
            for (; i < hi; i++) action.accept((T) d[i]);
        }

        @Override
        public long estimateSize() {
            return est < 0L ? (limit - pos) : est;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super T> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    private static final class IntSlice implements Spliterator.OfInt {
        private final int[] data;
        private int pos;
        private final int limit;
        private final int flags;
        private long est;

        IntSlice(int[] data, int start, int end, int extraFlags) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = extraFlags | Spliterator.SIZED | Spliterator.SUBSIZED;
            this.est = -1L;
        }

        private IntSlice(int[] data, int start, int end, int exactFlags, long est) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = exactFlags;
            this.est = est;
        }

        static IntSlice unsized(int[] data, int start, int end, int baseFlags, long est) {
            return new IntSlice(data, start, end, baseFlags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), est);
        }

        @Override
        public Spliterator.OfInt trySplit() {
            int lo = pos;
            int mid = (lo + limit) >>> 1;
            if (lo >= mid) return null;
            pos = mid;
            if (est < 0L) return new IntSlice(data, lo, mid, flags);
            long half = est >>> 1;
            est -= half;
            return new IntSlice(data, lo, mid, flags, half);
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (pos < limit) {
                action.accept(data[pos++]);
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            int[] d = data;
            int i = pos, hi = limit;
            pos = hi;
            for (; i < hi; i++) action.accept(d[i]);
        }

        @Override
        public long estimateSize() {
            return est < 0L ? (limit - pos) : est;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    private static final class LongSlice implements Spliterator.OfLong {
        private final long[] data;
        private int pos;
        private final int limit;
        private final int flags;
        private long est;

        LongSlice(long[] data, int start, int end, int extraFlags) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = extraFlags | Spliterator.SIZED | Spliterator.SUBSIZED;
            this.est = -1L;
        }

        private LongSlice(long[] data, int start, int end, int exactFlags, long est) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = exactFlags;
            this.est = est;
        }

        static LongSlice unsized(long[] data, int start, int end, int baseFlags, long est) {
            return new LongSlice(data, start, end, baseFlags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), est);
        }

        @Override
        public Spliterator.OfLong trySplit() {
            int lo = pos;
            int mid = (lo + limit) >>> 1;
            if (lo >= mid) return null;
            pos = mid;
            if (est < 0L) return new LongSlice(data, lo, mid, flags);
            long half = est >>> 1;
            est -= half;
            return new LongSlice(data, lo, mid, flags, half);
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (pos < limit) {
                action.accept(data[pos++]);
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            long[] d = data;
            int i = pos, hi = limit;
            pos = hi;
            for (; i < hi; i++) action.accept(d[i]);
        }

        @Override
        public long estimateSize() {
            return est < 0L ? (limit - pos) : est;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Long> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    private static final class DoubleSlice implements Spliterator.OfDouble {
        private final double[] data;
        private int pos;
        private final int limit;
        private final int flags;
        private long est;

        DoubleSlice(double[] data, int start, int end, int extraFlags) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = extraFlags | Spliterator.SIZED | Spliterator.SUBSIZED;
            this.est = -1L;
        }

        private DoubleSlice(double[] data, int start, int end, int exactFlags, long est) {
            this.data = data;
            this.pos = start;
            this.limit = end;
            this.flags = exactFlags;
            this.est = est;
        }

        static DoubleSlice unsized(double[] data, int start, int end, int baseFlags, long est) {
            return new DoubleSlice(data, start, end, baseFlags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), est);
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            int lo = pos;
            int mid = (lo + limit) >>> 1;
            if (lo >= mid) return null;
            pos = mid;
            if (est < 0L) return new DoubleSlice(data, lo, mid, flags);
            long half = est >>> 1;
            est -= half;
            return new DoubleSlice(data, lo, mid, flags, half);
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (pos < limit) {
                action.accept(data[pos++]);
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
            double[] d = data;
            int i = pos, hi = limit;
            pos = hi;
            for (; i < hi; i++) action.accept(d[i]);
        }

        @Override
        public long estimateSize() {
            return est < 0L ? (limit - pos) : est;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Double> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    // ---- collection and iterator spliterators ----

    private static int knownSizeFlags(int characteristics, boolean withSubsized) {
        if ((characteristics & Spliterator.CONCURRENT) != 0) return characteristics;
        return characteristics | Spliterator.SIZED | (withSubsized ? Spliterator.SUBSIZED : 0);
    }

    private static int nextChunkSize(int current, long remaining) {
        long next = current + (long) CHUNK_STEP;
        if (next > remaining) next = remaining;
        if (next > MAX_CHUNK) next = MAX_CHUNK;
        return (int) next;
    }

    private static class IterSource<T> implements Spliterator<T> {
        private final Collection<? extends T> source;
        private Iterator<? extends T> iter;
        private final int flags;
        private long remaining;
        private int chunkSize;

        IterSource(Collection<? extends T> source, int characteristics, boolean withSubsized) {
            this.source = source;
            this.iter = null;
            this.flags = knownSizeFlags(characteristics, withSubsized);
        }

        IterSource(Iterator<? extends T> iter, long size, int characteristics) {
            this.source = null;
            this.iter = iter;
            this.remaining = size;
            this.flags = knownSizeFlags(characteristics, true);
        }

        IterSource(Iterator<? extends T> iter, int characteristics) {
            this.source = null;
            this.iter = iter;
            this.remaining = Long.MAX_VALUE;
            this.flags = characteristics & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        private Iterator<? extends T> bind() {
            Iterator<? extends T> it = iter;
            if (it == null) {
                it = source.iterator();
                iter = it;
                remaining = source.size();
            }
            return it;
        }

        @Override
        public Spliterator<T> trySplit() {
            Iterator<? extends T> it = bind();
            long rem = remaining;
            if (rem > 1 && it.hasNext()) {
                int n = nextChunkSize(chunkSize, rem);
                Object[] buf = new Object[n];
                int count = 0;
                do {
                    buf[count++] = it.next();
                } while (count < n && it.hasNext());
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return RefSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new RefSlice<>(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            Iterator<? extends T> it = bind();
            if (it.hasNext()) {
                action.accept(it.next());
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            bind().forEachRemaining(action);
        }

        @Override
        public long estimateSize() {
            bind();
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super T> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    /** Package-private for TreeSet.spliterator (which has SIZED without SUBSIZED, matching TreeMap's key spliterator). */
    static class IteratorSpliterator<T> extends IterSource<T> {
        IteratorSpliterator(Collection<? extends T> source, int characteristics) {
            super(source, characteristics, false);
        }
    }

    private static final class IntIterSource implements Spliterator.OfInt {
        private final PrimitiveIterator.OfInt iter;
        private long remaining;
        private final int flags;
        private int chunkSize;

        IntIterSource(PrimitiveIterator.OfInt iter, long size, int characteristics) {
            this.iter = iter;
            this.remaining = size;
            this.flags = knownSizeFlags(characteristics, true);
        }

        IntIterSource(PrimitiveIterator.OfInt iter, int characteristics) {
            this.iter = iter;
            this.remaining = Long.MAX_VALUE;
            this.flags = characteristics & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Spliterator.OfInt trySplit() {
            if (remaining > 1 && iter.hasNext()) {
                int n = nextChunkSize(chunkSize, remaining);
                int[] buf = new int[n];
                int count = 0;
                do {
                    buf[count++] = iter.nextInt();
                } while (count < n && iter.hasNext());
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return IntSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new IntSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (iter.hasNext()) {
                action.accept(iter.nextInt());
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            iter.forEachRemaining(action);
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    private static final class LongIterSource implements Spliterator.OfLong {
        private final PrimitiveIterator.OfLong iter;
        private long remaining;
        private final int flags;
        private int chunkSize;

        LongIterSource(PrimitiveIterator.OfLong iter, long size, int characteristics) {
            this.iter = iter;
            this.remaining = size;
            this.flags = knownSizeFlags(characteristics, true);
        }

        LongIterSource(PrimitiveIterator.OfLong iter, int characteristics) {
            this.iter = iter;
            this.remaining = Long.MAX_VALUE;
            this.flags = characteristics & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Spliterator.OfLong trySplit() {
            if (remaining > 1 && iter.hasNext()) {
                int n = nextChunkSize(chunkSize, remaining);
                long[] buf = new long[n];
                int count = 0;
                do {
                    buf[count++] = iter.nextLong();
                } while (count < n && iter.hasNext());
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return LongSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new LongSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (iter.hasNext()) {
                action.accept(iter.nextLong());
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            iter.forEachRemaining(action);
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Long> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    private static final class DoubleIterSource implements Spliterator.OfDouble {
        private final PrimitiveIterator.OfDouble iter;
        private long remaining;
        private final int flags;
        private int chunkSize;

        DoubleIterSource(PrimitiveIterator.OfDouble iter, long size, int characteristics) {
            this.iter = iter;
            this.remaining = size;
            this.flags = knownSizeFlags(characteristics, true);
        }

        DoubleIterSource(PrimitiveIterator.OfDouble iter, int characteristics) {
            this.iter = iter;
            this.remaining = Long.MAX_VALUE;
            this.flags = characteristics & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            if (remaining > 1 && iter.hasNext()) {
                int n = nextChunkSize(chunkSize, remaining);
                double[] buf = new double[n];
                int count = 0;
                do {
                    buf[count++] = iter.nextDouble();
                } while (count < n && iter.hasNext());
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return DoubleSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new DoubleSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (iter.hasNext()) {
                action.accept(iter.nextDouble());
                return true;
            }
            return false;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
            iter.forEachRemaining(action);
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }

        @Override
        public Comparator<? super Double> getComparator() {
            if (hasCharacteristics(Spliterator.SORTED)) return null;
            throw new IllegalStateException();
        }
    }

    // ---- spliterator-to-iterator adapters ----

    private static final class RefIterAdapter<T> implements Iterator<T>, Consumer<T> {
        private final Spliterator<? extends T> source;
        private boolean ready;
        private T held;

        RefIterAdapter(Spliterator<? extends T> source) {
            this.source = source;
        }

        @Override
        public void accept(T t) {
            ready = true;
            held = t;
        }

        @Override
        public boolean hasNext() {
            if (!ready) source.tryAdvance(this);
            return ready;
        }

        @Override
        public T next() {
            if (!ready && !hasNext()) throw new NoSuchElementException();
            ready = false;
            T value = held;
            held = null;
            return value;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (ready) {
                ready = false;
                T value = held;
                held = null;
                action.accept(value);
            }
            source.forEachRemaining(action);
        }
    }

    private static final class IntIterAdapter implements PrimitiveIterator.OfInt, IntConsumer {
        private final Spliterator.OfInt source;
        private boolean ready;
        private int held;

        IntIterAdapter(Spliterator.OfInt source) {
            this.source = source;
        }

        @Override
        public void accept(int value) {
            ready = true;
            held = value;
        }

        @Override
        public boolean hasNext() {
            if (!ready) source.tryAdvance(this);
            return ready;
        }

        @Override
        public int nextInt() {
            if (!ready && !hasNext()) throw new NoSuchElementException();
            ready = false;
            return held;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            if (ready) {
                ready = false;
                action.accept(held);
            }
            source.forEachRemaining(action);
        }
    }

    private static final class LongIterAdapter implements PrimitiveIterator.OfLong, LongConsumer {
        private final Spliterator.OfLong source;
        private boolean ready;
        private long held;

        LongIterAdapter(Spliterator.OfLong source) {
            this.source = source;
        }

        @Override
        public void accept(long value) {
            ready = true;
            held = value;
        }

        @Override
        public boolean hasNext() {
            if (!ready) source.tryAdvance(this);
            return ready;
        }

        @Override
        public long nextLong() {
            if (!ready && !hasNext()) throw new NoSuchElementException();
            ready = false;
            return held;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            if (ready) {
                ready = false;
                action.accept(held);
            }
            source.forEachRemaining(action);
        }
    }

    private static final class DoubleIterAdapter implements PrimitiveIterator.OfDouble, DoubleConsumer {
        private final Spliterator.OfDouble source;
        private boolean ready;
        private double held;

        DoubleIterAdapter(Spliterator.OfDouble source) {
            this.source = source;
        }

        @Override
        public void accept(double value) {
            ready = true;
            held = value;
        }

        @Override
        public boolean hasNext() {
            if (!ready) source.tryAdvance(this);
            return ready;
        }

        @Override
        public double nextDouble() {
            if (!ready && !hasNext()) throw new NoSuchElementException();
            ready = false;
            return held;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (ready) {
                ready = false;
                action.accept(held);
            }
            source.forEachRemaining(action);
        }
    }

    // ---- abstract spliterators ----

    public abstract static class AbstractSpliterator<T> implements Spliterator<T> {
        private final int flags;
        private long remaining;
        private int chunkSize;

        protected AbstractSpliterator(long est, int additionalCharacteristics) {
            this.remaining = est;
            this.flags = (additionalCharacteristics & Spliterator.SIZED) != 0
                    ? additionalCharacteristics | Spliterator.SUBSIZED
                    : additionalCharacteristics;
        }

        private static final class Box<T> implements Consumer<T> {
            T value;

            @Override
            public void accept(T t) {
                value = t;
            }
        }

        @Override
        public Spliterator<T> trySplit() {
            Box<T> box = new Box<>();
            long rem = remaining;
            if (rem > 1 && tryAdvance(box)) {
                int n = nextChunkSize(chunkSize, rem);
                Object[] buf = new Object[n];
                int count = 0;
                do {
                    buf[count++] = box.value;
                } while (count < n && tryAdvance(box));
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return RefSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new RefSlice<>(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }
    }

    public abstract static class AbstractIntSpliterator implements Spliterator.OfInt {
        private final int flags;
        private long remaining;
        private int chunkSize;

        protected AbstractIntSpliterator(long est, int additionalCharacteristics) {
            this.remaining = est;
            this.flags = (additionalCharacteristics & Spliterator.SIZED) != 0
                    ? additionalCharacteristics | Spliterator.SUBSIZED
                    : additionalCharacteristics;
        }

        private static final class Box implements IntConsumer {
            int value;

            @Override
            public void accept(int value) {
                this.value = value;
            }
        }

        @Override
        public Spliterator.OfInt trySplit() {
            Box box = new Box();
            long rem = remaining;
            if (rem > 1 && tryAdvance(box)) {
                int n = nextChunkSize(chunkSize, rem);
                int[] buf = new int[n];
                int count = 0;
                do {
                    buf[count++] = box.value;
                } while (count < n && tryAdvance(box));
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return IntSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new IntSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }
    }

    public abstract static class AbstractLongSpliterator implements Spliterator.OfLong {
        private final int flags;
        private long remaining;
        private int chunkSize;

        protected AbstractLongSpliterator(long est, int additionalCharacteristics) {
            this.remaining = est;
            this.flags = (additionalCharacteristics & Spliterator.SIZED) != 0
                    ? additionalCharacteristics | Spliterator.SUBSIZED
                    : additionalCharacteristics;
        }

        private static final class Box implements LongConsumer {
            long value;

            @Override
            public void accept(long value) {
                this.value = value;
            }
        }

        @Override
        public Spliterator.OfLong trySplit() {
            Box box = new Box();
            long rem = remaining;
            if (rem > 1 && tryAdvance(box)) {
                int n = nextChunkSize(chunkSize, rem);
                long[] buf = new long[n];
                int count = 0;
                do {
                    buf[count++] = box.value;
                } while (count < n && tryAdvance(box));
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return LongSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new LongSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }
    }

    public abstract static class AbstractDoubleSpliterator implements Spliterator.OfDouble {
        private final int flags;
        private long remaining;
        private int chunkSize;

        protected AbstractDoubleSpliterator(long est, int additionalCharacteristics) {
            this.remaining = est;
            this.flags = (additionalCharacteristics & Spliterator.SIZED) != 0
                    ? additionalCharacteristics | Spliterator.SUBSIZED
                    : additionalCharacteristics;
        }

        private static final class Box implements DoubleConsumer {
            double value;

            @Override
            public void accept(double value) {
                this.value = value;
            }
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            Box box = new Box();
            long rem = remaining;
            if (rem > 1 && tryAdvance(box)) {
                int n = nextChunkSize(chunkSize, rem);
                double[] buf = new double[n];
                int count = 0;
                do {
                    buf[count++] = box.value;
                } while (count < n && tryAdvance(box));
                chunkSize = count;
                if (remaining == Long.MAX_VALUE) {
                    return DoubleSlice.unsized(buf, 0, count, flags, Long.MAX_VALUE >>> 1);
                }
                remaining -= count;
                return new DoubleSlice(buf, 0, count, flags);
            }
            return null;
        }

        @Override
        public long estimateSize() {
            return remaining;
        }

        @Override
        public int characteristics() {
            return flags;
        }
    }
}
