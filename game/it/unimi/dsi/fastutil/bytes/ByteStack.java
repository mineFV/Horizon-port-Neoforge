package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's ByteStack: a stack of longs, boxed where Stack's methods are asked. */
public interface ByteStack extends it.unimi.dsi.fastutil.Stack<Byte> {
    void push(byte k);

    byte popByte();

    byte topByte();

    byte peekByte(int i);

    @Override
    default void push(Byte o) {
        push(o.byteValue());
    }

    @Override
    default Byte pop() {
        return Byte.valueOf(popByte());
    }

    @Override
    default Byte top() {
        return Byte.valueOf(topByte());
    }

    @Override
    default Byte peek(int i) {
        return Byte.valueOf(peekByte(i));
    }
}
