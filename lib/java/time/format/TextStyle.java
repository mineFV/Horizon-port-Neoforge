package java.time.format;

/** The model of java.time.format.TextStyle. */
public enum TextStyle {
    FULL(false),
    FULL_STANDALONE(true),
    SHORT(false),
    SHORT_STANDALONE(true),
    NARROW(false),
    NARROW_STANDALONE(true);

    private final boolean standalone;

    TextStyle(boolean standalone) {
        this.standalone = standalone;
    }

    public boolean isStandalone() {
        return standalone;
    }

    public TextStyle asStandalone() {
        return values()[ordinal() | 1];
    }

    public TextStyle asNormal() {
        return values()[ordinal() & ~1];
    }
}
