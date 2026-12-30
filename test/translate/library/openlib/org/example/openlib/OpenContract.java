package org.example.openlib;

/** Interface with default, private, private static, and static methods. */
public interface OpenContract {
    int base(int x);

    default int compute(int x) {
        return mix(base(x), tag());
    }

    default String label(int x) {
        return formatTag(tag(), compute(x));
    }

    private int mix(int a, String t) {
        return a * 31 + t.length();
    }

    private static String formatTag(String t, int value) {
        return t + ":" + value;
    }

    static int combine(OpenContract a, OpenContract b, int x) {
        return a.compute(x) + b.compute(x);
    }

    default String tag() {
        return "open";
    }
}
