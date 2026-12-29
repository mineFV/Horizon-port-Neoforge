package com.google.common.cache;

/** The stand-in for Guava's CacheLoader: what makes a cache's values. */
public abstract class CacheLoader<K, V> {
    protected CacheLoader() {}

    public abstract V load(K key) throws Exception;

    /** One that calls that function. */
    public static <K, V> CacheLoader<K, V> from(com.google.common.base.Function<K, V> function) {
        return new HorizonLoader<>(function::apply);
    }

    public static <V> CacheLoader<Object, V> from(com.google.common.base.Supplier<V> supplier) {
        return new HorizonLoader<>(key -> supplier.get());
    }

    /** The stand-in for CacheLoader.InvalidCacheLoadException: a loader that gave nothing. */
    public static final class InvalidCacheLoadException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        public InvalidCacheLoadException(String message) {
            super(message);
        }
    }
}
