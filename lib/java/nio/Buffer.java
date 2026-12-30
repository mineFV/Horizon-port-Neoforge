package java.nio;

/**
 * The model of java.nio.Buffer: a position, a limit, a capacity and a mark, as the Java SE API specifies them; the
 * exceptions' messages the JDK's.
 */
public abstract class Buffer {
    int mark = -1;
    int position = 0;
    int limit;
    int capacity;

    Buffer(int mark, int pos, int lim, int cap) {
        if (cap < 0) throw new IllegalArgumentException("capacity < 0: (".concat(Integer.toString(cap)).concat(" < 0)"));
        this.capacity = cap;
        limit(lim);
        position(pos);
        if (mark >= 0) {
            if (mark > pos) {
                throw new IllegalArgumentException("mark > position: (".concat(Integer.toString(mark)).concat(" > ").concat(Integer.toString(pos)).concat(")"));
            }
            this.mark = mark;
        }
    }

    public final int capacity() {
        return capacity;
    }

    public final int position() {
        return position;
    }

    public Buffer position(int newPosition) {
        if (newPosition > limit | newPosition < 0) {
            String text = newPosition > limit ? "newPosition > limit: (".concat(Integer.toString(newPosition)).concat(" > ").concat(Integer.toString(limit)).concat(")")
                    : "newPosition < 0: (".concat(Integer.toString(newPosition)).concat(" < 0)");
            throw new IllegalArgumentException(text);
        }
        if (mark > newPosition) mark = -1;
        position = newPosition;
        return this;
    }

    public final int limit() {
        return limit;
    }

    public Buffer limit(int newLimit) {
        if (newLimit > capacity | newLimit < 0) {
            String text = newLimit > capacity ? "newLimit > capacity: (".concat(Integer.toString(newLimit)).concat(" > ").concat(Integer.toString(capacity)).concat(")")
                    : "newLimit < 0: (".concat(Integer.toString(newLimit)).concat(" < 0)");
            throw new IllegalArgumentException(text);
        }
        limit = newLimit;
        if (position > newLimit) position = newLimit;
        if (mark > newLimit) mark = -1;
        return this;
    }

    public Buffer mark() {
        mark = position;
        return this;
    }

    public Buffer reset() {
        int m = mark;
        if (m < 0) throw new InvalidMarkException();
        position = m;
        return this;
    }

    public Buffer clear() {
        position = 0;
        limit = capacity;
        mark = -1;
        return this;
    }

    public Buffer flip() {
        limit = position;
        position = 0;
        mark = -1;
        return this;
    }

    public Buffer rewind() {
        position = 0;
        mark = -1;
        return this;
    }

    public final int remaining() {
        int rem = limit - position;
        return rem > 0 ? rem : 0;
    }

    public final boolean hasRemaining() {
        return position < limit;
    }

    public abstract boolean isReadOnly();

    public abstract boolean hasArray();

    public abstract Object array();

    public abstract int arrayOffset();

    public abstract boolean isDirect();

    public abstract Buffer slice();

    public abstract Buffer slice(int index, int length);

    public abstract Buffer duplicate();

    /** The next index to read, the position moved past it. */
    final int nextGetIndex() {
        int p = position;
        if (p >= limit) throw new BufferUnderflowException();
        position = p + 1;
        return p;
    }

    final int nextGetIndex(int nb) {
        int p = position;
        if (limit - p < nb) throw new BufferUnderflowException();
        position = p + nb;
        return p;
    }

    /** The next index to write, the position moved past it. */
    final int nextPutIndex() {
        int p = position;
        if (p >= limit) throw new BufferOverflowException();
        position = p + 1;
        return p;
    }

    final int nextPutIndex(int nb) {
        int p = position;
        if (limit - p < nb) throw new BufferOverflowException();
        position = p + nb;
        return p;
    }

    final int markValue() {
        return mark;
    }
}
