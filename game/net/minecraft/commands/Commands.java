package net.minecraft.commands;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Commands {
    protected Commands() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.Commands.<init>");
    }
    public static com.mojang.brigadier.builder.RequiredArgumentBuilder argument(java.lang.String p0, com.mojang.brigadier.arguments.ArgumentType p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.Commands.argument");
    }
    public static com.mojang.brigadier.builder.LiteralArgumentBuilder literal(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.Commands.literal");
    }
}
