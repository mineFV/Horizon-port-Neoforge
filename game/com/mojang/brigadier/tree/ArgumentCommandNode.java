package com.mojang.brigadier.tree;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import java.util.function.Predicate;

/** The stand-in for Brigadier's ArgumentCommandNode: an argument of a command, its name and its type. */
public class ArgumentCommandNode<S, T> extends CommandNode<S> {
    private final String name;
    private final ArgumentType<T> type;

    /** Not Brigadier's: its own takes where the command goes on elsewhere and what it suggests, which aren't modelled. */
    public ArgumentCommandNode(String name, ArgumentType<T> type, Command<S> command, Predicate<S> requirement) {
        super(command, requirement);
        this.name = name;
        this.type = type;
    }

    public ArgumentType<T> getType() {
        return type;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getUsageText() {
        return "<" + name + ">";
    }

    @Override
    protected String getSortedKey() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof ArgumentCommandNode<?, ?> node && name.equals(node.name) && type.equals(node.type) && super.equals(o);
    }

    @Override
    public int hashCode() {
        return 31 * name.hashCode() + type.hashCode();
    }

    @Override
    public String toString() {
        return "<argument " + name + ":" + type + ">";
    }
}
