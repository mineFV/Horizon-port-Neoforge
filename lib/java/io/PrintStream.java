package java.io;

/**
 * The model of java.io.PrintStream, for System.out and System.err alone: texts written to the program's output or its errors, in
 * UTF-8. One over another stream isn't modelled.
 */
public class PrintStream extends FilterOutputStream {
    private final boolean errors;

    /** Not the JDK's: the program's own output, or its errors. */
    PrintStream(boolean errors) {
        super(null);
        this.errors = errors;
    }

    /** Not the JDK's: the two there are (System.out, System.err). */
    public static PrintStream jOf(boolean errors) {
        return new PrintStream(errors);
    }

    private static native void jWrite(boolean errors, String text);

    public void print(String s) {
        jWrite(errors, String.valueOf(s));
    }

    public void print(Object obj) {
        jWrite(errors, String.valueOf(obj));
    }

    public void print(boolean b) {
        jWrite(errors, String.valueOf(b));
    }

    public void print(char c) {
        jWrite(errors, String.valueOf(c));
    }

    public void print(int i) {
        jWrite(errors, String.valueOf(i));
    }

    public void print(long l) {
        jWrite(errors, String.valueOf(l));
    }

    public void print(float f) {
        jWrite(errors, String.valueOf(f));
    }

    public void print(double d) {
        jWrite(errors, String.valueOf(d));
    }

    public void println() {
        jWrite(errors, "\n");
    }

    public void println(String x) {
        jWrite(errors, String.valueOf(x) + "\n");
    }

    public void println(Object x) {
        jWrite(errors, String.valueOf(x) + "\n");
    }

    public void println(boolean x) {
        jWrite(errors, x + "\n");
    }

    public void println(char x) {
        jWrite(errors, x + "\n");
    }

    public void println(int x) {
        jWrite(errors, x + "\n");
    }

    public void println(long x) {
        jWrite(errors, x + "\n");
    }

    public void println(float x) {
        jWrite(errors, x + "\n");
    }

    public void println(double x) {
        jWrite(errors, x + "\n");
    }

    private static UnsupportedOperationException refused() {
        return new UnsupportedOperationException("bytes written to a PrintStream aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public void write(int b) {
        throw refused();
    }

    @Override
    public void write(byte[] buf) throws IOException {
        throw refused();
    }

    @Override
    public void write(byte[] buf, int off, int len) {
        throw refused();
    }

    @Override
    public void flush() {}

    @Override
    public void close() {}
}
