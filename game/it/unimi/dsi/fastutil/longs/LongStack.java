package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongStack: a stack of longs, boxed where Stack's methods are asked. */
public interface LongStack extends it.unimi.dsi.fastutil.Stack<Long> {
    void push(long k);

    long popLong();

    long topLong();

    long peekLong(int i);

    @Override
    default void push(Long o) {
        push(o.longValue());
    }

    @Override
    default Long pop() {
        return Long.valueOf(popLong());
    }

    @Override
    default Long top() {
        return Long.valueOf(topLong());
    }

    @Override
    default Long peek(int i) {
        return Long.valueOf(peekLong(i));
    }
}
