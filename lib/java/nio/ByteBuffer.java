package java.nio;

import java.util.Objects;

/**
 * The model of java.nio.ByteBuffer: heap, direct (heap-backed reporting isDirect()==true), and
 * read-only byte buffers with ByteOrder, typed primitive accessors, and typed view buffers.
 */
public abstract class ByteBuffer extends Buffer implements Comparable<ByteBuffer> {
    final byte[] hb;
    final int offset;
    boolean bigEndian = true;

    ByteBuffer(int mark, int pos, int lim, int cap, byte[] hb, int offset) {
        super(mark, pos, lim, cap);
        this.hb = hb;
        this.offset = offset;
    }

    public static ByteBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new HeapByteBuffer(new byte[capacity], -1, 0, capacity, capacity, 0, false, false);
    }

    public static ByteBuffer allocateDirect(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new HeapByteBuffer(new byte[capacity], -1, 0, capacity, capacity, 0, true, false);
    }

    public static ByteBuffer wrap(byte[] array, int offset, int length) {
        try {
            return new HeapByteBuffer(array, -1, offset, offset + length, array.length, 0, false, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static ByteBuffer wrap(byte[] array) {
        return wrap(array, 0, array.length);
    }

    @Override
    public abstract ByteBuffer slice();

    @Override
    public abstract ByteBuffer slice(int index, int length);

    @Override
    public abstract ByteBuffer duplicate();

    public abstract ByteBuffer asReadOnlyBuffer();

    public abstract byte get();

    public abstract ByteBuffer put(byte b);

    public abstract byte get(int index);

    public abstract ByteBuffer put(int index, byte b);

    public ByteBuffer get(byte[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        int pos = position();
        if (length > limit() - pos) throw new BufferUnderflowException();
        System.arraycopy(hb, this.offset + pos, dst, offset, length);
        position(pos + length);
        return this;
    }

    public ByteBuffer get(byte[] dst) {
        return get(dst, 0, dst.length);
    }

    public ByteBuffer get(int index, byte[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        System.arraycopy(hb, this.offset + index, dst, offset, length);
        return this;
    }

    public ByteBuffer get(int index, byte[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public ByteBuffer put(ByteBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        int srcPos = src.position();
        int dstPos = position();
        System.arraycopy(src.hb, src.offset + srcPos, hb, this.offset + dstPos, n);
        src.position(srcPos + n);
        position(dstPos + n);
        return this;
    }

    public ByteBuffer put(int index, ByteBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        System.arraycopy(src.hb, src.offset + offset, hb, this.offset + index, length);
        return this;
    }

    public ByteBuffer put(byte[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        int pos = position();
        if (length > limit() - pos) throw new BufferOverflowException();
        System.arraycopy(src, offset, hb, this.offset + pos, length);
        position(pos + length);
        return this;
    }

    public final ByteBuffer put(byte[] src) {
        return put(src, 0, src.length);
    }

    public ByteBuffer put(int index, byte[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        System.arraycopy(src, offset, hb, this.offset + index, length);
        return this;
    }

    public ByteBuffer put(int index, byte[] src) {
        return put(index, src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return hb != null && !isDirect() && !isReadOnly();
    }

    @Override
    public final byte[] array() {
        if (hb == null || isDirect()) throw new UnsupportedOperationException();
        if (isReadOnly()) throw new ReadOnlyBufferException();
        return hb;
    }

    @Override
    public final int arrayOffset() {
        if (hb == null || isDirect()) throw new UnsupportedOperationException();
        if (isReadOnly()) throw new ReadOnlyBufferException();
        return offset;
    }

    @Override
    public ByteBuffer position(int newPosition) {
        super.position(newPosition);
        return this;
    }

    @Override
    public ByteBuffer limit(int newLimit) {
        super.limit(newLimit);
        return this;
    }

    @Override
    public ByteBuffer mark() {
        super.mark();
        return this;
    }

    @Override
    public ByteBuffer reset() {
        super.reset();
        return this;
    }

    @Override
    public ByteBuffer clear() {
        super.clear();
        return this;
    }

    @Override
    public ByteBuffer flip() {
        super.flip();
        return this;
    }

    @Override
    public ByteBuffer rewind() {
        super.rewind();
        return this;
    }

    public abstract ByteBuffer compact();

    public final ByteOrder order() {
        return bigEndian ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
    }

    public final ByteBuffer order(ByteOrder bo) {
        bigEndian = (bo == ByteOrder.BIG_ENDIAN);
        return this;
    }

    public abstract char getChar();

    public abstract ByteBuffer putChar(char value);

    public abstract char getChar(int index);

    public abstract ByteBuffer putChar(int index, char value);

    public abstract CharBuffer asCharBuffer();

    public abstract short getShort();

    public abstract ByteBuffer putShort(short value);

    public abstract short getShort(int index);

    public abstract ByteBuffer putShort(int index, short value);

    public abstract ShortBuffer asShortBuffer();

    public abstract int getInt();

    public abstract ByteBuffer putInt(int value);

    public abstract int getInt(int index);

    public abstract ByteBuffer putInt(int index, int value);

    public abstract IntBuffer asIntBuffer();

    public abstract long getLong();

    public abstract ByteBuffer putLong(long value);

    public abstract long getLong(int index);

    public abstract ByteBuffer putLong(int index, long value);

    public abstract LongBuffer asLongBuffer();

    public abstract float getFloat();

    public abstract ByteBuffer putFloat(float value);

    public abstract float getFloat(int index);

    public abstract ByteBuffer putFloat(int index, float value);

    public abstract FloatBuffer asFloatBuffer();

    public abstract double getDouble();

    public abstract ByteBuffer putDouble(double value);

    public abstract double getDouble(int index);

    public abstract ByteBuffer putDouble(int index, double value);

    public abstract DoubleBuffer asDoubleBuffer();

    public int mismatch(ByteBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return i;
        }
        return remaining() != that.remaining() ? n : -1;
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
        if (!(ob instanceof ByteBuffer that)) return false;
        int thisRem = this.limit() - this.position();
        int thatRem = that.limit() - that.position();
        if (thisRem < 0 || thisRem != thatRem) return false;
        for (int i = 0; i < thisRem; i++) {
            if (this.get(this.position() + i) != that.get(that.position() + i)) return false;
        }
        return true;
    }

    @Override
    public int compareTo(ByteBuffer that) {
        int thisPos = this.position(), thisRem = this.limit() - thisPos;
        int thatPos = that.position(), thatRem = that.limit() - thatPos;
        int length = Math.min(thisRem, thatRem);
        if (length < 0) return -1;
        for (int i = 0; i < length; i++) {
            int c = Byte.compare(this.get(thisPos + i), that.get(thatPos + i));
            if (c != 0) return c;
        }
        return thisRem - thatRem;
    }

    static short readShort(byte[] arr, int at, boolean be) {
        int b0 = arr[at] & 0xFF, b1 = arr[at + 1] & 0xFF;
        return be ? (short) ((b0 << 8) | b1) : (short) ((b1 << 8) | b0);
    }

    static void writeShort(byte[] arr, int at, short v, boolean be) {
        if (be) {
            arr[at] = (byte) (v >>> 8);
            arr[at + 1] = (byte) v;
        } else {
            arr[at] = (byte) v;
            arr[at + 1] = (byte) (v >>> 8);
        }
    }

    static int readInt(byte[] arr, int at, boolean be) {
        int b0 = arr[at] & 0xFF, b1 = arr[at + 1] & 0xFF, b2 = arr[at + 2] & 0xFF, b3 = arr[at + 3] & 0xFF;
        return be ? ((b0 << 24) | (b1 << 16) | (b2 << 8) | b3)
                : ((b3 << 24) | (b2 << 16) | (b1 << 8) | b0);
    }

    static void writeInt(byte[] arr, int at, int v, boolean be) {
        if (be) {
            arr[at] = (byte) (v >>> 24);
            arr[at + 1] = (byte) (v >>> 16);
            arr[at + 2] = (byte) (v >>> 8);
            arr[at + 3] = (byte) v;
        } else {
            arr[at] = (byte) v;
            arr[at + 1] = (byte) (v >>> 8);
            arr[at + 2] = (byte) (v >>> 16);
            arr[at + 3] = (byte) (v >>> 24);
        }
    }

    static long readLong(byte[] arr, int at, boolean be) {
        if (be) {
            return ((long) readInt(arr, at, true) << 32) | (readInt(arr, at + 4, true) & 0xFFFFFFFFL);
        }
        return ((long) readInt(arr, at + 4, false) << 32) | (readInt(arr, at, false) & 0xFFFFFFFFL);
    }

    public final int alignmentOffset(int index, int unitSize) {
        if (index < 0) throw new IllegalArgumentException("Index less than zero: " + index);
        if (unitSize < 1 || (unitSize & (unitSize - 1)) != 0) {
            throw new IllegalArgumentException("Unit size not a power of two: " + unitSize);
        }
        if (unitSize > 8 && !isDirect()) {
            throw new UnsupportedOperationException("Unit size unsupported for non-direct buffers: " + unitSize);
        }
        return (this.offset + index) & (unitSize - 1);
    }

    public final ByteBuffer alignedSlice(int unitSize) {
        int pos = position();
        int lim = limit();
        int posMod = alignmentOffset(pos, unitSize);
        int limMod = alignmentOffset(lim, unitSize);
        int alignedPos = posMod > 0 ? pos + (unitSize - posMod) : pos;
        int alignedLim = lim - limMod;
        if (alignedPos > lim || alignedLim < pos) {
            alignedPos = alignedLim = pos;
        }
        return slice(alignedPos, alignedLim - alignedPos);
    }

    static void writeLong(byte[] arr, int at, long v, boolean be) {
        if (be) {
            writeInt(arr, at, (int) (v >>> 32), true);
            writeInt(arr, at + 4, (int) v, true);
        } else {
            writeInt(arr, at, (int) v, false);
            writeInt(arr, at + 4, (int) (v >>> 32), false);
        }
    }
}
