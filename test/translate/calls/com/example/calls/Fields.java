package com.example.calls;

/**
 * Made up: a virtual call that selects no translated method on the class its object is (Class: the library model leaves
 * reflection on members out). Translated with --refuse-when-run, it refuses there when it runs, though no instruction
 * of this method is a refusing one: translation.md lists the call apart, with this method as the one making it.
 */
public final class Fields {
    private Fields() {}

    public static Object field(Class<?> c) throws NoSuchFieldException {
        return c.getDeclaredField("x");
    }
}
