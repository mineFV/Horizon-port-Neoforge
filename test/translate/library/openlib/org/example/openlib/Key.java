package org.example.openlib;

import java.util.Comparator;

/** Cloneable value with equals/hashCode for model's HashMap and a Comparator for TreeMap. */
public final class Key implements Cloneable {
    public final String group;
    public int rank;

    public Key(String group, int rank) {
        this.group = group;
        this.rank = rank;
    }

    @Override
    public Key clone() {
        try {
            return (Key) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }

    @Override
    public int hashCode() {
        return 31 * (group == null ? 0 : group.hashCode()) + rank;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Key k)) return false;
        return rank == k.rank && (group == null ? k.group == null : group.equals(k.group));
    }

    @Override
    public String toString() {
        return group + "#" + rank;
    }

    public static Comparator<Key> byRankThenGroup() {
        return new RankComparator();
    }

    private static final class RankComparator implements Comparator<Key> {
        @Override
        public int compare(Key a, Key b) {
            int c = Integer.compare(a.rank, b.rank);
            if (c != 0) return c;
            if (a.group == null) return b.group == null ? 0 : -1;
            return b.group == null ? 1 : a.group.compareTo(b.group);
        }
    }
}
