package com.mojang.brigadier.suggestion;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.context.StringRange;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/** The stand-in for Brigadier's SuggestionsBuilder: what may come after what is typed, as it is gathered (observed: CommandProbe). */
public class SuggestionsBuilder {
    private final String input, inputLowerCase, remaining, remainingLowerCase;
    private final int start;
    private final List<Suggestion> result = new ArrayList<>();

    public SuggestionsBuilder(String input, String inputLowerCase, int start) {
        this.input = input;
        this.inputLowerCase = inputLowerCase;
        this.start = start;
        this.remaining = input.substring(start);
        this.remainingLowerCase = inputLowerCase.substring(start);
    }

    public SuggestionsBuilder(String input, int start) {
        this(input, input.toLowerCase(Locale.ROOT), start);
    }

    public String getInput() {
        return input;
    }

    public int getStart() {
        return start;
    }

    public String getRemaining() {
        return remaining;
    }

    public String getRemainingLowerCase() {
        return remainingLowerCase;
    }

    public Suggestions build() {
        return Suggestions.create(input, result);
    }

    public CompletableFuture<Suggestions> buildFuture() {
        return CompletableFuture.completedFuture(build());
    }

    private StringRange rest() {
        return StringRange.between(start, input.length());
    }

    /** Not what is typed already. */
    public SuggestionsBuilder suggest(String text) {
        return suggest(text, null);
    }

    public SuggestionsBuilder suggest(String text, Message tooltip) {
        if (!text.equals(remaining)) result.add(new Suggestion(rest(), text, tooltip));
        return this;
    }

    public SuggestionsBuilder suggest(int value) {
        return suggest(value, null);
    }

    public SuggestionsBuilder suggest(int value, Message tooltip) {
        result.add(new IntegerSuggestion(rest(), value, tooltip));
        return this;
    }

    public SuggestionsBuilder add(SuggestionsBuilder other) {
        result.addAll(other.result);
        return this;
    }

    public SuggestionsBuilder createOffset(int start) {
        return new SuggestionsBuilder(input, inputLowerCase, start);
    }

    public SuggestionsBuilder restart() {
        return createOffset(start);
    }
}
