package org.example.openlib;

/** Partner of {@link CycleA} in interdependent static initialization. */
public final class CycleB {
    public static final int SEEN_AFTER;
    public static final int VALUE;

    static {
        // CycleA is already being initialized on this thread: CycleA.AFTER is still 0 (its default).
        SEEN_AFTER = CycleA.AFTER;
        VALUE = CycleA.FIRST * 5 + SEEN_AFTER;
    }

    private CycleB() {}
}
