package net.minecraft.client.resources.sounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** The stand-in for the game's AbstractSoundInstance: what a sound is played with. */
public abstract class AbstractSoundInstance implements SoundInstance {
    protected final SoundSource source;
    protected final ResourceLocation location;
    protected float volume = 1.0F;
    protected float pitch = 1.0F;
    protected double x;
    protected double y;
    protected double z;
    protected boolean looping;
    protected int delay;
    protected SoundInstance.Attenuation attenuation = SoundInstance.Attenuation.LINEAR;
    protected boolean relative;
    protected RandomSource random;

    protected AbstractSoundInstance(SoundEvent soundEvent, SoundSource source, RandomSource random) {
        this(soundEvent.getLocation(), source, random);
    }

    protected AbstractSoundInstance(ResourceLocation location, SoundSource source, RandomSource random) {
        this.location = location;
        this.source = source;
        this.random = random;
    }

    @Override
    public ResourceLocation getLocation() {
        return location;
    }

    @Override
    public SoundSource getSource() {
        return source;
    }

    @Override
    public boolean isLooping() {
        return looping;
    }

    @Override
    public int getDelay() {
        return delay;
    }

    @Override
    public float getVolume() {
        return volume;
    }

    @Override
    public float getPitch() {
        return pitch;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public double getZ() {
        return z;
    }

    public SoundInstance.Attenuation getAttenuation() {
        return attenuation;
    }

    @Override
    public boolean isRelative() {
        return relative;
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.resources.sounds.AbstractSoundInstance.toString");
    }
}
