package java.util.concurrent.atomic;

import java.io.Serializable;
import java.util.function.DoubleBinaryOperator;

/**
 * The model of java.util.concurrent.atomic.DoubleAccumulator: tracks striped partial values as
 * IEEE-754 bit patterns with a touched bitmask so untouched stripes are skipped in get().
 */
public class DoubleAccumulator extends Number implements Serializable {
    private static final int STRIPES = 16;
    private final DoubleBinaryOperator op;
    private final long identityBits;
    private final AtomicLongArray buckets = new AtomicLongArray(STRIPES);
    private final AtomicInteger activeMask = new AtomicInteger(0);

    public DoubleAccumulator(DoubleBinaryOperator accumulatorFunction, double identity) {
        this.op = accumulatorFunction;
        this.identityBits = Double.doubleToRawLongBits(identity);
        for (int i = 0; i < STRIPES; i++) buckets.set(i, identityBits);
    }

    private static int slot() {
        long id = Thread.currentThread().threadId();
        return (int) ((id ^ (id >>> 4)) & (STRIPES - 1));
    }

    public void accumulate(double x) {
        int s = slot();
        int bit = 1 << s;
        while (true) {
            long cur = buckets.get(s);
            long next = Double.doubleToRawLongBits(op.applyAsDouble(Double.longBitsToDouble(cur), x));
            if (buckets.compareAndSet(s, cur, next)) {
                int m;
                while (((m = activeMask.get()) & bit) == 0) {
                    if (activeMask.compareAndSet(m, m | bit)) break;
                }
                return;
            }
        }
    }

    public double get() {
        int m = activeMask.get();
        double acc = Double.longBitsToDouble(identityBits);
        boolean has = false;
        for (int i = 0; i < STRIPES; i++) {
            if ((m & (1 << i)) != 0) {
                double v = Double.longBitsToDouble(buckets.get(i));
                acc = has ? op.applyAsDouble(acc, v) : v;
                has = true;
            }
        }
        return acc;
    }

    public void reset() {
        for (int i = 0; i < STRIPES; i++) buckets.set(i, identityBits);
        activeMask.set(0);
    }

    public double getThenReset() {
        int m = activeMask.getAndSet(0);
        double acc = Double.longBitsToDouble(identityBits);
        boolean has = false;
        for (int i = 0; i < STRIPES; i++) {
            long v = buckets.getAndSet(i, identityBits);
            if ((m & (1 << i)) != 0) {
                double dv = Double.longBitsToDouble(v);
                acc = has ? op.applyAsDouble(acc, dv) : dv;
                has = true;
            }
        }
        return acc;
    }

    @Override
    public String toString() {
        return Double.toString(get());
    }

    @Override
    public double doubleValue() {
        return get();
    }

    @Override
    public long longValue() {
        return (long) get();
    }

    @Override
    public int intValue() {
        return (int) get();
    }

    @Override
    public float floatValue() {
        return (float) get();
    }
}
