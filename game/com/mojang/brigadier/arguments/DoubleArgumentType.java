package com.mojang.brigadier.arguments;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class DoubleArgumentType implements com.mojang.brigadier.arguments.ArgumentType {
    public DoubleArgumentType(double p0, double p1) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.<init>");
    }
    public static com.mojang.brigadier.arguments.DoubleArgumentType doubleArg(double p0, double p1) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.equals");
    }
    public static double getDouble(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.getDouble");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.hashCode");
    }
    public java.lang.String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.brigadier.arguments.DoubleArgumentType.toString");
    }
}
