package net.minecraft.client.resources.sounds;

import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.Weighted;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's Sound: one of the files a sound may be, as `sounds.json` has it: how loud, how high, how often it is taken, how far it is heard. */
public class Sound implements Weighted<Sound> {
    private final ResourceLocation location;
    private final float volume, pitch;
    private final int weight, attenuationDistance;

    /** Not the game's constructor, whose volume and pitch may be taken at random. */
    public Sound(ResourceLocation location, float volume, float pitch, int weight, int attenuationDistance) {
        this.location = location;
        this.volume = volume;
        this.pitch = pitch;
        this.weight = weight;
        this.attenuationDistance = attenuationDistance;
    }

    public ResourceLocation getLocation() {
        return location;
    }

    /** Not the game's: its volume, always the same. */
    public float horizonVolume() {
        return volume;
    }

    /** Not the game's: its pitch, always the same. */
    public float horizonPitch() {
        return pitch;
    }

    @Override
    public int getWeight() {
        return weight;
    }

    @Override
    public Sound getSound(RandomSource randomSource) {
        return this;
    }

    /** Horizon reads the files itself. */
    @Override
    public void preloadIfRequired(SoundEngine engine) {}

    public int getAttenuationDistance() {
        return attenuationDistance;
    }

    @Override
    public String toString() {
        return "Sound[" + location + "]";
    }
}
