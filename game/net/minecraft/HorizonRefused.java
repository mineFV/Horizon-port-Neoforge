package net.minecraft;

/**
 * What a refusing stand-in throws when run: a member of the game this tool doesn't model, named. The refusing stand-ins
 * are made from the game's signatures alone (its API, never its code) for the classes a mod names in code that the
 * machines observed in a server never run (essais' trace of 2026-11-25); each of their methods and constructors refuses,
 * and so does the initializer of a class whose static field a mod reads.
 */
public final class HorizonRefused {
    private HorizonRefused() {}

    public static UnsupportedOperationException of(String member) {
        return new UnsupportedOperationException(member + " isn't modelled (horizon-port-neoforge)");
    }

    /** A value a refusing stand-in can't give (a static field's, a superclass constructor's argument): refuses. */
    public static <T> T value(String member) {
        throw of(member);
    }
}
