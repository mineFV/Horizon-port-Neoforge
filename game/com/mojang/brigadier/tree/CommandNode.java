package com.mojang.brigadier.tree;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.RedirectModifier;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

/** The stand-in for Brigadier's CommandNode: a word or an argument of a command, what it does when it ends there, and those after it by their names (observed: CommandProbe). */
public abstract class CommandNode<S> implements Comparable<CommandNode<S>> {
    private final Map<String, CommandNode<S>> children = new LinkedHashMap<>();
    private final Predicate<S> requirement;
    private final CommandNode<S> redirect;
    private final RedirectModifier<S> modifier;
    private final boolean forks;
    private Command<S> command;

    protected CommandNode(Command<S> command, Predicate<S> requirement, CommandNode<S> redirect, RedirectModifier<S> modifier, boolean forks) {
        this.command = command;
        this.requirement = requirement;
        this.redirect = redirect;
        this.modifier = modifier;
        this.forks = forks;
    }

    /** Where it goes on, when that is elsewhere. */
    public CommandNode<S> getRedirect() {
        return redirect;
    }

    public RedirectModifier<S> getRedirectModifier() {
        return modifier;
    }

    public boolean isFork() {
        return forks;
    }

    /** What may be typed there. */
    public abstract CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) throws CommandSyntaxException;

    public abstract Collection<String> getExamples();

    public abstract ArgumentBuilder<S, ?> createBuilder();

    public Command<S> getCommand() {
        return command;
    }

    public Collection<CommandNode<S>> getChildren() {
        return children.values();
    }

    public CommandNode<S> getChild(String name) {
        return children.get(name);
    }

    public boolean canUse(S source) {
        return requirement.test(source);
    }

    public Predicate<S> getRequirement() {
        return requirement;
    }

    /** One of the same name takes its command when it has one, and what comes after it. */
    public void addChild(CommandNode<S> node) {
        if (node instanceof RootCommandNode) throw new UnsupportedOperationException("Cannot add a RootCommandNode as a child to any other CommandNode");
        CommandNode<S> child = children.get(node.getName());
        if (child == null) {
            children.put(node.getName(), node);
            return;
        }
        if (node.command != null) child.command = node.command;
        for (CommandNode<S> grandchild : node.getChildren()) child.addChild(grandchild);
    }

    public abstract String getName();

    public abstract String getUsageText();

    protected abstract String getSortedKey();

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof CommandNode<?> node && children.equals(node.children) && java.util.Objects.equals(command, node.command);
    }

    @Override
    public int hashCode() {
        return 31 * children.hashCode() + (command != null ? command.hashCode() : 0);
    }

    /** The words first, then the arguments, each by its name. */
    @Override
    public int compareTo(CommandNode<S> o) {
        if (this instanceof LiteralCommandNode == o instanceof LiteralCommandNode) return getSortedKey().compareTo(o.getSortedKey());
        return o instanceof LiteralCommandNode ? 1 : -1;
    }
}
