package java.nio;

import java.util.Objects;

/**
 * The model of java.nio.FloatBuffer: heap arrays, read-only wrappers, and ByteBuffer views.
 * NaN values compare equal to NaN and -0.0f compares equal to +0.0f per the Buffer specification.
 */
public abstract class FloatBuffer extends Buffer implements Comparable<FloatBuffer> {
    final float[] backing;
    final int baseOffset;

    FloatBuffer(int mark, int pos, int lim, int cap, float[] backing, int baseOffset) {
        super(mark, pos, lim, cap);
        this.backing = backing;
        this.baseOffset = baseOffset;
    }

    FloatBuffer(int mark, int pos, int lim, int cap) {
        this(mark, pos, lim, cap, null, 0);
    }

    public static FloatBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new ArrayFloatBuffer(new float[capacity], -1, 0, capacity, capacity, 0, false);
    }

    public static FloatBuffer wrap(float[] array, int offset, int length) {
        try {
            return new ArrayFloatBuffer(array, -1, offset, offset + length, array.length, 0, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static FloatBuffer wrap(float[] array) {
        return wrap(array, 0, array.length);
    }

    @Override
    public abstract FloatBuffer slice();

    @Override
    public abstract FloatBuffer slice(int index, int length);

    @Override
    public abstract FloatBuffer duplicate();

    public abstract FloatBuffer asReadOnlyBuffer();

    public abstract float get();

    public abstract FloatBuffer put(float f);

    public abstract float get(int index);

    public abstract FloatBuffer put(int index, float f);

    public FloatBuffer get(float[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        if (length > remaining()) throw new BufferUnderflowException();
        for (int i = 0; i < length; i++) dst[offset + i] = get();
        return this;
    }

    public FloatBuffer get(float[] dst) {
        return get(dst, 0, dst.length);
    }

    public FloatBuffer get(int index, float[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        for (int i = 0; i < length; i++) dst[offset + i] = get(index + i);
        return this;
    }

    public FloatBuffer get(int index, float[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public FloatBuffer put(FloatBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < n; i++) put(src.get());
        return this;
    }

    public FloatBuffer put(int index, FloatBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        if (src == this) {
            float[] tmp = new float[length];
            for (int i = 0; i < length; i++) tmp[i] = src.get(offset + i);
            for (int i = 0; i < length; i++) put(index + i, tmp[i]);
        } else {
            for (int i = 0; i < length; i++) put(index + i, src.get(offset + i));
        }
        return this;
    }

    public FloatBuffer put(float[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        if (length > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < length; i++) put(src[offset + i]);
        return this;
    }

    public final FloatBuffer put(float[] src) {
        return put(src, 0, src.length);
    }

    public FloatBuffer put(int index, float[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        for (int i = 0; i < length; i++) put(index + i, src[offset + i]);
        return this;
    }

    public FloatBuffer put(int index, float[] src) {
        return put(index, src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return backing != null && !isReadOnly();
    }

    @Override
    public final float[] array() {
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
    public FloatBuffer position(int newPosition) { super.position(newPosition); return this; }

    @Override
    public FloatBuffer limit(int newLimit) { super.limit(newLimit); return this; }

    @Override
    public FloatBuffer mark() { super.mark(); return this; }

    @Override
    public FloatBuffer reset() { super.reset(); return this; }

    @Override
    public FloatBuffer clear() { super.clear(); return this; }

    @Override
    public FloatBuffer flip() { super.flip(); return this; }

    @Override
    public FloatBuffer rewind() { super.rewind(); return this; }

    public abstract FloatBuffer compact();

    public abstract ByteOrder order();

    private static boolean sameFloat(float a, float b) {
        return a == b || (Float.isNaN(a) && Float.isNaN(b));
    }

    private static int cmpFloat(float a, float b) {
        if (a < b) return -1;
        if (a > b) return 1;
        if (a == b) return 0;
        if (Float.isNaN(a)) return Float.isNaN(b) ? 0 : 1;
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
        if (!(ob instanceof FloatBuffer that)) return false;
        int rem = remaining();
        if (rem != that.remaining()) return false;
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < rem; i++) {
            if (!sameFloat(get(p1 + i), that.get(p2 + i))) return false;
        }
        return true;
    }

    @Override
    public int compareTo(FloatBuffer that) {
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            int cmp = cmpFloat(get(p1 + i), that.get(p2 + i));
            if (cmp != 0) return cmp;
        }
        return remaining() - that.remaining();
    }

    public int mismatch(FloatBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (!sameFloat(get(p1 + i), that.get(p2 + i))) return i;
        }
        return remaining() != that.remaining() ? n : -1;
    }

    static final class ArrayFloatBuffer extends FloatBuffer {
        private final boolean readOnly;

        ArrayFloatBuffer(float[] buf, int mark, int pos, int lim, int cap, int off, boolean readOnly) {
            super(mark, pos, lim, cap, buf, off);
            this.readOnly = readOnly;
        }

        @Override
        public FloatBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ArrayFloatBuffer(backing, -1, 0, rem, rem, baseOffset + pos, readOnly);
        }

        @Override
        public FloatBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ArrayFloatBuffer(backing, -1, 0, length, length, baseOffset + index, readOnly);
        }

        @Override
        public FloatBuffer duplicate() {
            return new ArrayFloatBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, readOnly);
        }

        @Override
        public FloatBuffer asReadOnlyBuffer() {
            return new ArrayFloatBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, true);
        }

        @Override
        public float get() {
            return backing[baseOffset + nextGetIndex()];
        }

        @Override
        public float get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return backing[baseOffset + index];
        }

        @Override
        public FloatBuffer put(float v) {
            if (readOnly) throw new ReadOnlyBufferException();
            backing[baseOffset + nextPutIndex()] = v;
            return this;
        }

        @Override
        public FloatBuffer put(int index, float v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            backing[baseOffset + index] = v;
            return this;
        }

        @Override
        public FloatBuffer compact() {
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

    static final class ByteViewFloatBuffer extends FloatBuffer {
        private final byte[] bytes;
        private final int byteStart;
        private final boolean bigEndian;
        private final boolean direct;
        private final boolean readOnly;

        ByteViewFloatBuffer(byte[] bytes, int byteStart, int mark, int pos, int lim, int cap,
                            boolean bigEndian, boolean direct, boolean readOnly) {
            super(mark, pos, lim, cap);
            this.bytes = bytes;
            this.byteStart = byteStart;
            this.bigEndian = bigEndian;
            this.direct = direct;
            this.readOnly = readOnly;
        }

        @Override
        public FloatBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ByteViewFloatBuffer(bytes, byteStart + (pos << 2), -1, 0, rem, rem, bigEndian, direct, readOnly);
        }

        @Override
        public FloatBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ByteViewFloatBuffer(bytes, byteStart + (index << 2), -1, 0, length, length, bigEndian, direct, readOnly);
        }

        @Override
        public FloatBuffer duplicate() {
            return new ByteViewFloatBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, readOnly);
        }

        @Override
        public FloatBuffer asReadOnlyBuffer() {
            return new ByteViewFloatBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, true);
        }

        @Override
        public float get() {
            return Float.intBitsToFloat(ByteBuffer.readInt(bytes, byteStart + (nextGetIndex() << 2), bigEndian));
        }

        @Override
        public float get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return Float.intBitsToFloat(ByteBuffer.readInt(bytes, byteStart + (index << 2), bigEndian));
        }

        @Override
        public FloatBuffer put(float v) {
            if (readOnly) throw new ReadOnlyBufferException();
            ByteBuffer.writeInt(bytes, byteStart + (nextPutIndex() << 2), Float.floatToRawIntBits(v), bigEndian);
            return this;
        }

        @Override
        public FloatBuffer put(int index, float v) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            ByteBuffer.writeInt(bytes, byteStart + (index << 2), Float.floatToRawIntBits(v), bigEndian);
            return this;
        }

        @Override
        public FloatBuffer compact() {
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
