package java.util;

/**
 * Clean-room model of java.util.HashSet backed by a HashMap (or LinkedHashMap for LinkedHashSet).
 */
public class HashSet<E> extends AbstractSet<E> implements Set<E>, Cloneable, java.io.Serializable {
    static final Object MARKER = new Object();

    transient HashMap<E, Object> store;

    public HashSet() {
        store = new HashMap<>();
    }

    public HashSet(Collection<? extends E> c) {
        store = new HashMap<>(Math.max(HashMap.capacityFor(c.size()), HashMap.INITIAL_BUCKETS));
        addAll(c);
    }

    public HashSet(int initialCapacity, float loadFactor) {
        store = new HashMap<>(initialCapacity, loadFactor);
    }

    public HashSet(int initialCapacity) {
        store = new HashMap<>(initialCapacity);
    }

    HashSet(int initialCapacity, float loadFactor, boolean linked) {
        store = new LinkedHashMap<>(initialCapacity, loadFactor);
    }

    public static <T> HashSet<T> newHashSet(int numElements) {
        if (numElements < 0) {
            throw new IllegalArgumentException("Negative number of elements: ".concat(Integer.toString(numElements)));
        }
        return new HashSet<>(HashMap.capacityFor(numElements));
    }

    @Override
    public Iterator<E> iterator() {
        return store.keySet().iterator();
    }

    @Override
    public int size() {
        return store.size();
    }

    @Override
    public boolean isEmpty() {
        return store.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return store.containsKey(o);
    }

    @Override
    public boolean add(E e) {
        return store.put(e, MARKER) == null;
    }

    @Override
    public boolean remove(Object o) {
        return store.remove(o) == MARKER;
    }

    @Override
    public void clear() {
        store.clear();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object clone() {
        try {
            HashSet<E> copy = (HashSet<E>) super.clone();
            copy.store = (HashMap<E, Object>) store.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public Spliterator<E> spliterator() {
        return store.keySet().spliterator();
    }

    @Override
    public Object[] toArray() {
        return store.keySet().toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return store.keySet().toArray(a);
    }
}
