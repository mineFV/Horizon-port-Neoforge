package net.minecraft.commands.arguments;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class DimensionArgument implements com.mojang.brigadier.arguments.ArgumentType {
    public DimensionArgument() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.DimensionArgument.<init>");
    }
    public static net.minecraft.commands.arguments.DimensionArgument dimension() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.DimensionArgument.dimension");
    }
    public static net.minecraft.server.level.ServerLevel getDimension(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.DimensionArgument.getDimension");
    }
}
