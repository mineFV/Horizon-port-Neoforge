package net.minecraft.client.resources.sounds;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** The stand-in for the game's SimpleSoundInstance: a sound of the interface's (observed, ClientProbe: a quarter of the volume, unless it is given). */
public class SimpleSoundInstance extends AbstractSoundInstance {
    private SimpleSoundInstance(SoundEvent soundEvent, float volume, float pitch) {
        super(soundEvent, SoundSource.MASTER, net.minecraft.util.RandomSource.create());
        this.volume = volume;
        this.pitch = pitch;
        this.relative = true;
        this.attenuation = SoundInstance.Attenuation.NONE;
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch) {
        return forUI(sound, pitch, 0.25F);
    }

    public static SimpleSoundInstance forUI(Holder<SoundEvent> soundHolder, float pitch) {
        return forUI(soundHolder.value(), pitch);
    }

    public static SimpleSoundInstance forUI(SoundEvent sound, float pitch, float volume) {
        return new SimpleSoundInstance(sound, volume, pitch);
    }
}
