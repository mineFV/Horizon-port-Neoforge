package com.google.common.cache;

/** The stand-in for Guava's CacheBuilder: a cache with no limit, whose values stay until they are taken away (observed, GuavaProbe); its limits aren't modelled. */
public final class CacheBuilder<K, V> {
    private CacheBuilder() {}

    public static CacheBuilder<Object, Object> newBuilder() {
        return new CacheBuilder<>();
    }

    public <K1 extends K, V1 extends V> LoadingCache<K1, V1> build(CacheLoader<? super K1, V1> loader) {
        return new HorizonCache<>(loader);
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.google.common.cache.CacheBuilder.toString");
    }
}
