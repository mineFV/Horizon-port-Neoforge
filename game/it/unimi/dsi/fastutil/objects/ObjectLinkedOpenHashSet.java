package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;

/**
 * The stand-in for fastutil's ObjectLinkedOpenHashSet: ObjectOpenHashSet's open hash table (each element at its mixed
 * hash or the next free slot after it, null in the slot past the table; a removal shifts the following ones back; a
 * table twice as large past its load factor, half as large below a quarter of it), each slot linked to the one added
 * before and after it in a long (the previous slot in its high 32 bits, the next in its low ones, -1 for none), so that
 * it is gone through in the order its elements were added. As fastutil's code does it, read in its bytecode (fastutil is
 * Apache 2.0), and observed against fastutil (`standins`, LinkedSetProbe). Not here: its array constructors, `of`, its
 * collectors, addAndMoveToFirst and addAndMoveToLast, trim, and its spliterator (fastutil's own over its iterator).
 */
public class ObjectLinkedOpenHashSet<K> extends AbstractObjectSortedSet<K> implements java.io.Serializable, Cloneable, Hash {
    protected transient K[] key;
    protected transient int mask;
    protected transient boolean containsNull;
    protected transient int first = -1;
    protected transient int last = -1;
    protected transient long[] link;
    protected transient int n;
    protected transient int maxFill;
    protected final transient int minN;
    protected int size;
    protected final float f;

    @SuppressWarnings("unchecked")
    public ObjectLinkedOpenHashSet(int expected, float f) {
        if (f <= 0 || f >= 1) throw new IllegalArgumentException("Load factor must be greater than 0 and smaller than 1");
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
        this.f = f;
        minN = n = HashCommon.arraySize(expected, f);
        mask = n - 1;
        maxFill = HashCommon.maxFill(n, f);
        key = (K[]) new Object[n + 1];
        link = new long[n + 1];
    }

    public ObjectLinkedOpenHashSet(int expected) {
        this(expected, DEFAULT_LOAD_FACTOR);
    }

    public ObjectLinkedOpenHashSet() {
        this(DEFAULT_INITIAL_SIZE, DEFAULT_LOAD_FACTOR);
    }

    public ObjectLinkedOpenHashSet(Collection<? extends K> c, float f) {
        this(c.size(), f);
        addAll(c);
    }

    public ObjectLinkedOpenHashSet(Collection<? extends K> c) {
        this(c, DEFAULT_LOAD_FACTOR);
    }

    public ObjectLinkedOpenHashSet(ObjectCollection<? extends K> c, float f) {
        this(c.size(), f);
        addAll(c);
    }

    public ObjectLinkedOpenHashSet(ObjectCollection<? extends K> c) {
        this(c, DEFAULT_LOAD_FACTOR);
    }

    public ObjectLinkedOpenHashSet(Iterator<? extends K> i, float f) {
        this(DEFAULT_INITIAL_SIZE, f);
        while (i.hasNext()) add(i.next());
    }

    public ObjectLinkedOpenHashSet(Iterator<? extends K> i) {
        this(i, DEFAULT_LOAD_FACTOR);
    }

    /** What fastutil's clone copies (Object.clone: every field), its table and links then cloned. Not fastutil's API. */
    private ObjectLinkedOpenHashSet(ObjectLinkedOpenHashSet<K> from, boolean cloned) {
        key = from.key.clone();
        mask = from.mask;
        containsNull = from.containsNull;
        first = from.first;
        last = from.last;
        link = from.link.clone();
        n = from.n;
        maxFill = from.maxFill;
        minN = from.minN;
        size = from.size;
        f = from.f;
    }

    private int realSize() {
        return containsNull ? size - 1 : size;
    }

    public void ensureCapacity(int capacity) {
        int needed = HashCommon.arraySize(capacity, f);
        if (needed > n) rehash(needed);
    }

    private void tryCapacity(long capacity) {
        int needed = (int) Math.min(1 << 30, Math.max(2, HashCommon.nextPowerOfTwo((long) Math.ceil(capacity / f))));
        if (needed > n) rehash(needed);
    }

    @Override
    public boolean addAll(Collection<? extends K> c) {
        if (f <= .5) ensureCapacity(c.size());
        else tryCapacity(size() + c.size());
        return super.addAll(c);
    }

