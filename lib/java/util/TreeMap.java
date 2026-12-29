package java.util;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Clean-room model of java.util.TreeMap backed by an index-addressed AVL tree.
 * All links are integer slot indices so there are no reference cycles between nodes; deleting a node with two
 * children swaps slot links with its in-order successor so surviving slot indices remain bound to their keys.
 * Every view (subMap, headMap, tailMap, descendingMap, reversed) is one class defined by optional bounds and direction.
 */
public class TreeMap<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V>, Cloneable, java.io.Serializable {
    static final int NIL = -1;
    private static final int INITIAL_SLOTS = 16;

    final Comparator<? super K> order;

    transient Object[] nodeKeys;
    transient Object[] nodeValues;
    transient int[] left;
    transient int[] right;
    transient int[] up;
    transient int[] height;
    transient int[] nodeGen;
    transient boolean[] nodeAlive;

    transient int root = NIL;
    transient int used;
    transient int freeHead = NIL;
    transient int count;
    transient int version;

    private transient NavigableSet<K> navKeys;
    private transient Set<Map.Entry<K, V>> entriesView;
    private transient NavigableMap<K, V> descendingView;

    public TreeMap() {
        this.order = null;
    }

    public TreeMap(Comparator<? super K> comparator) {
        this.order = comparator;
    }

    public TreeMap(Map<? extends K, ? extends V> m) {
        this.order = null;
        putAll(m);
    }

    public TreeMap(SortedMap<K, ? extends V> m) {
        this.order = m.comparator();
        for (Map.Entry<K, ? extends V> e : m.entrySet()) {
            put(e.getKey(), e.getValue());
        }
    }

    @SuppressWarnings("unchecked")
    int cmp(Object a, Object b) {
        if (order != null) return order.compare((K) a, (K) b);
        return ((Comparable<? super K>) a).compareTo((K) b);
    }

    private void ensurePool(int minCap) {
        int oldCap = nodeKeys == null ? 0 : nodeKeys.length;
        if (oldCap >= minCap) return;
        int newCap = oldCap == 0 ? INITIAL_SLOTS : oldCap << 1;
        while (newCap < minCap) newCap <<= 1;
        Object[] nk = new Object[newCap];
        Object[] nv = new Object[newCap];
        int[] nl = new int[newCap];
        int[] nr = new int[newCap];
        int[] nu = new int[newCap];
        int[] nh = new int[newCap];
        int[] ng = new int[newCap];
        boolean[] na = new boolean[newCap];
        if (oldCap > 0) {
            System.arraycopy(nodeKeys, 0, nk, 0, oldCap);
            System.arraycopy(nodeValues, 0, nv, 0, oldCap);
            System.arraycopy(left, 0, nl, 0, oldCap);
            System.arraycopy(right, 0, nr, 0, oldCap);
            System.arraycopy(up, 0, nu, 0, oldCap);
            System.arraycopy(height, 0, nh, 0, oldCap);
            System.arraycopy(nodeGen, 0, ng, 0, oldCap);
            System.arraycopy(nodeAlive, 0, na, 0, oldCap);
        }
        nodeKeys = nk;
        nodeValues = nv;
        left = nl;
        right = nr;
        up = nu;
        height = nh;
        nodeGen = ng;
        nodeAlive = na;
    }

    private int allocNode(K key, V value, int parent) {
        int n;
        if (freeHead != NIL) {
            n = freeHead;
            freeHead = right[n];
        } else {
            ensurePool(used + 1);
            n = used++;
        }
        nodeKeys[n] = key;
        nodeValues[n] = value;
        left[n] = NIL;
        right[n] = NIL;
        up[n] = parent;
        height[n] = 1;
        nodeGen[n]++;
        nodeAlive[n] = true;
        return n;
    }

    private void releaseNode(int n) {
        nodeAlive[n] = false;
        nodeGen[n]++;
        nodeKeys[n] = null;
        nodeValues[n] = null;
        left[n] = NIL;
        up[n] = NIL;
        height[n] = 0;
        right[n] = freeHead;
        freeHead = n;
    }

    private int nodeHeight(int n) {
        return n == NIL ? 0 : height[n];
    }

    private void refreshHeight(int n) {
        int hl = nodeHeight(left[n]);
        int hr = nodeHeight(right[n]);
        height[n] = (hl > hr ? hl : hr) + 1;
    }

    private int skew(int n) {
        return nodeHeight(left[n]) - nodeHeight(right[n]);
    }

    private int turnLeft(int x) {
        int y = right[x];
        int mid = left[y];
        right[x] = mid;
        if (mid != NIL) up[mid] = x;
        int p = up[x];
        up[y] = p;
        if (p == NIL) root = y;
        else if (left[p] == x) left[p] = y;
        else right[p] = y;
        left[y] = x;
        up[x] = y;
        refreshHeight(x);
        refreshHeight(y);
        return y;
    }

    private int turnRight(int x) {
        int y = left[x];
        int mid = right[y];
        left[x] = mid;
        if (mid != NIL) up[mid] = x;
        int p = up[x];
        up[y] = p;
        if (p == NIL) root = y;
        else if (left[p] == x) left[p] = y;
        else right[p] = y;
        right[y] = x;
        up[x] = y;
        refreshHeight(x);
        refreshHeight(y);
        return y;
    }

    private void rebalanceUp(int start) {
        int[] l = left;
        int[] r = right;
        int[] p = up;
        int[] h = height;
        int cur = start;
        while (cur != NIL) {
            int ln = l[cur];
            int rn = r[cur];
            int hl = ln == NIL ? 0 : h[ln];
            int hr = rn == NIL ? 0 : h[rn];
            int diff = hl - hr;
            if (diff > 1) {
                if (skew(ln) < 0) turnLeft(ln);
                cur = turnRight(cur);
            } else if (diff < -1) {
                if (skew(rn) > 0) turnRight(rn);
                cur = turnLeft(cur);
            } else {
                h[cur] = (hl > hr ? hl : hr) + 1;
            }
            cur = p[cur];
        }
    }

