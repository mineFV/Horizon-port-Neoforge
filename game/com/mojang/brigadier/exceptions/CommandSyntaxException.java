package com.mojang.brigadier.exceptions;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CommandSyntaxException extends java.lang.Exception {
    public CommandSyntaxException(com.mojang.brigadier.exceptions.CommandExceptionType p0, com.mojang.brigadier.Message p1) {
        super();
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.exceptions.CommandSyntaxException.<init>");
    }
    public java.lang.String getMessage() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.exceptions.CommandSyntaxException.getMessage");
    }
}
