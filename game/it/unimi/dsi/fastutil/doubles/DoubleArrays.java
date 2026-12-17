package it.unimi.dsi.fastutil.doubles;

/** The stand-in for fastutil's DoubleArrays: its two empty arrays alone (one marks a list never given a capacity). */
public final class DoubleArrays {
    private DoubleArrays() {}

    public static final double[] EMPTY_ARRAY = {};

    public static final double[] DEFAULT_EMPTY_ARRAY = {};
}
