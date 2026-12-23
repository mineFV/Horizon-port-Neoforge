package net.minecraft.client.resources.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/** The stand-in for the game's SoundInstance: a sound to play (SoundManager). */
public interface SoundInstance {
    ResourceLocation getLocation();

    SoundSource getSource();

    boolean isLooping();

    boolean isRelative();

    int getDelay();

    float getVolume();

    float getPitch();

    double getX();

    double getY();

    double getZ();

    enum Attenuation {
        NONE, LINEAR
    }
}
