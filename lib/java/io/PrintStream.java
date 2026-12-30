package java.io;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * The model of java.io.PrintStream: supports both System.out/System.err (via jWrite) and
 * arbitrary OutputStreams with configurable Charset and autoFlush.
 */
public class PrintStream extends FilterOutputStream implements Appendable {
    private final boolean errors;
    private final boolean systemStream;
    private final boolean autoFlush;
    private final Charset charset;
    private boolean trouble;

    /** Not the JDK's: the program's own output, or its errors. */
    PrintStream(boolean errors) {
        super(null);
        this.errors = errors;
        this.systemStream = true;
        this.autoFlush = true;
        this.charset = StandardCharsets.UTF_8;
    }

    public PrintStream(OutputStream out) {
        this(out, false, StandardCharsets.UTF_8);
    }

    public PrintStream(OutputStream out, boolean autoFlush) {
        this(out, autoFlush, StandardCharsets.UTF_8);
    }

    public PrintStream(OutputStream out, boolean autoFlush, String encoding) throws UnsupportedEncodingException {
        this(out, autoFlush, lookupCharset(encoding));
    }

    public PrintStream(OutputStream out, boolean autoFlush, Charset charset) {
        super(Objects.requireNonNull(out, "Null output stream"));
        this.errors = false;
        this.systemStream = false;
        this.autoFlush = autoFlush;
        this.charset = Objects.requireNonNull(charset, "charset");
    }

    private static Charset lookupCharset(String encoding) throws UnsupportedEncodingException {
        Objects.requireNonNull(encoding, "charsetName");
        try {
            return Charset.forName(encoding);
        } catch (RuntimeException ex) {
            throw new UnsupportedEncodingException(encoding);
        }
    }

    /** Not the JDK's: the two there are (System.out, System.err). */
    public static PrintStream jOf(boolean errors) {
        return new PrintStream(errors);
    }

    private static native void jWrite(boolean errors, String text);

    private void emitText(String text, boolean newline) {
        String s = newline ? text + "\n" : text;
        if (systemStream) {
            jWrite(errors, s);
            return;
        }
        try {
            out.write(s.getBytes(charset));
            if (autoFlush && (newline || text.indexOf('\n') >= 0)) out.flush();
        } catch (IOException ex) {
            trouble = true;
        }
    }

    public boolean checkError() {
        flush();
        return trouble;
    }

    public Charset charset() { return charset; }

    public void print(String s) { emitText(String.valueOf(s), false); }
    public void print(Object obj) { emitText(String.valueOf(obj), false); }
    public void print(boolean b) { emitText(String.valueOf(b), false); }
    public void print(char c) { emitText(String.valueOf(c), false); }
    public void print(int i) { emitText(String.valueOf(i), false); }
    public void print(long l) { emitText(String.valueOf(l), false); }
    public void print(float f) { emitText(String.valueOf(f), false); }
    public void print(double d) { emitText(String.valueOf(d), false); }
    public void print(char[] s) { emitText(new String(s), false); }

    public void println() { emitText("", true); }
    public void println(String x) { emitText(String.valueOf(x), true); }
    public void println(Object x) { emitText(String.valueOf(x), true); }
    public void println(boolean x) { emitText(String.valueOf(x), true); }
    public void println(char x) { emitText(String.valueOf(x), true); }
    public void println(int x) { emitText(String.valueOf(x), true); }
    public void println(long x) { emitText(String.valueOf(x), true); }
    public void println(float x) { emitText(String.valueOf(x), true); }
    public void println(double x) { emitText(String.valueOf(x), true); }
    public void println(char[] x) { emitText(new String(x), true); }

    @Override
    public PrintStream append(CharSequence csq) {
        print(String.valueOf(csq));
        return this;
    }

    @Override
    public PrintStream append(CharSequence csq, int start, int end) {
        CharSequence s = csq == null ? "null" : csq;
        print(s.subSequence(start, end).toString());
        return this;
    }

    @Override
    public PrintStream append(char c) {
        print(c);
        return this;
    }

    private static UnsupportedOperationException refused() {
        return new UnsupportedOperationException("bytes written to a PrintStream aren't modelled (horizon-port-neoforge)");
    }

    @Override
    public void write(int b) {
        if (systemStream) throw refused();
        try {
            out.write(b);
            if (autoFlush && b == '\n') out.flush();
        } catch (IOException ex) {
            trouble = true;
        }
    }

    @Override
    public void write(byte[] buf) throws IOException {
        if (systemStream) throw refused();
        write(buf, 0, buf.length);
    }

    @Override
    public void write(byte[] buf, int off, int len) {
        if (systemStream) throw refused();
        try {
            out.write(buf, off, len);
            if (autoFlush) out.flush();
        } catch (IOException ex) {
            trouble = true;
        }
    }

    @Override
    public void flush() {
        if (!systemStream && out != null) {
            try { out.flush(); } catch (IOException ex) { trouble = true; }
        }
    }

    @Override
    public void close() {
        if (!systemStream && out != null) {
            try { out.close(); } catch (IOException ex) { trouble = true; }
        }
    }
}
