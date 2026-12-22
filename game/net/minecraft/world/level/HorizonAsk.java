package net.minecraft.world.level;

/** Not the game's: the one native of HorizonWorld's, apart so that `standins` can answer it from a world of the probe's (probe/natives/HorizonAsk.java). */
final class HorizonAsk {
    private HorizonAsk() {}

    /** Horizon's answer to a question ("block x y z": the state there); null when no world answers. */
    static native String ask(String question);
}
