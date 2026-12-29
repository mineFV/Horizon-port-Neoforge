package com.mojang.brigadier.suggestion;

import com.mojang.brigadier.context.StringRange;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/** The stand-in for Brigadier's Suggestions: what a part of a line may be, sorted, each once (observed: CommandProbe). */
public class Suggestions {
    private static final Suggestions EMPTY = new Suggestions(StringRange.at(0), new ArrayList<>());

    private final StringRange range;
    private final List<Suggestion> suggestions;

    public Suggestions(StringRange range, List<Suggestion> suggestions) {
        this.range = range;
        this.suggestions = suggestions;
    }

    public StringRange getRange() {
        return range;
    }

    public List<Suggestion> getList() {
        return suggestions;
    }

    public boolean isEmpty() {
        return suggestions.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Suggestions other && Objects.equals(range, other.range) && Objects.equals(suggestions, other.suggestions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(range, suggestions);
    }

    @Override
    public String toString() {
        return "Suggestions{range=" + range + ", suggestions=" + suggestions + "}";
    }

    public static CompletableFuture<Suggestions> empty() {
        return CompletableFuture.completedFuture(EMPTY);
    }

    public static Suggestions merge(String command, Collection<Suggestions> input) {
        if (input.isEmpty()) return EMPTY;
        if (input.size() == 1) return input.iterator().next();
        Set<Suggestion> all = new HashSet<>();
        for (Suggestions some : input) all.addAll(some.suggestions);
        return create(command, all);
    }

    public static Suggestions create(String command, Collection<Suggestion> suggestions) {
        if (suggestions.isEmpty()) return EMPTY;
        int start = Integer.MAX_VALUE, end = Integer.MIN_VALUE;
        for (Suggestion one : suggestions) {
            start = Math.min(start, one.getRange().getStart());
            end = Math.max(end, one.getRange().getEnd());
        }
        StringRange range = new StringRange(start, end);
        Set<Suggestion> all = new HashSet<>();
        for (Suggestion one : suggestions) all.add(one.expand(command, range));
        List<Suggestion> sorted = new ArrayList<>(all);
        sorted.sort((a, b) -> a.compareToIgnoreCase(b));
        return new Suggestions(range, sorted);
    }
}
