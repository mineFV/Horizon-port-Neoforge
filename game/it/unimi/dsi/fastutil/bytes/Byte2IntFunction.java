package it.unimi.dsi.fastutil.bytes;

/** The stand-in for fastutil's Byte2IntFunction: Int2IntFunction's (see there) of bytes to ints. */
@FunctionalInterface
public interface Byte2IntFunction extends it.unimi.dsi.fastutil.Function<Byte, Integer>, java.util.function.IntUnaryOperator {
    @Override
    default int applyAsInt(int operand) {
        return get(HorizonBytes.safeIntToByte(operand));
    }

    default int put(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    int get(byte key);

    default int getOrDefault(byte key, int defaultValue) {
        int v;
        return (v = get(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default int remove(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    default Integer put(Byte key, Integer value) {
        byte k = key.byteValue();
        boolean containsKey = containsKey(k);
        int v = put(k, value.intValue());
        return containsKey ? Integer.valueOf(v) : null;
    }

    @Override
    default Integer get(Object key) {
        if (key == null) return null;
        byte k = ((Byte) key).byteValue();
        int v;
        return (v = get(k)) != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : null;
    }

    @Override
    default Integer getOrDefault(Object key, Integer defaultValue) {
        if (key == null) return defaultValue;
        byte k = ((Byte) key).byteValue();
        int v = get(k);
        return v != defaultReturnValue() || containsKey(k) ? Integer.valueOf(v) : defaultValue;
    }

    @Override
    default Integer remove(Object key) {
        if (key == null) return null;
        byte k = ((Byte) key).byteValue();
        return containsKey(k) ? Integer.valueOf(remove(k)) : null;
    }

    default boolean containsKey(byte key) {
        return true;
    }

    @Override
    default boolean containsKey(Object key) {
        return key != null && containsKey(((Byte) key).byteValue());
    }

    default void defaultReturnValue(int rv) {
        throw new UnsupportedOperationException();
    }

    default int defaultReturnValue() {
        return 0;
    }
}
