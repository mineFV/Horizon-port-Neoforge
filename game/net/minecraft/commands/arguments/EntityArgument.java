package net.minecraft.commands.arguments;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class EntityArgument implements com.mojang.brigadier.arguments.ArgumentType {
    protected EntityArgument(boolean p0, boolean p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.EntityArgument.<init>");
    }
    public static net.minecraft.commands.arguments.EntityArgument entities() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.EntityArgument.entities");
    }
    public static java.util.Collection getEntities(com.mojang.brigadier.context.CommandContext p0, java.lang.String p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.commands.arguments.EntityArgument.getEntities");
    }
}
