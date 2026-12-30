package java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.LongBinaryOperator;

/**
 * The model of java.util.concurrent.atomic.LongAccumulator: tracks striped partial values with a
 * touched bitmask so untouched stripes are not needlessly folded in get().
 */
public class LongAccumulator extends Number implements Serializable {
    private static final int STRIPES = 16;
    private final LongBinaryOperator op;
    private final long identity;
    private final AtomicLongArray buckets = new AtomicLongArray(STRIPES);
    private final AtomicInteger activeMask = new AtomicInteger(0);

    public LongAccumulator(LongBinaryOperator accumulatorFunction, long identity) {
        this.op = accumulatorFunction;
        this.identity = identity;
        for (int i = 0; i < STRIPES; i++) buckets.set(i, identity);
    }

    private static int slot() {
        long id = Thread.currentThread().threadId();
        return (int) ((id ^ (id >>> 4)) & (STRIPES - 1));
    }

    public void accumulate(long x) {
        int s = slot();
        int bit = 1 << s;
        while (true) {
            long cur = buckets.get(s);
            long next = op.applyAsLong(cur, x);
            if (buckets.compareAndSet(s, cur, next)) {
                int m;
                while (((m = activeMask.get()) & bit) == 0) {
                    if (activeMask.compareAndSet(m, m | bit)) break;
                }
                return;
            }
        }
    }

    public long get() {
        int m = activeMask.get();
        long acc = identity;
        boolean has = false;
        for (int i = 0; i < STRIPES; i++) {
            if ((m & (1 << i)) != 0) {
                long v = buckets.get(i);
                acc = has ? op.applyAsLong(acc, v) : v;
                has = true;
            }
        }
        return acc;
    }

    public void reset() {
        for (int i = 0; i < STRIPES; i++) buckets.set(i, identity);
        activeMask.set(0);
    }

    public long getThenReset() {
        int m = activeMask.getAndSet(0);
        long acc = identity;
        boolean has = false;
        for (int i = 0; i < STRIPES; i++) {
            long v = buckets.getAndSet(i, identity);
            if ((m & (1 << i)) != 0) {
                acc = has ? op.applyAsLong(acc, v) : v;
                has = true;
            }
        }
        return acc;
    }

    @Override
    public String toString() {
        return Long.toString(get());
    }

    @Override
    public long longValue() {
        return get();
    }

    @Override
    public int intValue() {
        return (int) get();
    }

    @Override
    public float floatValue() {
        return (float) get();
    }

    @Override
    public double doubleValue() {
        return (double) get();
    }
}
