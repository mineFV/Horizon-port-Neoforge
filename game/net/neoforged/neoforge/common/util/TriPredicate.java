package net.neoforged.neoforge.common.util;

import java.util.Objects;

/**
 * The stand-in for NeoForge's TriPredicate: a test on three values, joined and negated as Java's Predicate is, the second
 * one asked only when the first leaves the answer open; a null one refused when they are joined. Observed (ValueProbe).
 */
@FunctionalInterface
public interface TriPredicate<T, U, V> {
    boolean test(T t, U u, V v);

    default TriPredicate<T, U, V> and(TriPredicate<? super T, ? super U, ? super V> other) {
        Objects.requireNonNull(other);
        return (t, u, v) -> test(t, u, v) && other.test(t, u, v);
    }

    default TriPredicate<T, U, V> negate() {
        return (t, u, v) -> !test(t, u, v);
    }

    default TriPredicate<T, U, V> or(TriPredicate<? super T, ? super U, ? super V> other) {
        Objects.requireNonNull(other);
        return (t, u, v) -> test(t, u, v) || other.test(t, u, v);
    }
}
