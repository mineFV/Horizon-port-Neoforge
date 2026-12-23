package net.minecraft.world.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum GameType implements net.minecraft.util.StringRepresentable {
    SURVIVAL, CREATIVE, ADVENTURE, SPECTATOR;

    public java.lang.String getSerializedName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameType.getSerializedName");
    }
}
