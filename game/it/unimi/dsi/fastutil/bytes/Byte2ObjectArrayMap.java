package it.unimi.dsi.fastutil.bytes;

import it.unimi.dsi.fastutil.objects.AbstractObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectSet;

/**
 * The stand-in for fastutil's Byte2ObjectArrayMap: its keys and values in two arrays, in the order they were put, a
 * key found from the last one back; a removal moves the following ones down (observed against fastutil, `standins`).
 */
public class Byte2ObjectArrayMap<V> extends AbstractByte2ObjectMap<V> implements java.io.Serializable, Cloneable {
    private transient byte[] key;
    private transient Object[] value;
    private int size;

    public Byte2ObjectArrayMap() {
        this(0);
    }

    public Byte2ObjectArrayMap(int capacity) {
        key = new byte[capacity];
        value = new Object[capacity];
    }

    private int findKey(byte k) {
        for (int i = size; i-- != 0;) if (key[i] == k) return i;
        return -1;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V get(byte k) {
        for (int i = size; i-- != 0;) if (key[i] == k) return (V) value[i];
        return defRetValue;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public void clear() {
        for (int i = size; i-- != 0;) value[i] = null;
        size = 0;
    }

    @Override
    public boolean containsKey(byte k) {
        return findKey(k) != -1;
    }

    @Override
    public boolean containsValue(Object v) {
        for (int i = size; i-- != 0;) if (java.util.Objects.equals(value[i], v)) return true;
        return false;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V put(byte k, V v) {
        int oldKey = findKey(k);
        if (oldKey != -1) {
            V oldValue = (V) value[oldKey];
            value[oldKey] = v;
            return oldValue;
        }
        if (size == key.length) {
            byte[] newKey = new byte[size == 0 ? 2 : size * 2];
            Object[] newValue = new Object[size == 0 ? 2 : size * 2];
            for (int i = size; i-- != 0;) {
                newKey[i] = key[i];
                newValue[i] = value[i];
            }
            key = newKey;
            value = newValue;
        }
        key[size] = k;
        value[size] = v;
        size++;
        return defRetValue;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(byte k) {
        int oldPos = findKey(k);
        if (oldPos == -1) return defRetValue;
        V oldValue = (V) value[oldPos];
        int tail = size - oldPos - 1;
        System.arraycopy(key, oldPos + 1, key, oldPos, tail);
        System.arraycopy(value, oldPos + 1, value, oldPos, tail);
        size--;
        value[size] = null;
        return oldValue;
    }

    /** A copy: its own arrays, of its length. */
    @Override
    @SuppressWarnings("unchecked")
    public Byte2ObjectArrayMap<V> clone() {
        Byte2ObjectArrayMap<V> c = new Byte2ObjectArrayMap<>(0);
        c.key = key.clone();
        c.value = value.clone();
        c.size = size;
        c.defRetValue = defRetValue;
        return c;
    }

    /** Its entries in its order. */
    @Override
    public ObjectSet<Byte2ObjectMap.Entry<V>> byte2ObjectEntrySet() {
        return new EntrySet();
    }

    /** Its keys in its order. */
    @Override
    public ByteSet keySet() {
        return new KeySet();
    }

    /** Its values in its order. */
    @Override
    public it.unimi.dsi.fastutil.objects.ObjectCollection<V> values() {
        return new ValuesCollection();
    }

    private final class EntrySet extends AbstractObjectSet<Byte2ObjectMap.Entry<V>> implements Byte2ObjectMap.FastEntrySet<V> {
        @Override
        public ObjectIterator<Byte2ObjectMap.Entry<V>> iterator() {
            return new ObjectIterator<Byte2ObjectMap.Entry<V>>() {
                int next = 0;

                @Override
                public boolean hasNext() {
                    return next < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public Byte2ObjectMap.Entry<V> next() {
                    if (!hasNext()) throw new java.util.NoSuchElementException();
                    int i = next++;
                    return new AbstractByte2ObjectMap.BasicEntry<>(key[i], (V) value[i]);
                }
            };
        }

        /** An entry of a byte key and its value. */
        @Override
        public boolean contains(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            if (!(e.getKey() instanceof Byte c)) return false;
            byte k = c.byteValue();
            return Byte2ObjectArrayMap.this.containsKey(k) && java.util.Objects.equals(Byte2ObjectArrayMap.this.get(k), e.getValue());
        }

        /** The entry of that key, when it holds that value. */
        @Override
        public boolean remove(Object o) {
            if (!(o instanceof java.util.Map.Entry<?, ?> e)) return false;
            if (!(e.getKey() instanceof Byte c)) return false;
            byte k = c.byteValue();
            int oldPos = findKey(k);
            if (oldPos == -1 || !java.util.Objects.equals(value[oldPos], e.getValue())) return false;
            Byte2ObjectArrayMap.this.remove(k);
            return true;
        }

        @Override
        public ObjectIterator<Byte2ObjectMap.Entry<V>> fastIterator() {
            return iterator();
        }

        @Override
        public int size() {
            return size;
        }
    }

    private final class KeySet extends AbstractByteSet {
        @Override
        public boolean contains(byte k) {
            return findKey(k) != -1;
        }

        @Override
        public boolean remove(byte k) {
            if (findKey(k) == -1) return false;
            Byte2ObjectArrayMap.this.remove(k);
            return true;
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Byte2ObjectArrayMap.this.clear();
        }

        @Override
        public ByteIterator iterator() {
            return new ByteIterator() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                public byte nextByte() {
                    if (!hasNext()) throw new java.util.NoSuchElementException();
                    return key[pos++];
                }
            };
        }
    }

    private final class ValuesCollection extends it.unimi.dsi.fastutil.objects.AbstractObjectCollection<V> {
        @Override
        public boolean contains(Object v) {
            return containsValue(v);
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public void clear() {
            Byte2ObjectArrayMap.this.clear();
        }

        @Override
        public ObjectIterator<V> iterator() {
            return new ObjectIterator<V>() {
                int pos = 0;

                @Override
                public boolean hasNext() {
                    return pos < size;
                }

                @Override
                @SuppressWarnings("unchecked")
                public V next() {
                    if (!hasNext()) throw new java.util.NoSuchElementException();
                    return (V) value[pos++];
                }
            };
        }
    }
}
