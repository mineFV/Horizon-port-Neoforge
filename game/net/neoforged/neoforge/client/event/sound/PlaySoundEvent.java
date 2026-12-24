package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;

/** The stand-in for NeoForge's PlaySoundEvent: a sound is about to be heard: a mod may have another, or none. */
public class PlaySoundEvent extends SoundEvent {
    private final SoundInstance originalSound;
    private SoundInstance sound;

    public PlaySoundEvent(SoundEngine engine, SoundInstance sound) {
        super(engine);
        this.originalSound = sound;
        this.sound = sound;
    }

    public SoundInstance getSound() {
        return sound;
    }

    public void setSound(SoundInstance sound) {
        this.sound = sound;
    }

    public String getName() {
        return originalSound.getLocation().getPath();
    }

    public SoundInstance getOriginalSound() {
        return originalSound;
    }
}
