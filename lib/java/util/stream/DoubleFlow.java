package java.util.stream;

import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.HashSet;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoublePredicate;
import java.util.function.DoubleToIntFunction;
import java.util.function.DoubleToLongFunction;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ObjDoubleConsumer;
import java.util.function.Supplier;

/** Primitive double stream implementation with Kahan-compensated sum and average. */
class DoubleFlow extends StageState<Double, DoubleStream> implements DoubleStream {
    DoubleFlow(StreamControl control, StageState<?, ?> up, int flags, boolean shortCircuit) {
        super(control, up, flags, shortCircuit);
    }

    static DoubleFlow fromSpliterator(Spliterator.OfDouble sp, boolean parallel) {
        return new Source(new StreamControl(parallel), sp, sp.characteristics() & STREAM_FLAGS);
    }

    static DoubleFlow fromSupplier(Supplier<? extends Spliterator.OfDouble> supplier, int chars, boolean parallel) {
        return new SupplierSource(new StreamControl(parallel), supplier, chars & STREAM_FLAGS);
    }

    // ---- root sources ----

    private static final class Source extends DoubleFlow {
        private final Spliterator.OfDouble src;

        Source(StreamControl control, Spliterator.OfDouble src, int flags) {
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
            Takers.DoubleTaker t = (Takers.DoubleTaker) entry;
            if (mayStop) {
                while (!t.stopped() && src.tryAdvance(t)) {}
            } else {
                src.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return src.tryAdvance((Takers.DoubleTaker) entry);
        }

        @Override
        public Spliterator.OfDouble spliterator() {
            claimForTerminal();
            return src;
        }
    }

    private static final class SupplierSource extends DoubleFlow {
        private final Supplier<? extends Spliterator.OfDouble> supplier;
        private Spliterator.OfDouble bound;

        SupplierSource(StreamControl control, Supplier<? extends Spliterator.OfDouble> supplier, int flags) {
            super(control, null, flags, false);
            this.supplier = supplier;
        }

        private Spliterator.OfDouble bind() {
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
            Takers.DoubleTaker t = (Takers.DoubleTaker) entry;
            Spliterator.OfDouble sp = bind();
            if (mayStop) {
                while (!t.stopped() && sp.tryAdvance(t)) {}
            } else {
                sp.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return bind().tryAdvance((Takers.DoubleTaker) entry);
        }

        @Override
        public Spliterator.OfDouble spliterator() {
            claimForTerminal();
            return new Sources.LazyDoubleSpliterator(supplier);
        }
    }

    // ---- intermediate operations ----

    @Override
    public DoubleStream unordered() {
        if (!isOrdered()) return this;
        claimForLink();
        return new DoubleFlow(control, this, flags & ~Spliterator.ORDERED, shortCircuit);
    }

