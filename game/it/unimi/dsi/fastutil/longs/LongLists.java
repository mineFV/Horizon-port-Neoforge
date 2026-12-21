package it.unimi.dsi.fastutil.longs;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.RandomAccess;

/**
 * The stand-in for fastutil's LongLists: its unmodifiable view of a list alone (fastutil's classes, one for a list
 * with random access, as fastutil picks it): what the list is answers through it, a change refuses (an
 * UnsupportedOperationException without a message), its text, hash and equality the list's, its order the list's
 * compareTo. Mekanism's idle transporters keep their paths in one (TransporterPathfinder.IdlePath).
 */
public final class LongLists {
    private LongLists() {}

    public static LongList unmodifiable(LongList l) {
        return l instanceof RandomAccess ? new UnmodifiableRandomAccessList(l) : new UnmodifiableList(l);
    }

    public static class UnmodifiableList extends LongCollections.UnmodifiableCollection implements LongList, java.io.Serializable {
        private static final long serialVersionUID = -7046029254386353129L;

        protected final LongList list;

        protected UnmodifiableList(LongList l) {
            super(l);
            this.list = l;
        }

        @Override
        public long getLong(int i) {
            return list.getLong(i);
        }

        @Override
        public long set(int i, long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void add(int i, long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public long removeLong(int i) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int indexOf(long k) {
            return list.indexOf(k);
        }

        @Override
        public int lastIndexOf(long k) {
            return list.lastIndexOf(k);
        }

        @Override
        public boolean addAll(int index, Collection<? extends Long> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void replaceAll(java.util.function.UnaryOperator<Long> operator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void size(int size) {
            list.size(size);
        }

        @Override
        public LongListIterator listIterator() {
            return LongIterators.unmodifiable(list.listIterator());
        }

        @Override
        public LongListIterator iterator() {
            return listIterator();
        }

        @Override
        public LongListIterator listIterator(int i) {
            return LongIterators.unmodifiable(list.listIterator(i));
        }

        @Override
        public LongList subList(int from, int to) {
            return new UnmodifiableList(list.subList(from, to));
        }

        @Override
        public boolean equals(Object o) {
            if (o == this) return true;
            return collection.equals(o);
        }

        @Override
        public int hashCode() {
            return collection.hashCode();
        }

        @Override
        public int compareTo(List<? extends Long> o) {
            return list.compareTo(o);
        }

        @Override
        public boolean addAll(int index, LongCollection c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Long get(int i) {
            return list.get(i);
        }

        @Override
        public void add(int i, Long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Long set(int index, Long k) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Long remove(int i) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int indexOf(Object o) {
            return list.indexOf(o);
        }

        @Override
        public int lastIndexOf(Object o) {
            return list.lastIndexOf(o);
        }

        @Override
        public void sort(Comparator<? super Long> comparator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String toString() {
            return super.toString();
        }
    }

    public static class UnmodifiableRandomAccessList extends UnmodifiableList implements RandomAccess, java.io.Serializable {
        private static final long serialVersionUID = -7046029254386353129L;

        protected UnmodifiableRandomAccessList(LongList l) {
            super(l);
        }

        @Override
        public LongList subList(int from, int to) {
            return new UnmodifiableRandomAccessList(list.subList(from, to));
        }
    }
}
