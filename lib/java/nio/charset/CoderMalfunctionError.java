package java.nio.charset;

/** The model of java.nio.charset.CoderMalfunctionError. */
public class CoderMalfunctionError extends Error {
    public CoderMalfunctionError(Exception cause) {
        super(cause);
    }
}
