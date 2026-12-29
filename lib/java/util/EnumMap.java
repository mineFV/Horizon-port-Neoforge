package java.util;

/**
 * Clean-room model of java.util.EnumMap backed by parallel value and presence arrays indexed by enum ordinal.
 * Iterators are weakly consistent (no ConcurrentModificationException) and yield distinct live entries.
 */
public class EnumMap<K extends Enum<K>, V> extends AbstractMap<K, V> implements java.io.Serializable, Cloneable {
    private final Class<K> enumClass;
    private final Enum<?>[] constants;
    private transient Object[] mappedValues;
    private transient boolean[] occupied;
    private transient int mappedCount;

    private transient Set<Map.Entry<K, V>> entriesView;

    public EnumMap(Class<K> keyType) {
        Enum<?>[] all = keyType.jEnumUniverse();
        if (all == null) throw new NullPointerException();
        this.enumClass = keyType;
        this.constants = all;
        this.mappedValues = new Object[all.length];
        this.occupied = new boolean[all.length];
    }

    public EnumMap(EnumMap<K, ? extends V> m) {
        this(m.enumClass);
        copyArraysFrom(m);
    }

    @SuppressWarnings("unchecked")
    public EnumMap(Map<K, ? extends V> m) {
        if (m instanceof EnumMap<?, ?> em) {
            this.enumClass = (Class<K>) em.enumClass;
            this.constants = em.constants;
            int n = constants.length;
            this.mappedValues = new Object[n];
            this.occupied = new boolean[n];
            copyArraysFrom(em);
        } else {
            if (m.isEmpty()) throw new IllegalArgumentException("Specified map is empty");
            K sample = m.keySet().iterator().next();
            Class<K> cls = sample.getDeclaringClass();
            Enum<?>[] all = cls.jEnumUniverse();
            if (all == null) throw new NullPointerException();
            this.enumClass = cls;
            this.constants = all;
            this.mappedValues = new Object[all.length];
            this.occupied = new boolean[all.length];
            putAll(m);
        }
    }

    private void copyArraysFrom(EnumMap<?, ?> src) {
        int n = constants.length;
        System.arraycopy(src.mappedValues, 0, mappedValues, 0, n);
        System.arraycopy(src.occupied, 0, occupied, 0, n);
        mappedCount = src.mappedCount;
    }

    private int ordinalOf(Object key) {
        return enumClass.isInstance(key) ? ((Enum<?>) key).ordinal() : -1;
    }

    private int requireOrdinal(K key) {
        Objects.requireNonNull(key);
        if (!enumClass.isInstance(key)) {
            throw new ClassCastException(key.getClass().toString().concat(" != ").concat(enumClass.toString()));
        }
        return key.ordinal();
    }

    @Override
    public int size() {
        return mappedCount;
    }

    @Override
    public boolean containsValue(Object value) {
        boolean[] occ = occupied;
        Object[] vals = mappedValues;
        for (int i = 0; i < occ.length; i++) {
            if (occ[i] && Objects.equals(vals[i], value)) return true;
        }
        return false;
    }

    @Override
    public boolean containsKey(Object key) {
        int ord = ordinalOf(key);
        return ord >= 0 && occupied[ord];
    }

    @Override
    @SuppressWarnings("unchecked")
    public V get(Object key) {
        int ord = ordinalOf(key);
        return (ord >= 0 && occupied[ord]) ? (V) mappedValues[ord] : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V put(K key, V value) {
        int ord = requireOrdinal(key);
        boolean[] occ = occupied;
        Object[] vals = mappedValues;
        V old = occ[ord] ? (V) vals[ord] : null;
        if (!occ[ord]) {
            occ[ord] = true;
            mappedCount++;
        }
        vals[ord] = value;
        return old;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(Object key) {
        int ord = ordinalOf(key);
        if (ord < 0) return null;
        boolean[] occ = occupied;
        if (!occ[ord]) return null;
        Object[] vals = mappedValues;
        V old = (V) vals[ord];
        occ[ord] = false;
        vals[ord] = null;
        mappedCount--;
        return old;
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> m) {
        if (m instanceof EnumMap<?, ?> em) {
            if (em.mappedCount == 0) return;
            if (em.enumClass != enumClass) {
                throw new ClassCastException(em.enumClass.toString().concat(" != ").concat(enumClass.toString()));
            }
            boolean[] occ = occupied;
            boolean[] srcOcc = em.occupied;
            Object[] vals = mappedValues;
            Object[] srcVals = em.mappedValues;
            int added = 0;
            for (int i = 0; i < occ.length; i++) {
                if (srcOcc[i]) {
                    if (!occ[i]) {
                        occ[i] = true;
                        added++;
                    }
                    vals[i] = srcVals[i];
                }
            }
            mappedCount += added;
        } else {
            super.putAll(m);
        }
    }

    @Override
    public void clear() {
        if (mappedCount == 0) return;
        Arrays.fill(mappedValues, null);
        Arrays.fill(occupied, false);
        mappedCount = 0;
    }

    @Override
    public Set<K> keySet() {
        Set<K> ks = keySet;
        if (ks == null) {
            ks = new EnumKeyView();
            keySet = ks;
        }
        return ks;
    }

    @Override
    public Collection<V> values() {
        Collection<V> vs = values;
        if (vs == null) {
            vs = new EnumValueView();
            values = vs;
        }
        return vs;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> es = entriesView;
        if (es == null) {
            es = new EnumEntryView();
            entriesView = es;
        }
        return es;
    }

    private boolean sameMappings(EnumMap<?, ?> other) {
        boolean[] myOcc = occupied;
        boolean[] theirOcc = other.occupied;
        Object[] myVals = mappedValues;
        Object[] theirVals = other.mappedValues;
        for (int i = 0; i < myOcc.length; i++) {
            boolean present = myOcc[i];
            if (present != theirOcc[i]) return false;
            if (present && !Objects.equals(myVals[i], theirVals[i])) return false;
        }
        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof EnumMap<?, ?> other)) return super.equals(o);
        int sz = mappedCount;
        if (sz != other.mappedCount) return false;
        if (sz == 0) return true;
        return enumClass == other.enumClass && sameMappings(other);
    }

