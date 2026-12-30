package org.example.openlib;

/** Interdependent static initializers: CycleA triggers CycleB, which observes CycleA's in-progress statics. */
public final class CycleA {
    public static final int FIRST = 17;
    public static final int FROM_B;
    public static final int AFTER;

    static {
        FROM_B = CycleB.VALUE + 3;
        AFTER = FIRST * 2 + FROM_B;
    }

    private CycleA() {}

    public static int read() {
        return AFTER;
    }
}
