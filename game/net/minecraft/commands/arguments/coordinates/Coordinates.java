package net.minecraft.commands.arguments.coordinates;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface Coordinates {
    net.minecraft.world.phys.Vec3 getPosition(net.minecraft.commands.CommandSourceStack p0);
}
