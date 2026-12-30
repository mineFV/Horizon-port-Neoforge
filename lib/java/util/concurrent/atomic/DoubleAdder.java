package java.util.concurrent.atomic;

import java.io.Serializable;

/**
 * The model of java.util.concurrent.atomic.DoubleAdder: spreads updates across an AtomicLongArray
 * storing IEEE-754 bit patterns of per-stripe partial sums.
 */
public class DoubleAdder extends Number implements Serializable {
    private static final int STRIPES = 16;
    private static final long ZERO_BITS = Double.doubleToRawLongBits(0.0);
    private final AtomicLongArray buckets = new AtomicLongArray(STRIPES);

    public DoubleAdder() {}

    private static int slot() {
        long id = Thread.currentThread().threadId();
        return (int) ((id ^ (id >>> 4)) & (STRIPES - 1));
    }

    public void add(double x) {
        int s = slot();
        while (true) {
            long cur = buckets.get(s);
            long next = Double.doubleToRawLongBits(Double.longBitsToDouble(cur) + x);
            if (buckets.compareAndSet(s, cur, next)) return;
        }
    }

    public double sum() {
        double total = 0.0;
        for (int i = 0; i < STRIPES; i++) total += Double.longBitsToDouble(buckets.get(i));
        return total;
    }

    public void reset() {
        for (int i = 0; i < STRIPES; i++) buckets.set(i, ZERO_BITS);
    }

    public double sumThenReset() {
        double total = 0.0;
        for (int i = 0; i < STRIPES; i++) total += Double.longBitsToDouble(buckets.getAndSet(i, ZERO_BITS));
        return total;
    }

    @Override
    public String toString() {
        return Double.toString(sum());
    }

    @Override
    public double doubleValue() {
        return sum();
    }

    @Override
    public long longValue() {
        return (long) sum();
    }

    @Override
    public int intValue() {
        return (int) sum();
    }

    @Override
    public float floatValue() {
        return (float) sum();
    }
}
