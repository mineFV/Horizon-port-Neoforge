package net.minecraft.commands.arguments.coordinates;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's Vec3Argument: a place, which Horizon has found from where the command is run. */
public class Vec3Argument implements ArgumentType<Coordinates> {
    public static Vec3Argument vec3() {
        return new Vec3Argument();
    }

    public static Coordinates getCoordinates(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Coordinates.class);
    }

    public static Vec3 getVec3(CommandContext<CommandSourceStack> context, String name) {
        return getCoordinates(context, name).getPosition(context.getSource());
    }
}
