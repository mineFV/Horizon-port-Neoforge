package com.example.calls;

/**
 * Made up: a virtual call that selects no translated method on the class its object is (Class: the library model leaves
 * out what a sealed class permits). Translated with --refuse-when-run, it refuses there when it runs, though no instruction
 * of this method is a refusing one: translation.md lists the call apart, with this method as the one making it.
 */
public final class Permits {
    private Permits() {}

    public static Object permitted(Class<?> c) {
        return c.getPermittedSubclasses();
    }
}
