package java.util.stream;

import java.util.Objects;
import java.util.Spliterator;

/**
 * Shared base for all four stream types: holds lifecycle control, upstream link,
 * Spliterator characteristics mask, short-circuit tracking, and the iterative stage-chaining loop.
 */
abstract class StageState<T, S extends BaseStream<T, S>> implements BaseStream<T, S> {
    static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;
    static final int STREAM_FLAGS =
            Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.SORTED | Spliterator.SIZED | Spliterator.SUBSIZED;

    final StreamControl control;
    final StageState<?, ?> up;
    final StageState<?, ?> root;
    final int flags;
    final boolean shortCircuit;
    boolean linked;

    StageState(StreamControl control, StageState<?, ?> up, int flags, boolean shortCircuit) {
        this.control = control;
        this.up = up;
        this.root = up == null ? this : up.root;
        this.flags = flags;
        this.shortCircuit = shortCircuit;
    }

    @SuppressWarnings("unchecked")
    final S self() {
        return (S) this;
    }

    final boolean isSized() {
        return (flags & Spliterator.SIZED) != 0;
    }

    final boolean isDistinct() {
        return (flags & Spliterator.DISTINCT) != 0;
    }

    final boolean isNaturalSorted() {
        return (flags & Spliterator.SORTED) != 0;
    }

    final boolean isOrdered() {
        return (flags & Spliterator.ORDERED) != 0;
    }

    final void claimForLink() {
        if (linked) throw new IllegalStateException("stream has already been operated upon or closed");
        linked = true;
    }

    final void claimForTerminal() {
        if (linked) throw new IllegalStateException("stream has already been operated upon or closed");
        linked = true;
        control.markConsumed();
    }

    /** Transforms an upstream size through this stage (overridden by limit and skip). */
    long adjustSize(long srcSize) {
        return up == null ? srcSize : up.adjustSize(srcSize);
    }

    /** Exact count if SIZED without running intermediate stages, else -1. */
    final long exactCount() {
        if (!isSized()) return -1L;
        long src = root.sourceExactSize();
        return src < 0L ? -1L : adjustSize(src);
    }

    /** Size reported by a derived stream spliterator (binds lazy supplier sources). */
    final long derivedEstimateSize() {
        root.bindSource();
        long src = root.sourceEstimateSize();
        return isSized() ? adjustSize(src) : src;
    }

    /** Wraps the taker for the stage after this one into the taker for the stage before this one. */
    Takers.BaseTaker wrap(Takers.BaseTaker downstream) {
        return downstream;
    }

    /** Iteratively builds the entry taker from this stage back to the root source (no recursion). */
    final Takers.BaseTaker buildEntry(Takers.BaseTaker terminal) {
        Takers.BaseTaker cur = terminal;
        for (StageState<?, ?> s = this; s.up != null; s = s.up) {
            cur = s.wrap(cur);
        }
        return cur;
    }

    /** Runs the chain from the root source into terminal. */
    final void run(Takers.BaseTaker terminal, boolean terminalMayStop) {
        Takers.BaseTaker entry = buildEntry(terminal);
        root.driveSource(entry, shortCircuit || terminalMayStop);
    }

    // ---- hooks implemented by root source stages ----

    void bindSource() {
        if (up != null) root.bindSource();
    }

    long sourceExactSize() {
        return -1L;
    }

    long sourceEstimateSize() {
        return Long.MAX_VALUE;
    }

    void driveSource(Takers.BaseTaker entry, boolean mayStop) {
        throw new AssertionError("not a root stage");
    }

    boolean stepSource(Takers.BaseTaker entry) {
        throw new AssertionError("not a root stage");
    }

    // ---- BaseStream lifecycle methods ----

    @Override
    public final boolean isParallel() {
        return control.parallel;
    }

    @Override
    public final S sequential() {
        control.parallel = false;
        return self();
    }

    @Override
    public final S parallel() {
        control.parallel = true;
        return self();
    }

    @Override
    public final S onClose(Runnable closeHandler) {
        if (linked) throw new IllegalStateException("stream has already been operated upon or closed");
        Objects.requireNonNull(closeHandler);
        control.addCloseHook(closeHandler);
        return self();
    }

    @Override
    public final void close() {
        linked = true;
        control.runCloseHooks();
    }
}
