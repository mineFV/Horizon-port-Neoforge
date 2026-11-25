package net.neoforged.fml;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class InterModComms {
    public InterModComms() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.InterModComms.<init>");
    }
    public static boolean sendTo(java.lang.String p0, java.lang.String p1, java.util.function.Supplier p2) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.InterModComms.sendTo");
    }
}
