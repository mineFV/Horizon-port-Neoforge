package net.minecraft.nbt;

import java.util.ArrayList;
import java.util.List;

/**
 * Not the game's: the lists NbtOps makes of tags, as observed (see NbtOps): bytes, ints and longs alone an array tag;
 * other tags of one kind a list; mixed kinds or compounds a list of compounds, the others wrapped under the key "".
 */
final class HorizonListCollectors {
    private HorizonListCollectors() {}

    /** A compound of the single key "", that key's tag; any other compound itself. */
    static Tag unwrapped(CompoundTag c) {
        if (c.size() == 1) {
            Tag t = c.get("");
            if (t != null) return t;
        }
        return c;
    }

    static CompoundTag wrapped(Tag tag) {
        if (tag instanceof CompoundTag c && !(c.size() == 1 && c.contains(""))) return c;
        CompoundTag c = new CompoundTag();
        c.put("", tag);
        return c;
    }

    static ListCollector collector(Tag tag) {
        if (tag instanceof EndTag) return new Initial();
        if (!(tag instanceof CollectionTag<?> c)) return null;
        if (c.isEmpty()) return new Initial();
        if (tag instanceof ListTag l) {
            List<Tag> elements = new ArrayList<>(l);
            return l.getElementType() == 10 ? new Heterogenous(elements) : new Homogenous(elements, l.getElementType());
        }
        if (tag instanceof ByteArrayTag b) return new Numbers(1, numbers(c));
        if (tag instanceof IntArrayTag) return new Numbers(3, numbers(c));
        return new Numbers(4, numbers(c));
    }

    private static List<Tag> numbers(CollectionTag<?> c) {
        List<Tag> out = new ArrayList<>();
        for (Tag t : c) out.add(t);
        return out;
    }

    interface ListCollector {
        ListCollector accept(Tag tag);

        Tag result();
    }

    /** Nothing yet: an empty list. */
    static final class Initial implements ListCollector {
        @Override
        public ListCollector accept(Tag tag) {
            if (tag instanceof CompoundTag) return new Heterogenous(new ArrayList<>()).accept(tag);
            if (tag instanceof ByteTag) return new Numbers(1, new ArrayList<>(List.of(tag)));
            if (tag instanceof IntTag) return new Numbers(3, new ArrayList<>(List.of(tag)));
            if (tag instanceof LongTag) return new Numbers(4, new ArrayList<>(List.of(tag)));
            List<Tag> first = new ArrayList<>();
            first.add(tag);
            return new Homogenous(first, tag.getId());
        }

        @Override
        public Tag result() {
            return new ListTag();
        }
    }

    /** Bytes, ints or longs alone (by their tag's id): an array tag of them. */
    static final class Numbers implements ListCollector {
        private final int kind;
        private final List<Tag> values;

        Numbers(int kind, List<Tag> values) {
            this.kind = kind;
            this.values = values;
        }

        @Override
        public ListCollector accept(Tag tag) {
            if (tag.getId() == kind) {
                values.add(tag);
                return this;
            }
            return new Heterogenous(wrappedAll(values)).accept(tag);
        }

        @Override
        public Tag result() {
            int n = values.size();
            if (kind == 1) {
                byte[] a = new byte[n];
                for (int i = 0; i < n; i++) a[i] = ((NumericTag) values.get(i)).getAsByte();
                return new ByteArrayTag(a);
            }
            if (kind == 3) {
                int[] a = new int[n];
                for (int i = 0; i < n; i++) a[i] = ((NumericTag) values.get(i)).getAsInt();
                return new IntArrayTag(a);
            }
            long[] a = new long[n];
            for (int i = 0; i < n; i++) a[i] = ((NumericTag) values.get(i)).getAsLong();
            return new LongArrayTag(a);
        }
    }

    /** Tags of one kind (no compound): a list of them. */
    static final class Homogenous implements ListCollector {
        private final List<Tag> values;
        private final byte kind;

        Homogenous(List<Tag> values, byte kind) {
            this.values = values;
            this.kind = kind;
        }

        @Override
        public ListCollector accept(Tag tag) {
            if (tag.getId() != kind) return new Heterogenous(wrappedAll(values)).accept(tag);
            values.add(tag);
            return this;
        }

        @Override
        public Tag result() {
            ListTag l = new ListTag();
            for (Tag t : values) l.add(t);
            return l;
        }
    }

    /** Mixed kinds: a list of compounds, each other tag wrapped. */
    static final class Heterogenous implements ListCollector {
        private final List<Tag> values;

        Heterogenous(List<Tag> values) {
            this.values = values;
        }

        @Override
        public ListCollector accept(Tag tag) {
            values.add(wrapped(tag));
            return this;
        }

        @Override
        public Tag result() {
            ListTag l = new ListTag();
            for (Tag t : values) l.add(t);
            return l;
        }
    }

    private static List<Tag> wrappedAll(List<Tag> values) {
        List<Tag> out = new ArrayList<>();
        for (Tag t : values) out.add(wrapped(t));
        return out;
    }
}
