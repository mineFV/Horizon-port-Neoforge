package java.util.stream;

import java.util.Arrays;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.IntBinaryOperator;
import java.util.function.IntConsumer;
import java.util.function.IntFunction;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.ObjIntConsumer;
import java.util.function.Supplier;

/** Primitive int stream implementation: stages chain push takers from terminal operation back to source. */
class IntFlow extends StageState<Integer, IntStream> implements IntStream {
    IntFlow(StreamControl control, StageState<?, ?> up, int flags, boolean shortCircuit) {
        super(control, up, flags, shortCircuit);
    }

    static IntFlow fromSpliterator(Spliterator.OfInt sp, boolean parallel) {
        return new Source(new StreamControl(parallel), sp, sp.characteristics() & STREAM_FLAGS);
    }

    static IntFlow fromSupplier(Supplier<? extends Spliterator.OfInt> supplier, int chars, boolean parallel) {
        return new SupplierSource(new StreamControl(parallel), supplier, chars & STREAM_FLAGS);
    }

    // ---- root sources ----

    private static final class Source extends IntFlow {
        private final Spliterator.OfInt src;

        Source(StreamControl control, Spliterator.OfInt src, int flags) {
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
            Takers.IntTaker t = (Takers.IntTaker) entry;
            if (mayStop) {
                while (!t.stopped() && src.tryAdvance(t)) {}
            } else {
                src.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return src.tryAdvance((Takers.IntTaker) entry);
        }

        @Override
        public Spliterator.OfInt spliterator() {
            claimForTerminal();
            return src;
        }
    }

    private static final class SupplierSource extends IntFlow {
        private final Supplier<? extends Spliterator.OfInt> supplier;
        private Spliterator.OfInt bound;

        SupplierSource(StreamControl control, Supplier<? extends Spliterator.OfInt> supplier, int flags) {
            super(control, null, flags, false);
            this.supplier = supplier;
        }

        private Spliterator.OfInt bind() {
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
            Takers.IntTaker t = (Takers.IntTaker) entry;
            Spliterator.OfInt sp = bind();
            if (mayStop) {
                while (!t.stopped() && sp.tryAdvance(t)) {}
            } else {
                sp.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return bind().tryAdvance((Takers.IntTaker) entry);
        }

        @Override
        public Spliterator.OfInt spliterator() {
            claimForTerminal();
            return new Sources.LazyIntSpliterator(supplier);
        }
    }

    // ---- intermediate operations ----

    @Override
    public IntStream unordered() {
        if (!isOrdered()) return this;
        claimForLink();
        return new IntFlow(control, this, flags & ~Spliterator.ORDERED, shortCircuit);
    }

