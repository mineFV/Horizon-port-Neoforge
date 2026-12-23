package net.minecraft.world.level;

/** Not the game's: a question to Horizon (its world, HorizonWorld; its client, the mod's screens), apart so that `standins` can answer it from a world of the probe's (probe/natives/HorizonAsk.java). */
public final class HorizonAsk {
    private HorizonAsk() {}

    /** Horizon's answer to a question ("block x y z": the state there); null when no world answers. */
    public static native String ask(String question);

    /** As `ask`, for an answer that is a tag (an entity's stack); null when no world answers, or with none. */
    public static native net.minecraft.nbt.Tag tag(String question);
}
