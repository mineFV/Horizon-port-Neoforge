package net.minecraft;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Not the game's: what Util.memoize gives: each input's result kept. */
final class HorizonMemo<T, R> implements Function<T, R> {
    private final Function<T, R> function;
    private final Map<T, R> known = new ConcurrentHashMap<>();

    HorizonMemo(Function<T, R> function) {
        this.function = function;
    }

    @Override
    public R apply(T input) {
        return known.computeIfAbsent(input, function);
    }

    @Override
    public String toString() {
        return "memoize/1[function=" + function + ", size=" + known.size() + "]";
    }
}
