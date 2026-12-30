package java.util.concurrent.atomic;

import java.io.Serializable;

/**
 * The model of java.util.concurrent.atomic.LongAdder: spreads updates across an AtomicLongArray
 * indexed by the calling thread's id so concurrent additions contend little.
 */
public class LongAdder extends Number implements Serializable {
    private static final int STRIPES = 16;
    private final AtomicLongArray buckets = new AtomicLongArray(STRIPES);

    public LongAdder() {}

    private static int slot() {
        long id = Thread.currentThread().threadId();
        return (int) ((id ^ (id >>> 4)) & (STRIPES - 1));
    }

    public void add(long x) {
        buckets.getAndAdd(slot(), x);
    }

    public void increment() {
        add(1L);
    }

    public void decrement() {
        add(-1L);
    }

    public long sum() {
        long total = 0L;
        for (int i = 0; i < STRIPES; i++) total += buckets.get(i);
        return total;
    }

    public void reset() {
        for (int i = 0; i < STRIPES; i++) buckets.set(i, 0L);
    }

    public long sumThenReset() {
        long total = 0L;
        for (int i = 0; i < STRIPES; i++) total += buckets.getAndSet(i, 0L);
        return total;
    }

    @Override
    public String toString() {
        return Long.toString(sum());
    }

    @Override
    public long longValue() {
        return sum();
    }

    @Override
    public int intValue() {
        return (int) sum();
    }

    @Override
    public float floatValue() {
        return (float) sum();
    }

    @Override
    public double doubleValue() {
        return (double) sum();
    }
}
