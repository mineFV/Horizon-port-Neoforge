package java.nio;

import java.util.Objects;

/** The model of java.nio.IntBuffer: heap arrays, read-only wrappers, and ByteBuffer views. */
public abstract class IntBuffer extends Buffer implements Comparable<IntBuffer> {
    final int[] backing;
    final int baseOffset;

    IntBuffer(int mark, int pos, int lim, int cap, int[] backing, int baseOffset) {
        super(mark, pos, lim, cap);
        this.backing = backing;
        this.baseOffset = baseOffset;
    }

    IntBuffer(int mark, int pos, int lim, int cap) {
        this(mark, pos, lim, cap, null, 0);
    }

    public static IntBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new ArrayIntBuffer(new int[capacity], -1, 0, capacity, capacity, 0, false);
    }

    public static IntBuffer wrap(int[] array, int offset, int length) {
        try {
            return new ArrayIntBuffer(array, -1, offset, offset + length, array.length, 0, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static IntBuffer wrap(int[] array) {
        return wrap(array, 0, array.length);
    }

    @Override
    public abstract IntBuffer slice();

    @Override
    public abstract IntBuffer slice(int index, int length);

    @Override
    public abstract IntBuffer duplicate();

    public abstract IntBuffer asReadOnlyBuffer();

    public abstract int get();

    public abstract IntBuffer put(int i);

    public abstract int get(int index);

    public abstract IntBuffer put(int index, int i);

    public IntBuffer get(int[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        if (length > remaining()) throw new BufferUnderflowException();
        for (int i = 0; i < length; i++) dst[offset + i] = get();
        return this;
    }

    public IntBuffer get(int[] dst) {
        return get(dst, 0, dst.length);
    }

    public IntBuffer get(int index, int[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        for (int i = 0; i < length; i++) dst[offset + i] = get(index + i);
        return this;
    }

    public IntBuffer get(int index, int[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public IntBuffer put(IntBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < n; i++) put(src.get());
        return this;
    }

    public IntBuffer put(int index, IntBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        if (src == this) {
            int[] tmp = new int[length];
            for (int i = 0; i < length; i++) tmp[i] = src.get(offset + i);
            for (int i = 0; i < length; i++) put(index + i, tmp[i]);
        } else {
            for (int i = 0; i < length; i++) put(index + i, src.get(offset + i));
        }
        return this;
    }

    public IntBuffer put(int[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        if (length > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < length; i++) put(src[offset + i]);
        return this;
    }

    public final IntBuffer put(int[] src) {
        return put(src, 0, src.length);
    }

    public IntBuffer put(int index, int[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        for (int i = 0; i < length; i++) put(index + i, src[offset + i]);
        return this;
    }

    public IntBuffer put(int index, int[] src) {
        return put(index, src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return backing != null && !isReadOnly();
    }

    @Override
    public final int[] array() {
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
    public IntBuffer position(int newPosition) { super.position(newPosition); return this; }

    @Override
    public IntBuffer limit(int newLimit) { super.limit(newLimit); return this; }

    @Override
    public IntBuffer mark() { super.mark(); return this; }

    @Override
    public IntBuffer reset() { super.reset(); return this; }

    @Override
    public IntBuffer clear() { super.clear(); return this; }

    @Override
    public IntBuffer flip() { super.flip(); return this; }

    @Override
    public IntBuffer rewind() { super.rewind(); return this; }

    public abstract IntBuffer compact();

    public abstract ByteOrder order();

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
        for (int i = limit() - 1; i >= p; i--) h = 31 * h + get(i);
        return h;
    }

    @Override
    public boolean equals(Object ob) {
        if (this == ob) return true;
        if (!(ob instanceof IntBuffer that)) return false;
        int rem = remaining();
        if (rem != that.remaining()) return false;
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < rem; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return false;
        }
        return true;
    }

    @Override
    public int compareTo(IntBuffer that) {
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            int cmp = Integer.compare(get(p1 + i), that.get(p2 + i));
            if (cmp != 0) return cmp;
        }
        return remaining() - that.remaining();
    }

    public int mismatch(IntBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return i;
        }
        return remaining() != that.remaining() ? n : -1;
    }

    static final class ArrayIntBuffer extends IntBuffer {
        private final boolean readOnly;

        ArrayIntBuffer(int[] buf, int mark, int pos, int lim, int cap, int off, boolean readOnly) {
            super(mark, pos, lim, cap, buf, off);
            this.readOnly = readOnly;
        }

        @Override
        public IntBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ArrayIntBuffer(backing, -1, 0, rem, rem, baseOffset + pos, readOnly);
        }

        @Override
        public IntBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ArrayIntBuffer(backing, -1, 0, length, length, baseOffset + index, readOnly);
        }

        @Override
        public IntBuffer duplicate() {
            return new ArrayIntBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, readOnly);
        }

        @Override
        public IntBuffer asReadOnlyBuffer() {
            return new ArrayIntBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, true);
        }

        @Override
        public int get() {
            return backing[baseOffset + nextGetIndex()];
        }

        @Override
        public int get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return backing[baseOffset + index];
        }

        @Override
        public IntBuffer put(int v) {
            if (readOnly) throw new ReadOnlyBufferException();
            backing[baseOffset + nextPutIndex()] = v;
            return this;
        }

        @Override
        public IntBuffer put(int index, int v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            backing[baseOffset + index] = v;
            return this;
        }

        @Override
        public IntBuffer compact() {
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

    static final class ByteViewIntBuffer extends IntBuffer {
        private final byte[] bytes;
        private final int byteStart;
        private final boolean bigEndian;
        private final boolean direct;
        private final boolean readOnly;

        ByteViewIntBuffer(byte[] bytes, int byteStart, int mark, int pos, int lim, int cap,
                          boolean bigEndian, boolean direct, boolean readOnly) {
            super(mark, pos, lim, cap);
            this.bytes = bytes;
            this.byteStart = byteStart;
            this.bigEndian = bigEndian;
            this.direct = direct;
            this.readOnly = readOnly;
        }

        @Override
        public IntBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ByteViewIntBuffer(bytes, byteStart + (pos << 2), -1, 0, rem, rem, bigEndian, direct, readOnly);
        }

        @Override
        public IntBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ByteViewIntBuffer(bytes, byteStart + (index << 2), -1, 0, length, length, bigEndian, direct, readOnly);
        }

        @Override
        public IntBuffer duplicate() {
            return new ByteViewIntBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, readOnly);
        }

        @Override
        public IntBuffer asReadOnlyBuffer() {
            return new ByteViewIntBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, true);
        }

        @Override
        public int get() {
            return ByteBuffer.readInt(bytes, byteStart + (nextGetIndex() << 2), bigEndian);
        }

        @Override
        public int get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return ByteBuffer.readInt(bytes, byteStart + (index << 2), bigEndian);
        }

        @Override
        public IntBuffer put(int v) {
            if (readOnly) throw new ReadOnlyBufferException();
            ByteBuffer.writeInt(bytes, byteStart + (nextPutIndex() << 2), v, bigEndian);
            return this;
        }

        @Override
        public IntBuffer put(int index, int v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            ByteBuffer.writeInt(bytes, byteStart + (index << 2), v, bigEndian);
            return this;
        }

        @Override
        public IntBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(bytes, byteStart + (pos << 2), bytes, byteStart, rem << 2);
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