    int leftmost(int n) {
        if (n == NIL) return NIL;
        int[] l = left;
        int next;
        while ((next = l[n]) != NIL) n = next;
        return n;
    }

    int rightmost(int n) {
        if (n == NIL) return NIL;
        int[] r = right;
        int next;
        while ((next = r[n]) != NIL) n = next;
        return n;
    }

    int firstNode() {
        return leftmost(root);
    }

    int lastNode() {
        return rightmost(root);
    }

    int nextNode(int n) {
        if (n == NIL) return NIL;
        int rn = right[n];
        if (rn != NIL) return leftmost(rn);
        int[] p = up;
        int[] r = right;
        int parent = p[n];
        while (parent != NIL && n == r[parent]) {
            n = parent;
            parent = p[parent];
        }
        return parent;
    }

    int prevNode(int n) {
        if (n == NIL) return NIL;
        int ln = left[n];
        if (ln != NIL) return rightmost(ln);
        int[] p = up;
        int[] l = left;
        int parent = p[n];
        while (parent != NIL && n == l[parent]) {
            n = parent;
            parent = p[parent];
        }
        return parent;
    }

    int findExact(Object key) {
        if (order == null && key == null) throw new NullPointerException();
        int cur = root;
        if (cur == NIL) return NIL;
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        while (cur != NIL) {
            int c = cmp(key, ks[cur]);
            if (c < 0) cur = l[cur];
            else if (c > 0) cur = r[cur];
            else return cur;
        }
        return NIL;
    }

    int findCeiling(K key) {
        int cur = root;
        if (cur == NIL) return NIL;
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        int best = NIL;
        while (cur != NIL) {
            int c = cmp(key, ks[cur]);
            if (c < 0) {
                best = cur;
                cur = l[cur];
            } else if (c > 0) {
                cur = r[cur];
            } else {
                return cur;
            }
        }
        return best;
    }

    int findHigher(K key) {
        int cur = root;
        if (cur == NIL) return NIL;
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        int best = NIL;
        while (cur != NIL) {
            int c = cmp(key, ks[cur]);
            if (c < 0) {
                best = cur;
                cur = l[cur];
            } else {
                cur = r[cur];
            }
        }
        return best;
    }

    int findFloor(K key) {
        int cur = root;
        if (cur == NIL) return NIL;
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        int best = NIL;
        while (cur != NIL) {
            int c = cmp(key, ks[cur]);
            if (c > 0) {
                best = cur;
                cur = r[cur];
            } else if (c < 0) {
                cur = l[cur];
            } else {
                return cur;
            }
        }
        return best;
    }

    int findLower(K key) {
        int cur = root;
        if (cur == NIL) return NIL;
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        int best = NIL;
        while (cur != NIL) {
            int c = cmp(key, ks[cur]);
            if (c > 0) {
                best = cur;
                cur = r[cur];
            } else {
                cur = l[cur];
            }
        }
        return best;
    }

    @SuppressWarnings("unchecked")
    V insert(K key, V value, boolean replaceExisting) {
        int cur = root;
        if (cur == NIL) {
            // Check key validity even for the first mapping, matching the JDK.
            cmp(key, key);
            root = allocNode(key, value, NIL);
            count = 1;
            version++;
            return null;
        }
        Object[] ks = nodeKeys;
        int[] l = left;
        int[] r = right;
        int parent = NIL;
        int dir = 0;
        while (cur != NIL) {
            parent = cur;
            dir = cmp(key, ks[cur]);
            if (dir < 0) cur = l[cur];
            else if (dir > 0) cur = r[cur];
            else {
                V old = (V) nodeValues[cur];
                if (replaceExisting) nodeValues[cur] = value;
                return old;
            }
        }
        int created = allocNode(key, value, parent);
        if (dir < 0) left[parent] = created;
        else right[parent] = created;
        count++;
        version++;
        rebalanceUp(parent);
        return null;
    }

    void detachNode(int target) {
        if (left[target] != NIL && right[target] != NIL) {
            // Swap tree links with the in-order successor so no surviving entry changes slot index.
            int succ = leftmost(right[target]);
            int tp = up[target], tl = left[target], tr = right[target];
            int sp = up[succ], sr = right[succ];
            int th = height[target];
            height[target] = height[succ];
            height[succ] = th;

            up[succ] = tp;
            if (tp == NIL) root = succ;
            else if (left[tp] == target) left[tp] = succ;
            else right[tp] = succ;

            left[succ] = tl;
            up[tl] = succ;

            if (tr == succ) {
                right[succ] = target;
                up[target] = succ;
            } else {
                right[succ] = tr;
                up[tr] = succ;
                up[target] = sp;
                left[sp] = target;
            }
            left[target] = NIL;
            right[target] = sr;
            if (sr != NIL) up[sr] = target;
        }
        int child = left[target] != NIL ? left[target] : right[target];
        int p = up[target];
        if (child != NIL) up[child] = p;
        if (p == NIL) root = child;
        else if (left[p] == target) left[p] = child;
        else right[p] = child;
        releaseNode(target);
        count--;
        version++;
        rebalanceUp(p);
    }

    boolean removeKeyIfPresent(Object key) {
        int n = findExact(key);
        if (n == NIL) return false;
        detachNode(n);
        return true;
    }

    @SuppressWarnings("unchecked")
    Map.Entry<K, V> snapshot(int n) {
        return n == NIL ? null : new AbstractMap.SimpleImmutableEntry<>((K) nodeKeys[n], (V) nodeValues[n]);
    }

    @SuppressWarnings("unchecked")
    K keyAt(int n) {
        return n == NIL ? null : (K) nodeKeys[n];
    }

    @SuppressWarnings("unchecked")
    K requireKeyAt(int n) {
        if (n == NIL) throw new NoSuchElementException();
        return (K) nodeKeys[n];
    }

    @Override
    public int size() {
        return count;
    }

