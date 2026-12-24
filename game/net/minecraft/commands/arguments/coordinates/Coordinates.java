package net.minecraft.commands.arguments.coordinates;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's Coordinates: a place a player names, from where they are or not. */
public interface Coordinates {
    Vec3 getPosition(CommandSourceStack source);
}
