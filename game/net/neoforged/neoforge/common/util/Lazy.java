package net.neoforged.neoforge.common.util;

import java.util.function.Supplier;

/**
 * The stand-in for NeoForge's Lazy: a value made by its supplier the first time it is asked, then kept until it is
 * invalidated; a supplier giving null is an error, each time (observed, `standins`).
 */
public final class Lazy<T> implements Supplier<T> {
    private final Supplier<T> supplier;
    private volatile T value;

    private Lazy(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    public static <T> Lazy<T> of(Supplier<T> supplier) {
        return new Lazy<>(supplier);
    }

    public synchronized void invalidate() {
        value = null;
    }

    @Override
    public T get() {
        T ret = value;
        if (ret == null) {
            synchronized (this) {
                ret = value;
                if (ret == null) {
                    ret = supplier.get();
                    if (ret == null) throw new IllegalStateException("Lazy value cannot be null, but supplier returned null: " + supplier);
                    value = ret;
                }
            }
        }
        return ret;
    }
}
