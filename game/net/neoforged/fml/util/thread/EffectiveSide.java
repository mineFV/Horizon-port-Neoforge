package net.neoforged.fml.util.thread;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class EffectiveSide {
    public EffectiveSide() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.util.thread.EffectiveSide.<init>");
    }
    public static net.neoforged.fml.LogicalSide get() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.util.thread.EffectiveSide.get");
    }
}
