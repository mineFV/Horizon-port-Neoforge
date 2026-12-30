package java.util;

import java.nio.ByteBuffer;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * The model of java.util.BitSet: bits 64 to a cell, those past the last cell all clear. Which cells have a bit set isn't kept: what needs to know looks from the end (`filled`). How large it grows, which size() shows, is the JDK's.
 */
public class BitSet implements Cloneable, java.io.Serializable {
    private long[] cells;
    /** Made for a number of bits: a copy of it keeps its size. */
    private transient boolean asked;

    public BitSet() {
        cells = new long[1];
    }

    public BitSet(int nbits) {
        if (nbits < 0) throw new NegativeArraySizeException("nbits < 0: " + nbits);
        cells = new long[(int) ((nbits + 63L) / 64)];
        asked = true;
    }

    private BitSet(long[] cells) {
        this.cells = cells;
    }

    /** How many cells there are up to the last with a bit set. */
    private int filled() {
        int n = cells.length;
        while (n > 0 && cells[n - 1] == 0) n--;
        return n;
    }

    private long cell(int number) {
        return number < cells.length ? cells[number] : 0;
    }

    /** Room for that cell. */
    private void reach(int number) {
        if (number < cells.length) return;
        cells = Arrays.copyOf(cells, Math.max(2 * cells.length, number + 1));
        asked = false;
    }

    private static void bit(String name, int index) {
        if (index < 0) throw new IndexOutOfBoundsException(name + " < 0: " + index);
    }

    private static void range(int from, int to) {
        bit("fromIndex", from);
        bit("toIndex", to);
        if (from > to) throw new IndexOutOfBoundsException("fromIndex: " + from + " > toIndex: " + to);
    }

    /** The bits of a cell that are of a range, which holds one of them at least. */
    private static long part(int number, int from, int to) {
        long start = number * 64L, all = -1L;
        if (from > start) all &= -1L << (int) (from - start);
        if (to < start + 64) all &= (1L << (int) (to - start)) - 1;
        return all;
    }

    public static BitSet valueOf(long[] longs) {
        BitSet all = new BitSet(longs);
        all.cells = Arrays.copyOf(longs, all.filled());
        return all;
    }

    public static BitSet valueOf(java.nio.LongBuffer lb) {
        java.nio.LongBuffer own = lb.slice();
        int end = own.remaining();
        while (end > 0 && own.get(end - 1) == 0L) end--;
        long[] cells = new long[end];
        for (int i = 0; i < end; i++) cells[i] = own.get(i);
        return new BitSet(cells);
    }

    public static BitSet valueOf(byte[] bytes) {
        return valueOf(ByteBuffer.wrap(bytes));
    }

    public static BitSet valueOf(ByteBuffer bb) {
        ByteBuffer own = bb.slice();
        int end = own.remaining();
        while (end > 0 && own.get(end - 1) == 0) end--;
        long[] cells = new long[(end + 7) / 8];
        for (int i = 0; i < end; i++) cells[i / 8] |= (own.get(i) & 255L) << 8 * (i % 8);
        return new BitSet(cells);
    }

    public byte[] toByteArray() {
        byte[] out = new byte[(length() + 7) / 8];
        for (int i = 0; i < out.length; i++) out[i] = (byte) (cells[i / 8] >>> 8 * (i % 8));
        return out;
    }

    public long[] toLongArray() {
        return Arrays.copyOf(cells, filled());
    }

    public boolean get(int bitIndex) {
        bit("bitIndex", bitIndex);
        return (cell(bitIndex / 64) >>> bitIndex & 1) != 0;
    }

    public BitSet get(int fromIndex, int toIndex) {
        range(fromIndex, toIndex);
        int end = Math.min(toIndex, length());
        if (fromIndex >= end) return new BitSet(0);
        BitSet out = new BitSet(end - fromIndex);
        int shift = fromIndex % 64;
        for (int i = 0; i < out.cells.length; i++) {
            int of = fromIndex / 64 + i;
            long value = cell(of) >>> shift;
            if (shift != 0) value |= cell(of + 1) << 64 - shift;
            out.cells[i] = value;
        }
        int last = out.cells.length - 1;
        out.cells[last] &= part(last, 0, end - fromIndex);
        return out;
    }

    public void set(int bitIndex) {
        bit("bitIndex", bitIndex);
        reach(bitIndex / 64);
        cells[bitIndex / 64] |= 1L << bitIndex;
    }

    public void set(int bitIndex, boolean value) {
        if (value) set(bitIndex);
        else clear(bitIndex);
    }

    public void set(int fromIndex, int toIndex) {
        range(fromIndex, toIndex);
        if (fromIndex == toIndex) return;
        reach((toIndex - 1) / 64);
        for (int i = fromIndex / 64; i <= (toIndex - 1) / 64; i++) cells[i] |= part(i, fromIndex, toIndex);
    }

    public void set(int fromIndex, int toIndex, boolean value) {
        if (value) set(fromIndex, toIndex);
        else clear(fromIndex, toIndex);
    }

    public void clear() {
        for (int i = 0; i < cells.length; i++) cells[i] = 0;
    }

    public void clear(int bitIndex) {
        bit("bitIndex", bitIndex);
        if (bitIndex / 64 < cells.length) cells[bitIndex / 64] &= ~(1L << bitIndex);
    }

    public void clear(int fromIndex, int toIndex) {
        range(fromIndex, toIndex);
        for (int i = fromIndex / 64; i < cells.length && i * 64L < toIndex; i++) cells[i] &= ~part(i, fromIndex, toIndex);
    }

    public void flip(int bitIndex) {
        bit("bitIndex", bitIndex);
        reach(bitIndex / 64);
        cells[bitIndex / 64] ^= 1L << bitIndex;
    }

