package net.minecraft.client.resources.model;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface ModelState extends net.neoforged.neoforge.client.extensions.ModelStateExtension {
    default com.mojang.math.Transformation getRotation() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelState.getRotation");
    }
    default boolean isUvLocked() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.model.ModelState.isUvLocked");
    }
}
