package com.mojang.brigadier.tree;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class CommandNode implements java.lang.Comparable {
    protected CommandNode() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.tree.CommandNode.<init>");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.tree.CommandNode.equals");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.tree.CommandNode.hashCode");
    }
}
