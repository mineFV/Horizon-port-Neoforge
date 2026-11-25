package net.minecraft.commands.arguments.coordinates;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Vec3Argument implements com.mojang.brigadier.arguments.ArgumentType {
    public Vec3Argument(boolean p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.Vec3Argument.<init>");
    }
    public static net.minecraft.commands.arguments.coordinates.Coordinates getCoordinates(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.Vec3Argument.getCoordinates");
    }
    public static net.minecraft.commands.arguments.coordinates.Vec3Argument vec3() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.coordinates.Vec3Argument.vec3");
    }
}
