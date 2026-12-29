package com.mojang.brigadier.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The stand-in for Brigadier's ArgumentType (MIT): what an argument is. Horizon's dispatcher reads those it has a kind for (HorizonCommands), so the
 * game's own types aren't read here: only Brigadier's and a mod's are.
 */
public interface ArgumentType<T> {
    default T parse(StringReader reader) throws CommandSyntaxException {
        throw net.minecraft.HorizonRefused.of(getClass().getName() + ".parse, which Horizon's dispatcher does");
    }

    default <S> T parse(StringReader reader, S source) throws CommandSyntaxException {
        return parse(reader);
    }

    default <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return Suggestions.empty();
    }

    default Collection<String> getExamples() {
        return List.of();
    }
}
