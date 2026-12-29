package com.mojang.brigadier.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;

/** The stand-in for Brigadier's FloatArgumentType (MIT): a number within bounds (observed: CommandProbe). */
public class FloatArgumentType implements ArgumentType<Float> {
    private static final Collection<String> EXAMPLES = List.of("0", "1.2", ".5", "-1", "-.5", "-1234.56");

    private final float minimum, maximum;

    private FloatArgumentType(float minimum, float maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public static FloatArgumentType floatArg() {
        return floatArg(-Float.MAX_VALUE);
    }

    public static FloatArgumentType floatArg(float min) {
        return floatArg(min, Float.MAX_VALUE);
    }

    public static FloatArgumentType floatArg(float min, float max) {
        return new FloatArgumentType(min, max);
    }

    public static float getFloat(CommandContext<?> context, String name) {
        return context.getArgument(name, float.class);
    }

    public float getMinimum() {
        return minimum;
    }

    public float getMaximum() {
        return maximum;
    }

    @Override
    public Float parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        float result = reader.readFloat();
        if (result >= minimum && result <= maximum) return result;
        reader.setCursor(start);
        if (result < minimum) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.floatTooLow().createWithContext(reader, result, minimum);
        throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.floatTooHigh().createWithContext(reader, result, maximum);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof FloatArgumentType that && maximum == that.maximum && minimum == that.minimum;
    }

    @Override
    public int hashCode() {
        return (int) (31 * minimum + maximum);
    }

    @Override
    public String toString() {
        return minimum == -Float.MAX_VALUE && maximum == Float.MAX_VALUE ? "float()" : maximum == Float.MAX_VALUE ? "float(" + minimum + ")" : "float(" + minimum + ", " + maximum + ")";
    }
}
