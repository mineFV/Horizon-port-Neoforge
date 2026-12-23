package com.google.common.base;

/** The stand-in for Guava's Suppliers: memoize, what a supplier gives the first time, kept (read in Guava, Apache 2.0; observed, GuavaProbe). */
public final class Suppliers {
    private Suppliers() {}

    /** Itself when it keeps what it gives already. */
    public static <T> Supplier<T> memoize(Supplier<T> delegate) {
        if (delegate instanceof NonSerializableMemoizingSupplier) return delegate;
        return new NonSerializableMemoizingSupplier<>(delegate);
    }

    static class NonSerializableMemoizingSupplier<T> implements Supplier<T> {
        private volatile Supplier<T> delegate;
        private T value;

        NonSerializableMemoizingSupplier(Supplier<T> delegate) {
            this.delegate = java.util.Objects.requireNonNull(delegate);
        }

        @Override
        public T get() {
            if (delegate != null) {
                synchronized (this) {
                    if (delegate != null) {
                        T t = delegate.get();
                        value = t;
                        delegate = null;
                        return t;
                    }
                }
            }
            return value;
        }

        @Override
        public String toString() {
            Supplier<T> delegate = this.delegate;
            return "Suppliers.memoize(" + (delegate == null ? "<supplier that returned " + value + ">" : delegate) + ")";
        }
    }
}
