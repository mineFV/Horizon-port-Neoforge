package com.mojang.brigadier.suggestion;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.StringRange;
import java.util.Objects;

/** The stand-in for Brigadier's Suggestion: what a part of a line may be, and why. */
public class Suggestion implements Comparable<Suggestion> {
    private final StringRange range;
    private final String text;
    private final Message tooltip;

    public Suggestion(StringRange range, String text) {
        this(range, text, null);
    }

    public Suggestion(StringRange range, String text, Message tooltip) {
        this.range = range;
        this.text = text;
        this.tooltip = tooltip;
    }

    public StringRange getRange() {
        return range;
    }

    public String getText() {
        return text;
    }

    public Message getTooltip() {
        return tooltip;
    }

    public String apply(String input) {
        return input.substring(0, range.getStart()) + text + input.substring(range.getEnd());
    }

    /** The same over a larger part of the line. */
    public Suggestion expand(String command, StringRange range) {
        if (range.equals(this.range)) return this;
        return new Suggestion(range, command.substring(range.getStart(), this.range.getStart()) + text + command.substring(this.range.getEnd(), range.getEnd()), tooltip);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Suggestion other && Objects.equals(range, other.range) && Objects.equals(text, other.text) && Objects.equals(tooltip, other.tooltip);
    }

    @Override
    public int hashCode() {
        return Objects.hash(range, text, tooltip);
    }

    @Override
    public String toString() {
        return "Suggestion{range=" + range + ", text='" + text + "', tooltip='" + tooltip + "'}";
    }

    @Override
    public int compareTo(Suggestion o) {
        return text.compareTo(o.text);
    }

    public int compareToIgnoreCase(Suggestion b) {
        return text.compareToIgnoreCase(b.text);
    }
}
