package net.minecraft.client.sounds;

/** Not the game's: a sound going on: Horizon's number for it, the volume it was last given. */
final class HorizonPlayed {
    final String number;
    float volume;

    HorizonPlayed(String number, float volume) {
        this.number = number;
        this.volume = volume;
    }
}
