package org.example.openlib;

/** Generic abstract base whose concrete subclasses emit bridge methods, with a callback hook. */
public abstract class AbstractProcessor<T, R> {
    private final String prefix;

    protected AbstractProcessor(String prefix) {
        this.prefix = prefix;
    }

    public abstract R transform(T input);

    public String runAndFormat(T input) {
        R out = transform(input);
        return prefix + "=" + out;
    }

    public R runWithHook(T input, Hook<R> hook) {
        R out = transform(input);
        return hook.after(out);
    }

    public interface Hook<R> {
        R after(R value);
    }
}
