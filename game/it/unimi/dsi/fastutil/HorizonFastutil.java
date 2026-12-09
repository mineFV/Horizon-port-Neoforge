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

    public static final it.unimi.dsi.fastutil.objects.Object2IntSortedMap EMPTY_OBJECT2INT = new Object2IntView(null, "Object2IntSortedMaps.emptyMap");
    public static final it.unimi.dsi.fastutil.objects.Object2LongSortedMap EMPTY_OBJECT2LONG = new Object2LongView(null, "Object2LongSortedMaps.emptyMap");

    /** A map of fastutil's made, not modelled: what it views is kept, nothing more. */
    public static final class Object2IntView extends it.unimi.dsi.fastutil.objects.AbstractObject2IntSortedMap {
        final Object viewed;
        final String what;

        public Object2IntView(Object viewed, String what) {
            this.viewed = viewed;
            this.what = what;
        }

        @Override
        public int applyAsInt(Object key) {
            throw refused(what + ".applyAsInt");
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
        public boolean containsKey(Object key) {
            throw refused(what + ".containsKey");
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
        public java.util.Comparator comparator() {
            throw refused(what + ".comparator");
        }

        // The JDK's SortedMap declares these (the model's doesn't): no @Override, for both to compile.
        public java.util.SortedMap subMap(Object from, Object to) {
            throw refused(what + ".subMap");
        }

        public java.util.SortedMap headMap(Object to) {
            throw refused(what + ".headMap");
        }

        public java.util.SortedMap tailMap(Object from) {
            throw refused(what + ".tailMap");
        }

        @Override
        public Object firstKey() {
            throw refused(what + ".firstKey");
        }

        @Override
        public Object lastKey() {
            throw refused(what + ".lastKey");
        }

        @Override
        public Object get(Object key) {
            throw refused(what + ".get");
        }
    }

    public static final class Object2LongView extends it.unimi.dsi.fastutil.objects.AbstractObject2LongSortedMap {
        final Object viewed;
        final String what;

        public Object2LongView(Object viewed, String what) {
            this.viewed = viewed;
            this.what = what;
        }

        @Override
        public long applyAsLong(Object key) {
            throw refused(what + ".applyAsLong");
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
        public boolean containsKey(Object key) {
            throw refused(what + ".containsKey");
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
        public it.unimi.dsi.fastutil.longs.LongCollection values() {
            throw refused(what + ".values");
        }

        @Override
        public java.util.Set entrySet() {
            throw refused(what + ".entrySet");
        }

        @Override
        public java.util.Comparator comparator() {
            throw refused(what + ".comparator");
        }

        // The JDK's SortedMap declares these (the model's doesn't): no @Override, for both to compile.
        public java.util.SortedMap subMap(Object from, Object to) {
            throw refused(what + ".subMap");
        }

        public java.util.SortedMap headMap(Object to) {
            throw refused(what + ".headMap");
        }

        public java.util.SortedMap tailMap(Object from) {
            throw refused(what + ".tailMap");
        }

        @Override
        public Object firstKey() {
            throw refused(what + ".firstKey");
        }

        @Override
        public Object lastKey() {
            throw refused(what + ".lastKey");
        }

        @Override
        public it.unimi.dsi.fastutil.objects.ObjectSet object2LongEntrySet() {
            throw refused(what + ".object2LongEntrySet");
        }

        @Override
        public Object get(Object key) {
            throw refused(what + ".get");
        }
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
