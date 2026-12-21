package it.unimi.dsi.fastutil.longs;

/** The stand-in for fastutil's LongArrays: its two empty arrays alone (one marks a list never given a capacity). */
public final class LongArrays {
    private LongArrays() {}

    public static final long[] EMPTY_ARRAY = {};

    public static final long[] DEFAULT_EMPTY_ARRAY = {};
}
