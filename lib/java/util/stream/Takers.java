package java.util.stream;

import java.util.Comparator;
import java.util.Objects;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.LongConsumer;

/**
 * Push-driven stage takers and piecewise spliterators (one source element pushed into a small queue per step).
 * Implementing the standard Consumer interfaces lets mapMulti and Spliterator pass takers directly without wrappers.
 */
final class Takers {
    private Takers() {}

    abstract static class BaseTaker {
        boolean stopped() {
            return false;
        }

        void complete() {}
    }

    abstract static class ObjTaker<T> extends BaseTaker implements Consumer<T> {}

    abstract static class IntTaker extends BaseTaker implements IntConsumer {}

    abstract static class LongTaker extends BaseTaker implements LongConsumer {}

    abstract static class DoubleTaker extends BaseTaker implements DoubleConsumer {}

    static <T> ObjTaker<T> ofObj(Consumer<? super T> action) {
        return new ObjTaker<>() {
            @Override
            public void accept(T value) {
                action.accept(value);
            }
        };
    }

    static IntTaker ofInt(IntConsumer action) {
        return new IntTaker() {
            @Override
            public void accept(int value) {
                action.accept(value);
            }
        };
    }

    static LongTaker ofLong(LongConsumer action) {
        return new LongTaker() {
            @Override
            public void accept(long value) {
                action.accept(value);
            }
        };
    }

    static DoubleTaker ofDouble(DoubleConsumer action) {
        return new DoubleTaker() {
            @Override
            public void accept(double value) {
                action.accept(value);
            }
        };
    }

    // ---- helpers to drive inner flatMap streams without completing the outer downstream ----

    @SuppressWarnings("unchecked")
    static <R> void driveRefInner(Stream<? extends R> inner, ObjTaker<R> outerNext) {
        ObjTaker<R> pass = new ObjTaker<>() {
            @Override
            public void accept(R value) {
                outerNext.accept(value);
            }

            @Override
            public boolean stopped() {
                return outerNext.stopped();
            }
        };
        if (inner instanceof StageState<?, ?> st) {
            st.claimForTerminal();
            st.run(pass, true);
        } else {
            Spliterator<R> sp = (Spliterator<R>) inner.spliterator();
            while (!outerNext.stopped() && sp.tryAdvance(outerNext)) {}
        }
    }

    static void driveIntInner(IntStream inner, IntTaker outerNext) {
        IntTaker pass = new IntTaker() {
            @Override
            public void accept(int value) {
                outerNext.accept(value);
            }

            @Override
            public boolean stopped() {
                return outerNext.stopped();
            }
        };
        if (inner instanceof StageState<?, ?> st) {
            st.claimForTerminal();
            st.run(pass, true);
        } else {
            Spliterator.OfInt sp = inner.spliterator();
            while (!outerNext.stopped() && sp.tryAdvance(outerNext)) {}
        }
    }

    static void driveLongInner(LongStream inner, LongTaker outerNext) {
        LongTaker pass = new LongTaker() {
            @Override
            public void accept(long value) {
                outerNext.accept(value);
            }

            @Override
            public boolean stopped() {
                return outerNext.stopped();
            }
        };
        if (inner instanceof StageState<?, ?> st) {
            st.claimForTerminal();
            st.run(pass, true);
        } else {
            Spliterator.OfLong sp = inner.spliterator();
            while (!outerNext.stopped() && sp.tryAdvance(outerNext)) {}
        }
    }

    static void driveDoubleInner(DoubleStream inner, DoubleTaker outerNext) {
        DoubleTaker pass = new DoubleTaker() {
            @Override
            public void accept(double value) {
                outerNext.accept(value);
            }

            @Override
            public boolean stopped() {
                return outerNext.stopped();
            }
        };
        if (inner instanceof StageState<?, ?> st) {
            st.claimForTerminal();
            st.run(pass, true);
        } else {
            Spliterator.OfDouble sp = inner.spliterator();
            while (!outerNext.stopped() && sp.tryAdvance(outerNext)) {}
        }
    }

    // ---- piecewise spliterators for derived streams ----

