package java.io;

import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

/**
 * The model of java.io.SequenceInputStream: concatenates a sequence of InputStreams, closing each
 * as it reaches EOF and advancing to the next.
 */
public class SequenceInputStream extends InputStream {
    private final Enumeration<? extends InputStream> sources;
    private InputStream current;

    public SequenceInputStream(Enumeration<? extends InputStream> e) {
        this.sources = e;
        advanceQuiet();
    }

    public SequenceInputStream(InputStream s1, InputStream s2) {
        this(Collections.enumeration(List.of(s1, s2)));
    }

    private void advanceQuiet() {
        try {
            advance();
        } catch (IOException ex) {
            throw new Error("panic");
        }
    }

    private void advance() throws IOException {
        if (current != null) current.close();
        if (sources.hasMoreElements()) {
            current = sources.nextElement();
            if (current == null) throw new NullPointerException();
        } else {
            current = null;
        }
    }

    @Override
    public int available() throws IOException {
        return current == null ? 0 : current.available();
    }

    @Override
    public int read() throws IOException {
        while (current != null) {
            int b = current.read();
            if (b != -1) return b;
            advance();
        }
        return -1;
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        if (current == null) return -1;
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        while (current != null) {
            int got = current.read(b, off, len);
            if (got > 0) return got;
            advance();
        }
        return -1;
    }

    @Override
    public void close() throws IOException {
        IOException first = null;
        while (current != null) {
            try {
                current.close();
            } catch (IOException e) {
                if (first == null) first = e;
                else first.addSuppressed(e);
            }
            if (sources.hasMoreElements()) {
                current = sources.nextElement();
            } else {
                current = null;
            }
        }
        if (first != null) throw first;
    }
}
