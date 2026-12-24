package net.minecraft.client;

/** The stand-in for the game's ParticleStatus: how many particles the player wants (its number and its text's key observed: DrawProbe). */
public enum ParticleStatus implements net.minecraft.util.OptionEnum {
    ALL, DECREASED, MINIMAL;

    @Override
    public String getKey() {
        return "options.particles." + name().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public int getId() {
        return ordinal();
    }

    public static ParticleStatus byId(int id) {
        return values()[Math.floorMod(id, 3)];
    }
}
