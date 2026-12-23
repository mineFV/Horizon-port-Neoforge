package it.unimi.dsi.fastutil;

/**
 * Not fastutil's: the objects its refusing stand-ins hand out where a mod only makes them (an empty map, a view of
 * one): made, every question refusing (fastutil's own classes for them, nested in its *Maps classes, aren't stood in).
 */
public final class HorizonFastutil {
    private HorizonFastutil() {}

    static UnsupportedOperationException refused(String what) {
        return new UnsupportedOperationException("fastutil's " + what + " isn't modelled (horizon-port-neoforge)");
    }

    public static final class Short2ObjectView extends it.unimi.dsi.fastutil.shorts.AbstractShort2ObjectMap {
        final Object viewed;
        final String what;

        public Short2ObjectView(Object viewed, String what) {
            this.viewed = viewed;
            this.what = what;
        }

        @Override
        public Object apply(int key) {
            throw refused(what + ".apply");
        }

        @Override
        public boolean containsKey(Object key) {
            throw refused(what + ".containsKey");
        }

        @Override
        public int size() {
            throw refused(what + ".size");
        }

        @Override
        public boolean isEmpty() {
            throw refused(what + ".isEmpty");
        }

        @Override
        public boolean containsValue(Object value) {
            throw refused(what + ".containsValue");
        }

        @Override
        public void putAll(java.util.Map map) {
            throw refused(what + ".putAll");
        }

        @Override
        public java.util.Set keySet() {
            throw refused(what + ".keySet");
        }

        @Override
        public java.util.Collection values() {
            throw refused(what + ".values");
        }

        @Override
        public java.util.Set entrySet() {
            throw refused(what + ".entrySet");
        }

        @Override
        public Object get(Object key) {
            throw refused(what + ".get");
        }
    }
}
