package java.nio;

import java.util.Objects;

/**
 * The model of java.nio.HeapByteBuffer: backs heap, direct (heap-backed reporting isDirect()==true),
 * and read-only ByteBuffers, their slices, duplicates, typed accessors, and typed view buffers.
 */
class HeapByteBuffer extends ByteBuffer {
    private final boolean direct;
    private final boolean readOnly;

    HeapByteBuffer(byte[] buf, int mark, int pos, int lim, int cap, int off) {
        this(buf, mark, pos, lim, cap, off, false, false);
    }

    HeapByteBuffer(byte[] buf, int mark, int pos, int lim, int cap, int off, boolean direct, boolean readOnly) {
        super(mark, pos, lim, cap, buf, off);
        this.direct = direct;
        this.readOnly = readOnly;
    }

    @Override
    public ByteBuffer slice() {
        int pos = position(), lim = limit();
        int rem = pos <= lim ? lim - pos : 0;
        return new HeapByteBuffer(hb, -1, 0, rem, rem, pos + offset, direct, readOnly);
    }

    @Override
    public ByteBuffer slice(int index, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        return new HeapByteBuffer(hb, -1, 0, length, length, index + offset, direct, readOnly);
    }

    @Override
    public ByteBuffer duplicate() {
        return new HeapByteBuffer(hb, markValue(), position(), limit(), capacity(), offset, direct, readOnly);
    }

    @Override
    public ByteBuffer asReadOnlyBuffer() {
        return new HeapByteBuffer(hb, markValue(), position(), limit(), capacity(), offset, direct, true);
    }

    private int checked(int i, int width) {
        if (i < 0 || i > limit - width) throw new IndexOutOfBoundsException();
        return i;
    }

    private void requireWritable() {
        if (readOnly) throw new ReadOnlyBufferException();
    }

    @Override
    public byte get() {
        return hb[offset + nextGetIndex()];
    }

    @Override
    public byte get(int i) {
        return hb[offset + checked(i, 1)];
    }

    @Override
    public ByteBuffer put(byte x) {
        requireWritable();
        hb[offset + nextPutIndex()] = x;
        return this;
    }

    @Override
    public ByteBuffer put(int i, byte x) {
        requireWritable();
        hb[offset + checked(i, 1)] = x;
        return this;
    }

    @Override
    public ByteBuffer compact() {
        requireWritable();
        int pos = position(), lim = limit(), rem = lim - pos;
        System.arraycopy(hb, offset + pos, hb, offset, rem);
        position(rem);
        limit(capacity());
        mark = -1;
        return this;
    }

    @Override
    public boolean isDirect() {
        return direct;
    }

    @Override
    public boolean isReadOnly() {
        return readOnly;
    }

    @Override
    public char getChar() {
        return (char) readShort(hb, offset + nextGetIndex(2), bigEndian);
    }

    @Override
    public char getChar(int index) {
        return (char) readShort(hb, offset + checked(index, 2), bigEndian);
    }

    @Override
    public ByteBuffer putChar(char value) {
        requireWritable();
        writeShort(hb, offset + nextPutIndex(2), (short) value, bigEndian);
        return this;
    }

    @Override
    public ByteBuffer putChar(int index, char value) {
        requireWritable();
        writeShort(hb, offset + checked(index, 2), (short) value, bigEndian);
        return this;
    }

    @Override
    public CharBuffer asCharBuffer() {
        int pos = position();
        int size = remaining() >>> 1;
        return new CharBuffer.ByteViewCharBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }

    @Override
    public short getShort() {
        return readShort(hb, offset + nextGetIndex(2), bigEndian);
    }

    @Override
    public short getShort(int index) {
        return readShort(hb, offset + checked(index, 2), bigEndian);
    }

    @Override
    public ByteBuffer putShort(short value) {
        requireWritable();
        writeShort(hb, offset + nextPutIndex(2), value, bigEndian);
        return this;
    }

    @Override
    public ByteBuffer putShort(int index, short value) {
        requireWritable();
        writeShort(hb, offset + checked(index, 2), value, bigEndian);
        return this;
    }

    @Override
    public ShortBuffer asShortBuffer() {
        int pos = position();
        int size = remaining() >>> 1;
        return new ShortBuffer.ByteViewShortBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }

    @Override
    public int getInt() {
        return readInt(hb, offset + nextGetIndex(4), bigEndian);
    }

    @Override
    public int getInt(int index) {
        return readInt(hb, offset + checked(index, 4), bigEndian);
    }

    @Override
    public ByteBuffer putInt(int value) {
        requireWritable();
        writeInt(hb, offset + nextPutIndex(4), value, bigEndian);
        return this;
    }

    @Override
    public ByteBuffer putInt(int index, int value) {
        requireWritable();
        writeInt(hb, offset + checked(index, 4), value, bigEndian);
        return this;
    }

    @Override
    public IntBuffer asIntBuffer() {
        int pos = position();
        int size = remaining() >>> 2;
        return new IntBuffer.ByteViewIntBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }

    @Override
    public long getLong() {
        return readLong(hb, offset + nextGetIndex(8), bigEndian);
    }

    @Override
    public long getLong(int index) {
        return readLong(hb, offset + checked(index, 8), bigEndian);
    }

    @Override
    public ByteBuffer putLong(long value) {
        requireWritable();
        writeLong(hb, offset + nextPutIndex(8), value, bigEndian);
        return this;
    }

    @Override
    public ByteBuffer putLong(int index, long value) {
        requireWritable();
        writeLong(hb, offset + checked(index, 8), value, bigEndian);
        return this;
    }

    @Override
    public LongBuffer asLongBuffer() {
        int pos = position();
        int size = remaining() >>> 3;
        return new LongBuffer.ByteViewLongBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }

    @Override
    public float getFloat() {
        return Float.intBitsToFloat(getInt());
    }

    @Override
    public float getFloat(int index) {
        return Float.intBitsToFloat(getInt(index));
    }

    @Override
    public ByteBuffer putFloat(float value) {
        return putInt(Float.floatToRawIntBits(value));
    }

    @Override
    public ByteBuffer putFloat(int index, float value) {
        return putInt(index, Float.floatToRawIntBits(value));
    }

    @Override
    public FloatBuffer asFloatBuffer() {
        int pos = position();
        int size = remaining() >>> 2;
        return new FloatBuffer.ByteViewFloatBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }

    @Override
    public double getDouble() {
        return Double.longBitsToDouble(getLong());
    }

    @Override
    public double getDouble(int index) {
        return Double.longBitsToDouble(getLong(index));
    }

    @Override
    public ByteBuffer putDouble(double value) {
        return putLong(Double.doubleToRawLongBits(value));
    }

    @Override
    public ByteBuffer putDouble(int index, double value) {
        return putLong(index, Double.doubleToRawLongBits(value));
    }

    @Override
    public DoubleBuffer asDoubleBuffer() {
        int pos = position();
        int size = remaining() >>> 3;
        return new DoubleBuffer.ByteViewDoubleBuffer(hb, offset + pos, -1, 0, size, size, bigEndian, direct, readOnly);
    }
}
