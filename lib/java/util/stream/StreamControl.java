package java.util.stream;

import java.util.ArrayList;

/**
 * Shared lifecycle state for all stages of a single stream chain: whether the stream is marked parallel,
 * whether the source has been consumed or closed, and the registered close handlers.
 */
final class StreamControl {
    boolean parallel;
    boolean consumed;
    private ArrayList<Runnable> closeHooks;

    StreamControl(boolean parallel) {
        this.parallel = parallel;
    }

    void addCloseHook(Runnable hook) {
        if (closeHooks == null) closeHooks = new ArrayList<>(2);
        closeHooks.add(hook);
    }

    void markConsumed() {
        if (consumed) throw new IllegalStateException("source already consumed or closed");
        consumed = true;
    }

    void runCloseHooks() {
        consumed = true;
        ArrayList<Runnable> hooks = closeHooks;
        if (hooks == null) return;
        closeHooks = null;
        Throwable first = null;
        for (int i = 0; i < hooks.size(); i++) {
            try {
                hooks.get(i).run();
            } catch (Throwable t) {
                if (first == null) first = t;
                else if (t != first) first.addSuppressed(t);
            }
        }
        if (first != null) rethrow(first);
    }

    static void closeBoth(BaseStream<?, ?> firstStream, BaseStream<?, ?> secondStream) {
        Throwable first = null;
        try {
            firstStream.close();
        } catch (Throwable t) {
            first = t;
        }
        try {
            secondStream.close();
        } catch (Throwable t) {
            if (first == null) first = t;
            else if (t != first) first.addSuppressed(t);
        }
        if (first != null) rethrow(first);
    }

    static void rethrow(Throwable t) {
        if (t instanceof RuntimeException r) throw r;
        if (t instanceof Error e) throw e;
        throw new IllegalStateException(t);
    }
}
