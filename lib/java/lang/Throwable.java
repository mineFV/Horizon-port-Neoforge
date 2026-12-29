package java.lang;

/**
 * The model of java.lang.Throwable: its message and its cause, as the API specifies them (a cause not yet given is
 * the throwable itself, so that initCause can tell). No stack trace is kept: printStackTrace says what was thrown and what
 * brought it about, not where, getStackTrace gives an empty one, and fillInStackTrace does nothing.
 */
public class Throwable implements java.io.Serializable {
    private String detailMessage;
    private StackTraceElement[] trace;
    private Throwable cause = this;
    /** The exceptions suppressed for this one (try-with-resources), none yet when null. */
    private Throwable[] suppressedExceptions;
    /** Its fields' defaults are what the runtime's own exceptions (made without a constructor) need: suppression on. */
    private boolean suppressionOff;

    public Throwable() {}

    public Throwable(String message) {
        detailMessage = message;
    }

    public Throwable(String message, Throwable cause) {
        detailMessage = message;
        this.cause = cause;
    }

    public Throwable(Throwable cause) {
        detailMessage = cause == null ? null : cause.toString();
        this.cause = cause;
    }

    protected Throwable(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        detailMessage = message;
        this.cause = cause;
        suppressionOff = !enableSuppression;
    }

    /** Not synchronized, as the JDK's is: the translation runs one thread. */
    public final void addSuppressed(Throwable exception) {
        if (exception == this) throw new IllegalArgumentException("Self-suppression not permitted", exception);
        java.util.Objects.requireNonNull(exception, "Cannot suppress a null exception.");
        if (suppressionOff) return;
        // An array by hand, not a list's: a cast to Throwable[] would ask it of every array there is, which can't be told of one whose class is another program's.
        int there = suppressedExceptions == null ? 0 : suppressedExceptions.length;
        Throwable[] all = new Throwable[there + 1];
        for (int i = 0; i < there; i++) all[i] = suppressedExceptions[i];
        all[there] = exception;
        suppressedExceptions = all;
    }

    public final Throwable[] getSuppressed() {
        Throwable[] all = new Throwable[suppressedExceptions == null ? 0 : suppressedExceptions.length];
        for (int i = 0; i < all.length; i++) all[i] = suppressedExceptions[i];
        return all;
    }

    public String getMessage() {
        return detailMessage;
    }

    public String getLocalizedMessage() {
        return getMessage();
    }

    public Throwable getCause() {
        return cause == this ? null : cause;
    }

    public Throwable initCause(Throwable cause) {
        if (this.cause != this) {
            throw new IllegalStateException("Can't overwrite cause with ".concat(cause == null ? "a null" : cause.toString()), this);
        }
        if (cause == this) throw new IllegalArgumentException("Self-causation not permitted", this);
        this.cause = cause;
        return this;
    }

    public Throwable fillInStackTrace() {
        return this;
    }

    /** What it was given (setStackTrace), else an empty one, as the specification lets a machine give that keeps none. */
    public StackTraceElement[] getStackTrace() {
        return trace == null ? new StackTraceElement[0] : trace.clone();
    }

    public void setStackTrace(StackTraceElement[] stackTrace) {
        StackTraceElement[] given = stackTrace.clone();
        for (int i = 0; i < given.length; i++) if (given[i] == null) throw new NullPointerException("stackTrace[".concat(String.valueOf(i)).concat("]"));
        trace = given;
    }

    public String toString() {
        String s = jClassName();
        String message = getLocalizedMessage();
        return message != null ? s.concat(": ").concat(message) : s;
    }

    /** To the program's errors, as the JDK prints it, without the lines saying where. */
    public void printStackTrace() {
        String said = toString().concat("\n");
        Throwable e = getCause();
        for (int i = 0; i < 100 && e != null; i++, e = e.getCause()) said = said.concat("Caused by: ").concat(e.toString()).concat("\n");
        System.err.print(said);
    }
}
