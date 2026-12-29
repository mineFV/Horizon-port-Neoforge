package com.google.common.cache;

import com.google.common.util.concurrent.ExecutionError;
import com.google.common.util.concurrent.UncheckedExecutionException;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

/**
 * Not Guava's: the cache CacheBuilder makes. The one asked for or written the longest ago goes first when there are too many (Guava counts them by the parts it is cut in, and may let one go
 * sooner); one too old isn't there any more.
 */
final class HorizonCache<K, V> implements LoadingCache<K, V> {
    /** A key told apart as an object, where that is asked. */
    private record Same(Object key) {
        @Override
        public boolean equals(Object other) {
            return other instanceof Same one && one.key == key;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(key);
        }
    }

    private static final class Kept<V> {
        final V value;
        final long written = System.nanoTime();
        long asked = written;

        Kept(V value) {
            this.value = value;
        }
    }

    private final CacheLoader<? super K, V> loader;
    private final long most, afterWrite, afterAccess;
    private final boolean identity;
    private final LinkedHashMap<Object, Kept<V>> kept = new LinkedHashMap<>(16, 0.75F, true);

    HorizonCache(CacheLoader<? super K, V> loader, long most, long afterWrite, long afterAccess, boolean identity) {
        this.loader = loader;
        this.most = most;
        this.afterWrite = afterWrite;
        this.afterAccess = afterAccess;
        this.identity = identity;
    }

    private Object by(Object key) {
        if (key == null) throw new NullPointerException();
        return identity ? new Same(key) : key;
    }

    private boolean old(Kept<V> one, long now) {
        return afterWrite >= 0 && now - one.written >= afterWrite || afterAccess >= 0 && now - one.asked >= afterAccess;
    }

    @Override
    public synchronized V getIfPresent(Object key) {
        Object by = by(key);
        Kept<V> found = kept.get(by);
        if (found == null) return null;
        long now = afterWrite < 0 && afterAccess < 0 ? 0 : System.nanoTime();
        if (now != 0 && old(found, now)) {
            kept.remove(by);
            return null;
        }
        found.asked = now;
        return found.value;
    }

    @Override
    public synchronized void put(K key, V value) {
        if (value == null) throw new NullPointerException();
        kept.put(by(key), new Kept<>(value));
        if (most < 0 || kept.size() <= most) return;
        Iterator<Object> eldest = kept.keySet().iterator();
        while (kept.size() > most && eldest.hasNext()) {
            eldest.next();
            eldest.remove();
        }
    }

    /** What the loader throws comes in another: ExecutionException, UncheckedExecutionException or ExecutionError, as it is checked, not, or an error. */
    private V made(K key, Callable<? extends V> how) throws ExecutionException {
        V value;
        try {
            value = how.call();
        } catch (RuntimeException e) {
            throw new UncheckedExecutionException(e);
        } catch (Exception e) {
            throw new ExecutionException(e);
        } catch (Error e) {
            throw new ExecutionError(e);
        }
        if (value == null) throw new CacheLoader.InvalidCacheLoadException("CacheLoader returned null for key " + key + ".");
        put(key, value);
        return value;
    }

    @Override
    public synchronized V get(K key, Callable<? extends V> how) throws ExecutionException {
        if (how == null) throw new NullPointerException();
        V value = getIfPresent(key);
        return value != null ? value : made(key, how);
    }

    @Override
    public synchronized V get(K key) throws ExecutionException {
        V value = getIfPresent(key);
        return value != null ? value : made(key, () -> loader.load(key));
    }

    @Override
    public V getUnchecked(K key) {
        try {
            return get(key);
        } catch (ExecutionException e) {
            throw new UncheckedExecutionException(e.getCause());
        }
    }

    @Override
    public synchronized void refresh(K key) {
        try {
            made(key, () -> loader.load(key));
        } catch (Exception e) {
            // Guava logs it, and keeps what there was.
            com.mojang.logging.LogUtils.getLogger().warn("Exception thrown during refresh", e);
        }
    }

    @Override
    public V apply(K key) {
        return getUnchecked(key);
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        for (Map.Entry<? extends K, ? extends V> e : m.entrySet()) put(e.getKey(), e.getValue());
    }

    @Override
    public synchronized void invalidate(Object key) {
        kept.remove(by(key));
    }

    @Override
    public synchronized void invalidateAll(Iterable<? extends Object> keys) {
        for (Object key : keys) kept.remove(by(key));
    }

    @Override
    public synchronized void invalidateAll() {
        kept.clear();
    }

    @Override
    public synchronized long size() {
        return kept.size();
    }

    @Override
    public synchronized void cleanUp() {
        long now = System.nanoTime();
        kept.values().removeIf(one -> old(one, now));
    }
}
