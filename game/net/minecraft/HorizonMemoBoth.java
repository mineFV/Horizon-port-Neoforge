package net.minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiFunction;

/** Not the game's: a function of two that keeps what it gave (Util.memoize). */
final class HorizonMemoBoth<T, U, R> implements BiFunction<T, U, R> {
    private record Both<T, U>(T first, U second) {}

    private final Map<Both<T, U>, R> kept = new ConcurrentHashMap<>();
    private final BiFunction<T, U, R> function;

    HorizonMemoBoth(BiFunction<T, U, R> function) {
        this.function = function;
    }

    @Override
    public R apply(T first, U second) {
        return kept.computeIfAbsent(new Both<>(first, second), both -> function.apply(both.first(), both.second()));
    }
}
