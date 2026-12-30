package java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

/**
 * The model of java.util.concurrent.atomic.AtomicIntegerArray: backed by a plain int[] whose elements
 * are stored as AtomicI32 in the runtime, with native CAS/swap/add operations.
 */
public class AtomicIntegerArray implements Serializable {
    private final int[] array;

    public AtomicIntegerArray(int length) {
        array = new int[length];
    }

    public AtomicIntegerArray(int[] array) {
        this.array = array.clone();
    }

    public final int length() {
        return array.length;
    }

    public final int get(int i) {
        return array[i];
    }

    public final void set(int i, int newValue) {
        array[i] = newValue;
    }

    public final void lazySet(int i, int newValue) {
        array[i] = newValue;
    }

    public final int getAndSet(int i, int newValue) {
        return jSwap(array, i, newValue);
    }

    public final boolean compareAndSet(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    @Deprecated
    public final boolean weakCompareAndSet(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetPlain(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetVolatile(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetAcquire(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final boolean weakCompareAndSetRelease(int i, int expectedValue, int newValue) {
        return jCas(array, i, expectedValue, newValue);
    }

    public final int getPlain(int i) {
        return array[i];
    }

    public final void setPlain(int i, int newValue) {
        array[i] = newValue;
    }

    public final int getOpaque(int i) {
        return array[i];
    }

    public final void setOpaque(int i, int newValue) {
        array[i] = newValue;
    }

    public final int getAcquire(int i) {
        return array[i];
    }

    public final void setRelease(int i, int newValue) {
        array[i] = newValue;
    }

    public final int compareAndExchange(int i, int expectedValue, int newValue) {
        while (true) {
            int cur = array[i];
            if (cur != expectedValue || jCas(array, i, expectedValue, newValue)) return cur;
        }
    }

    public final int compareAndExchangeAcquire(int i, int expectedValue, int newValue) {
        return compareAndExchange(i, expectedValue, newValue);
    }

    public final int compareAndExchangeRelease(int i, int expectedValue, int newValue) {
        return compareAndExchange(i, expectedValue, newValue);
    }

    public final int getAndIncrement(int i) {
        return jAdd(array, i, 1);
    }

    public final int getAndDecrement(int i) {
        return jAdd(array, i, -1);
    }

    public final int getAndAdd(int i, int delta) {
        return jAdd(array, i, delta);
    }

    public final int incrementAndGet(int i) {
        return jAdd(array, i, 1) + 1;
    }

    public final int decrementAndGet(int i) {
        return jAdd(array, i, -1) - 1;
    }

    public final int addAndGet(int i, int delta) {
        return jAdd(array, i, delta) + delta;
    }

    public final int getAndUpdate(int i, IntUnaryOperator updateFunction) {
        int prev = array[i], next = 0;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = updateFunction.applyAsInt(prev);
            if (jCas(array, i, prev, next)) return prev;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final int updateAndGet(int i, IntUnaryOperator updateFunction) {
        int prev = array[i], next = 0;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = updateFunction.applyAsInt(prev);
            if (jCas(array, i, prev, next)) return next;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final int getAndAccumulate(int i, int x, IntBinaryOperator accumulatorFunction) {
        int prev = array[i], next = 0;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = accumulatorFunction.applyAsInt(prev, x);
            if (jCas(array, i, prev, next)) return prev;
            haveNext = (prev == (prev = array[i]));
        }
    }

    public final int accumulateAndGet(int i, int x, IntBinaryOperator accumulatorFunction) {
        int prev = array[i], next = 0;
        for (boolean haveNext = false;;) {
            if (!haveNext) next = accumulatorFunction.applyAsInt(prev, x);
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

    private static native int jSwap(int[] array, int i, int newValue);

    private static native boolean jCas(int[] array, int i, int expectedValue, int newValue);

    private static native int jAdd(int[] array, int i, int delta);
}
