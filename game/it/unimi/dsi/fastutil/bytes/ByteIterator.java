package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteIterator: an iterator of bytes, boxing them for next(). */
public interface ByteIterator extends java.util.PrimitiveIterator<Byte, ByteConsumer> {
    byte nextByte();

    @Override
    default Byte next() {
        return nextByte();
    }

    @Override
    default void forEachRemaining(ByteConsumer action) {
        java.util.Objects.requireNonNull(action);
        while (hasNext()) action.accept(nextByte());
    }

    default int skip(int n) {
        if (n < 0) throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        int i = n;
        while (i-- != 0 && hasNext()) nextByte();
        return n - i - 1;
    }
}
