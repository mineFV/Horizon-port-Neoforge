package it.unimi.dsi.fastutil.ints;

/**
 * The stand-in for fastutil's Int2IntLinkedOpenHashMap, for what Mekanism does with one (the slots of a stack a
 * transporter takes from an inventory, HandlerTransitRequest): its keys' values in the order they were first put (a key
 * put again keeps its place, one removed and put again goes last), as fastutil's linked map gives them; put, get,
 * remove, containsKey, containsValue, getOrDefault, putIfAbsent, its default return value, size, isEmpty, clear, its
 * entries (their fast iterator reusing one entry, a removal through an iterator, an entry's value set through it), its
 * hash and text, as fastutil's (observed: PrimitiveMapsProbe). Its comparator is null. Refusing: its keys and values as
 * collections, its first and last keys and parts of it, its entries' contains, remove and other orders, its equality,
 * a copy.
 */
public class Int2IntLinkedOpenHashMap extends AbstractInt2IntSortedMap implements java.io.Serializable, Cloneable, it.unimi.dsi.fastutil.Hash {
    private static final long serialVersionUID = 0L;

    final java.util.LinkedHashMap<Integer, Integer> held = new java.util.LinkedHashMap<>();

    private transient HorizonInt2IntLinked.Entries entries;

    public Int2IntLinkedOpenHashMap() {}

    public Int2IntLinkedOpenHashMap(int expected) {
        if (expected < 0) throw new IllegalArgumentException("The expected number of elements must be nonnegative");
    }

    @Override
    public int put(int k, int v) {
        Integer old = held.put(Integer.valueOf(k), Integer.valueOf(v));
        return old == null ? defRetValue : old.intValue();
    }

    @Override
    public int get(int k) {
        Integer v = held.get(Integer.valueOf(k));
        return v == null ? defRetValue : v.intValue();
    }

    @Override
    public int remove(int k) {
        Integer old = held.remove(Integer.valueOf(k));
        return old == null ? defRetValue : old.intValue();
    }

    @Override
    public boolean containsKey(int k) {
        return held.containsKey(Integer.valueOf(k));
    }

    @Override
    public boolean containsValue(int v) {
        for (Integer x : held.values()) if (x.intValue() == v) return true;
        return false;
    }

    @Override
    public int getOrDefault(int k, int defaultValue) {
        Integer v = held.get(Integer.valueOf(k));
        return v == null ? defaultValue : v.intValue();
    }

    @Override
    public int putIfAbsent(int k, int v) {
        Integer old = held.get(Integer.valueOf(k));
        if (old != null) return old.intValue();
        held.put(Integer.valueOf(k), Integer.valueOf(v));
        return defRetValue;
    }

    @Override
    public int size() {
        return held.size();
    }

    @Override
    public boolean isEmpty() {
        return held.isEmpty();
    }

    @Override
    public void clear() {
        held.clear();
    }

    @Override
    public it.unimi.dsi.fastutil.objects.ObjectSet<Int2IntMap.Entry> int2IntEntrySet() {
        if (entries == null) entries = new HorizonInt2IntLinked.Entries(this);
        return entries;
    }

    @Override
    public IntSet keySet() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.keySet");
    }

    @Override
    public IntCollection values() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.values");
    }

    @Override
    public void putAll(java.util.Map<? extends Integer, ? extends Integer> m) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.putAll");
    }

    @Override
    public java.util.Comparator<? super Integer> comparator() {
        return null;
    }

    @Override
    public Integer firstKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.firstKey");
    }

    @Override
    public Integer lastKey() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.lastKey");
    }

    // The model's SortedMap doesn't have these three, the JDK's does (the tests compile the stand-ins against both): no
    // @Override.

    public Int2IntSortedMap subMap(Integer from, Integer to) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.subMap");
    }

    public Int2IntSortedMap headMap(Integer to) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.headMap");
    }

    public Int2IntSortedMap tailMap(Integer from) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.tailMap");
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (java.util.Map.Entry<Integer, Integer> e : held.entrySet()) h += e.getKey().intValue() ^ e.getValue().intValue();
        return h;
    }

    @Override
    public Int2IntLinkedOpenHashMap clone() {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.ints.Int2IntLinkedOpenHashMap.clone");
    }
}
