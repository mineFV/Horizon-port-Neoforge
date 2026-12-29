package com.mojang.brigadier.tree;

/** The stand-in for Brigadier's RootCommandNode: before a command's first word. */
public class RootCommandNode<S> extends CommandNode<S> {
    public RootCommandNode() {
        super(null, s -> true, null, null, false);
    }

    @Override
    public java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> listSuggestions(com.mojang.brigadier.context.CommandContext<S> context,
            com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        return com.mojang.brigadier.suggestion.Suggestions.empty();
    }

    @Override
    public java.util.Collection<String> getExamples() {
        return java.util.List.of();
    }

    @Override
    public com.mojang.brigadier.builder.ArgumentBuilder<S, ?> createBuilder() {
        throw new IllegalStateException("Cannot convert root into a builder");
    }

    @Override
    public String getName() {
        return "";
    }

    @Override
    public String getUsageText() {
        return "";
    }

    @Override
    protected String getSortedKey() {
        return "";
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof RootCommandNode && super.equals(o);
    }

    @Override
    public String toString() {
        return "<root>";
    }
}
