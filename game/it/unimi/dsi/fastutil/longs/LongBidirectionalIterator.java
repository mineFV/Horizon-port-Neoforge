package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongBidirectionalIterator. */
public interface LongBidirectionalIterator extends LongIterator, it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator<Long> {
    long previousLong();

    @Override
    default Long previous() {
        return Long.valueOf(previousLong());
    }

    @Override
    default int back(int n) {
        int i = n;
        while (i-- != 0 && hasPrevious()) previousLong();
        return n - i - 1;
    }

    @Override
    default int skip(int n) {
        return LongIterator.super.skip(n);
    }
}
