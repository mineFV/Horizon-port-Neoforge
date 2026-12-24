package net.minecraft.client.resources.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;

/** The stand-in for the game's SoundInstance: a sound to play (SoundManager). */
public interface SoundInstance {
    ResourceLocation getLocation();

    net.minecraft.client.sounds.WeighedSoundEvents resolve(net.minecraft.client.sounds.SoundManager manager);

    Sound getSound();

    SoundSource getSource();

    boolean isLooping();

    boolean isRelative();

    int getDelay();

    float getVolume();

    float getPitch();

    double getX();

    double getY();

    double getZ();

    Attenuation getAttenuation();

    /** Whether it is played though it can't be heard yet. */
    default boolean canStartSilent() {
        return false;
    }

    default boolean canPlaySound() {
        return true;
    }

    enum Attenuation {
        NONE, LINEAR
    }
}
