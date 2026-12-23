package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteIterable. */
public interface ByteIterable extends Iterable<Byte> {
    @Override
    ByteIterator iterator();
}
