package net.minecraft.client.resources.sounds;

/** The stand-in for the game's TickableSoundInstance: a sound that changes as it goes, until it stops. */
public interface TickableSoundInstance extends SoundInstance {
    boolean isStopped();

    void tick();
}
