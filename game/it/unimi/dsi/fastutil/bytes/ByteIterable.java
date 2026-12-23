package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteIterable. */
public interface ByteIterable extends Iterable<Byte> {
    @Override
    ByteIterator iterator();

    default void forEach(ByteConsumer action) {
        java.util.Objects.requireNonNull(action);
        ByteIterator i = iterator();
        while (i.hasNext()) action.accept(i.nextByte());
    }

    @Override
    default void forEach(java.util.function.Consumer<? super Byte> action) {
        java.util.Objects.requireNonNull(action);
        ByteIterator i = iterator();
        while (i.hasNext()) action.accept(Byte.valueOf(i.nextByte()));
    }
}
