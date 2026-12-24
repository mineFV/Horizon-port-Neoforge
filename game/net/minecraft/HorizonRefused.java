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

    /**
     * The refusal that brought about what was thrown: itself, or what stopped the initializer of a class it uses (an
     * ExceptionInInitializerError, then a NoClassDefFoundError each time it is used again); null for anything else thrown.
     */
    public static UnsupportedOperationException behind(Throwable thrown) {
        if (thrown instanceof UnsupportedOperationException own) return own;
        Throwable e = thrown;
        for (int i = 0; i < 16 && e instanceof LinkageError; i++) {
            String said = e.getMessage();
            if (e instanceof ExceptionInInitializerError && said != null && said.startsWith("Exception java.lang.UnsupportedOperationException: ")) {
                return new UnsupportedOperationException(why(thrown), thrown);
            }
            e = e.getCause();
            if (e instanceof UnsupportedOperationException) return new UnsupportedOperationException(why(thrown), thrown);
        }
        return null;
    }

    /** What was thrown in a line, with what brought it about, and what that. */
    public static String why(Throwable thrown) {
        StringBuilder said = new StringBuilder();
        Throwable e = thrown;
        for (int i = 0; i < 16 && e != null; i++, e = e.getCause()) said.append(i == 0 ? "" : ", caused by ").append(e);
        return said.toString();
    }

    /** A value a refusing stand-in can't give (a static field's, a superclass constructor's argument): refuses. */
    public static <T> T value(String member) {
        throw of(member);
    }
}
