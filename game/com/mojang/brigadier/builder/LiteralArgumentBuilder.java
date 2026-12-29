package com.mojang.brigadier.builder;

import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

/** The stand-in for Brigadier's LiteralArgumentBuilder: a word of a command as it is made. */
public class LiteralArgumentBuilder<S> extends ArgumentBuilder<S, LiteralArgumentBuilder<S>> {
    private final String literal;

    protected LiteralArgumentBuilder(String literal) {
        this.literal = literal;
    }

    public static <S> LiteralArgumentBuilder<S> literal(String name) {
        return new LiteralArgumentBuilder<>(name);
    }

    @Override
    protected LiteralArgumentBuilder<S> getThis() {
        return this;
    }

    public String getLiteral() {
        return literal;
    }

    @Override
    public LiteralCommandNode<S> build() {
        LiteralCommandNode<S> result = new LiteralCommandNode<>(literal, getCommand(), getRequirement(), getRedirect(), getRedirectModifier(), isFork());
        for (CommandNode<S> argument : getArguments()) result.addChild(argument);
        return result;
    }
}