    /** The slot `pos` linked after the last one (the first when it is empty). */
    private void linkLast(int pos) {
        if (size == 0) {
            first = last = pos;
            link[pos] = -1L;
        } else {
            link[last] ^= (link[last] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            link[pos] = ((last & 0xFFFFFFFFL) << 32) | 0xFFFFFFFFL;
            last = pos;
        }
    }

    @Override
    public boolean add(K k) {
        int pos;
        if (k == null) {
            if (containsNull) return false;
            pos = n;
            containsNull = true;
        } else {
            K curr;
            K[] key = this.key;
            if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) != null) {
                if (curr.equals(k)) return false;
                while ((curr = key[pos = (pos + 1) & mask]) != null) if (curr.equals(k)) return false;
            }
            key[pos] = k;
        }
        linkLast(pos);
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
        return true;
    }

    /** The element equal to k already in it, else k added. */
    public K addOrGet(K k) {
        int pos;
        if (k == null) {
            if (containsNull) return key[n];
            pos = n;
            containsNull = true;
        } else {
            K curr;
            K[] key = this.key;
            if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) != null) {
                if (curr.equals(k)) return curr;
                while ((curr = key[pos = (pos + 1) & mask]) != null) if (curr.equals(k)) return curr;
            }
            key[pos] = k;
        }
        linkLast(pos);
        if (size++ >= maxFill) rehash(HashCommon.arraySize(size + 1, f));
        return k;
    }

    protected final void shiftKeys(int pos) {
        int last, slot;
        K curr;
        K[] key = this.key;
        for (;;) {
            pos = ((last = pos) + 1) & mask;
            for (;;) {
                if ((curr = key[pos]) == null) {
                    key[last] = null;
                    return;
                }
                slot = HashCommon.mix(curr.hashCode()) & mask;
                if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                pos = (pos + 1) & mask;
            }
            key[last] = curr;
            fixPointers(pos, last);
        }
    }

    private boolean removeEntry(int pos) {
        size--;
        fixPointers(pos);
        shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return true;
    }

    private boolean removeNullEntry() {
        containsNull = false;
        key[n] = null;
        size--;
        fixPointers(n);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return true;
    }

    @Override
    public boolean remove(Object k) {
        if (k == null) return containsNull && removeNullEntry();
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
        if (k.equals(curr)) return removeEntry(pos);
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
            if (k.equals(curr)) return removeEntry(pos);
        }
    }

    @Override
    public boolean contains(Object k) {
        if (k == null) return containsNull;
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return false;
        if (k.equals(curr)) return true;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return false;
            if (k.equals(curr)) return true;
        }
    }

    /** The element equal to k in it, else null. */
    public K get(Object k) {
        if (k == null) return key[n];
        K curr;
        K[] key = this.key;
        int pos;
        if ((curr = key[pos = HashCommon.mix(k.hashCode()) & mask]) == null) return null;
        if (k.equals(curr)) return curr;
        while (true) {
            if ((curr = key[pos = (pos + 1) & mask]) == null) return null;
            if (k.equals(curr)) return curr;
        }
    }

    /** Its first element, taken out. */
    @Override
    public K removeFirst() {
        if (size == 0) throw new NoSuchElementException();
        int pos = first;
        if (size == 1) first = last = -1;
        else {
            first = (int) link[pos];
            if (0 <= first) link[first] |= 0xFFFFFFFF00000000L;
        }
        K k = key[pos];
        size--;
        if (k == null) {
            containsNull = false;
            key[n] = null;
        } else shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return k;
    }

    /** Its last element, taken out. */
    @Override
    public K removeLast() {
        if (size == 0) throw new NoSuchElementException();
        int pos = last;
        if (size == 1) first = last = -1;
        else {
            last = (int) (link[pos] >>> 32);
            if (0 <= last) link[last] |= 0xFFFFFFFFL;
        }
        K k = key[pos];
        size--;
        if (k == null) {
            containsNull = false;
            key[n] = null;
        } else shiftKeys(pos);
        if (n > minN && size < maxFill / 4 && n > DEFAULT_INITIAL_SIZE) rehash(n / 2);
        return k;
    }

    /** Empty: its table cleared, its links left as they were (none is read once it is empty). */
    @Override
    public void clear() {
        if (size == 0) return;
        size = 0;
        containsNull = false;
        Arrays.fill(key, null);
        first = last = -1;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    /** The slot i taken out of the links (its neighbours linked to each other), size already lowered. */
    protected void fixPointers(int i) {
        if (size == 0) {
            first = last = -1;
            return;
        }
        if (first == i) {
            first = (int) link[i];
            if (0 <= first) link[first] |= 0xFFFFFFFF00000000L;
            return;
        }
        if (last == i) {
            last = (int) (link[i] >>> 32);
            if (0 <= last) link[last] |= 0xFFFFFFFFL;
            return;
        }
        long linki = link[i];
        int prev = (int) (linki >>> 32);
        int next = (int) linki;
        link[prev] ^= (link[prev] ^ (linki & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
        link[next] ^= (link[next] ^ (linki & 0xFFFFFFFF00000000L)) & 0xFFFFFFFF00000000L;
    }

    /** The element at slot s moved to slot d: its links follow it. */
    protected void fixPointers(int s, int d) {
        if (size == 1) {
            first = last = d;
            link[d] = -1L;
            return;
        }
        if (first == s) {
            first = d;
            link[(int) link[s]] ^= (link[(int) link[s]] ^ ((d & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
            link[d] = link[s];
            return;
        }
        if (last == s) {
            last = d;
            link[(int) (link[s] >>> 32)] ^= (link[(int) (link[s] >>> 32)] ^ (d & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            link[d] = link[s];
            return;
        }
        long links = link[s];
        int prev = (int) (links >>> 32);
        int next = (int) links;
        link[prev] ^= (link[prev] ^ (d & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
        link[next] ^= (link[next] ^ ((d & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
        link[d] = links;
    }

    @Override
    public K first() {
        if (size == 0) throw new NoSuchElementException();
        return key[first];
    }

    @Override
    public K last() {
        if (size == 0) throw new NoSuchElementException();
        return key[last];
    }

    /** fastutil's: refused, without a message. */
    @Override
    public ObjectSortedSet<K> tailSet(K from) {
        throw new UnsupportedOperationException();
    }

    /** fastutil's: refused, without a message. */
    @Override
    public ObjectSortedSet<K> headSet(K to) {
        throw new UnsupportedOperationException();
    }

    /** fastutil's: refused, without a message. */
    @Override
    public ObjectSortedSet<K> subSet(K from, K to) {
        throw new UnsupportedOperationException();
    }

    /** None: its order is the order its elements were added in. */
    @Override
    public java.util.Comparator<? super K> comparator() {
        return null;
    }

    /** Its elements in the order they were added, both ways; a removal through it shifts the table as remove does, but never shrinks it. */
    private final class SetIterator implements ObjectListIterator<K> {
        int prev = -1;
        int next = -1;
        int curr = -1;
        int index = -1;

        SetIterator() {
            next = first;
            index = 0;
        }

        /** Just after `from`, which must be there (NoSuchElementException otherwise). */
        SetIterator(K from) {
            if (from == null) {
                if (ObjectLinkedOpenHashSet.this.containsNull) {
                    next = (int) link[n];
                    prev = n;
                    return;
                }
                throw new NoSuchElementException("The key " + from + " does not belong to this set.");
            }
            if (java.util.Objects.equals(key[last], from)) {
                prev = last;
                index = size;
                return;
            }
            K[] key = ObjectLinkedOpenHashSet.this.key;
            int pos = HashCommon.mix(from.hashCode()) & mask;
            while (key[pos] != null) {
                if (key[pos].equals(from)) {
                    next = (int) link[pos];
                    prev = pos;
                    return;
                }
                pos = (pos + 1) & mask;
            }
            throw new NoSuchElementException("The key " + from + " does not belong to this set.");
        }

        @Override
        public boolean hasNext() {
            return next != -1;
        }

        @Override
        public boolean hasPrevious() {
            return prev != -1;
        }

        @Override
        public K next() {
            if (!hasNext()) throw new NoSuchElementException();
            curr = next;
            next = (int) link[curr];
            prev = curr;
            if (index >= 0) index++;
            return key[curr];
        }

        @Override
        public K previous() {
            if (!hasPrevious()) throw new NoSuchElementException();
            curr = prev;
            prev = (int) (link[curr] >>> 32);
            next = curr;
            if (index >= 0) index--;
            return key[curr];
        }

        @Override
        public void forEachRemaining(Consumer<? super K> action) {
            K[] key = ObjectLinkedOpenHashSet.this.key;
            long[] link = ObjectLinkedOpenHashSet.this.link;
            while (next != -1) {
                curr = next;
                next = (int) link[curr];
                prev = curr;
                if (index >= 0) index++;
                action.accept(key[curr]);
            }
        }

        private void ensureIndexKnown() {
            if (index >= 0) return;
            if (prev == -1) {
                index = 0;
                return;
            }
            if (next == -1) {
                index = size;
                return;
            }
            int pos = first;
            index = 1;
            while (pos != prev) {
                pos = (int) link[pos];
                index++;
            }
        }

        @Override
        public int nextIndex() {
            ensureIndexKnown();
            return index;
        }

        @Override
        public int previousIndex() {
            ensureIndexKnown();
            return index - 1;
        }

        @Override
        public void remove() {
            ensureIndexKnown();
            if (curr == -1) throw new IllegalStateException();
            if (curr == prev) {
                index--;
                prev = (int) (link[curr] >>> 32);
            } else next = (int) link[curr];
            size--;
            if (prev == -1) first = next;
            else link[prev] ^= (link[prev] ^ (next & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
            if (next == -1) last = prev;
            else link[next] ^= (link[next] ^ ((prev & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
            int pos = curr;
            curr = -1;
            if (pos == n) {
                ObjectLinkedOpenHashSet.this.containsNull = false;
                key[n] = null;
            } else {
                int last, slot;
                K c;
                K[] key = ObjectLinkedOpenHashSet.this.key;
                for (;;) {
                    pos = ((last = pos) + 1) & mask;
                    for (;;) {
                        if ((c = key[pos]) == null) {
                            key[last] = null;
                            return;
                        }
                        slot = HashCommon.mix(c.hashCode()) & mask;
                        if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) break;
                        pos = (pos + 1) & mask;
                    }
                    key[last] = c;
                    if (next == pos) next = last;
                    if (prev == pos) prev = last;
                    fixPointers(pos, last);
                }
            }
        }
    }

    @Override
    public ObjectListIterator<K> iterator(K from) {
        return new SetIterator(from);
    }

    @Override
    public ObjectListIterator<K> iterator() {
        return new SetIterator();
    }

    /** fastutil's is its own over the iterator (ObjectSpliterators.asSpliterator, sized, ordered, distinct): not modelled. */
    @Override
    public ObjectSpliterator<K> spliterator() {
        throw new UnsupportedOperationException("fastutil's spliterator of a linked hash set isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void forEach(Consumer<? super K> action) {
        for (int i = first, next; i != -1;) {
            int curr = i;
            next = (int) link[curr];
            i = next;
            action.accept(key[curr]);
        }
    }

    @SuppressWarnings("unchecked")
    protected void rehash(int newN) {
        K[] key = this.key;
        int mask = newN - 1;
        K[] newKey = (K[]) new Object[newN + 1];
        int i = first, prev = -1, newPrev = -1, t, pos;
        long[] link = this.link;
        long[] newLink = new long[newN + 1];
        first = -1;
        for (int j = size; j-- != 0;) {
            if (key[i] == null) pos = newN;
            else {
                pos = HashCommon.mix(key[i].hashCode()) & mask;
                while (newKey[pos] != null) pos = (pos + 1) & mask;
            }
            newKey[pos] = key[i];
            if (prev != -1) {
                newLink[newPrev] ^= (newLink[newPrev] ^ (pos & 0xFFFFFFFFL)) & 0xFFFFFFFFL;
                newLink[pos] ^= (newLink[pos] ^ ((newPrev & 0xFFFFFFFFL) << 32)) & 0xFFFFFFFF00000000L;
                newPrev = pos;
            } else {
                newPrev = first = pos;
                newLink[pos] = -1L;
            }
            t = i;
            i = (int) link[i];
            prev = t;
        }
        this.link = newLink;
        this.last = newPrev;
        if (newPrev != -1) newLink[newPrev] |= 0xFFFFFFFFL;
        n = newN;
        this.mask = mask;
        maxFill = HashCommon.maxFill(n, f);
        this.key = newKey;
    }

    /** As fastutil's (Object.clone, its table and links cloned); refused for a subclass, whose clone would be of its own class. */
    @Override
    public ObjectLinkedOpenHashSet<K> clone() {
        if (getClass() != ObjectLinkedOpenHashSet.class) throw new UnsupportedOperationException("cloning a subclass of fastutil's ObjectLinkedOpenHashSet isn't modelled (horizon-port-neoforge)");
        return new ObjectLinkedOpenHashSet<>(this, true);
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int j = realSize(), i = 0; j-- != 0;) {
            while (key[i] == null) i++;
            if (this != key[i]) h += key[i].hashCode();
            i++;
        }
        return h;
    }
}
