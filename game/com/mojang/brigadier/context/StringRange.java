package com.mojang.brigadier.context;

import com.mojang.brigadier.ImmutableStringReader;
import java.util.Objects;

/** The stand-in for Brigadier's StringRange: a part of a line. */
public class StringRange {
    private final int start, end;

    public StringRange(int start, int end) {
        this.start = start;
        this.end = end;
    }

    public static StringRange at(int pos) {
        return new StringRange(pos, pos);
    }

    public static StringRange between(int start, int end) {
        return new StringRange(start, end);
    }

    public static StringRange encompassing(StringRange a, StringRange b) {
        return new StringRange(Math.min(a.start, b.start), Math.max(a.end, b.end));
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public String get(ImmutableStringReader reader) {
        return get(reader.getString());
    }

    public String get(String string) {
        return string.substring(start, end);
    }

    public boolean isEmpty() {
        return start == end;
    }

    public int getLength() {
        return end - start;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof StringRange other && start == other.start && end == other.end;
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "StringRange{start=" + start + ", end=" + end + "}";
    }
}
