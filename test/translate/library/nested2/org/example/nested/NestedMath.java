package org.example.nested;

/** Version 2.0 of a nested carried jar: highest version wins in JarJar resolution. */
public final class NestedMath {
    private NestedMath() {}

    public static String version() {
        return "2.0";
    }

    public static int compute(int n) {
        return n * 10 + 2;
    }
}
