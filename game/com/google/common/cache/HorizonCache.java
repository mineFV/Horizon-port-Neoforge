package com.google.common.cache;

import java.util.HashMap;
import java.util.Map;

/** Not Guava's: the cache CacheBuilder makes. A loader that throws, or gives nothing, isn't modelled (Guava wraps what it throws). */
final class HorizonCache<K, V> implements LoadingCache<K, V> {
    private final CacheLoader<? super K, V> loader;
    private final Map<K, V> kept = new HashMap<>();

    HorizonCache(CacheLoader<? super K, V> loader) {
        this.loader = loader;
    }

    @Override
    public synchronized V getUnchecked(K key) {
        if (key == null) throw new NullPointerException();
        V value = kept.get(key);
        if (value != null) return value;
        try {
            value = loader.load(key);
        } catch (Exception | Error e) {
            throw new UnsupportedOperationException("a cache's loader that throws isn't modelled (horizon-port-neoforge)", e);
        }
        if (value == null) throw new UnsupportedOperationException("a cache's loader that gives nothing isn't modelled (horizon-port-neoforge)");
        kept.put(key, value);
        return value;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object apply(Object key) {
        return getUnchecked((K) key);
    }

    @Override
    public synchronized void invalidateAll() {
        kept.clear();
    }

    @Override
    public synchronized long size() {
        return kept.size();
    }
}
