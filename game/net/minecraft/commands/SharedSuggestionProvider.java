package net.minecraft.commands;

import com.mojang.brigadier.Message;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's SharedSuggestionProvider: of some words or ids, those that go on as what is typed does, at their beginning or after one of their signs (observed: probe/CommandProbe). */
public interface SharedSuggestionProvider {
    static <T> void filterResources(Iterable<T> resources, String input, Function<T, ResourceLocation> locationFunction, Consumer<T> resourceConsumer) {
        boolean whole = input.indexOf(':') >= 0;
        for (T one : resources) {
            ResourceLocation id = locationFunction.apply(one);
            boolean fits = whole ? matchesSubStr(input, id.toString()) : matchesSubStr(input, id.getNamespace()) || matchesSubStr(input, id.getPath());
            if (fits) resourceConsumer.accept(one);
        }
    }

    /** Each after `prefix` (a tag's #): all while nothing is typed, none once something else is. */
    static <T> void filterResources(Iterable<T> resources, String remaining, String prefix, Function<T, ResourceLocation> locationFunction, Consumer<T> resourceConsumer) {
        if (remaining.isEmpty()) {
            resources.forEach(resourceConsumer);
            return;
        }
        int same = 0;
        while (same < prefix.length() && same < remaining.length() && prefix.charAt(same) == remaining.charAt(same)) same++;
        if (same > 0) filterResources(resources, remaining.substring(same), locationFunction, resourceConsumer);
    }

    private static String typed(SuggestionsBuilder builder) {
        return builder.getRemaining().toLowerCase(Locale.ROOT);
    }

    static CompletableFuture<Suggestions> suggestResource(Iterable<ResourceLocation> resources, SuggestionsBuilder builder, String prefix) {
        filterResources(resources, typed(builder), prefix, id -> id, id -> builder.suggest(prefix + id));
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(Stream<ResourceLocation> resources, SuggestionsBuilder builder, String prefix) {
        return suggestResource(resources.toList(), builder, prefix);
    }

    static CompletableFuture<Suggestions> suggestResource(Iterable<ResourceLocation> resources, SuggestionsBuilder builder) {
        filterResources(resources, typed(builder), id -> id, id -> builder.suggest(id.toString()));
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggestResource(Stream<ResourceLocation> resources, SuggestionsBuilder builder) {
        return suggestResource(resources.toList(), builder);
    }

    static <T> CompletableFuture<Suggestions> suggestResource(Iterable<T> resources, SuggestionsBuilder builder, Function<T, ResourceLocation> locationFunction, Function<T, Message> suggestionFunction) {
        filterResources(resources, typed(builder), locationFunction, one -> builder.suggest(locationFunction.apply(one).toString(), suggestionFunction.apply(one)));
        return builder.buildFuture();
    }

    static <T> CompletableFuture<Suggestions> suggestResource(Stream<T> resources, SuggestionsBuilder builder, Function<T, ResourceLocation> locationFunction, Function<T, Message> suggestionFunction) {
        return suggestResource(resources.toList(), builder, locationFunction, suggestionFunction);
    }

    static CompletableFuture<Suggestions> suggest(Iterable<String> strings, SuggestionsBuilder builder) {
        String typed = typed(builder);
        for (String one : strings) if (matchesSubStr(typed, one.toLowerCase(Locale.ROOT))) builder.suggest(one);
        return builder.buildFuture();
    }

    static CompletableFuture<Suggestions> suggest(Stream<String> strings, SuggestionsBuilder builder) {
        return suggest(strings.toList(), builder);
    }

    static CompletableFuture<Suggestions> suggest(String[] strings, SuggestionsBuilder builder) {
        return suggest(Arrays.asList(strings), builder);
    }

    static <T> CompletableFuture<Suggestions> suggest(Iterable<T> resources, SuggestionsBuilder builder, Function<T, String> stringFunction, Function<T, Message> suggestionFunction) {
        String typed = typed(builder);
        for (T one : resources) {
            String text = stringFunction.apply(one);
            if (matchesSubStr(typed, text.toLowerCase(Locale.ROOT))) builder.suggest(text, suggestionFunction.apply(one));
        }
        return builder.buildFuture();
    }

    static boolean matchesSubStr(String input, String substring) {
        int at = 0;
        while (!substring.startsWith(input, at)) {
            while (at < substring.length() && "._".indexOf(substring.charAt(at)) < 0) at++;
            if (at++ >= substring.length()) return false;
        }
        return true;
    }
}
