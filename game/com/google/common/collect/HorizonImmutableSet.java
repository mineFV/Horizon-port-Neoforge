package com.google.common.collect;

/** ImmutableSet's one class here: its elements in an array, and in a table by their hashes. */
final class HorizonImmutableSet<E> extends ImmutableSet<E> {
    private final Object[] elements;
    private final Object[] table;

    HorizonImmutableSet(Object[] elements, Object[] table) {
        this.elements = elements;
        this.table = table;
    }

    /** Whether a table holds an object equal to another, as the element says it. */
    static boolean find(Object[] table, Object target) {
        for (int i = start(target);; i++) {
            Object candidate = table[i & table.length - 1];
            if (candidate == null) return false;
            if (candidate.equals(target)) return true;
        }
    }

    static void put(Object[] table, Object element) {
        int i = start(element);
        while (table[i & table.length - 1] != null) i++;
        table[i & table.length - 1] = element;
    }

    private static int start(Object element) {
        int hash = element.hashCode();
        return hash ^ hash >>> 16;
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(Object target) {
        return target != null && find(table, target);
    }

    @Override
    @SuppressWarnings("unchecked")
    public UnmodifiableIterator<E> iterator() {
        return (UnmodifiableIterator<E>) ImmutableList.copyOfArray(elements).iterator();
    }
}
