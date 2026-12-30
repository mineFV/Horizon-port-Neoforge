package java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.LongBinaryOperator;
import java.util.function.LongUnaryOperator;

/**
 * The model of java.util.concurrent.atomic.AtomicLongArray: backed by a plain long[] whose elements
 * are stored as AtomicI64 in the runtime, with native CAS/swap/add operations.
 */
public class AtomicLongArray implements Serializable {
    private final long[] array;

    public AtomicLongArray(int length) {
        array = new long[length];
    }

    public AtomicLongArray(long[] array) {
        this.array = array.clone();
    }

    public final int length() {
        return array.length;
    }

    public final long get(int i) {
        return array[i];
    }

    public final void set(int i, long newValue) {
        array[i] = newValue;
    }

    public final void lazySet(int i, long newValue) {
        array[i] = newValue;
    }

    public final long getAndSet(int i, long newValue) {
        return jSwap(array, i, newValue);
    }

    public final boolean compareAndSet(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    @Deprecated
    public final boolean weakCompareAndSet(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetPlain(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetVolatile(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetAcquire(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetRelease(int i, long expectedValue, long newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final long getPlain(int i) {
        return array[i];
    }

    public final void setPlain(int i, long newValue) {
        array[i] = newValue;
    }

    public final long getOpaque(int i) {
        return array[i];
    }

    public final void setOpaque(int i, long newValue) {
        array[i] = newValue;
    }

    public final long getAcquire(int i) {
        return array[i];
    }

    public final void setRelease(int i, long newValue) {
        array[i] = newValue;
    }

    public final long compareAndExchange(int i, long expectedValue, long newValue) {
        while (true) {
            long cur = array[i];
            if (cur != expectedValue || jCas(array, i, expectedValue, newValue)) return cur;
        }
    }

    public final long compareAndExchangeAcquire(int i, long expectedValue, long newValue) {
        return compareAndExchange(i, expectedValue, newValue);
    }

    public final long compareAndExchangeRelease(int i, long expectedValue, long newValue) {
        return compareAndExchange(i, expectedValue, newValue);
    }

    public final long getAndIncrement(int i) {
        return jAdd(array, i, 1L);
    }

    public final long getAndDecrement(int i) {
        return jAdd(array, i, -1L);
    }

    public final long getAndAdd(int i, long delta) {
        return jAdd(array, i, delta);
    }

    public final long incrementAndGet(int i) {
        return jAdd(array, i, 1L) + 1L;
    }

    public final long decrementAndGet(int i) {
        return jAdd(array, i, -1L) - 1L;
    }

    public final long addAndGet(int i, long delta) {
        return jAdd(array, i, delta) + delta;
    }

    public final long getAndUpdate(int i, LongUnaryOperator updateFunction) {
        long prev = array[i], next = 0L;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = updateFunction.applyAsLong(prev);
            if (jCas(array, i, prev, next)) return prev;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final long updateAndGet(int i, LongUnaryOperator updateFunction) {
        long prev = array[i], next = 0L;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = updateFunction.applyAsLong(prev);
            if (jCas(array, i, prev, next)) return next;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final long getAndAccumulate(int i, long x, LongBinaryOperator accumulatorFunction) {
        long prev = array[i], next = 0L;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = accumulatorFunction.applyAsLong(prev, x);
            if (jCas(array, i, prev, next)) return prev;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final long accumulateAndGet(int i, long x, LongBinaryOperator accumulatorFunction) {
        long prev = array[i], next = 0L;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = accumulatorFunction.applyAsLong(prev, x);
            if (jCas(array, i, prev, next)) return next;
            haveNext = (prev == (prev = array[i]));
        }
    }

    @Override
    public String toString() {
        int last = array.length - 1;
        if (last < 0) return "[]";
        StringBuilder b = new StringBuilder();
        b.append('[');
        for (int i = 0; ; i++) {
            b.append(array[i]);
            if (i == last) return b.append(']').toString();
            b.append(", ");
        }
    }

    private static native long jSwap(long[] array, int i, long newValue);

    private static native boolean jCas(long[] array, int i, long expectedValue, long newValue);

    private static native long jAdd(long[] array, int i, long delta);
}
