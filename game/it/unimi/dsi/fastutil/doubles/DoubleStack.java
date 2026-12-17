package it.unimi.dsi.fastutil.doubles;

/** The stand-in for fastutil's DoubleStack: a stack of doubles, boxed where Stack's methods are asked. */
public interface DoubleStack extends it.unimi.dsi.fastutil.Stack<Double> {
    void push(double k);

    double popDouble();

    double topDouble();

    double peekDouble(int i);

    @Override
    default void push(Double o) {
        push(o.doubleValue());
    }

    @Override
    default Double pop() {
        return Double.valueOf(popDouble());
    }

    @Override
    default Double top() {
        return Double.valueOf(topDouble());
    }

    @Override
    default Double peek(int i) {
        return Double.valueOf(peekDouble(i));
    }
}
