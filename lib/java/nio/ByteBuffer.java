package java.nio;

/**
 * The model of java.nio.ByteBuffer: bytes in an array (HeapByteBuffer), as the Java SE API specifies them: allocated or
 * wrapping an array, read and written at the position or at an index, duplicated or sliced over the same array; equal
 * to another with the same remaining bytes, and compared by them; the exceptions the JDK's. Not modelled: direct and
 * read-only buffers, byte order, and the getters and views of other types (getInt, asIntBuffer...).
 */
public abstract class ByteBuffer extends Buffer implements Comparable<ByteBuffer> {
    final byte[] hb;
    final int offset;

    ByteBuffer(int mark, int pos, int lim, int cap, byte[] hb, int offset) {
        super(mark, pos, lim, cap);
        this.hb = hb;
        this.offset = offset;
    }

    public static ByteBuffer allocate(int capacity) {
        if (capacity < 0) throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        return new HeapByteBuffer(new byte[capacity], -1, 0, capacity, capacity, 0);
    }

    /** The JDK's: an offset or a length outside the array, an IndexOutOfBoundsException without a message. */
    public static ByteBuffer wrap(byte[] array, int offset, int length) {
        try {
            return new HeapByteBuffer(array, -1, offset, offset + length, array.length, 0);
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
    public abstract ByteBuffer duplicate();

    public abstract byte get();

    public abstract ByteBuffer put(byte b);

    public abstract byte get(int index);

    public abstract ByteBuffer put(int index, byte b);

    public ByteBuffer get(byte[] dst, int offset, int length) {
        java.util.Objects.checkFromIndexSize(offset, length, dst.length);
        int pos = position();
        if (length > limit() - pos) throw new BufferUnderflowException();
        System.arraycopy(hb, this.offset + pos, dst, offset, length);
        position(pos + length);
        return this;
    }

    public ByteBuffer get(byte[] dst) {
        return get(dst, 0, dst.length);
    }

    public ByteBuffer put(byte[] src, int offset, int length) {
        java.util.Objects.checkFromIndexSize(offset, length, src.length);
        int pos = position();
        if (length > limit() - pos) throw new BufferOverflowException();
        System.arraycopy(src, offset, hb, this.offset + pos, length);
        position(pos + length);
        return this;
    }

    public final ByteBuffer put(byte[] src) {
        return put(src, 0, src.length);
    }

    @Override
    public final boolean hasArray() {
        return hb != null && !isReadOnly();
    }

    @Override
    public final byte[] array() {
        if (hb == null) throw new UnsupportedOperationException();
        if (isReadOnly()) throw new ReadOnlyBufferException();
        return hb;
    }

    @Override
    public final int arrayOffset() {
        if (hb == null) throw new UnsupportedOperationException();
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

    @Override
    public String toString() {
        return getClass().getName().concat("[pos=").concat(Integer.toString(position())).concat(" lim=").concat(Integer.toString(limit())).concat(" cap=")
                .concat(Integer.toString(capacity())).concat("]");
    }

    @Override
    public int hashCode() {
        int h = 1;
        int p = position();
        for (int i = limit() - 1; i >= p; i--) h = 31 * h + (int) get(i);
        return h;
    }

    /** The JDK's: another byte buffer with as many bytes remaining, each the same. */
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

    /** The JDK's: the remaining bytes as signed bytes, then how many remain. */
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
}
