package com.mojang.brigadier.exceptions;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class SimpleCommandExceptionType implements com.mojang.brigadier.exceptions.CommandExceptionType {
    public SimpleCommandExceptionType(com.mojang.brigadier.Message p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.exceptions.SimpleCommandExceptionType.<init>");
    }
    public com.mojang.brigadier.exceptions.CommandSyntaxException create() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.exceptions.SimpleCommandExceptionType.create");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.exceptions.SimpleCommandExceptionType.toString");
    }
}