    @Override
    public DoubleStream filter(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { if (predicate.test(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream map(DoubleUnaryOperator mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { next.accept(mapper.applyAsDouble(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <U> Stream<U> mapToObj(DoubleFunction<? extends U> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<U> next = RefFlow.asObj(downstream);
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { next.accept(mapper.apply(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream mapToInt(DoubleToIntFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { next.accept(mapper.applyAsInt(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream mapToLong(DoubleToLongFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { next.accept(mapper.applyAsLong(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream flatMap(DoubleFunction<? extends DoubleStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override
                    public void accept(double v) {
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
    public DoubleStream mapMulti(DoubleMapMultiConsumer mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream distinct() {
        claimForLink();
        int f = (flags | Spliterator.DISTINCT) & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        if (isDistinct()) return new DoubleFlow(control, this, f, shortCircuit);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                HashSet<Double> seen = new HashSet<>();
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { if (seen.add(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream sorted() {
        claimForLink();
        int f = flags | Spliterator.ORDERED | Spliterator.SORTED;
        if (isNaturalSorted()) return new DoubleFlow(control, this, f, shortCircuit);
        return new DoubleFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    private double[] buf = new double[16];
                    private int count;

                    @Override
                    public void accept(double v) {
                        if (count == buf.length) buf = Arrays.copyOf(buf, buf.length * 2);
                        buf[count++] = v;
                    }

                    @Override
                    public void complete() {
                        Arrays.sort(buf, 0, count);
                        for (int i = 0; i < count; i++) {
                            if (next.stopped()) break;
                            next.accept(buf[i]);
                        }
                        next.complete();
                    }
                };
            }
        };
    }

    @Override
    public DoubleStream peek(DoubleConsumer action) {
        Objects.requireNonNull(action);
        claimForLink();
        return new DoubleFlow(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { action.accept(v); next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream limit(long maxSize) {
        if (maxSize < 0L) throw new IllegalArgumentException(Long.toString(maxSize));
        claimForLink();
        return new DoubleFlow(control, this, flags, true) {
            @Override
            long adjustSize(long srcSize) {
                return Math.min(up.adjustSize(srcSize), maxSize);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    private long rem = maxSize;
                    @Override public void accept(double v) { if (rem > 0L) { rem--; next.accept(v); } }
                    @Override public boolean stopped() { return rem <= 0L || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream skip(long n) {
        if (n < 0L) throw new IllegalArgumentException(Long.toString(n));
        if (n == 0L) return this;
        claimForLink();
        return new DoubleFlow(control, this, flags, shortCircuit) {
            @Override
            long adjustSize(long srcSize) {
                return Math.max(0L, up.adjustSize(srcSize) - n);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    private long left = n;
                    @Override public void accept(double v) { if (left > 0L) left--; else next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream takeWhile(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), true) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    private boolean taking = true;
                    @Override public void accept(double v) { if (taking && (taking = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return !taking || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream dropWhile(DoublePredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.DoubleTaker() {
                    private boolean dropping = true;
                    @Override public void accept(double v) { if (!dropping || !(dropping = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<Double> boxed() {
        claimForLink();
        return new RefFlow<>(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<Double> next = RefFlow.asObj(downstream);
                return new Takers.DoubleTaker() {
                    @Override public void accept(double v) { next.accept(Double.valueOf(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    // ---- terminal operations ----

    @Override
    public Spliterator.OfDouble spliterator() {
        claimForTerminal();
        return new Takers.DoubleStepper(this);
    }

    @Override
    public PrimitiveIterator.OfDouble iterator() {
        return Spliterators.iterator(spliterator());
    }

    @Override
    public void forEach(DoubleConsumer action) {
        Objects.requireNonNull(action);
        claimForTerminal();
        run(Takers.ofDouble(action), false);
    }

    @Override
    public void forEachOrdered(DoubleConsumer action) {
        forEach(action);
    }

    @Override
    public double[] toArray() {
        claimForTerminal();
        long known = exactCount();
        int cap = 16;
        if (known >= 0L) {
            if (known >= MAX_ARRAY_SIZE) throw new IllegalArgumentException("Stream size exceeds max array size");
            cap = (int) known;
        }
        double[][] box = {new double[cap]};
        int[] idx = {0};
        run(Takers.ofDouble(v -> {
            if (idx[0] == box[0].length) box[0] = Arrays.copyOf(box[0], box[0].length == 0 ? 8 : box[0].length * 2);
            box[0][idx[0]++] = v;
        }), false);
        return idx[0] == box[0].length ? box[0] : Arrays.copyOf(box[0], idx[0]);
    }

    @Override
    public double reduce(double identity, DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        double[] acc = {identity};
        run(Takers.ofDouble(v -> acc[0] = op.applyAsDouble(acc[0], v)), false);
        return acc[0];
    }

    @Override
    public OptionalDouble reduce(DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        boolean[] found = {false};
        double[] acc = {0.0d};
        run(Takers.ofDouble(v -> {
            if (!found[0]) {
                found[0] = true;
                acc[0] = v;
            } else {
                acc[0] = op.applyAsDouble(acc[0], v);
            }
        }), false);
        return found[0] ? OptionalDouble.of(acc[0]) : OptionalDouble.empty();
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjDoubleConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(accumulator);
        Objects.requireNonNull(combiner);
        claimForTerminal();
        R box = supplier.get();
        run(Takers.ofDouble(v -> accumulator.accept(box, v)), false);
        return box;
    }

    @Override
    public double sum() {
        claimForTerminal();
        double[] state = new double[3]; // [sum, comp, plain]
        run(Takers.ofDouble(v -> {
            state[2] += v;
            double y = v - state[1];
            double t = state[0] + y;
            state[1] = (t - state[0]) - y;
            state[0] = t;
        }), false);
        double total = state[0] - state[1];
        return (Double.isNaN(total) && Double.isInfinite(state[2])) ? state[2] : total;
    }

    @Override
    public OptionalDouble min() {
        return reduce((a, b) -> Math.min(a, b));
    }

    @Override
    public OptionalDouble max() {
        return reduce((a, b) -> Math.max(a, b));
    }

    @Override
    public long count() {
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) return known;
        long[] total = {0L};
        run(Takers.ofDouble(v -> total[0]++), false);
        return total[0];
    }

    @Override
    public OptionalDouble average() {
        claimForTerminal();
        long[] count = {0L};
        double[] state = new double[3];
        run(Takers.ofDouble(v -> {
            count[0]++;
            state[2] += v;
            double y = v - state[1];
            double t = state[0] + y;
            state[1] = (t - state[0]) - y;
            state[0] = t;
        }), false);
        if (count[0] == 0L) return OptionalDouble.empty();
        double total = state[0] - state[1];
        if (Double.isNaN(total) && Double.isInfinite(state[2])) total = state[2];
        return OptionalDouble.of(total / count[0]);
    }

    @Override
    public DoubleSummaryStatistics summaryStatistics() {
        claimForTerminal();
        DoubleSummaryStatistics stats = new DoubleSummaryStatistics();
        run(Takers.ofDouble(stats), false);
        return stats;
    }

    private boolean match(DoublePredicate predicate, boolean stopOn, boolean resultOnStop) {
        Objects.requireNonNull(predicate);
        claimForTerminal();
        boolean[] done = {false};
        boolean[] result = {!resultOnStop};
        run(new Takers.DoubleTaker() {
            @Override
            public void accept(double v) {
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
    public boolean anyMatch(DoublePredicate predicate) {
        return match(predicate, true, true);
    }

    @Override
    public boolean allMatch(DoublePredicate predicate) {
        return match(predicate, false, false);
    }

    @Override
    public boolean noneMatch(DoublePredicate predicate) {
        return match(predicate, true, false);
    }

    @Override
    public OptionalDouble findFirst() {
        claimForTerminal();
        boolean[] found = {false};
        double[] first = {0.0d};
        run(new Takers.DoubleTaker() {
            @Override
            public void accept(double v) {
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
        return found[0] ? OptionalDouble.of(first[0]) : OptionalDouble.empty();
    }

    @Override
    public OptionalDouble findAny() {
        return findFirst();
    }
}
