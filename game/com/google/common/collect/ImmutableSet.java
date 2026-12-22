package com.google.common.collect;

/**
 * The stand-in for Guava's ImmutableSet: a set without null that can't be changed, in the order its elements first came,
 * equal to any set of the same elements (observed against Guava, `standins`). One class here for every size (Guava's
 * picks others for 0 and 1).
 */
public abstract class ImmutableSet<E> extends ImmutableCollection<E> implements java.util.Set<E> {
    ImmutableSet() {}

    /** Observed: a null among them is refused with no message, where a list's names its index. */
    @SuppressWarnings("unchecked")
    private static <E> ImmutableSet<E> made(Object... elements) {
        Builder<Object> set = new Builder<>();
        for (Object e : elements) set.add(e);
        return (ImmutableSet<E>) set.build();
    }

    public static <E> ImmutableSet<E> of() {
        return made();
    }

    public static <E> ImmutableSet<E> of(E e1) {
        return made(e1);
    }

    public static <E> ImmutableSet<E> of(E e1, E e2) {
        return made(e1, e2);
    }

    public static <E> ImmutableSet<E> of(E e1, E e2, E e3) {
        return made(e1, e2, e3);
    }

    public static <E> ImmutableSet<E> of(E e1, E e2, E e3, E e4) {
        return made(e1, e2, e3, e4);
    }

    public static <E> ImmutableSet<E> of(E e1, E e2, E e3, E e4, E e5) {
        return made(e1, e2, e3, e4, e5);
    }

    @SafeVarargs
    public static <E> ImmutableSet<E> of(E e1, E e2, E e3, E e4, E e5, E e6, E... others) {
        Object[] all = new Object[6 + others.length];
        all[0] = e1;
        all[1] = e2;
        all[2] = e3;
        all[3] = e4;
        all[4] = e5;
        all[5] = e6;
        System.arraycopy(others, 0, all, 6, others.length);
        return made(all);
    }

    /** Observed: an ImmutableSet is its own copy. */
    @SuppressWarnings("unchecked")
    public static <E> ImmutableSet<E> copyOf(java.util.Collection<? extends E> elements) {
        return elements instanceof ImmutableSet<?> set ? (ImmutableSet<E>) set : made(elements.toArray());
    }

    @SuppressWarnings("unchecked")
    public static <E> ImmutableSet<E> copyOf(Iterable<? extends E> elements) {
        return elements instanceof java.util.Collection<?> collection ? copyOf((java.util.Collection<? extends E>) collection) : copyOf(elements.iterator());
    }

    public static <E> ImmutableSet<E> copyOf(java.util.Iterator<? extends E> elements) {
        return new Builder<E>().addAll(elements).build();
    }

    public static <E> ImmutableSet<E> copyOf(E[] elements) {
        return made((Object[]) elements);
    }

    public static <E> Builder<E> builder() {
        return new Builder<>();
    }

    @Override
    public abstract UnmodifiableIterator<E> iterator();

    /** Observed: equal to any set of the same elements. */
    @Override
    public boolean equals(Object object) {
        return object == this || object instanceof java.util.Set<?> other && size() == other.size() && containsAll(other);
    }

    /** Observed: a set's hash, the sum of its elements'. */
    @Override
    public int hashCode() {
        int hash = 0;
        for (E e : this) hash += e.hashCode();
        return hash;
    }

    /** The stand-in for ImmutableSet.Builder: its elements in the order each first came, null refused. */
    public static class Builder<E> extends ImmutableCollection.Builder<E> {
        private final java.util.ArrayList<Object> contents = new java.util.ArrayList<>();
        /** Where each element is: a table twice as large as what it holds at least, by the hash, then on. */
        private Object[] table = new Object[8];

        public Builder() {}

        @Override
        public Builder<E> add(E element) {
            java.util.Objects.requireNonNull(element);
            if (HorizonImmutableSet.find(table, element)) return this;
            contents.add(element);
            if (contents.size() * 2 > table.length) {
                table = new Object[table.length * 2];
                for (Object e : contents) HorizonImmutableSet.put(table, e);
            } else {
                HorizonImmutableSet.put(table, element);
            }
            return this;
        }

        @Override
        @SuppressWarnings("unchecked")
        public Builder<E> add(E... elements) {
            super.add(elements);
            return this;
        }

        @Override
        public Builder<E> addAll(Iterable<? extends E> elements) {
            super.addAll(elements);
            return this;
        }

        @Override
        public Builder<E> addAll(java.util.Iterator<? extends E> elements) {
            super.addAll(elements);
            return this;
        }

        @Override
        public ImmutableSet<E> build() {
            return new HorizonImmutableSet<>(contents.toArray(), table.clone());
        }
    }
}
