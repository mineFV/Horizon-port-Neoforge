package com.mojang.brigadier.tree;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/** The stand-in for Brigadier's LiteralCommandNode: a word of a command. */
public class LiteralCommandNode<S> extends CommandNode<S> {
    private final String literal;

    public LiteralCommandNode(String literal, Command<S> command, Predicate<S> requirement, CommandNode<S> redirect, RedirectModifier<S> modifier, boolean forks) {
        super(command, requirement, redirect, modifier, forks);
        this.literal = literal;
    }

    @Override
    public CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return literal.toLowerCase(java.util.Locale.ROOT).startsWith(builder.getRemainingLowerCase()) ? builder.suggest(literal).buildFuture() : Suggestions.empty();
    }

    @Override
    public Collection<String> getExamples() {
        return Collections.singleton(literal);
    }

    @Override
    public LiteralArgumentBuilder<S> createBuilder() {
        LiteralArgumentBuilder<S> builder = LiteralArgumentBuilder.literal(literal);
        builder.requires(getRequirement());
        builder.forward(getRedirect(), getRedirectModifier(), isFork());
        if (getCommand() != null) builder.executes(getCommand());
        return builder;
    }

    public String getLiteral() {
        return literal;
    }

    @Override
    public String getName() {
        return literal;
    }

    @Override
    public String getUsageText() {
        return literal;
    }

    @Override
    protected String getSortedKey() {
        return literal;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof LiteralCommandNode<?> node && literal.equals(node.literal) && super.equals(o);
    }

    @Override
    public int hashCode() {
        return 31 * literal.hashCode() + super.hashCode();
    }

    @Override
    public String toString() {
        return "<literal " + literal + ">";
    }
}
