package com.mojang.brigadier.tree;

import com.mojang.brigadier.Command;
import java.util.function.Predicate;

/** The stand-in for Brigadier's LiteralCommandNode: a word of a command. */
public class LiteralCommandNode<S> extends CommandNode<S> {
    private final String literal;

    /** Not Brigadier's: its own takes where the command goes on elsewhere, which isn't modelled. */
    public LiteralCommandNode(String literal, Command<S> command, Predicate<S> requirement) {
        super(command, requirement);
        this.literal = literal;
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
