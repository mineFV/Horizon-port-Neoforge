package java.io;

import java.nio.CharBuffer;
import java.util.Objects;

/** The model of java.io.Reader: abstract character input stream. */
public abstract class Reader implements Readable, Closeable {
    protected Object lock;

    protected Reader() {
        this.lock = this;
    }

    protected Reader(Object lock) {
        this.lock = Objects.requireNonNull(lock);
    }

    public static Reader nullReader() {
        return new Reader() {
            private volatile boolean closed;

            private void verifyOpen() throws IOException {
                if (closed) throw new IOException("Stream closed");
            }

            @Override
            public int read() throws IOException {
                verifyOpen();
                return -1;
            }

            @Override
            public int read(char[] cbuf, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, cbuf.length);
                verifyOpen();
                return len == 0 ? 0 : -1;
            }

            @Override
            public int read(CharBuffer target) throws IOException {
                Objects.requireNonNull(target);
                verifyOpen();
                return -1;
            }

            @Override
            public boolean ready() throws IOException {
                verifyOpen();
                return false;
            }

            @Override
            public long skip(long n) throws IOException {
                verifyOpen();
                return 0L;
            }

            @Override
            public long transferTo(Writer out) throws IOException {
                Objects.requireNonNull(out);
                verifyOpen();
                return 0L;
            }

            @Override
            public void close() {
                closed = true;
            }
        };
    }

    @Override
    public int read(CharBuffer target) throws IOException {
        int len = target.remaining();
        char[] buf = new char[len];
        int got = read(buf, 0, len);
        if (got > 0) target.put(buf, 0, got);
        return got;
    }

    public int read() throws IOException {
        char[] one = new char[1];
        return read(one, 0, 1) == -1 ? -1 : one[0];
    }

    public int read(char[] cbuf) throws IOException {
        return read(cbuf, 0, cbuf.length);
    }

    public abstract int read(char[] cbuf, int off, int len) throws IOException;

    public long skip(long n) throws IOException {
        if (n < 0L) throw new IllegalArgumentException("skip value is negative");
        int chunk = (int) Math.min(n, 8192L);
        char[] scratch = new char[chunk];
        synchronized (lock) {
            long left = n;
            while (left > 0L) {
                int got = read(scratch, 0, (int) Math.min(left, chunk));
                if (got == -1) break;
                left -= got;
            }
            return n - left;
        }
    }

    public boolean ready() throws IOException {
        return false;
    }

    public boolean markSupported() {
        return false;
    }

    public void mark(int readAheadLimit) throws IOException {
        throw new IOException("mark() not supported");
    }

    public void reset() throws IOException {
        throw new IOException("reset() not supported");
    }

    @Override
    public abstract void close() throws IOException;

    public long transferTo(Writer out) throws IOException {
        Objects.requireNonNull(out);
        long moved = 0L;
        char[] buf = new char[8192];
        int n;
        while ((n = read(buf, 0, buf.length)) >= 0) {
            out.write(buf, 0, n);
            moved += n;
        }
        return moved;
    }
}
