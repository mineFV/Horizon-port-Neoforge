package net.minecraft.client.sounds;

import net.minecraft.util.RandomSource;

/** The stand-in for the game's Weighted: one of several sounds, taken as often as its weight says. */
public interface Weighted<T> {
    int getWeight();

    T getSound(RandomSource randomSource);

    void preloadIfRequired(SoundEngine engine);
}
