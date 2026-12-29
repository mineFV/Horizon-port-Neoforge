package com.mojang.brigadier.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;

/** The stand-in for Brigadier's LongArgumentType (MIT): a number within bounds (observed: CommandProbe). */
public class LongArgumentType implements ArgumentType<Long> {
    private static final Collection<String> EXAMPLES = List.of("0", "123", "-123");

    private final long minimum, maximum;

    private LongArgumentType(long minimum, long maximum) {
        this.minimum = minimum;
        this.maximum = maximum;
    }

    public static LongArgumentType longArg() {
        return longArg(Long.MIN_VALUE);
    }

    public static LongArgumentType longArg(long min) {
        return longArg(min, Long.MAX_VALUE);
    }

    public static LongArgumentType longArg(long min, long max) {
        return new LongArgumentType(min, max);
    }

    public static long getLong(CommandContext<?> context, String name) {
        return context.getArgument(name, long.class);
    }

    public long getMinimum() {
        return minimum;
    }

    public long getMaximum() {
        return maximum;
    }

    @Override
    public Long parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        long result = reader.readLong();
        if (result >= minimum && result <= maximum) return result;
        reader.setCursor(start);
        if (result < minimum) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.longTooLow().createWithContext(reader, result, minimum);
        throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.longTooHigh().createWithContext(reader, result, maximum);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof LongArgumentType that && maximum == that.maximum && minimum == that.minimum;
    }

    @Override
    public int hashCode() {
        return 31 * Long.hashCode(minimum) + Long.hashCode(maximum);
    }

    @Override
    public String toString() {
        return minimum == Long.MIN_VALUE && maximum == Long.MAX_VALUE ? "longArg()" : maximum == Long.MAX_VALUE ? "longArg(" + minimum + ")" : "longArg(" + minimum + ", " + maximum + ")";
    }
}