    @Override
    public boolean containsKey(Object key) {
        return findExact(key) != NIL;
    }

    @Override
    public boolean containsValue(Object value) {
        for (int n = firstNode(); n != NIL; n = nextNode(n)) {
            if (Objects.equals(nodeValues[n], value)) return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V get(Object key) {
        int n = findExact(key);
        return n == NIL ? null : (V) nodeValues[n];
    }

    @Override
    public Comparator<? super K> comparator() {
        return order;
    }

    @Override
    public K firstKey() {
        return requireKeyAt(firstNode());
    }

    @Override
    public K lastKey() {
        return requireKeyAt(lastNode());
    }

    @Override
    public V putFirst(K k, V v) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V putLast(K k, V v) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void putAll(Map<? extends K, ? extends V> map) {
        super.putAll(map);
    }

    @Override
    public V put(K key, V value) {
        return insert(key, value, true);
    }

    @Override
    @SuppressWarnings("unchecked")
    public V putIfAbsent(K key, V value) {
        if (root == NIL) {
            cmp(key, key);
            root = allocNode(key, value, NIL);
            count = 1;
            version++;
            return null;
        }
        int cur = root;
        int parent = NIL;
        int dir = 0;
        while (cur != NIL) {
            parent = cur;
            dir = cmp(key, nodeKeys[cur]);
            if (dir < 0) cur = left[cur];
            else if (dir > 0) cur = right[cur];
            else {
                V old = (V) nodeValues[cur];
                if (old == null) nodeValues[cur] = value;
                return old;
            }
        }
        int created = allocNode(key, value, parent);
        if (dir < 0) left[parent] = created;
        else right[parent] = created;
        count++;
        version++;
        rebalanceUp(parent);
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V computeIfAbsent(K key, Function<? super K, ? extends V> mappingFunction) {
        Objects.requireNonNull(mappingFunction);
        if (root == NIL) {
            cmp(key, key);
            int before = version;
            V nv = mappingFunction.apply(key);
            if (before != version) throw new ConcurrentModificationException();
            if (nv != null) {
                root = allocNode(key, nv, NIL);
                count = 1;
                version++;
            }
            return nv;
        }
        int cur = root;
        int parent = NIL;
        int dir = 0;
        while (cur != NIL) {
            parent = cur;
            dir = cmp(key, nodeKeys[cur]);
            if (dir < 0) cur = left[cur];
            else if (dir > 0) cur = right[cur];
            else {
                V existing = (V) nodeValues[cur];
                if (existing != null) return existing;
                int before = version;
                V nv = mappingFunction.apply(key);
                if (before != version) throw new ConcurrentModificationException();
                if (nv != null) nodeValues[cur] = nv;
                return nv;
            }
        }
        int before = version;
        V nv = mappingFunction.apply(key);
        if (before != version) throw new ConcurrentModificationException();
        if (nv != null) {
            int created = allocNode(key, nv, parent);
            if (dir < 0) left[parent] = created;
            else right[parent] = created;
            count++;
            version++;
            rebalanceUp(parent);
        }
        return nv;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V computeIfPresent(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        int n = findExact(key);
        if (n != NIL && nodeValues[n] != null) {
            int before = version;
            V nv = remappingFunction.apply(key, (V) nodeValues[n]);
            if (before != version) throw new ConcurrentModificationException();
            if (nv != null) {
                nodeValues[n] = nv;
                return nv;
            }
            detachNode(n);
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V compute(K key, BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(remappingFunction);
        if (root == NIL) {
            cmp(key, key);
            int before = version;
            V nv = remappingFunction.apply(key, null);
            if (before != version) throw new ConcurrentModificationException();
            if (nv != null) {
                root = allocNode(key, nv, NIL);
                count = 1;
                version++;
            }
            return nv;
        }
        int cur = root;
        int parent = NIL;
        int dir = 0;
        while (cur != NIL) {
            parent = cur;
            dir = cmp(key, nodeKeys[cur]);
            if (dir < 0) cur = left[cur];
            else if (dir > 0) cur = right[cur];
            else {
                int before = version;
                V nv = remappingFunction.apply(key, (V) nodeValues[cur]);
                if (before != version) throw new ConcurrentModificationException();
                if (nv != null) nodeValues[cur] = nv;
                else detachNode(cur);
                return nv;
            }
        }
        int before = version;
        V nv = remappingFunction.apply(key, null);
        if (before != version) throw new ConcurrentModificationException();
        if (nv != null) {
            int created = allocNode(key, nv, parent);
            if (dir < 0) left[parent] = created;
            else right[parent] = created;
            count++;
            version++;
            rebalanceUp(parent);
        }
        return nv;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V merge(K key, V value, BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
        Objects.requireNonNull(value);
        Objects.requireNonNull(remappingFunction);
        if (root == NIL) {
            cmp(key, key);
            root = allocNode(key, value, NIL);
            count = 1;
            version++;
            return value;
        }
        int cur = root;
        int parent = NIL;
        int dir = 0;
        while (cur != NIL) {
            parent = cur;
            dir = cmp(key, nodeKeys[cur]);
            if (dir < 0) cur = left[cur];
            else if (dir > 0) cur = right[cur];
            else {
                V old = (V) nodeValues[cur];
                V nv;
                if (old == null) {
                    nv = value;
                } else {
                    int before = version;
                    nv = remappingFunction.apply(old, value);
                    if (before != version) throw new ConcurrentModificationException();
                }
                if (nv != null) nodeValues[cur] = nv;
                else detachNode(cur);
                return nv;
            }
        }
        int created = allocNode(key, value, parent);
        if (dir < 0) left[parent] = created;
        else right[parent] = created;
        count++;
        version++;
        rebalanceUp(parent);
        return value;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V remove(Object key) {
        int n = findExact(key);
        if (n == NIL) return null;
        V old = (V) nodeValues[n];
        detachNode(n);
        return old;
    }

    @Override
    public void clear() {
        version++;
        if (count > 0) {
            for (int i = 0; i < used; i++) {
                if (nodeAlive[i]) {
                    nodeAlive[i] = false;
                    nodeGen[i]++;
                    nodeKeys[i] = null;
                    nodeValues[i] = null;
                }
            }
            root = NIL;
            used = 0;
            freeHead = NIL;
            count = 0;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object clone() {
        TreeMap<K, V> copy;
        try {
            copy = (TreeMap<K, V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
        copy.nodeKeys = null;
        copy.nodeValues = null;
        copy.left = null;
        copy.right = null;
        copy.up = null;
        copy.height = null;
        copy.nodeGen = null;
        copy.nodeAlive = null;
        copy.root = NIL;
        copy.used = 0;
        copy.freeHead = NIL;
        copy.count = 0;
        copy.version = 0;
        copy.keySet = null;
        copy.values = null;
        copy.navKeys = null;
        copy.entriesView = null;
        copy.descendingView = null;
        for (int n = firstNode(); n != NIL; n = nextNode(n)) {
            copy.insert((K) nodeKeys[n], (V) nodeValues[n], true);
        }
        return copy;
    }

    @Override
    public Map.Entry<K, V> firstEntry() {
        return snapshot(firstNode());
    }

    @Override
    public Map.Entry<K, V> lastEntry() {
        return snapshot(lastNode());
    }

    @Override
    public Map.Entry<K, V> pollFirstEntry() {
        int n = firstNode();
        if (n == NIL) return null;
        Map.Entry<K, V> copy = snapshot(n);
        detachNode(n);
        return copy;
    }

    @Override
    public Map.Entry<K, V> pollLastEntry() {
        int n = lastNode();
        if (n == NIL) return null;
        Map.Entry<K, V> copy = snapshot(n);
        detachNode(n);
        return copy;
    }

    @Override
    public Map.Entry<K, V> lowerEntry(K key) {
        return snapshot(findLower(key));
    }

    @Override
    public K lowerKey(K key) {
        return keyAt(findLower(key));
    }

    @Override
    public Map.Entry<K, V> floorEntry(K key) {
        return snapshot(findFloor(key));
    }

    @Override
    public K floorKey(K key) {
        return keyAt(findFloor(key));
    }

    @Override
    public Map.Entry<K, V> ceilingEntry(K key) {
        return snapshot(findCeiling(key));
    }

    @Override
    public K ceilingKey(K key) {
        return keyAt(findCeiling(key));
    }

    @Override
    public Map.Entry<K, V> higherEntry(K key) {
        return snapshot(findHigher(key));
    }

    @Override
    public K higherKey(K key) {
        return keyAt(findHigher(key));
    }

    @Override
    public boolean replace(K key, V oldValue, V newValue) {
        int n = findExact(key);
        if (n != NIL && Objects.equals(nodeValues[n], oldValue)) {
            nodeValues[n] = newValue;
            return true;
        }
        return false;
    }

    @Override
    @SuppressWarnings("unchecked")
    public V replace(K key, V value) {
        int n = findExact(key);
        if (n != NIL) {
            V old = (V) nodeValues[n];
            nodeValues[n] = value;
            return old;
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void forEach(BiConsumer<? super K, ? super V> action) {
        Objects.requireNonNull(action);
        int before = version;
        for (int n = firstNode(); n != NIL; n = nextNode(n)) {
            action.accept((K) nodeKeys[n], (V) nodeValues[n]);
            if (before != version) throw new ConcurrentModificationException();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
        Objects.requireNonNull(function);
        int before = version;
        for (int n = firstNode(); n != NIL; n = nextNode(n)) {
            nodeValues[n] = function.apply((K) nodeKeys[n], (V) nodeValues[n]);
            if (before != version) throw new ConcurrentModificationException();
        }
    }

    @Override
    public Set<K> keySet() {
        return navigableKeySet();
    }

    @Override
    public NavigableSet<K> navigableKeySet() {
        NavigableSet<K> ks = navKeys;
        if (ks == null) {
            ks = new KeyView<>(this, this, false, false);
            navKeys = ks;
        }
        return ks;
    }

    @Override
    public NavigableSet<K> descendingKeySet() {
        return descendingMap().navigableKeySet();
    }

    @Override
    public Collection<V> values() {
        Collection<V> vs = values;
        if (vs == null) {
            vs = new TreeValueView();
            values = vs;
        }
        return vs;
    }

    @Override
    public Set<Map.Entry<K, V>> entrySet() {
        Set<Map.Entry<K, V>> es = entriesView;
        if (es == null) {
            es = new TreeEntryView();
            entriesView = es;
        }
        return es;
    }

    @Override
    public NavigableMap<K, V> descendingMap() {
        NavigableMap<K, V> d = descendingView;
        if (d == null) {
            d = new RangeMap<>(this, true, false, null, false, false, null, false);
            descendingView = d;
        }
        return d;
    }

    @Override
    public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
        if (cmp(fromKey, toKey) > 0) throw new IllegalArgumentException("fromKey > toKey");
        return new RangeMap<>(this, false, true, fromKey, fromInclusive, true, toKey, toInclusive);
    }

    @Override
    public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
        cmp(toKey, toKey);
        return new RangeMap<>(this, false, false, null, false, true, toKey, inclusive);
    }

    @Override
    public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
        cmp(fromKey, fromKey);
        return new RangeMap<>(this, false, true, fromKey, inclusive, false, null, false);
    }

    @Override
    public SortedMap<K, V> subMap(K fromKey, K toKey) {
        return subMap(fromKey, true, toKey, false);
    }

    @Override
    public SortedMap<K, V> headMap(K toKey) {
        return headMap(toKey, false);
    }

    @Override
    public SortedMap<K, V> tailMap(K fromKey) {
        return tailMap(fromKey, true);
    }

    /** Live handle to a tree slot: writes through while the slot still holds the same entry. */
    final class TreeEntry implements Map.Entry<K, V> {
        private final int slot;
        private final int gen;
        private final K key;
        private V fallback;

        @SuppressWarnings("unchecked")
        TreeEntry(int slot) {
            this.slot = slot;
            this.gen = nodeGen[slot];
            this.key = (K) nodeKeys[slot];
            this.fallback = (V) nodeValues[slot];
        }

        private boolean attached() {
            return nodeAlive != null && slot < nodeAlive.length && nodeAlive[slot] && nodeGen[slot] == gen;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V getValue() {
            return attached() ? (V) nodeValues[slot] : fallback;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V setValue(V value) {
            if (attached()) {
                V old = (V) nodeValues[slot];
                nodeValues[slot] = value;
                fallback = value;
                return old;
            }
            V old = fallback;
            fallback = value;
            return old;
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return o instanceof Map.Entry<?, ?> e && Objects.equals(key, e.getKey()) && Objects.equals(getValue(), e.getValue());
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(key) ^ Objects.hashCode(getValue());
        }

        @Override
        public String toString() {
            return String.valueOf(key).concat("=").concat(String.valueOf(getValue()));
        }
    }

    /** Walks a contiguous range of nodes (ascending or descending) with fail-fast version checks. */
    abstract class TreeCursor<T> implements Iterator<T> {
        final boolean reverse;
        final int stopSlot;
        int upcoming;
        int lastSlot = NIL;
        int expectedVer = version;

        TreeCursor(int startSlot, int stopSlot, boolean reverse) {
            this.reverse = reverse;
            this.stopSlot = stopSlot;
            this.upcoming = startSlot;
        }

        @Override
        public final boolean hasNext() {
            return upcoming != NIL && upcoming != stopSlot;
        }

        final int stepNode() {
            if (version != expectedVer) throw new ConcurrentModificationException();
            int n = upcoming;
            if (n == NIL || n == stopSlot) throw new NoSuchElementException();
            lastSlot = n;
            upcoming = reverse ? prevNode(n) : nextNode(n);
            return n;
        }

        @Override
        public final void remove() {
            int n = lastSlot;
            if (n == NIL) throw new IllegalStateException();
            if (version != expectedVer) throw new ConcurrentModificationException();
            lastSlot = NIL;
            detachNode(n);
            expectedVer = version;
        }
    }

    private final class TreeValueView extends AbstractCollection<V> {
        @Override
        public int size() {
            return count;
        }

        @Override
        public void clear() {
            TreeMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            return containsValue(o);
        }

        @Override
        public Iterator<V> iterator() {
            return new TreeCursor<V>(firstNode(), NIL, false) {
                @Override
                @SuppressWarnings("unchecked")
                public V next() {
                    return (V) nodeValues[stepNode()];
                }
            };
        }

        @Override
        public Spliterator<V> spliterator() {
            return new TreeSpliterator<>(TreeMap.this, firstNode(), NIL, false, false, Spliterator.SIZED | Spliterator.ORDERED, false) {
                @Override
                @SuppressWarnings("unchecked")
                V extract(int slot) {
                    return (V) nodeValues[slot];
                }
            };
        }
    }

    private final class TreeEntryView extends AbstractSet<Map.Entry<K, V>> {
        @Override
        public int size() {
            return count;
        }

        @Override
        public void clear() {
            TreeMap.this.clear();
        }

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            int n = findExact(e.getKey());
            return n != NIL && Objects.equals(nodeValues[n], e.getValue());
        }

        @Override
        public boolean remove(Object o) {
            if (!(o instanceof Map.Entry<?, ?> e)) return false;
            int n = findExact(e.getKey());
            if (n != NIL && Objects.equals(nodeValues[n], e.getValue())) {
                detachNode(n);
                return true;
            }
            return false;
        }

        @Override
        public Iterator<Map.Entry<K, V>> iterator() {
            return new TreeCursor<Map.Entry<K, V>>(firstNode(), NIL, false) {
                @Override
                public Map.Entry<K, V> next() {
                    return new TreeEntry(stepNode());
                }
            };
        }

        @Override
        public Spliterator<Map.Entry<K, V>> spliterator() {
            return new TreeSpliterator<>(TreeMap.this, firstNode(), NIL, false, false, Spliterator.SIZED | Spliterator.ORDERED | Spliterator.SORTED | Spliterator.DISTINCT, true) {
                @Override
                Map.Entry<K, V> extract(int slot) {
                    return new TreeEntry(slot);
                }

                @Override
                public Comparator<? super Map.Entry<K, V>> getComparator() {
                    if (order != null) return Map.Entry.comparingByKey(order);
                    return (a, b) -> cmp(a.getKey(), b.getKey());
                }
            };
        }
    }

    /** Non-splitting spliterator over a tree or range view. */
    static abstract class TreeSpliterator<K, V, T> implements Spliterator<T> {
        final TreeMap<K, V> owner;
        final boolean reverse;
        final boolean bounded;
        final int chars;
        final boolean entrySorted;
        int current;
        int stopSlot;
        /** How many there were as the walk was made, which the JDK's says to its end (observed); the most there can be for a part of the map. */
        final long est;
        int expectedVer;
        boolean started;

        TreeSpliterator(TreeMap<K, V> owner, int start, int stop, boolean reverse, boolean bounded, int chars, boolean entrySorted) {
            this.owner = owner;
            this.current = start;
            this.stopSlot = stop;
            this.reverse = reverse;
            this.bounded = bounded;
            this.chars = chars;
            this.entrySorted = entrySorted;
            this.est = bounded ? Long.MAX_VALUE : owner.count;
            this.expectedVer = owner.version;
        }

        abstract T extract(int slot);

        @Override
        public boolean tryAdvance(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (!started) {
                started = true;
                expectedVer = owner.version;
            }
            if (current == NIL || current == stopSlot) return false;
            int n = current;
            current = reverse ? owner.prevNode(n) : owner.nextNode(n);
            action.accept(extract(n));
            if (owner.version != expectedVer) throw new ConcurrentModificationException();
            return true;
        }

        @Override
        public void forEachRemaining(Consumer<? super T> action) {
            Objects.requireNonNull(action);
            if (!started) {
                started = true;
                expectedVer = owner.version;
            }
            while (current != NIL && current != stopSlot) {
                int n = current;
                current = reverse ? owner.prevNode(n) : owner.nextNode(n);
                action.accept(extract(n));
            }
            if (owner.version != expectedVer) throw new ConcurrentModificationException();
        }

        @Override
        public Spliterator<T> trySplit() {
            return null;
        }

        @Override
        public long estimateSize() {
            return est;
        }

        @Override
        public int characteristics() {
            return chars;
        }
    }

    /**
     * Single view class covering subMap, headMap, tailMap, descendingMap, and reversed.
     * Bounds (hasMin/minKey/minInc and hasMax/maxKey/maxInc) are always stored in owner's ascending order;
     * descending flips the view's direction and comparator.
     */
    static final class RangeMap<K, V> extends AbstractMap<K, V> implements NavigableMap<K, V> {
        final TreeMap<K, V> owner;
        final boolean descending;
        final boolean hasMin;
        final K minKey;
        final boolean minInc;
        final boolean hasMax;
        final K maxKey;
        final boolean maxInc;

        private transient Comparator<? super K> reversedOrder;
        private transient NavigableSet<K> navKeys;
        private transient Set<Map.Entry<K, V>> entriesView;
        private transient Collection<V> valuesView;
        private transient int cachedSize = -1;
        private transient int cachedVer = -1;

        RangeMap(TreeMap<K, V> owner, boolean descending, boolean hasMin, K minKey, boolean minInc, boolean hasMax, K maxKey, boolean maxInc) {
            this.owner = owner;
            this.descending = descending;
            this.hasMin = hasMin;
            this.minKey = minKey;
            this.minInc = minInc;
            this.hasMax = hasMax;
            this.maxKey = maxKey;
            this.maxInc = maxInc;
        }

        boolean belowMin(Object k) {
            if (!hasMin) return false;
            int c = owner.cmp(k, minKey);
            return c < 0 || (c == 0 && !minInc);
        }

        boolean aboveMax(Object k) {
            if (!hasMax) return false;
            int c = owner.cmp(k, maxKey);
            return c > 0 || (c == 0 && !maxInc);
        }

        boolean inRange(Object k) {
            return !belowMin(k) && !aboveMax(k);
        }

        boolean inClosedRange(Object k) {
            return (!hasMin || owner.cmp(k, minKey) >= 0) && (!hasMax || owner.cmp(k, maxKey) <= 0);
        }

        boolean inBound(Object k, boolean inclusive) {
            return inclusive ? inRange(k) : inClosedRange(k);
        }

        int firstAsc() {
            int n = !hasMin ? owner.firstNode() : (minInc ? owner.findCeiling(minKey) : owner.findHigher(minKey));
            return (n == NIL || aboveMax(owner.nodeKeys[n])) ? NIL : n;
        }

        int lastAsc() {
            int n = !hasMax ? owner.lastNode() : (maxInc ? owner.findFloor(maxKey) : owner.findLower(maxKey));
            return (n == NIL || belowMin(owner.nodeKeys[n])) ? NIL : n;
        }

        int firstNode() {
            return descending ? lastAsc() : firstAsc();
        }

        int lastNode() {
            return descending ? firstAsc() : lastAsc();
        }

        int stopNode() {
            int end = lastNode();
            if (end == NIL) return NIL;
            return descending ? owner.prevNode(end) : owner.nextNode(end);
        }

        int ceilAsc(K key) {
            if (belowMin(key)) return firstAsc();
            int n = owner.findCeiling(key);
            return (n == NIL || aboveMax(owner.nodeKeys[n])) ? NIL : n;
        }

        int higherAsc(K key) {
            if (belowMin(key)) return firstAsc();
            int n = owner.findHigher(key);
            return (n == NIL || aboveMax(owner.nodeKeys[n])) ? NIL : n;
        }

        int floorAsc(K key) {
            if (aboveMax(key)) return lastAsc();
            int n = owner.findFloor(key);
            return (n == NIL || belowMin(owner.nodeKeys[n])) ? NIL : n;
        }

        int lowerAsc(K key) {
            if (aboveMax(key)) return lastAsc();
            int n = owner.findLower(key);
            return (n == NIL || belowMin(owner.nodeKeys[n])) ? NIL : n;
        }

        @Override
        public Comparator<? super K> comparator() {
            if (!descending) return owner.order;
            if (reversedOrder == null) reversedOrder = Collections.reverseOrder(owner.order);
            return reversedOrder;
        }

        @Override
        public int size() {
            if (!hasMin && !hasMax) return owner.count;
            if (cachedSize == -1 || cachedVer != owner.version) {
                cachedVer = owner.version;
                int n = 0;
                int stop = stopNode();
                for (int cur = firstNode(); cur != NIL && cur != stop; cur = descending ? owner.prevNode(cur) : owner.nextNode(cur)) {
                    n++;
                }
                cachedSize = n;
            }
            return cachedSize;
        }

        @Override
        public boolean isEmpty() {
            return firstNode() == NIL;
        }

        @Override
        public boolean containsKey(Object key) {
            return inRange(key) && owner.containsKey(key);
        }

        @Override
        public V get(Object key) {
            return inRange(key) ? owner.get(key) : null;
        }

        @Override
        public V put(K key, V value) {
            if (!inRange(key)) throw new IllegalArgumentException("key out of range");
            return owner.put(key, value);
        }

        @Override
        public V putIfAbsent(K key, V value) {
            if (!inRange(key)) throw new IllegalArgumentException("key out of range");
            return owner.putIfAbsent(key, value);
        }

        @Override
        public V putFirst(K k, V v) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V putLast(K k, V v) {
            throw new UnsupportedOperationException();
        }

        @Override
        public V remove(Object key) {
            return inRange(key) ? owner.remove(key) : null;
        }

        boolean removeKeyIfPresent(Object key) {
            return inRange(key) && owner.removeKeyIfPresent(key);
        }

        @Override
        public K firstKey() {
            return owner.requireKeyAt(firstNode());
        }

        @Override
        public K lastKey() {
            return owner.requireKeyAt(lastNode());
        }

        @Override
        public Map.Entry<K, V> firstEntry() {
            return owner.snapshot(firstNode());
        }

        @Override
        public Map.Entry<K, V> lastEntry() {
            return owner.snapshot(lastNode());
        }

        @Override
        public Map.Entry<K, V> pollFirstEntry() {
            int n = firstNode();
            if (n == NIL) return null;
            Map.Entry<K, V> copy = owner.snapshot(n);
            owner.detachNode(n);
            return copy;
        }

        @Override
        public Map.Entry<K, V> pollLastEntry() {
            int n = lastNode();
            if (n == NIL) return null;
            Map.Entry<K, V> copy = owner.snapshot(n);
            owner.detachNode(n);
            return copy;
        }

        @Override
        public Map.Entry<K, V> lowerEntry(K key) {
            return owner.snapshot(descending ? higherAsc(key) : lowerAsc(key));
        }

        @Override
        public K lowerKey(K key) {
            return owner.keyAt(descending ? higherAsc(key) : lowerAsc(key));
        }

        @Override
        public Map.Entry<K, V> floorEntry(K key) {
            return owner.snapshot(descending ? ceilAsc(key) : floorAsc(key));
        }

        @Override
        public K floorKey(K key) {
            return owner.keyAt(descending ? ceilAsc(key) : floorAsc(key));
        }

        @Override
        public Map.Entry<K, V> ceilingEntry(K key) {
            return owner.snapshot(descending ? floorAsc(key) : ceilAsc(key));
        }

        @Override
        public K ceilingKey(K key) {
            return owner.keyAt(descending ? floorAsc(key) : ceilAsc(key));
        }

        @Override
        public Map.Entry<K, V> higherEntry(K key) {
            return owner.snapshot(descending ? lowerAsc(key) : higherAsc(key));
        }

        @Override
        public K higherKey(K key) {
            return owner.keyAt(descending ? lowerAsc(key) : higherAsc(key));
        }

        @Override
        public NavigableMap<K, V> descendingMap() {
            return new RangeMap<>(owner, !descending, hasMin, minKey, minInc, hasMax, maxKey, maxInc);
        }

        @Override
        public NavigableMap<K, V> subMap(K fromKey, boolean fromInclusive, K toKey, boolean toInclusive) {
            if (!inBound(fromKey, fromInclusive)) throw new IllegalArgumentException("fromKey out of range");
            if (!inBound(toKey, toInclusive)) throw new IllegalArgumentException("toKey out of range");
            if (descending) {
                if (owner.cmp(fromKey, toKey) < 0) throw new IllegalArgumentException("fromKey > toKey");
                return new RangeMap<>(owner, true, true, toKey, toInclusive, true, fromKey, fromInclusive);
            }
            if (owner.cmp(fromKey, toKey) > 0) throw new IllegalArgumentException("fromKey > toKey");
            return new RangeMap<>(owner, false, true, fromKey, fromInclusive, true, toKey, toInclusive);
        }

        @Override
        public NavigableMap<K, V> headMap(K toKey, boolean inclusive) {
            owner.cmp(toKey, toKey);
            if (!inBound(toKey, inclusive)) throw new IllegalArgumentException("toKey out of range");
            if (descending) {
                return new RangeMap<>(owner, true, true, toKey, inclusive, hasMax, maxKey, maxInc);
            }
            return new RangeMap<>(owner, false, hasMin, minKey, minInc, true, toKey, inclusive);
        }

        @Override
        public NavigableMap<K, V> tailMap(K fromKey, boolean inclusive) {
            owner.cmp(fromKey, fromKey);
            if (!inBound(fromKey, inclusive)) throw new IllegalArgumentException("fromKey out of range");
            if (descending) {
                return new RangeMap<>(owner, true, hasMin, minKey, minInc, true, fromKey, inclusive);
            }
            return new RangeMap<>(owner, false, true, fromKey, inclusive, hasMax, maxKey, maxInc);
        }

        @Override
        public SortedMap<K, V> subMap(K fromKey, K toKey) {
            return subMap(fromKey, true, toKey, false);
        }

        @Override
        public SortedMap<K, V> headMap(K toKey) {
            return headMap(toKey, false);
        }

        @Override
        public SortedMap<K, V> tailMap(K fromKey) {
            return tailMap(fromKey, true);
        }

        @Override
        public Set<K> keySet() {
            return navigableKeySet();
        }

        @Override
        public NavigableSet<K> navigableKeySet() {
            NavigableSet<K> ks = navKeys;
            if (ks == null) {
                ks = new KeyView<>(owner, this, descending, hasMin || hasMax);
                navKeys = ks;
            }
            return ks;
        }

        @Override
        public NavigableSet<K> descendingKeySet() {
            return descendingMap().navigableKeySet();
        }

        @Override
        public Collection<V> values() {
            Collection<V> vs = valuesView;
            if (vs == null) {
                vs = new AbstractCollection<V>() {
                    @Override
                    public int size() {
                        return RangeMap.this.size();
                    }

                    @Override
                    public boolean isEmpty() {
                        return RangeMap.this.isEmpty();
                    }

                    @Override
                    public Iterator<V> iterator() {
                        return owner.new TreeCursor<V>(firstNode(), stopNode(), descending) {
                            @Override
                            @SuppressWarnings("unchecked")
                            public V next() {
                                return (V) owner.nodeValues[stepNode()];
                            }
                        };
                    }
                };
                valuesView = vs;
            }
            return vs;
        }

        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            Set<Map.Entry<K, V>> es = entriesView;
            if (es == null) {
                es = new AbstractSet<Map.Entry<K, V>>() {
                    @Override
                    public int size() {
                        return RangeMap.this.size();
                    }

                    @Override
                    public boolean isEmpty() {
                        return RangeMap.this.isEmpty();
                    }

                    @Override
                    public boolean contains(Object o) {
                        if (!(o instanceof Map.Entry<?, ?> e)) return false;
                        if (!inRange(e.getKey())) return false;
                        int n = owner.findExact(e.getKey());
                        return n != NIL && Objects.equals(owner.nodeValues[n], e.getValue());
                    }

                    @Override
                    public boolean remove(Object o) {
                        if (!(o instanceof Map.Entry<?, ?> e)) return false;
                        if (!inRange(e.getKey())) return false;
                        int n = owner.findExact(e.getKey());
                        if (n != NIL && Objects.equals(owner.nodeValues[n], e.getValue())) {
                            owner.detachNode(n);
                            return true;
                        }
                        return false;
                    }

                    @Override
                    public Iterator<Map.Entry<K, V>> iterator() {
                        return owner.new TreeCursor<Map.Entry<K, V>>(firstNode(), stopNode(), descending) {
                            @Override
                            public Map.Entry<K, V> next() {
                                return owner.new TreeEntry(stepNode());
                            }
                        };
                    }
                };
                entriesView = es;
            }
            return es;
        }
    }

    /** Shared NavigableSet view over either TreeMap or RangeMap keys. */
    static final class KeyView<K, V> extends AbstractSet<K> implements NavigableSet<K> {
        private final TreeMap<K, V> owner;
        private final NavigableMap<K, V> view;
        private final boolean descending;
        private final boolean bounded;

        KeyView(TreeMap<K, V> owner, NavigableMap<K, V> view, boolean descending, boolean bounded) {
            this.owner = owner;
            this.view = view;
            this.descending = descending;
            this.bounded = bounded;
        }

        @Override
        public int size() {
            return view.size();
        }

        @Override
        public boolean isEmpty() {
            return view.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return view.containsKey(o);
        }

        @Override
        public boolean remove(Object o) {
            if (view instanceof TreeMap<?, ?> tm) return tm.removeKeyIfPresent(o);
            return ((RangeMap<?, ?>) view).removeKeyIfPresent(o);
        }

        @Override
        public void clear() {
            view.clear();
        }

        @Override
        public Comparator<? super K> comparator() {
            return view.comparator();
        }

        @Override
        public K first() {
            return view.firstKey();
        }

        @Override
        public K last() {
            return view.lastKey();
        }

        @Override
        public K lower(K e) {
            return view.lowerKey(e);
        }

        @Override
        public K floor(K e) {
            return view.floorKey(e);
        }

        @Override
        public K ceiling(K e) {
            return view.ceilingKey(e);
        }

        @Override
        public K higher(K e) {
            return view.higherKey(e);
        }

        @Override
        public K pollFirst() {
            Map.Entry<K, ?> e = view.pollFirstEntry();
            return e == null ? null : e.getKey();
        }

        @Override
        public K pollLast() {
            Map.Entry<K, ?> e = view.pollLastEntry();
            return e == null ? null : e.getKey();
        }

        private Iterator<K> cursor(boolean flip) {
            boolean rev = flip ? !descending : descending;
            int start;
            int stop;
            if (view instanceof TreeMap<?, ?>) {
                start = rev ? owner.lastNode() : owner.firstNode();
                stop = NIL;
            } else {
                RangeMap<K, ?> rm = (RangeMap<K, ?>) view;
                start = flip ? rm.lastNode() : rm.firstNode();
                int end = flip ? rm.firstNode() : rm.lastNode();
                stop = end == NIL ? NIL : (rev ? owner.prevNode(end) : owner.nextNode(end));
            }
            return owner.new TreeCursor<K>(start, stop, rev) {
                @Override
                @SuppressWarnings("unchecked")
                public K next() {
                    return (K) owner.nodeKeys[stepNode()];
                }
            };
        }

        @Override
        public Iterator<K> iterator() {
            return cursor(false);
        }

        @Override
        public Iterator<K> descendingIterator() {
            return cursor(true);
        }

        @Override
        public NavigableSet<K> descendingSet() {
            return view.descendingKeySet();
        }

        @Override
        public NavigableSet<K> subSet(K fromElement, boolean fromInclusive, K toElement, boolean toInclusive) {
            return view.subMap(fromElement, fromInclusive, toElement, toInclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> headSet(K toElement, boolean inclusive) {
            return view.headMap(toElement, inclusive).navigableKeySet();
        }

        @Override
        public NavigableSet<K> tailSet(K fromElement, boolean inclusive) {
            return view.tailMap(fromElement, inclusive).navigableKeySet();
        }

        @Override
        public SortedSet<K> subSet(K fromElement, K toElement) {
            return subSet(fromElement, true, toElement, false);
        }

        @Override
        public SortedSet<K> headSet(K toElement) {
            return headSet(toElement, false);
        }

        @Override
        public SortedSet<K> tailSet(K fromElement) {
            return tailSet(fromElement, true);
        }

        @Override
        public Spliterator<K> spliterator() {
            int start;
            int stop;
            if (view instanceof TreeMap<?, ?>) {
                start = owner.firstNode();
                stop = NIL;
            } else {
                RangeMap<K, ?> rm = (RangeMap<K, ?>) view;
                start = rm.firstNode();
                stop = rm.stopNode();
            }
            int chars = Spliterator.DISTINCT | Spliterator.ORDERED
                    | (bounded ? 0 : Spliterator.SIZED)
                    | (descending ? 0 : Spliterator.SORTED);
            return new TreeSpliterator<K, V, K>(owner, start, stop, descending, bounded, chars, false) {
                @Override
                @SuppressWarnings("unchecked")
                K extract(int slot) {
                    return (K) owner.nodeKeys[slot];
                }

                @Override
                public Comparator<? super K> getComparator() {
                    if (descending) throw new IllegalStateException();
                    return owner.order;
                }
            };
        }
    }
}