    @Override
    public IntStream filter(IntPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { if (predicate.test(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream map(IntUnaryOperator mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(mapper.applyAsInt(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <U> Stream<U> mapToObj(IntFunction<? extends U> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<U> next = RefFlow.asObj(downstream);
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(mapper.apply(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream mapToLong(IntToLongFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(mapper.applyAsLong(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream mapToDouble(IntToDoubleFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(mapper.applyAsDouble(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream flatMap(IntFunction<? extends IntStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    @Override
                    public void accept(int v) {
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
    public IntStream mapMulti(IntMapMultiConsumer mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream distinct() {
        claimForLink();
        int f = (flags | Spliterator.DISTINCT) & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        if (isDistinct()) return new IntFlow(control, this, f, shortCircuit);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                HashSet<Integer> seen = new HashSet<>();
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { if (seen.add(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream sorted() {
        claimForLink();
        int f = flags | Spliterator.ORDERED | Spliterator.SORTED;
        if (isNaturalSorted()) return new IntFlow(control, this, f, shortCircuit);
        return new IntFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    private int[] buf = new int[16];
                    private int count;

                    @Override
                    public void accept(int v) {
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
    public IntStream peek(IntConsumer action) {
        Objects.requireNonNull(action);
        claimForLink();
        return new IntFlow(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { action.accept(v); next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream limit(long maxSize) {
        if (maxSize < 0L) throw new IllegalArgumentException(Long.toString(maxSize));
        claimForLink();
        return new IntFlow(control, this, flags, true) {
            @Override
            long adjustSize(long srcSize) {
                return Math.min(up.adjustSize(srcSize), maxSize);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    private long rem = maxSize;
                    @Override public void accept(int v) { if (rem > 0L) { rem--; next.accept(v); } }
                    @Override public boolean stopped() { return rem <= 0L || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream skip(long n) {
        if (n < 0L) throw new IllegalArgumentException(Long.toString(n));
        if (n == 0L) return this;
        claimForLink();
        return new IntFlow(control, this, flags, shortCircuit) {
            @Override
            long adjustSize(long srcSize) {
                return Math.max(0L, up.adjustSize(srcSize) - n);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    private long left = n;
                    @Override public void accept(int v) { if (left > 0L) left--; else next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream takeWhile(IntPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), true) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    private boolean taking = true;
                    @Override public void accept(int v) { if (taking && (taking = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return !taking || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream dropWhile(IntPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.IntTaker() {
                    private boolean dropping = true;
                    @Override public void accept(int v) { if (!dropping || !(dropping = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream asLongStream() {
        claimForLink();
        return new LongFlow(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream asDoubleStream() {
        claimForLink();
        return new DoubleFlow(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<Integer> boxed() {
        claimForLink();
        return new RefFlow<>(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<Integer> next = RefFlow.asObj(downstream);
                return new Takers.IntTaker() {
                    @Override public void accept(int v) { next.accept(Integer.valueOf(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    // ---- terminal operations ----

    @Override
    public Spliterator.OfInt spliterator() {
        claimForTerminal();
        return new Takers.IntStepper(this);
    }

    @Override
    public PrimitiveIterator.OfInt iterator() {
        return Spliterators.iterator(spliterator());
    }

    @Override
    public void forEach(IntConsumer action) {
        Objects.requireNonNull(action);
        claimForTerminal();
        run(Takers.ofInt(action), false);
    }

    @Override
    public void forEachOrdered(IntConsumer action) {
        forEach(action);
    }

    @Override
    public int[] toArray() {
        claimForTerminal();
        long known = exactCount();
        int cap = 16;
        if (known >= 0L) {
            if (known >= MAX_ARRAY_SIZE) throw new IllegalArgumentException("Stream size exceeds max array size");
            cap = (int) known;
        }
        int[][] box = {new int[cap]};
        int[] idx = {0};
        run(Takers.ofInt(v -> {
            if (idx[0] == box[0].length) box[0] = Arrays.copyOf(box[0], box[0].length == 0 ? 8 : box[0].length * 2);
            box[0][idx[0]++] = v;
        }), false);
        return idx[0] == box[0].length ? box[0] : Arrays.copyOf(box[0], idx[0]);
    }

    @Override
    public int reduce(int identity, IntBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        int[] acc = {identity};
        run(Takers.ofInt(v -> acc[0] = op.applyAsInt(acc[0], v)), false);
        return acc[0];
    }

    @Override
    public OptionalInt reduce(IntBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        boolean[] found = {false};
        int[] acc = {0};
        run(Takers.ofInt(v -> {
            if (!found[0]) {
                found[0] = true;
                acc[0] = v;
            } else {
                acc[0] = op.applyAsInt(acc[0], v);
            }
        }), false);
        return found[0] ? OptionalInt.of(acc[0]) : OptionalInt.empty();
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjIntConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(accumulator);
        Objects.requireNonNull(combiner);
        claimForTerminal();
        R box = supplier.get();
        run(Takers.ofInt(v -> accumulator.accept(box, v)), false);
        return box;
    }

    @Override
    public int sum() {
        claimForTerminal();
        int[] total = {0};
        run(Takers.ofInt(v -> total[0] += v), false);
        return total[0];
    }

    @Override
    public OptionalInt min() {
        return reduce((a, b) -> Math.min(a, b));
    }

    @Override
    public OptionalInt max() {
        return reduce((a, b) -> Math.max(a, b));
    }

    @Override
    public long count() {
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) return known;
        long[] total = {0L};
        run(Takers.ofInt(v -> total[0]++), false);
        return total[0];
    }

    @Override
    public OptionalDouble average() {
        claimForTerminal();
        long[] stats = new long[2];
        run(Takers.ofInt(v -> {
            stats[0]++;
            stats[1] += v;
        }), false);
        return stats[0] > 0L ? OptionalDouble.of((double) stats[1] / stats[0]) : OptionalDouble.empty();
    }

    @Override
    public IntSummaryStatistics summaryStatistics() {
        claimForTerminal();
        IntSummaryStatistics stats = new IntSummaryStatistics();
        run(Takers.ofInt(stats), false);
        return stats;
    }

    private boolean match(IntPredicate predicate, boolean stopOn, boolean resultOnStop) {
        Objects.requireNonNull(predicate);
        claimForTerminal();
        boolean[] done = {false};
        boolean[] result = {!resultOnStop};
        run(new Takers.IntTaker() {
            @Override
            public void accept(int v) {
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
    public boolean anyMatch(IntPredicate predicate) {
        return match(predicate, true, true);
    }

    @Override
    public boolean allMatch(IntPredicate predicate) {
        return match(predicate, false, false);
    }

    @Override
    public boolean noneMatch(IntPredicate predicate) {
        return match(predicate, true, false);
    }

    @Override
    public OptionalInt findFirst() {
        claimForTerminal();
        boolean[] found = {false};
        int[] first = {0};
        run(new Takers.IntTaker() {
            @Override
            public void accept(int v) {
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
        return found[0] ? OptionalInt.of(first[0]) : OptionalInt.empty();
    }

    @Override
    public OptionalInt findAny() {
        return findFirst();
    }
}
