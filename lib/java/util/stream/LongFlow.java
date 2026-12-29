package java.util.stream;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LongSummaryStatistics;
import java.util.Objects;
import java.util.OptionalDouble;
import java.util.OptionalLong;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.BiConsumer;
import java.util.function.LongBinaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.function.LongToDoubleFunction;
import java.util.function.LongToIntFunction;
import java.util.function.LongUnaryOperator;
import java.util.function.ObjLongConsumer;
import java.util.function.Supplier;

/** Primitive long stream implementation: stages chain push takers from terminal operation back to source. */
class LongFlow extends StageState<Long, LongStream> implements LongStream {
    LongFlow(StreamControl control, StageState<?, ?> up, int flags, boolean shortCircuit) {
        super(control, up, flags, shortCircuit);
    }

    static LongFlow fromSpliterator(Spliterator.OfLong sp, boolean parallel) {
        return new Source(new StreamControl(parallel), sp, sp.characteristics() & STREAM_FLAGS);
    }

    static LongFlow fromSupplier(Supplier<? extends Spliterator.OfLong> supplier, int chars, boolean parallel) {
        return new SupplierSource(new StreamControl(parallel), supplier, chars & STREAM_FLAGS);
    }

    // ---- root sources ----

    private static final class Source extends LongFlow {
        private final Spliterator.OfLong src;

        Source(StreamControl control, Spliterator.OfLong src, int flags) {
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
            Takers.LongTaker t = (Takers.LongTaker) entry;
            if (mayStop) {
                while (!t.stopped() && src.tryAdvance(t)) {}
            } else {
                src.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return src.tryAdvance((Takers.LongTaker) entry);
        }

        @Override
        public Spliterator.OfLong spliterator() {
            claimForTerminal();
            return src;
        }
    }

    private static final class SupplierSource extends LongFlow {
        private final Supplier<? extends Spliterator.OfLong> supplier;
        private Spliterator.OfLong bound;

        SupplierSource(StreamControl control, Supplier<? extends Spliterator.OfLong> supplier, int flags) {
            super(control, null, flags, false);
            this.supplier = supplier;
        }

        private Spliterator.OfLong bind() {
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
            Takers.LongTaker t = (Takers.LongTaker) entry;
            Spliterator.OfLong sp = bind();
            if (mayStop) {
                while (!t.stopped() && sp.tryAdvance(t)) {}
            } else {
                sp.forEachRemaining(t);
            }
            t.complete();
        }

        @Override
        boolean stepSource(Takers.BaseTaker entry) {
            return bind().tryAdvance((Takers.LongTaker) entry);
        }

        @Override
        public Spliterator.OfLong spliterator() {
            claimForTerminal();
            return new Sources.LazyLongSpliterator(supplier);
        }
    }

    // ---- intermediate operations ----

    @Override
    public LongStream unordered() {
        if (!isOrdered()) return this;
        claimForLink();
        return new LongFlow(control, this, flags & ~Spliterator.ORDERED, shortCircuit);
    }

