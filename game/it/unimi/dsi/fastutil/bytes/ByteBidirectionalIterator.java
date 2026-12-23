package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteBidirectionalIterator. */
public interface ByteBidirectionalIterator extends ByteIterator, it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator<Byte> {
    byte previousByte();

    @Override
    default Byte previous() {
        return Byte.valueOf(previousByte());
    }

    @Override
    default int back(int n) {
        int i = n;
        while (i-- != 0 && hasPrevious()) previousByte();
        return n - i - 1;
    }

    @Override
    default int skip(int n) {
        return ByteIterator.super.skip(n);
    }
}
