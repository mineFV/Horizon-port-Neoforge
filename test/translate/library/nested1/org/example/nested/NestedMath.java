package org.example.nested;

/** Version 1.0 of a nested carried jar: must be superseded by 2.0. */
public final class NestedMath {
    private NestedMath() {}

    public static String version() {
        return "1.0";
    }

    public static int compute(int n) {
        return n + 1;
    }
}
