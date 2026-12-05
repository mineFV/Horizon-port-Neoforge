package java.nio;

/** The model of java.nio.HeapByteBuffer: a ByteBuffer over an array of the heap, its class's name the JDK's. */
class HeapByteBuffer extends ByteBuffer {
    HeapByteBuffer(byte[] buf, int mark, int pos, int lim, int cap, int off) {
        super(mark, pos, lim, cap, buf, off);
    }

    @Override
    public ByteBuffer slice() {
        int pos = position(), lim = limit();
        int rem = pos <= lim ? lim - pos : 0;
        return new HeapByteBuffer(hb, -1, 0, rem, rem, pos + offset);
    }

    @Override
    public ByteBuffer duplicate() {
        return new HeapByteBuffer(hb, markValue(), position(), limit(), capacity(), offset);
    }

    @Override
    public byte get() {
        return hb[offset + nextGetIndex()];
    }

    /** The JDK's: an index outside the limit, an IndexOutOfBoundsException without a message. */
    @Override
    public byte get(int i) {
        return hb[offset + checked(i)];
    }

    @Override
    public ByteBuffer put(byte x) {
        hb[offset + nextPutIndex()] = x;
        return this;
    }

    @Override
    public ByteBuffer put(int i, byte x) {
        hb[offset + checked(i)] = x;
        return this;
    }

    private int checked(int i) {
        if (i < 0 || i >= limit) throw new IndexOutOfBoundsException();
        return i;
    }

    @Override
    public boolean isDirect() {
        return false;
    }

    @Override
    public boolean isReadOnly() {
        return false;
    }
}
