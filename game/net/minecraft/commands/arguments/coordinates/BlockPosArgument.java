package net.minecraft.commands.arguments.coordinates;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class BlockPosArgument implements com.mojang.brigadier.arguments.ArgumentType {
    public static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType ERROR_OUT_OF_WORLD = net.minecraft.HorizonRefused.<com.mojang.brigadier.exceptions.SimpleCommandExceptionType>value("net.minecraft.commands.arguments.coordinates.BlockPosArgument.ERROR_OUT_OF_WORLD");
    public BlockPosArgument() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.BlockPosArgument.<init>");
    }
    public static net.minecraft.commands.arguments.coordinates.BlockPosArgument blockPos() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos");
    }
    public static net.minecraft.core.BlockPos getLoadedBlockPos(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos");
    }
}
