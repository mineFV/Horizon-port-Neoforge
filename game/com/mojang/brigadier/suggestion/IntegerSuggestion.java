package com.mojang.brigadier.suggestion;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.StringRange;
import java.util.Objects;

/** The stand-in for Brigadier's IntegerSuggestion: a number, sorted as one. */
public class IntegerSuggestion extends Suggestion {
    private final int value;

    public IntegerSuggestion(StringRange range, int value) {
        this(range, value, null);
    }

    public IntegerSuggestion(StringRange range, int value, Message tooltip) {
        super(range, Integer.toString(value), tooltip);
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof IntegerSuggestion other && value == other.value && super.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), value);
    }

    @Override
    public String toString() {
        return "IntegerSuggestion{value=" + value + ", range=" + getRange() + ", text='" + getText() + "', tooltip='" + getTooltip() + "'}";
    }

    @Override
    public int compareTo(Suggestion o) {
        return o instanceof IntegerSuggestion other ? Integer.compare(value, other.value) : super.compareTo(o);
    }

    @Override
    public int compareToIgnoreCase(Suggestion b) {
        return compareTo(b);
    }
}
