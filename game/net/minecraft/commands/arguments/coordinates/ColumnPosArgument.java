package net.minecraft.commands.arguments.coordinates;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ColumnPosArgument implements com.mojang.brigadier.arguments.ArgumentType {
    public ColumnPosArgument() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.ColumnPosArgument.<init>");
    }
    public static net.minecraft.commands.arguments.coordinates.ColumnPosArgument columnPos() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.ColumnPosArgument.columnPos");
    }
    public static net.minecraft.server.level.ColumnPos getColumnPos(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.ColumnPosArgument.getColumnPos");
    }
}
