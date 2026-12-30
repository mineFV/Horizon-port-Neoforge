package java.nio;

import java.io.IOException;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * The model of java.nio.CharBuffer: heap arrays, read-only wrappers, CharSequence views, and
 * ByteBuffer views (via subclasses).
 */
public abstract class CharBuffer extends Buffer implements Comparable<CharBuffer>, Appendable, CharSequence, Readable {
    final char[] backing;
    final int baseOffset;

    CharBuffer(int mark, int pos, int lim, int cap, char[] backing, int baseOffset) {
        super(mark, pos, lim, cap);
        this.backing = backing;
        this.baseOffset = baseOffset;
    }

    CharBuffer(int mark, int pos, int lim, int cap) {
        this(mark, pos, lim, cap, null, 0);
    }

    public static CharBuffer allocate(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(capacity)).concat(" < 0)"));
        }
        return new ArrayCharBuffer(new char[capacity], -1, 0, capacity, capacity, 0, false);
    }

    public static CharBuffer wrap(char[] array, int offset, int length) {
        try {
            return new ArrayCharBuffer(array, -1, offset, offset + length, array.length, 0, false);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static CharBuffer wrap(char[] array) {
        return wrap(array, 0, array.length);
    }

    public static CharBuffer wrap(CharSequence csq, int start, int end) {
        Objects.requireNonNull(csq);
        try {
            return new SequenceCharBuffer(csq, start, end);
        } catch (IllegalArgumentException x) {
            throw new IndexOutOfBoundsException();
        }
    }

    public static CharBuffer wrap(CharSequence csq) {
        return wrap(csq, 0, csq.length());
    }

    @Override
    public int read(CharBuffer target) throws IOException {
        Objects.requireNonNull(target);
        if (target == this) throw new IllegalArgumentException("The target buffer is the same as this buffer");
        int n = remaining();
        if (n == 0) return -1;
        int take = Math.min(n, target.remaining());
        for (int i = 0; i < take; i++) target.put(get());
        return take;
    }

    @Override
    public abstract CharBuffer slice();

    public abstract CharBuffer slice(int index, int length);

    @Override
    public abstract CharBuffer duplicate();

    public abstract CharBuffer asReadOnlyBuffer();

    public abstract char get();

    public abstract CharBuffer put(char c);

    public abstract char get(int index);

    public abstract CharBuffer put(int index, char c);

    public CharBuffer get(char[] dst, int offset, int length) {
        Objects.checkFromIndexSize(offset, length, dst.length);
        if (length > remaining()) throw new BufferUnderflowException();
        for (int i = 0; i < length; i++) dst[offset + i] = get();
        return this;
    }

    public CharBuffer get(char[] dst) {
        return get(dst, 0, dst.length);
    }

    public CharBuffer get(int index, char[] dst, int offset, int length) {
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, dst.length);
        for (int i = 0; i < length; i++) dst[offset + i] = get(index + i);
        return this;
    }

    public CharBuffer get(int index, char[] dst) {
        return get(index, dst, 0, dst.length);
    }

    public CharBuffer put(CharBuffer src) {
        if (src == this) throw new IllegalArgumentException("The source buffer is this buffer");
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int n = src.remaining();
        if (n > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < n; i++) put(src.get());
        return this;
    }

    public CharBuffer put(int index, CharBuffer src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.limit());
        if (src == this) {
            char[] tmp = new char[length];
            for (int i = 0; i < length; i++) tmp[i] = src.get(offset + i);
            for (int i = 0; i < length; i++) put(index + i, tmp[i]);
        } else {
            for (int i = 0; i < length; i++) put(index + i, src.get(offset + i));
        }
        return this;
    }

    public CharBuffer put(char[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(offset, length, src.length);
        if (length > remaining()) throw new BufferOverflowException();
        for (int i = 0; i < length; i++) put(src[offset + i]);
        return this;
    }

    public final CharBuffer put(char[] src) {
        return put(src, 0, src.length);
    }

    public CharBuffer put(int index, char[] src, int offset, int length) {
        if (isReadOnly()) throw new ReadOnlyBufferException();
        Objects.checkFromIndexSize(index, length, limit());
        Objects.checkFromIndexSize(offset, length, src.length);
        for (int i = 0; i < length; i++) put(index + i, src[offset + i]);
        return this;
    }

    public CharBuffer put(int index, char[] src) {
        return put(index, src, 0, src.length);
    }

    public CharBuffer put(String src, int start, int end) {
        Objects.checkFromToIndex(start, end, src.length());
        if (isReadOnly()) throw new ReadOnlyBufferException();
        int len = end - start;
        if (len > remaining()) throw new BufferOverflowException();
        for (int i = start; i < end; i++) put(src.charAt(i));
        return this;
    }

    public final CharBuffer put(String src) {
        return put(src, 0, src.length());
    }

    @Override
    public final boolean hasArray() {
        return backing != null && !isReadOnly();
    }

    @Override
    public final char[] array() {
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
    public CharBuffer position(int newPosition) {
        super.position(newPosition);
        return this;
    }

    @Override
    public CharBuffer limit(int newLimit) {
        super.limit(newLimit);
        return this;
    }

    @Override
    public CharBuffer mark() {
        super.mark();
        return this;
    }

    @Override
    public CharBuffer reset() {
        super.reset();
        return this;
    }

    @Override
    public CharBuffer clear() {
        super.clear();
        return this;
    }

    @Override
    public CharBuffer flip() {
        super.flip();
        return this;
    }

    @Override
    public CharBuffer rewind() {
        super.rewind();
        return this;
    }

    public abstract CharBuffer compact();

    public abstract ByteOrder order();

    @Override
    public final int length() {
        return remaining();
    }

    @Override
    public final boolean isEmpty() {
        return remaining() == 0;
    }

    @Override
    public final char charAt(int index) {
        if (index < 0 || index >= remaining()) throw new IndexOutOfBoundsException();
        return get(position() + index);
    }

    @Override
    public abstract CharBuffer subSequence(int start, int end);

    @Override
    public CharBuffer append(CharSequence csq) {
        if (csq == null) return put("null");
        return put(csq.toString());
    }

    @Override
    public CharBuffer append(CharSequence csq, int start, int end) {
        CharSequence cs = (csq == null ? "null" : csq);
        return put(cs.subSequence(start, end).toString());
    }

    @Override
    public CharBuffer append(char c) {
        return put(c);
    }

    @Override
    public String toString() {
        int n = remaining();
        char[] chars = new char[n];
        int p = position();
        for (int i = 0; i < n; i++) chars[i] = get(p + i);
        return new String(chars);
    }

    @Override
    public IntStream chars() {
        return toString().chars();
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
        if (!(ob instanceof CharBuffer that)) return false;
        int rem = remaining();
        if (rem != that.remaining()) return false;
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < rem; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return false;
        }
        return true;
    }

    @Override
    public int compareTo(CharBuffer that) {
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            int cmp = Character.compare(get(p1 + i), that.get(p2 + i));
            if (cmp != 0) return cmp;
        }
        return remaining() - that.remaining();
    }

    public int mismatch(CharBuffer that) {
        Objects.requireNonNull(that);
        int n = Math.min(remaining(), that.remaining());
        int p1 = position(), p2 = that.position();
        for (int i = 0; i < n; i++) {
            if (get(p1 + i) != that.get(p2 + i)) return i;
        }
        return remaining() != that.remaining() ? n : -1;
    }

    /** Heap char[] backed CharBuffer (writable or read-only). */
    static final class ArrayCharBuffer extends CharBuffer {
        private final boolean readOnly;

        ArrayCharBuffer(char[] buf, int mark, int pos, int lim, int cap, int off, boolean readOnly) {
            super(mark, pos, lim, cap, buf, off);
            this.readOnly = readOnly;
        }

        @Override
        public CharBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ArrayCharBuffer(backing, -1, 0, rem, rem, baseOffset + pos, readOnly);
        }

        @Override
        public CharBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ArrayCharBuffer(backing, -1, 0, length, length, baseOffset + index, readOnly);
        }

        @Override
        public CharBuffer duplicate() {
            return new ArrayCharBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, readOnly);
        }

        @Override
        public CharBuffer asReadOnlyBuffer() {
            return new ArrayCharBuffer(backing, markValue(), position(), limit(), capacity(), baseOffset, true);
        }

        @Override
        public char get() {
            return backing[baseOffset + nextGetIndex()];
        }

        @Override
        public char get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return backing[baseOffset + index];
        }

        @Override
        public CharBuffer put(char c) {
            if (readOnly) throw new ReadOnlyBufferException();
            backing[baseOffset + nextPutIndex()] = c;
            return this;
        }

        @Override
        public CharBuffer put(int index, char c) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            backing[baseOffset + index] = c;
            return this;
        }

        @Override
        public CharBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(backing, baseOffset + pos, backing, baseOffset, rem);
            position(rem);
            limit(capacity());
            mark = -1;
            return this;
        }

        @Override
        public CharBuffer subSequence(int start, int end) {
            int rem = remaining();
            Objects.checkFromToIndex(start, end, rem);
            int pos = position();
            return new ArrayCharBuffer(backing, -1, pos + start, pos + end, capacity(), baseOffset, readOnly);
        }

        @Override
        public boolean isDirect() {
            return false;
        }

        @Override
        public boolean isReadOnly() {
            return readOnly;
        }

        @Override
        public ByteOrder order() {
            return ByteOrder.nativeOrder();
        }
    }

    /** Read-only CharBuffer wrapping an arbitrary CharSequence. */
    private static final class SequenceCharBuffer extends CharBuffer {
        private final CharSequence seq;
        private final int seqOffset;

        SequenceCharBuffer(CharSequence seq, int start, int end) {
            super(-1, start, end, seq.length());
            this.seq = seq;
            this.seqOffset = 0;
        }

        private SequenceCharBuffer(CharSequence seq, int mark, int pos, int lim, int cap, int seqOffset) {
            super(mark, pos, lim, cap);
            this.seq = seq;
            this.seqOffset = seqOffset;
        }

        @Override
        public CharBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new SequenceCharBuffer(seq, -1, 0, rem, rem, seqOffset + pos);
        }

        @Override
        public CharBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new SequenceCharBuffer(seq, -1, 0, length, length, seqOffset + index);
        }

        @Override
        public CharBuffer duplicate() {
            return new SequenceCharBuffer(seq, markValue(), position(), limit(), capacity(), seqOffset);
        }

        @Override
        public CharBuffer asReadOnlyBuffer() {
            return duplicate();
        }

        @Override
        public char get() {
            return seq.charAt(seqOffset + nextGetIndex());
        }

        @Override
        public char get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return seq.charAt(seqOffset + index);
        }

        @Override
        public CharBuffer put(char c) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer put(int index, char c) {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer compact() {
            throw new ReadOnlyBufferException();
        }

        @Override
        public CharBuffer subSequence(int start, int end) {
            int rem = remaining();
            Objects.checkFromToIndex(start, end, rem);
            int pos = position();
            return new SequenceCharBuffer(seq, -1, pos + start, pos + end, capacity(), seqOffset);
        }

        @Override
        public boolean isDirect() {
            return false;
        }

        @Override
        public boolean isReadOnly() {
            return true;
        }

        @Override
        public ByteOrder order() {
            return ByteOrder.nativeOrder();
        }
    }

    /** CharBuffer view backed by a ByteBuffer's byte array. */
    static final class ByteViewCharBuffer extends CharBuffer {
        private final byte[] bytes;
        private final int byteStart;
        private final boolean bigEndian;
        private final boolean direct;
        private final boolean readOnly;

        ByteViewCharBuffer(byte[] bytes, int byteStart, int mark, int pos, int lim, int cap,
                           boolean bigEndian, boolean direct, boolean readOnly) {
            super(mark, pos, lim, cap);
            this.bytes = bytes;
            this.byteStart = byteStart;
            this.bigEndian = bigEndian;
            this.direct = direct;
            this.readOnly = readOnly;
        }

        @Override
        public CharBuffer slice() {
            int pos = position(), lim = limit();
            int rem = pos <= lim ? lim - pos : 0;
            return new ByteViewCharBuffer(bytes, byteStart + (pos << 1), -1, 0, rem, rem, bigEndian, direct, readOnly);
        }

        @Override
        public CharBuffer slice(int index, int length) {
            Objects.checkFromIndexSize(index, length, limit());
            return new ByteViewCharBuffer(bytes, byteStart + (index << 1), -1, 0, length, length, bigEndian, direct, readOnly);
        }

        @Override
        public CharBuffer duplicate() {
            return new ByteViewCharBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, readOnly);
        }

        @Override
        public CharBuffer asReadOnlyBuffer() {
            return new ByteViewCharBuffer(bytes, byteStart, markValue(), position(), limit(), capacity(), bigEndian, direct, true);
        }

        @Override
        public char get() {
            return (char) ByteBuffer.readShort(bytes, byteStart + (nextGetIndex() << 1), bigEndian);
        }

        @Override
        public char get(int index) {
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            return (char) ByteBuffer.readShort(bytes, byteStart + (index << 1), bigEndian);
        }

        @Override
        public CharBuffer put(char c) {
            if (readOnly) throw new ReadOnlyBufferException();
            ByteBuffer.writeShort(bytes, byteStart + (nextPutIndex() << 1), (short) c, bigEndian);
            return this;
        }

        @Override
        public CharBuffer put(int index, char c) {
            if (readOnly) throw new ReadOnlyBufferException();
            if (index < 0 || index >= limit) throw new IndexOutOfBoundsException();
            ByteBuffer.writeShort(bytes, byteStart + (index << 1), (short) c, bigEndian);
            return this;
        }

        @Override
        public CharBuffer compact() {
            if (readOnly) throw new ReadOnlyBufferException();
            int pos = position(), lim = limit(), rem = lim - pos;
            System.arraycopy(bytes, byteStart + (pos << 1), bytes, byteStart, rem << 1);
            position(rem);
            limit(capacity());
            mark = -1;
            return this;
        }

        @Override
        public CharBuffer subSequence(int start, int end) {
            int rem = remaining();
            Objects.checkFromToIndex(start, end, rem);
            int pos = position();
            return new ByteViewCharBuffer(bytes, byteStart, -1, pos + start, pos + end, capacity(), bigEndian, direct, readOnly);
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
        public ByteOrder order() {
            return bigEndian ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN;
        }
    }
}
