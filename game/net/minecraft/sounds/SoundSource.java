package net.minecraft.sounds;

/**
 * The stand-in for the game's SoundSource: the sound categories, in the game's order, each with its name (observed:
 * InteractionProbe asks every constant's name, ordinal and valueOf).
 */
public enum SoundSource {
    MASTER("master"),
    MUSIC("music"),
    RECORDS("record"),
    WEATHER("weather"),
    BLOCKS("block"),
    HOSTILE("hostile"),
    NEUTRAL("neutral"),
    PLAYERS("player"),
    AMBIENT("ambient"),
    VOICE("voice");

    private final String name;

    SoundSource(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