    @Override
    public int hashCode() {
        boolean[] occ = occupied;
        Object[] vals = mappedValues;
        Enum<?>[] cs = constants;
        int h = 0;
        for (int i = 0; i < occ.length; i++) {
            if (occ[i]) h += cs[i].hashCode() ^ Objects.hashCode(vals[i]);
        }
        return h;
    }

    @Override
    @SuppressWarnings("unchecked")
    public EnumMap<K, V> clone() {
        EnumMap<K, V> copy;
        try {
            copy = (EnumMap<K, V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        copy.mappedValues = mappedValues.clone();
        copy.occupied = occupied.clone();
        copy.keySet = null;
        copy.values = null;
        copy.entriesView = null;
        return copy;
    }

    private abstract class OrdinalCursor<T> implements Iterator<T> {
        int scan = 0;
        int lastOrd = -1;

        @Override
        public boolean hasNext() {
            boolean[] occ = occupied;
            int len = occ.length;
            while (scan < len && !occ[scan]) scan++;
            return scan < len;
        }

        int stepOrdinal() {
            if (!hasNext()) throw new NoSuchElementException();
            lastOrd = scan++;
            return lastOrd;
        }

        @Override
        public void remove() {
            int ord = lastOrd;
            if (ord < 0) throw new IllegalStateException();
            lastOrd = -1;
            boolean[] occ = occupied;
            if (occ[ord]) {
                occ[ord] = false;
                mappedValues[ord] = null;
                mappedCount--;
            }
        }
    }

    private final class EnumEntry implements Map.Entry<K, V> {
        private final int ord;

        EnumEntry(int ord) {
            this.ord = ord;
        }

        @Override
        @SuppressWarnings("unchecked")
        public K getKey() {
            return (K) constants[ord];
        }

        @Override
        @SuppressWarnings("unchecked")
        public V getValue() {
            return occupied[ord] ? (V) mappedValues[ord] : null;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V setValue(V value) {
            V old = occupied[ord] ? (V) mappedValues[ord] : null;
            mappedValues[ord] = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return o instanceof Map.Entry<?, ?> e && Objects.equals(getKey(), e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return constants[ord].hashCode() ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return constants[ord].toString().concat("=").concat(String.valueOf(getValue()));
        }
    }

    private final class EnumKeyView extends AbstractSet<K> {
        @Override
        public int size() {
            return mappedCount;
        }

        @Override
        public boolean contains(Object o) {
            return containsKey(o);
        }

        @Override
        public boolean remove(Object o) {
            int ord = ordinalOf(o);
            if (ord < 0) return false;
            boolean[] occ = occupied;
            if (!occ[ord]) return false;
            occ[ord] = false;
            mappedValues[ord] = null;
            mappedCount--;
            return true;
        }

        @Override
        public void clear() {
            EnumMap.this.clear();
        }

        @Override
        public Iterator<K> iterator() {
            return new OrdinalCursor<K>() {
                @Override
                @SuppressWarnings("unchecked")
                public K next() {
                    return (K) constants[stepOrdinal()];
                }
            };
        }
    }

    private final class EnumValueView extends AbstractCollection<V> {
        @Override
        public int size() {
            return mappedCount;
        }

        @Override
        public boolean contains(Object o) {
            return containsValue(o);
        }

        @Override
        public boolean remove(Object o) {
            boolean[] occ = occupied;
            Object[] vals = mappedValues;
            for (int i = 0; i < occ.length; i++) {
                if (occ[i] && Objects.equals(vals[i], o)) {
                    occ[i] = false;
                    vals[i] = null;
                    mappedCount--;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void clear() {
            EnumMap.this.clear();
        }

        @Override
        public Iterator<V> iterator() {
            return new OrdinalCursor<V>() {
                @Override
                @SuppressWarnings("unchecked")
                public V next() {
                    return (V) mappedValues[stepOrdinal()];
                }
            };
        }
    }

    private final class EnumEntryView extends AbstractSet<Map.Entry<K, V>> {
        @Override
        public int size() {
            return mappedCount;
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            int ord = ordinalOf(e.getKey());
            return ord >= 0 && occupied[ord] && Objects.equals(mappedValues[ord], e.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            int ord = ordinalOf(e.getKey());
            if (ord < 0) return false;
            boolean[] occ = occupied;
            Object[] vals = mappedValues;
            if (occ[ord] && Objects.equals(vals[ord], e.getValue())) {
                occ[ord] = false;
                vals[ord] = null;
                mappedCount--;
                return true;
            }
            return false;
        }

        @Override
        public void clear() {
            EnumMap.this.clear();
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            return new OrdinalCursor<Map.Entry<K, V>>() {
                @Override
                public Map.Entry<K, V> next() {
                    return new EnumEntry(stepOrdinal());
                }
            };
        }
    }
}
