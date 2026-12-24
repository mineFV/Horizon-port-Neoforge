package com.mojang.brigadier;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;

/**
 * The stand-in for Brigadier's CommandDispatcher: the tree of the commands a mod registers (observed: CommandProbe), which Horizon's own dispatcher
 * is given (HorizonCommands): it reads what a player types.
 */
public class CommandDispatcher<S> {
    private final RootCommandNode<S> root;

    public CommandDispatcher() {
        this(new RootCommandNode<>());
    }

    public CommandDispatcher(RootCommandNode<S> root) {
        this.root = root;
    }

    /** At the root, beside those of the same name when there are (CommandNode.addChild). */
    public LiteralCommandNode<S> register(LiteralArgumentBuilder<S> command) {
        LiteralCommandNode<S> build = command.build();
        root.addChild(build);
        return build;
    }

    public RootCommandNode<S> getRoot() {
        return root;
    }
}
