package com.mojang.brigadier.arguments;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class StringArgumentType implements com.mojang.brigadier.arguments.ArgumentType {
    protected StringArgumentType() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.StringArgumentType.<init>");
    }
    public static java.lang.String getString(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.StringArgumentType.getString");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.StringArgumentType.toString");
    }
    public static com.mojang.brigadier.arguments.StringArgumentType word() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.StringArgumentType.word");
    }
}
