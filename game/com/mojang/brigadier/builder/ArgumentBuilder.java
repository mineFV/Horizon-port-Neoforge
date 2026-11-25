package com.mojang.brigadier.builder;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class ArgumentBuilder {
    public ArgumentBuilder() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.builder.ArgumentBuilder.<init>");
    }
    public com.mojang.brigadier.builder.ArgumentBuilder executes(com.mojang.brigadier.Command p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.builder.ArgumentBuilder.executes");
    }
    public com.mojang.brigadier.builder.ArgumentBuilder requires(java.util.function.Predicate p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.builder.ArgumentBuilder.requires");
    }
    public com.mojang.brigadier.builder.ArgumentBuilder then(com.mojang.brigadier.builder.ArgumentBuilder p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.builder.ArgumentBuilder.then");
    }
}
