package com.mojang.brigadier.builder;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RequiredArgumentBuilder extends com.mojang.brigadier.builder.ArgumentBuilder {
    public RequiredArgumentBuilder(java.lang.String p0, com.mojang.brigadier.arguments.ArgumentType p1) {
        super();
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.builder.RequiredArgumentBuilder.<init>");
    }
}
