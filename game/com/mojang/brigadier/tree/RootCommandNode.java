package com.mojang.brigadier.tree;

/** The stand-in for Brigadier's RootCommandNode: before a command's first word. */
public class RootCommandNode<S> extends CommandNode<S> {
    public RootCommandNode() {
        super(null, s -> true);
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