    @Override
    public LongStream filter(LongPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { if (predicate.test(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream map(LongUnaryOperator mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(mapper.applyAsLong(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public <U> Stream<U> mapToObj(LongFunction<? extends U> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new RefFlow<>(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<U> next = RefFlow.asObj(downstream);
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(mapper.apply(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public IntStream mapToInt(LongToIntFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new IntFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.IntTaker next = (Takers.IntTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(mapper.applyAsInt(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream mapToDouble(LongToDoubleFunction mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        return new DoubleFlow(control, this, flags & ~(Spliterator.DISTINCT | Spliterator.SORTED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(mapper.applyAsDouble(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream flatMap(LongFunction<? extends LongStream> mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    @Override
                    public void accept(long v) {
                        try (LongStream inner = mapper.apply(v)) {
                            if (inner != null && !next.stopped()) Takers.driveLongInner(inner, next);
                        }
                    }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream mapMulti(LongMapMultiConsumer mapper) {
        Objects.requireNonNull(mapper);
        claimForLink();
        int f = flags & ~(Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { mapper.accept(v, next); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream distinct() {
        claimForLink();
        int f = (flags | Spliterator.DISTINCT) & ~(Spliterator.SIZED | Spliterator.SUBSIZED);
        if (isDistinct()) return new LongFlow(control, this, f, shortCircuit);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                HashSet<Long> seen = new HashSet<>();
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { if (seen.add(v)) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream sorted() {
        claimForLink();
        int f = flags | Spliterator.ORDERED | Spliterator.SORTED;
        if (isNaturalSorted()) return new LongFlow(control, this, f, shortCircuit);
        return new LongFlow(control, this, f, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    private long[] buf = new long[16];
                    private int count;

                    @Override
                    public void accept(long v) {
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
    public LongStream peek(LongConsumer action) {
        Objects.requireNonNull(action);
        claimForLink();
        return new LongFlow(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { action.accept(v); next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream limit(long maxSize) {
        if (maxSize < 0L) throw new IllegalArgumentException(Long.toString(maxSize));
        claimForLink();
        return new LongFlow(control, this, flags, true) {
            @Override
            long adjustSize(long srcSize) {
                return Math.min(up.adjustSize(srcSize), maxSize);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    private long rem = maxSize;
                    @Override public void accept(long v) { if (rem > 0L) { rem--; next.accept(v); } }
                    @Override public boolean stopped() { return rem <= 0L || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream skip(long n) {
        if (n < 0L) throw new IllegalArgumentException(Long.toString(n));
        if (n == 0L) return this;
        claimForLink();
        return new LongFlow(control, this, flags, shortCircuit) {
            @Override
            long adjustSize(long srcSize) {
                return Math.max(0L, up.adjustSize(srcSize) - n);
            }

            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    private long left = n;
                    @Override public void accept(long v) { if (left > 0L) left--; else next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream takeWhile(LongPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), true) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    private boolean taking = true;
                    @Override public void accept(long v) { if (taking && (taking = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return !taking || next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public LongStream dropWhile(LongPredicate predicate) {
        Objects.requireNonNull(predicate);
        claimForLink();
        return new LongFlow(control, this, flags & ~(Spliterator.SIZED | Spliterator.SUBSIZED), shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.LongTaker next = (Takers.LongTaker) downstream;
                return new Takers.LongTaker() {
                    private boolean dropping = true;
                    @Override public void accept(long v) { if (!dropping || !(dropping = predicate.test(v))) next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public DoubleStream asDoubleStream() {
        claimForLink();
        // Widening long to double is monotonic (keeps SORTED) but lossy (clears DISTINCT).
        return new DoubleFlow(control, this, flags & ~Spliterator.DISTINCT, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.DoubleTaker next = (Takers.DoubleTaker) downstream;
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(v); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    @Override
    public Stream<Long> boxed() {
        claimForLink();
        return new RefFlow<>(control, this, flags, shortCircuit) {
            @Override
            Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
                Takers.ObjTaker<Long> next = RefFlow.asObj(downstream);
                return new Takers.LongTaker() {
                    @Override public void accept(long v) { next.accept(Long.valueOf(v)); }
                    @Override public boolean stopped() { return next.stopped(); }
                    @Override public void complete() { next.complete(); }
                };
            }
        };
    }

    // ---- terminal operations ----

    @Override
    public Spliterator.OfLong spliterator() {
        claimForTerminal();
        return new Takers.LongStepper(this);
    }

    @Override
    public PrimitiveIterator.OfLong iterator() {
        return Spliterators.iterator(spliterator());
    }

    @Override
    public void forEach(LongConsumer action) {
        Objects.requireNonNull(action);
        claimForTerminal();
        run(Takers.ofLong(action), false);
    }

    @Override
    public void forEachOrdered(LongConsumer action) {
        forEach(action);
    }

    @Override
    public long[] toArray() {
        claimForTerminal();
        long known = exactCount();
        int cap = 16;
        if (known >= 0L) {
            if (known >= MAX_ARRAY_SIZE) throw new IllegalArgumentException("Stream size exceeds max array size");
            cap = (int) known;
        }
        long[][] box = {new long[cap]};
        int[] idx = {0};
        run(Takers.ofLong(v -> {
            if (idx[0] == box[0].length) box[0] = Arrays.copyOf(box[0], box[0].length == 0 ? 8 : box[0].length * 2);
            box[0][idx[0]++] = v;
        }), false);
        return idx[0] == box[0].length ? box[0] : Arrays.copyOf(box[0], idx[0]);
    }

    @Override
    public long reduce(long identity, LongBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        long[] acc = {identity};
        run(Takers.ofLong(v -> acc[0] = op.applyAsLong(acc[0], v)), false);
        return acc[0];
    }

    @Override
    public OptionalLong reduce(LongBinaryOperator op) {
        Objects.requireNonNull(op);
        claimForTerminal();
        boolean[] found = {false};
        long[] acc = {0L};
        run(Takers.ofLong(v -> {
            if (!found[0]) {
                found[0] = true;
                acc[0] = v;
            } else {
                acc[0] = op.applyAsLong(acc[0], v);
            }
        }), false);
        return found[0] ? OptionalLong.of(acc[0]) : OptionalLong.empty();
    }

    @Override
    public <R> R collect(Supplier<R> supplier, ObjLongConsumer<R> accumulator, BiConsumer<R, R> combiner) {
        Objects.requireNonNull(supplier);
        Objects.requireNonNull(accumulator);
        Objects.requireNonNull(combiner);
        claimForTerminal();
        R box = supplier.get();
        run(Takers.ofLong(v -> accumulator.accept(box, v)), false);
        return box;
    }

    @Override
    public long sum() {
        claimForTerminal();
        long[] total = {0L};
        run(Takers.ofLong(v -> total[0] += v), false);
        return total[0];
    }

    @Override
    public OptionalLong min() {
        return reduce((a, b) -> Math.min(a, b));
    }

    @Override
    public OptionalLong max() {
        return reduce((a, b) -> Math.max(a, b));
    }

    @Override
    public long count() {
        claimForTerminal();
        long known = exactCount();
        if (known >= 0L) return known;
        long[] total = {0L};
        run(Takers.ofLong(v -> total[0]++), false);
        return total[0];
    }

    @Override
    public OptionalDouble average() {
        claimForTerminal();
        long[] stats = new long[2];
        run(Takers.ofLong(v -> {
            stats[0]++;
            stats[1] += v;
        }), false);
        return stats[0] > 0L ? OptionalDouble.of((double) stats[1] / stats[0]) : OptionalDouble.empty();
    }

    @Override
    public LongSummaryStatistics summaryStatistics() {
        claimForTerminal();
        LongSummaryStatistics stats = new LongSummaryStatistics();
        run(Takers.ofLong(stats), false);
        return stats;
    }

    private boolean match(LongPredicate predicate, boolean stopOn, boolean resultOnStop) {
        Objects.requireNonNull(predicate);
        claimForTerminal();
        boolean[] done = {false};
        boolean[] result = {!resultOnStop};
        run(new Takers.LongTaker() {
            @Override
            public void accept(long v) {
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
    public boolean anyMatch(LongPredicate predicate) {
        return match(predicate, true, true);
    }

    @Override
    public boolean allMatch(LongPredicate predicate) {
        return match(predicate, false, false);
    }

    @Override
    public boolean noneMatch(LongPredicate predicate) {
        return match(predicate, true, false);
    }

    @Override
    public OptionalLong findFirst() {
        claimForTerminal();
        boolean[] found = {false};
        long[] first = {0L};
        run(new Takers.LongTaker() {
            @Override
            public void accept(long v) {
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
        return found[0] ? OptionalLong.of(first[0]) : OptionalLong.empty();
    }

    @Override
    public OptionalLong findAny() {
        return findFirst();
    }
}