    public void flip(int fromIndex, int toIndex) {
        range(fromIndex, toIndex);
        if (fromIndex == toIndex) return;
        reach((toIndex - 1) / 64);
        for (int i = fromIndex / 64; i <= (toIndex - 1) / 64; i++) cells[i] ^= part(i, fromIndex, toIndex);
    }

    /** The first bit from there on that is set, or that is clear when `flipped` is -1; -1 when no cell has one. */
    private int onward(int from, long flipped) {
        for (int i = from / 64; i < cells.length; i++) {
            long there = cells[i] ^ flipped;
            if (i == from / 64) there &= -1L << from;
            if (there != 0) return i * 64 + Long.numberOfTrailingZeros(there);
        }
        return -1;
    }

    /** The last bit up to there that is set, or that is clear when `flipped` is -1; -1 for none. */
    private int backward(int from, long flipped) {
        for (int i = Math.min(from / 64, cells.length - 1); i >= 0; i--) {
            long there = cells[i] ^ flipped;
            if (i == from / 64) there &= -1L >>> 63 - from % 64;
            if (there != 0) return i * 64 + 63 - Long.numberOfLeadingZeros(there);
        }
        return -1;
    }

    public int nextSetBit(int fromIndex) {
        bit("fromIndex", fromIndex);
        return onward(fromIndex, 0);
    }

    public int nextClearBit(int fromIndex) {
        bit("fromIndex", fromIndex);
        int there = onward(fromIndex, -1L);
        return there >= 0 ? there : Math.max(fromIndex, cells.length * 64);
    }

    public int previousSetBit(int fromIndex) {
        if (fromIndex < 0) return none(fromIndex);
        return backward(fromIndex, 0);
    }

    public int previousClearBit(int fromIndex) {
        if (fromIndex < 0) return none(fromIndex);
        return fromIndex / 64 >= cells.length ? fromIndex : backward(fromIndex, -1L);
    }

    private static int none(int fromIndex) {
        if (fromIndex == -1) return -1;
        throw new IndexOutOfBoundsException("fromIndex < -1: " + fromIndex);
    }

    public int length() {
        int n = filled();
        return n == 0 ? 0 : n * 64 - Long.numberOfLeadingZeros(cells[n - 1]);
    }

    public boolean isEmpty() {
        return filled() == 0;
    }

    public int size() {
        return cells.length * 64;
    }

    public int cardinality() {
        int n = 0;
        for (long cell : cells) n += Long.bitCount(cell);
        return n;
    }

    public boolean intersects(BitSet set) {
        for (int i = Math.min(cells.length, set.cells.length) - 1; i >= 0; i--) if ((cells[i] & set.cells[i]) != 0) return true;
        return false;
    }

    public void and(BitSet set) {
        for (int i = 0; i < cells.length; i++) cells[i] &= set.cell(i);
    }

    public void andNot(BitSet set) {
        for (int i = 0; i < cells.length; i++) cells[i] &= ~set.cell(i);
    }

    public void or(BitSet set) {
        int n = set.filled();
        if (n > 0) reach(n - 1);
        for (int i = 0; i < n; i++) cells[i] |= set.cells[i];
    }

    public void xor(BitSet set) {
        int n = set.filled();
        if (n > 0) reach(n - 1);
        for (int i = 0; i < n; i++) cells[i] ^= set.cells[i];
    }

    /** As its specification has it, of the longs toLongArray gives. */
    @Override
    public int hashCode() {
        long h = 1234;
        for (int i = filled() - 1; i >= 0; i--) h ^= cells[i] * (i + 1);
        return (int) (h >> 32 ^ h);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof BitSet other)) return false;
        for (int i = Math.max(cells.length, other.cells.length) - 1; i >= 0; i--) if (cell(i) != other.cell(i)) return false;
        return true;
    }

    /** Observed: a copy, and the one it is made of, as short as may be, unless its size was asked for. */
    @Override
    public Object clone() {
        if (!asked) cells = Arrays.copyOf(cells, filled());
        try {
            BitSet copy = (BitSet) super.clone();
            copy.cells = cells.clone();
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }

    @Override
    public String toString() {
        StringBuilder all = new StringBuilder("{");
        for (int i = nextSetBit(0); i >= 0; i = i == Integer.MAX_VALUE ? -1 : nextSetBit(i + 1)) {
            if (all.length() > 1) all.append(", ");
            all.append(i);
        }
        return all.append('}').toString();
    }

    public IntStream stream() {
        return StreamSupport.intStream(() -> new Numbers(), Numbers.KIND, false);
    }

    /** The numbers of the bits set, in order, looked for as they are asked. */
    private final class Numbers implements Spliterator.OfInt {
        static final int KIND = ORDERED | DISTINCT | SORTED | SIZED | SUBSIZED;

        private int next = nextSetBit(0);

        @Override
        public Spliterator.OfInt trySplit() {
            return null;
        }

        @Override
        public boolean tryAdvance(IntConsumer action) {
            Objects.requireNonNull(action);
            if (next < 0) return false;
            int given = next;
            next = given == Integer.MAX_VALUE ? -1 : nextSetBit(given + 1);
            action.accept(given);
            return true;
        }

        @Override
        public long estimateSize() {
            if (next < 0) return 0;
            long n = 0;
            for (int i = next / 64; i < cells.length; i++) n += Long.bitCount(i == next / 64 ? cells[i] & -1L << next : cells[i]);
            return n;
        }

        @Override
        public int characteristics() {
            return KIND;
        }

        @Override
        public Comparator<? super Integer> getComparator() {
            return null;
        }
    }
}
