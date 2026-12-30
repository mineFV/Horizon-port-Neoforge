package java.io;

import java.util.Objects;

/** The model of java.io.StringReader: character Reader over an in-memory String. */
public class StringReader extends Reader {
    private String source;
    private final int length;
    private int cursor;
    private int markPos;

    public StringReader(String s) {
        this.source = s;
        this.length = s.length();
    }

    private void checkOpen() throws IOException {
        if (source == null) throw new IOException("Stream closed");
    }

    @Override
    public int read() throws IOException {
        synchronized (lock) {
            checkOpen();
            return cursor >= length ? -1 : source.charAt(cursor++);
        }
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        synchronized (lock) {
            checkOpen();
            Objects.checkFromIndexSize(off, len, cbuf.length);
            if (len == 0) return 0;
            if (cursor >= length) return -1;
            int take = Math.min(length - cursor, len);
            source.getChars(cursor, cursor + take, cbuf, off);
            cursor += take;
            return take;
        }
    }

    @Override
    public long skip(long n) throws IOException {
        synchronized (lock) {
            checkOpen();
            if (cursor >= length) return 0L;
            long delta = Math.min(length - cursor, n);
            delta = Math.max(-cursor, delta);
            cursor += (int) delta;
            return delta;
        }
    }

    @Override
    public boolean ready() throws IOException {
        synchronized (lock) {
            checkOpen();
            return true;
        }
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    public void mark(int readAheadLimit) throws IOException {
        if (readAheadLimit < 0) throw new IllegalArgumentException("Read-ahead limit < 0");
        synchronized (lock) {
            checkOpen();
            markPos = cursor;
        }
    }

    @Override
    public void reset() throws IOException {
        synchronized (lock) {
            checkOpen();
            cursor = markPos;
        }
    }

    @Override
    public void close() {
        synchronized (lock) {
            source = null;
        }
    }
}
