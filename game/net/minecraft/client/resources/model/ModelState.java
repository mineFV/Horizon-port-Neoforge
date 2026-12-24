package net.minecraft.client.resources.model;

import com.mojang.math.Transformation;

/** The stand-in for the game's ModelState: how a model is turned as it is baked. */
public interface ModelState extends net.neoforged.neoforge.client.extensions.ModelStateExtension {
    default Transformation getRotation() {
        return Transformation.identity();
    }

    default boolean isUvLocked() {
        return false;
    }
}
