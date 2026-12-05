package com.google.common.collect;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Not Guava's: the one kind of ImmutableMap here, over a map in the order its entries were given. */
final class HorizonImmutableMap<K, V> extends ImmutableMap<K, V> {
    static final HorizonImmutableMap<Object, Object> EMPTY = new HorizonImmutableMap<>(new LinkedHashMap<>());

    private final Map<K, V> map;

    HorizonImmutableMap(LinkedHashMap<K, V> map) {
        this.map = map;
    }

    @Override
    public int size() {
        return map.size();
    }

    @Override
    public V get(Object key) {
        return key == null ? null : map.get(key);
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        return Collections.unmodifiableMap(map).entrySet();
    }

    @Override
    public Set<K> keySet() {
        return Collections.unmodifiableSet(map.keySet());
    }

    @Override
    public Collection<V> values() {
        return Collections.unmodifiableCollection(map.values());
    }
}
