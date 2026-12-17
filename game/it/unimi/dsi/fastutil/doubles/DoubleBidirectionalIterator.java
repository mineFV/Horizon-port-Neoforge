package it.unimi.dsi.fastutil.doubles;

/** The stand-in for fastutil's DoubleBidirectionalIterator. */
public interface DoubleBidirectionalIterator extends DoubleIterator, it.unimi.dsi.fastutil.objects.ObjectBidirectionalIterator<Double> {
    double previousDouble();

    @Override
    default Double previous() {
        return Double.valueOf(previousDouble());
    }

    @Override
    default int back(int n) {
        int i = n;
        while (i-- != 0 && hasPrevious()) previousDouble();
        return n - i - 1;
    }

    @Override
    default int skip(int n) {
        return DoubleIterator.super.skip(n);
    }
}
