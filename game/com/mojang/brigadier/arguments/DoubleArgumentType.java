package com.mojang.brigadier.arguments;

import com.mojang.brigadier.context.CommandContext;

/** The stand-in for Brigadier's DoubleArgumentType: a number within bounds. */
public class DoubleArgumentType implements ArgumentType<Double> {
    private final double minimum, maximum;

    private DoubleArgumentType(double minimum, double maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public static DoubleArgumentType doubleArg() {
        return doubleArg(-Double.MAX_VALUE);
    }

    public static DoubleArgumentType doubleArg(double min) {
        return doubleArg(min, Double.MAX_VALUE);
    }

    public static DoubleArgumentType doubleArg(double min, double max) {
        return new DoubleArgumentType(min, max);
    }

    public static double getDouble(CommandContext<?> context, String name) {
        return context.getArgument(name, Double.class);
    }

    public double getMinimum() {
        return minimum;
    }

    public double getMaximum() {
        return maximum;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof DoubleArgumentType that && maximum == that.maximum && minimum == that.minimum;
    }

    @Override
    public int hashCode() {
        return (int) (31 * minimum + maximum);
    }

    @Override
    public String toString() {
        return minimum == -Double.MAX_VALUE && maximum == Double.MAX_VALUE ? "double()" : maximum == Double.MAX_VALUE ? "double(" + minimum + ")" : "double(" + minimum + ", " + maximum + ")";
    }
}
