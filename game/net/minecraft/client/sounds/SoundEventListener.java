package net.minecraft.client.sounds;

import net.minecraft.client.resources.sounds.SoundInstance;

/** The stand-in for the game's SoundEventListener: told of each sound that is played, and how far it is heard. */
public interface SoundEventListener {
    void onPlaySound(SoundInstance sound, WeighedSoundEvents accessor, float range);
}
