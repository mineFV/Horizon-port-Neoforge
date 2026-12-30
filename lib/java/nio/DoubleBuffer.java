package java.nio;

import java.util.Objects;

/**
 * The model of java.nio.DoubleBuffer: heap arrays, read-only wrappers, and ByteBuffer views.
 * NaN values compare equal to NaN and -0.0 compares equal to +0.0 per the Buffer specification.
 */
public abstract class DoubleBuffer extends Buffer implements Comparable<DoubleBuffer> {
    final double[] backing;
    final int baseOffset;

    DoubleBuffer(int mark, int pos, int lim, int cap, double[] backing, int baseOffset) {
        super(mark, pos, lim, cap);
        this.backing = backing;
        this.baseOffset = baseOffset;
    }

    DoubleBuffer(int mark, int pos, int lim, int cap) {
        this(mark, pos, lim, cap, null, 0);
    }

    public static DoubleBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new ArrayDoubleBuffer(new double[capacity], -1, 0, capacity, capacity, 0, false);
    }

    public static DoubleBuffer wrap(double[] array, int offset, int length) {
        try {
            return new ArrayDoubleBuffer(array, -1, offset, offset + length, array.length, 0, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static DoubleBuffer wrap(double[] array) {
        return wrap(array, 0, array.length);
    }

    @Override
    public abstract DoubleBuffer slice();

    @Override
    public abstract DoubleBuffer slice(int index, int length);

    @Override
    public abstract DoubleBuffer duplicate();

    public abstract DoubleBuffer asReadOnlyBuffer();

    public abstract double get();

    public abstract DoubleBuffer put(double d);

    public abstract double get(int index);

    public abstract DoubleBuffer put(int index, double d);

    public DoubleBuffer get(double[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        if (length > remaining()) throw new BufferUnderflowException();
        for (int i = 0; i < length; i++) dst[offset + i] = get();
        return this;
    }

    public DoubleBuffer get(double[] dst) {
        return get(dst, 0, dst.length);
    }

    public DoubleBuffer get(int index, double[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        for (int i = 0; i < length; i++) dst[offset + i] = get(index + i);
        return this;
    }

    public DoubleBuffer get(int index, double[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public DoubleBuffer put(DoubleBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < n; i++) put(src.get());
        return this;
    }

    public DoubleBuffer put(int index, DoubleBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        if (src == this) {
            double[] tmp = new double[length];
            for (int i = 0; i < length; i++) tmp[i] = src.get(offset + i);
            for (int i = 0; i < length; i++) put(index + i, tmp[i]);
        } else {
            for (int i = 0; i < length; i++) put(index + i, src.get(offset + i));
        }
        return this;
    }

    public DoubleBuffer put(double[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        if (length > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < length; i++) put(src[offset + i]);
        return this;
    }

    public final DoubleBuffer put(double[] src) {
        return put(src, 0, src.length);
    }

    public DoubleBuffer put(int index, double[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        for (int i = 0; i < length; i++) put(index + i, src[offset + i]);
        return this;
    }

    public DoubleBuffer put(int index, double[] src) {
        return put(index, src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return backing != null && !isReadOnly();
    }

    @Override
    public final double[] array() {
        if (backing == null) throw new UnsupportedOperationException();
        if (isReadOnly()) throw new ReadOnlyBufferException();
        return backing;
    }

    @Override
    public final int arrayOffset() {
        if (backing == null) throw new UnsupportedOperationException();
        if (isReadOnly()) throw new ReadOnlyBufferException();
        return baseOffset;
    }

    @Override
    public DoubleBuffer position(int newPosition) { super.position(newPosition); return this; }

    @Override
    public DoubleBuffer limit(int newLimit) { super.limit(newLimit); return this; }

    @Override
    public DoubleBuffer mark() { super.mark(); return this; }

    @Override
    public DoubleBuffer reset() { super.reset(); return this; }

    @Override
    public DoubleBuffer clear() { super.clear(); return this; }

    @Override
    public DoubleBuffer flip() { super.flip(); return this; }

    @Override
    public DoubleBuffer rewind() { super.rewind(); return this; }

    public abstract DoubleBuffer compact();

    public abstract ByteOrder order();

    private static boolean sameDouble(double a, double b) {
        return a == b || (Double.isNaN(a) && Double.isNaN(b));
    }

    private static int cmpDouble(double a, double b) {
        if (a < b) return -1;
        if (a > b) return 1;
        if (a == b) return 0;
        if (Double.isNaN(a)) return Double.isNaN(b) ? 0 : 1;
        return -1;
    }

    @Override
    public String toString() {
        return getClass().getName().concat("[pos=").concat(Integer.toString(position()))
                .concat(" lim=").concat(Integer.toString(limit()))
                .concat(" cap=").concat(Integer.toString(capacity())).concat("]");
    }

    @Override
    public int hashCode() {
        int h = 1;
        int p = position();
        for (int i = limit() - 1; i >= p; i--) h = 31 * h + (int) get(i);
        return h;
    }

    @Override
    public boolean equals(Object ob) {
        if (this == ob) return true;
        if (!(ob instanceof DoubleBuffer that)) return false;
        int rem = remaining();
        if (rem != that.remaining()) return false;
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < rem; i++) {
            if (!sameDouble(get(p1 + i), that.get(p2 + i))) return false;
        }
        return true;
    }

    @Override
    public int compareTo(DoubleBuffer that) {
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            int cmp = cmpDouble(get(p1 + i), that.get(p2 + i));
            if (cmp != 0) return cmp;
        }
        return remaining() - that.remaining();
    }

    public int mismatch(DoubleBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (!sameDouble(get(p1 + i), that.get(p2 + i))) return i;
        }
        return remaining() != that.remaining() ? n : -1;
    }

    static final class ArrayDoubleBuffer extends DoubleBuffer {
        private final boolean readOnly;

        ArrayDoubleBuffer(double[] buf, int mark, int pos, int lim, int cap, int off, boolean readOnly) {
            super(mark, pos, lim, cap, buf, off);
            this.readOnly = readOnly;
        }

        @Override
        public DoubleBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ArrayDoubleBuffer(backing, -1, 0, rem, rem, baseOffset + pos, readOnly);
        }

        @Override
        public DoubleBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ArrayDoubleBuffer(backing, -1, 0, length, length, baseOffset + index, readOnly);
        }

        @Override
        public DoubleBuffer duplicate() {
            return new ArrayDoubleBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, readOnly);
        }

        @Override
        public DoubleBuffer asReadOnlyBuffer() {
            return new ArrayDoubleBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, true);
        }

        @Override
        public double get() {
            return backing[baseOffset + nextGetIndex()];
        }

        @Override
        public double get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return backing[baseOffset + index];
        }

        @Override
        public DoubleBuffer put(double v) {
            if (readOnly) throw new ReadOnlyBufferException();
            backing[baseOffset + nextPutIndex()] = v;
            return this;
        }

        @Override
        public DoubleBuffer put(int index, double v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            backing[baseOffset + index] = v;
            return this;
        }

        @Override
        public DoubleBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(backing, baseOffset + pos, backing, baseOffset, rem);
            position(rem);
            limit(capacity());
            mark = -1;
            return this;
        }

        @Override
        public boolean isDirect() { return false; }

        @Override
        public boolean isReadOnly() { return readOnly; }

        @Override
        public ByteOrder order() { return ByteOrder.nativeOrder(); }
    }

    static final class ByteViewDoubleBuffer extends DoubleBuffer {
        private final byte[] bytes;
        private final int byteStart;
        private final boolean bigEndian;
        private final boolean direct;
        private final boolean readOnly;

        ByteViewDoubleBuffer(byte[] bytes, int byteStart, int mark, int pos, int lim, int cap,
                             boolean bigEndian, boolean direct, boolean readOnly) {
            super(mark, pos, lim, cap);
            this.bytes = bytes;
            this.byteStart = byteStart;
            this.bigEndian = bigEndian;
            this.direct = direct;
            this.readOnly = readOnly;
        }

        @Override
        public DoubleBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ByteViewDoubleBuffer(bytes, byteStart + (pos << 3), -1, 0, rem, rem, bigEndian, direct, readOnly);
        }

        @Override
        public DoubleBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ByteViewDoubleBuffer(bytes, byteStart + (index << 3), -1, 0, length, length, bigEndian, direct, readOnly);
        }

        @Override
        public DoubleBuffer duplicate() {
            return new ByteViewDoubleBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, readOnly);
        }

        @Override
        public DoubleBuffer asReadOnlyBuffer() {
            return new ByteViewDoubleBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, true);
        }

        @Override
        public double get() {
            return Double.longBitsToDouble(ByteBuffer.readLong(bytes, byteStart + (nextGetIndex() << 3), bigEndian));
        }

        @Override
        public double get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return Double.longBitsToDouble(ByteBuffer.readLong(bytes, byteStart + (index << 3), bigEndian));
        }

        @Override
        public DoubleBuffer put(double v) {
            if (readOnly) throw new ReadOnlyBufferException();
            ByteBuffer.writeLong(bytes, byteStart + (nextPutIndex() << 3), Double.doubleToRawLongBits(v), bigEndian);
            return this;
        }

        @Override
        public DoubleBuffer put(int index, double v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            ByteBuffer.writeLong(bytes, byteStart + (index << 3), Double.doubleToRawLongBits(v), bigEndian);
            return this;
        }

        @Override
        public DoubleBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(bytes, byteStart + (pos << 3), bytes, byteStart, rem << 3);
            position(rem);
            limit(capacity());
            mark = -1;
            return this;
        }

        @Override
        public boolean isDirect() { return direct; }

        @Override
        public boolean isReadOnly() { return readOnly; }

        @Override
        public ByteOrder order() { return bigEndian ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN; }
    }
}