    static final class RefStepper<T> implements Spliterator<T> {
        private final StageState<T, Stream<T>> flow;
        private BaseTaker entry;
        private boolean finished;
        private Object[] queue;
        private int qHead;
        private int qTail;

        RefStepper(StageState<T, Stream<T>> flow) {
            this.flow = flow;
        }

        private void enqueue(T value) {
            if (queue == null) {
                queue = new Object[8];
            } else if (qTail == queue.length) {
                int len = qTail - qHead;
                if (len == 0) {
                    qHead = 0;
                    qTail = 0;
                } else if (len * 2 <= queue.length) {
                    System.arraycopy(queue, qHead, queue, 0, len);
                    qHead = 0;
                    qTail = len;
                } else {
                    Object[] grown = new Object[queue.length * 2];
                    System.arraycopy(queue, qHead, grown, 0, len);
                    queue = grown;
                    qHead = 0;
                    qTail = len;
                }
            }
            queue[qTail++] = value;
        }

        @SuppressWarnings("unchecked")
        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (qHead == qTail) {
                if (finished) return false;
                if (entry == null) {
                    entry = flow.buildEntry(new ObjTaker<T>() {
                        @Override
                        public void accept(T v) {
                            enqueue(v);
                        }
                    });
                }
                while (qHead == qTail) {
                    if (entry.stopped() || !flow.root.stepSource(entry)) {
                        finished = true;
                        entry.complete();
                        break;
                    }
                }
                if (qHead == qTail) return false;
            }
            T val = (T) queue[qHead];
            queue[qHead++] = null;
            action.accept(val);
            return true;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (entry == null && !finished) {
                finished = true;
                flow.run(ofObj(action), false);
            } else {
                while (tryAdvance(action)) {}
            }
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return flow.derivedEstimateSize();
        }

        @Override
        public int characteristics() {
            flow.root.bindSource();
            return flow.flags;
        }

