package it.unimi.dsi.fastutil.objects;

/**
 * The stand-in for fastutil's Object2BooleanFunction: a function to booleans with a default return value (false), as
 * Object2ObjectFunction is one to objects. Its boxed methods, which fastutil deprecates, aren't modelled.
 */
@FunctionalInterface
public interface Object2BooleanFunction<K> extends it.unimi.dsi.fastutil.Function<K, Boolean>, java.util.function.Predicate<K> {
    @Override
    default boolean test(K key) {
        return getBoolean(key);
    }

    default boolean put(K key, boolean value) {
        throw new UnsupportedOperationException();
    }

    boolean getBoolean(Object key);

    default boolean getOrDefault(Object key, boolean defaultValue) {
        boolean v;
        return (v = getBoolean(key)) != defaultReturnValue() || containsKey(key) ? v : defaultValue;
    }

    default boolean removeBoolean(Object key) {
        throw new UnsupportedOperationException();
    }

    default void defaultReturnValue(boolean rv) {
        throw new UnsupportedOperationException();
    }

    default boolean defaultReturnValue() {
        return false;
    }

    @Override
    default Boolean put(K key, Boolean value) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanFunction.put");
    }

    @Override
    default Boolean get(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanFunction.get");
    }

    @Override
    default Boolean getOrDefault(Object key, Boolean defaultValue) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanFunction.getOrDefault");
    }

    @Override
    default Boolean remove(Object key) {
        throw net.minecraft.HorizonRefused.of("it.unimi.dsi.fastutil.objects.Object2BooleanFunction.remove");
    }
}
