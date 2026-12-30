package java.nio;

import java.util.Objects;

/** The model of java.nio.ShortBuffer: heap arrays, read-only wrappers, and ByteBuffer views. */
public abstract class ShortBuffer extends Buffer implements Comparable<ShortBuffer> {
    final short[] backing;
    final int baseOffset;

    ShortBuffer(int mark, int pos, int lim, int cap, short[] backing, int baseOffset) {
        super(mark, pos, lim, cap);
        this.backing = backing;
        this.baseOffset = baseOffset;
    }

    ShortBuffer(int mark, int pos, int lim, int cap) {
        this(mark, pos, lim, cap, null, 0);
    }

    public static ShortBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new ArrayShortBuffer(new short[capacity], -1, 0, capacity, capacity, 0, false);
    }

    public static ShortBuffer wrap(short[] array, int offset, int length) {
        try {
            return new ArrayShortBuffer(array, -1, offset, offset + length, array.length, 0, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static ShortBuffer wrap(short[] array) {
        return wrap(array, 0, array.length);
    }

    @Override
    public abstract ShortBuffer slice();

    @Override
    public abstract ShortBuffer slice(int index, int length);

    @Override
    public abstract ShortBuffer duplicate();

    public abstract ShortBuffer asReadOnlyBuffer();

    public abstract short get();

    public abstract ShortBuffer put(short s);

    public abstract short get(int index);

    public abstract ShortBuffer put(int index, short s);

    public ShortBuffer get(short[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        if (length > remaining()) throw new BufferUnderflowException();
        for (int i = 0; i < length; i++) dst[offset + i] = get();
        return this;
    }

    public ShortBuffer get(short[] dst) {
        return get(dst, 0, dst.length);
    }

    public ShortBuffer get(int index, short[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        for (int i = 0; i < length; i++) dst[offset + i] = get(index + i);
        return this;
    }

    public ShortBuffer get(int index, short[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public ShortBuffer put(ShortBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < n; i++) put(src.get());
        return this;
    }

    public ShortBuffer put(int index, ShortBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        if (src == this) {
            short[] tmp = new short[length];
            for (int i = 0; i < length; i++) tmp[i] = src.get(offset + i);
            for (int i = 0; i < length; i++) put(index + i, tmp[i]);
        } else {
            for (int i = 0; i < length; i++) put(index + i, src.get(offset + i));
        }
        return this;
    }

    public ShortBuffer put(short[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        if (length > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < length; i++) put(src[offset + i]);
        return this;
    }

    public final ShortBuffer put(short[] src) {
        return put(src, 0, src.length);
    }

    public ShortBuffer put(int index, short[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        for (int i = 0; i < length; i++) put(index + i, src[offset + i]);
        return this;
    }

    public ShortBuffer put(int index, short[] src) {
        return put(index, src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return backing != null && !isReadOnly();
    }

    @Override
    public final short[] array() {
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
    public ShortBuffer position(int newPosition) { super.position(newPosition); return this; }

    @Override
    public ShortBuffer limit(int newLimit) { super.limit(newLimit); return this; }

    @Override
    public ShortBuffer mark() { super.mark(); return this; }

    @Override
    public ShortBuffer reset() { super.reset(); return this; }

    @Override
    public ShortBuffer clear() { super.clear(); return this; }

    @Override
    public ShortBuffer flip() { super.flip(); return this; }

    @Override
    public ShortBuffer rewind() { super.rewind(); return this; }

    public abstract ShortBuffer compact();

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
        for (int i = limit() - 1; i >= p; i--) h = 31 * h + (int) get(i);
        return h;
    }

    @Override
    public boolean equals(Object ob) {
        if (this == ob) return true;
        if (!(ob instanceof ShortBuffer that)) return false;
        int rem = remaining();
        if (rem != that.remaining()) return false;
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < rem; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return false;
        }
        return true;
    }

    @Override
    public int compareTo(ShortBuffer that) {
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            int cmp = Short.compare(get(p1 + i), that.get(p2 + i));
            if (cmp != 0) return cmp;
        }
        return remaining() - that.remaining();
    }

    public int mismatch(ShortBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return i;
        }
        return remaining() != that.remaining() ? n : -1;
    }

    static final class ArrayShortBuffer extends ShortBuffer {
        private final boolean readOnly;

        ArrayShortBuffer(short[] buf, int mark, int pos, int lim, int cap, int off, boolean readOnly) {
            super(mark, pos, lim, cap, buf, off);
            this.readOnly = readOnly;
        }

        @Override
        public ShortBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ArrayShortBuffer(backing, -1, 0, rem, rem, baseOffset + pos, readOnly);
        }

        @Override
        public ShortBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ArrayShortBuffer(backing, -1, 0, length, length, baseOffset + index, readOnly);
        }

        @Override
        public ShortBuffer duplicate() {
            return new ArrayShortBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, readOnly);
        }

        @Override
        public ShortBuffer asReadOnlyBuffer() {
            return new ArrayShortBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, true);
        }

        @Override
        public short get() {
            return backing[baseOffset + nextGetIndex()];
        }

        @Override
        public short get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return backing[baseOffset + index];
        }

        @Override
        public ShortBuffer put(short s) {
            if (readOnly) throw new ReadOnlyBufferException();
            backing[baseOffset + nextPutIndex()] = s;
            return this;
        }

        @Override
        public ShortBuffer put(int index, short s) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            backing[baseOffset + index] = s;
            return this;
        }

        @Override
        public ShortBuffer compact() {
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

    static final class ByteViewShortBuffer extends ShortBuffer {
        private final byte[] bytes;
        private final int byteStart;
        private final boolean bigEndian;
        private final boolean direct;
        private final boolean readOnly;

        ByteViewShortBuffer(byte[] bytes, int byteStart, int mark, int pos, int lim, int cap,
                            boolean bigEndian, boolean direct, boolean readOnly) {
            super(mark, pos, lim, cap);
            this.bytes = bytes;
            this.byteStart = byteStart;
            this.bigEndian = bigEndian;
            this.direct = direct;
            this.readOnly = readOnly;
        }

        @Override
        public ShortBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ByteViewShortBuffer(bytes, byteStart + (pos << 1), -1, 0, rem, rem, bigEndian, direct, readOnly);
        }

        @Override
        public ShortBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ByteViewShortBuffer(bytes, byteStart + (index << 1), -1, 0, length, length, bigEndian, direct, readOnly);
        }

        @Override
        public ShortBuffer duplicate() {
            return new ByteViewShortBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, readOnly);
        }

        @Override
        public ShortBuffer asReadOnlyBuffer() {
            return new ByteViewShortBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, true);
        }

        @Override
        public short get() {
            return ByteBuffer.readShort(bytes, byteStart + (nextGetIndex() << 1), bigEndian);
        }

        @Override
        public short get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return ByteBuffer.readShort(bytes, byteStart + (index << 1), bigEndian);
        }

        @Override
        public ShortBuffer put(short s) {
            if (readOnly) throw new ReadOnlyBufferException();
            ByteBuffer.writeShort(bytes, byteStart + (nextPutIndex() << 1), s, bigEndian);
            return this;
        }

        @Override
        public ShortBuffer put(int index, short s) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            ByteBuffer.writeShort(bytes, byteStart + (index << 1), s, bigEndian);
            return this;
        }

        @Override
        public ShortBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(bytes, byteStart + (pos << 1), bytes, byteStart, rem << 1);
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
