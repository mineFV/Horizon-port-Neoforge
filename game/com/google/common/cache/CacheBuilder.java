package com.google.common.cache;

import java.util.concurrent.TimeUnit;

/**
 * The stand-in for Guava's CacheBuilder: how many values a cache keeps at the most, and for how long (observed, GuavaProbe). What is said of the threads that share it, of how it begins and of
 * its statistics changes nothing here; one that would let its values go when no one else has them keeps them.
 */
public final class CacheBuilder<K, V> {
    private long most = -1, afterWrite = -1, afterAccess = -1;
    private boolean identity;

    private CacheBuilder() {}

    public static CacheBuilder<Object, Object> newBuilder() {
        return new CacheBuilder<>();
    }

    private static void once(boolean set, String what, long was) {
        if (set) throw new IllegalStateException(what + " was already set to " + was);
    }

    public CacheBuilder<K, V> initialCapacity(int initialCapacity) {
        if (initialCapacity < 0) throw new IllegalArgumentException();
        return this;
    }

    public CacheBuilder<K, V> concurrencyLevel(int concurrencyLevel) {
        if (concurrencyLevel <= 0) throw new IllegalArgumentException();
        return this;
    }

    public CacheBuilder<K, V> maximumSize(long maximumSize) {
        once(most != -1, "maximum size", most);
        if (maximumSize < 0) throw new IllegalArgumentException("maximum size must not be negative");
        most = maximumSize;
        return this;
    }

    public CacheBuilder<K, V> expireAfterWrite(long duration, TimeUnit unit) {
        once(afterWrite != -1, "expireAfterWrite", afterWrite);
        if (duration < 0) throw new IllegalArgumentException("duration cannot be negative: " + duration + " " + unit);
        afterWrite = unit.toNanos(duration);
        return this;
    }

    public CacheBuilder<K, V> expireAfterAccess(long duration, TimeUnit unit) {
        once(afterAccess != -1, "expireAfterAccess", afterAccess);
        if (duration < 0) throw new IllegalArgumentException("duration cannot be negative: " + duration + " " + unit);
        afterAccess = unit.toNanos(duration);
        return this;
    }

    /** Its keys are told apart as objects, not by what they say of each other. */
    public CacheBuilder<K, V> weakKeys() {
        identity = true;
        return this;
    }

    public CacheBuilder<K, V> weakValues() {
        return this;
    }

    public CacheBuilder<K, V> softValues() {
        return this;
    }

    public CacheBuilder<K, V> recordStats() {
        return this;
    }

    public <K1 extends K, V1 extends V> LoadingCache<K1, V1> build(CacheLoader<? super K1, V1> loader) {
        if (loader == null) throw new NullPointerException();
        return new HorizonCache<>(loader, most, afterWrite, afterAccess, identity);
    }

    public <K1 extends K, V1 extends V> Cache<K1, V1> build() {
        return new HorizonCache<>(null, most, afterWrite, afterAccess, identity);
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.google.common.cache.CacheBuilder.toString");
    }
}
