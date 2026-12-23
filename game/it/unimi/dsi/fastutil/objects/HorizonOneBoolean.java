package it.unimi.dsi.fastutil.objects;

/** Not fastutil's: its map of one entry by identity (Reference2BooleanMaps.singleton), which refuses every change. */
final class HorizonOneBoolean<K> extends AbstractReference2BooleanMap<K> implements java.io.Serializable, Cloneable {
    private final K key;
    private final boolean value;
    private final Reference2BooleanArrayMap<K> one;

    HorizonOneBoolean(K key, boolean value) {
        this.key = key;
        this.value = value;
        this.one = new Reference2BooleanArrayMap<>(new Object[] {key}, new boolean[] {value});
    }

    @Override
    public boolean containsKey(Object k) {
        return key == k;
    }

    @Override
    public boolean getBoolean(Object k) {
        return key == k ? value : defRetValue;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public void defaultReturnValue(boolean defRetValue) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ObjectSet<Reference2BooleanMap.Entry<K>> reference2BooleanEntrySet() {
        return ObjectSets.unmodifiable(one.reference2BooleanEntrySet());
    }

    @Override
    public ReferenceSet<K> keySet() {
        throw new UnsupportedOperationException("the keys of fastutil's map of one entry as a view aren't modelled (horizon-port-neoforge)");
    }
}