        @Override
        public Comparator<? super T> getComparator() {
            if (flow.isNaturalSorted()) return null;
            throw new IllegalStateException();
        }
    }

    static final class IntStepper implements Spliterator.OfInt {
        private final StageState<Integer, IntStream> flow;
        private BaseTaker entry;
        private boolean finished;
        private int[] queue;
        private int qHead;
        private int qTail;

        IntStepper(StageState<Integer, IntStream> flow) {
            this.flow = flow;
        }

        private void enqueue(int value) {
            if (queue == null) {
                queue = new int[8];
            } else if (qTail == queue.length) {
                int len = qTail - qHead;
                if (len == 0) {
                    qHead = 0;
                    qTail = 0;
                } else if (len * 2 <= queue.length) {
                    System.arraycopy(queue, qHead, queue, 0, len);
                    qHead = 0;
                    qTail = len;
                } else {
                    int[] grown = new int[queue.length * 2];
                    System.arraycopy(queue, qHead, grown, 0, len);
                    queue = grown;
                    qHead = 0;
                    qTail = len;
                }
            }
            queue[qTail++] = value;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (qHead == qTail) {
                if (finished) return false;
                if (entry == null) {
                    entry = flow.buildEntry(new IntTaker() {
                        @Override
                        public void accept(int v) {
                            enqueue(v);
                        }
                    });
                }
                while (qHead == qTail) {
                    if (entry.stopped() || !flow.root.stepSource(entry)) {
                        finished = true;
                        entry.complete();
                        break;
                    }
                }
                if (qHead == qTail) return false;
            }
            action.accept(queue[qHead++]);
            return true;
        }

        @Override
        public void forEachRemaining(IntConsumer action) {
            Objects.requireNonNull(action);
            if (entry == null && !finished) {
                finished = true;
                flow.run(ofInt(action), false);
            } else {
                while (tryAdvance(action)) {}
            }
        }

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return flow.derivedEstimateSize();
        }

        @Override
        public int characteristics() {
            flow.root.bindSource();
            return flow.flags;
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            if (flow.isNaturalSorted()) return null;
            throw new IllegalStateException();
        }
    }

    static final class LongStepper implements Spliterator.OfLong {
        private final StageState<Long, LongStream> flow;
        private BaseTaker entry;
        private boolean finished;
        private long[] queue;
        private int qHead;
        private int qTail;

        LongStepper(StageState<Long, LongStream> flow) {
            this.flow = flow;
        }

        private void enqueue(long value) {
            if (queue == null) {
                queue = new long[8];
            } else if (qTail == queue.length) {
                int len = qTail - qHead;
                if (len == 0) {
                    qHead = 0;
                    qTail = 0;
                } else if (len * 2 <= queue.length) {
                    System.arraycopy(queue, qHead, queue, 0, len);
                    qHead = 0;
                    qTail = len;
                } else {
                    long[] grown = new long[queue.length * 2];
                    System.arraycopy(queue, qHead, grown, 0, len);
                    queue = grown;
                    qHead = 0;
                    qTail = len;
                }
            }
            queue[qTail++] = value;
        }

        @Override
        public boolean tryAdvance(LongConsumer action) {
            Objects.requireNonNull(action);
            if (qHead == qTail) {
                if (finished) return false;
                if (entry == null) {
                    entry = flow.buildEntry(new LongTaker() {
                        @Override
                        public void accept(long v) {
                            enqueue(v);
                        }
                    });
                }
                while (qHead == qTail) {
                    if (entry.stopped() || !flow.root.stepSource(entry)) {
                        finished = true;
                        entry.complete();
                        break;
                    }
                }
                if (qHead == qTail) return false;
            }
            action.accept(queue[qHead++]);
            return true;
        }

        @Override
        public void forEachRemaining(LongConsumer action) {
            Objects.requireNonNull(action);
            if (entry == null && !finished) {
                finished = true;
                flow.run(ofLong(action), false);
            } else {
                while (tryAdvance(action)) {}
            }
        }

        @Override
        public Spliterator.OfLong trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return flow.derivedEstimateSize();
        }

        @Override
        public int characteristics() {
            flow.root.bindSource();
            return flow.flags;
        }

        @Override
        public Comparator<? super Long> getComparator() {
            if (flow.isNaturalSorted()) return null;
            throw new IllegalStateException();
        }
    }

    static final class DoubleStepper implements Spliterator.OfDouble {
        private final StageState<Double, DoubleStream> flow;
        private BaseTaker entry;
        private boolean finished;
        private double[] queue;
        private int qHead;
        private int qTail;

        DoubleStepper(StageState<Double, DoubleStream> flow) {
            this.flow = flow;
        }

        private void enqueue(double value) {
            if (queue == null) {
                queue = new double[8];
            } else if (qTail == queue.length) {
                int len = qTail - qHead;
                if (len == 0) {
                    qHead = 0;
                    qTail = 0;
                } else if (len * 2 <= queue.length) {
                    System.arraycopy(queue, qHead, queue, 0, len);
                    qHead = 0;
                    qTail = len;
                } else {
                    double[] grown = new double[queue.length * 2];
                    System.arraycopy(queue, qHead, grown, 0, len);
                    queue = grown;
                    qHead = 0;
                    qTail = len;
                }
            }
            queue[qTail++] = value;
        }

        @Override
        public boolean tryAdvance(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (qHead == qTail) {
                if (finished) return false;
                if (entry == null) {
                    entry = flow.buildEntry(new DoubleTaker() {
                        @Override
                        public void accept(double v) {
                            enqueue(v);
                        }
                    });
                }
                while (qHead == qTail) {
                    if (entry.stopped() || !flow.root.stepSource(entry)) {
                        finished = true;
                        entry.complete();
                        break;
                    }
                }
                if (qHead == qTail) return false;
            }
            action.accept(queue[qHead++]);
            return true;
        }

        @Override
        public void forEachRemaining(DoubleConsumer action) {
            Objects.requireNonNull(action);
            if (entry == null && !finished) {
                finished = true;
                flow.run(ofDouble(action), false);
            } else {
                while (tryAdvance(action)) {}
            }
        }

        @Override
        public Spliterator.OfDouble trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return flow.derivedEstimateSize();
        }

        @Override
        public int characteristics() {
            flow.root.bindSource();
            return flow.flags;
        }

        @Override
        public Comparator<? super Double> getComparator() {
            if (flow.isNaturalSorted()) return null;
            throw new IllegalStateException();
        }
    }
}
