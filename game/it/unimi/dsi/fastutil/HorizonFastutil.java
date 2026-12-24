package it.unimi.dsi.fastutil;

import it.unimi.dsi.fastutil.shorts.AbstractShort2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;

/** Not fastutil's: the views of its maps that a mod makes (fastutil's own classes for them are nested in its *Maps classes). */
public final class HorizonFastutil {
    private HorizonFastutil() {}

    /** One that one thread at a time uses (Short2ObjectMaps.synchronize). */
    public static final class Short2ObjectView<V> extends AbstractShort2ObjectMap<V> {
        private final Short2ObjectMap<V> viewed;

        public Short2ObjectView(Short2ObjectMap<V> viewed) {
            this.viewed = java.util.Objects.requireNonNull(viewed);
        }

        @Override
        public V get(short key) {
            synchronized (viewed) {
                return viewed.get(key);
            }
        }

        @Override
        public V put(short key, V value) {
            synchronized (viewed) {
                return viewed.put(key, value);
            }
        }

        @Override
        public V remove(short key) {
            synchronized (viewed) {
                return viewed.remove(key);
            }
        }

        @Override
        public boolean containsKey(short key) {
            synchronized (viewed) {
                return viewed.containsKey(key);
            }
        }

        @Override
        public void defaultReturnValue(V rv) {
            synchronized (viewed) {
                viewed.defaultReturnValue(rv);
            }
        }

        @Override
        public V defaultReturnValue() {
            synchronized (viewed) {
                return viewed.defaultReturnValue();
            }
        }

        @Override
        public int size() {
            synchronized (viewed) {
                return viewed.size();
            }
        }

        @Override
        public void clear() {
            synchronized (viewed) {
                viewed.clear();
            }
        }

        @Override
        public java.util.Set<java.util.Map.Entry<Short, V>> entrySet() {
            throw new UnsupportedOperationException("the entries of a fastutil map of shorts aren't modelled (horizon-port-neoforge)");
        }
    }
}
