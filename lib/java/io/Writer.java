package java.io;

import java.util.Objects;

/** The model of java.io.Writer: abstract character output stream. */
public abstract class Writer implements Appendable, Closeable, Flushable {
    protected Object lock;

    protected Writer() {
        this.lock = this;
    }

    protected Writer(Object lock) {
        this.lock = Objects.requireNonNull(lock);
    }

    public static Writer nullWriter() {
        return new Writer() {
            private volatile boolean closed;

            private void verifyOpen() throws IOException {
                if (closed) throw new IOException("Stream closed");
            }

            @Override
            public void write(int c) throws IOException {
                verifyOpen();
            }

            @Override
            public void write(char[] cbuf, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, cbuf.length);
                verifyOpen();
            }

            @Override
            public void write(String str) throws IOException {
                Objects.requireNonNull(str);
                verifyOpen();
            }

            @Override
            public void write(String str, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, str.length());
                verifyOpen();
            }

            @Override
            public Writer append(CharSequence csq) throws IOException {
                verifyOpen();
                return this;
            }

            @Override
            public Writer append(CharSequence csq, int start, int end) throws IOException {
                verifyOpen();
                if (csq != null) Objects.checkFromToIndex(start, end, csq.length());
                return this;
            }

            @Override
            public Writer append(char c) throws IOException {
                verifyOpen();
                return this;
            }

            @Override
            public void flush() throws IOException {
                verifyOpen();
            }

            @Override
            public void close() {
                closed = true;
            }
        };
    }

    public void write(int c) throws IOException {
        synchronized (lock) {
            char[] one = {(char) c};
            write(one, 0, 1);
        }
    }

    public void write(char[] cbuf) throws IOException {
        write(cbuf, 0, cbuf.length);
    }

    public abstract void write(char[] cbuf, int off, int len) throws IOException;

    public void write(String str) throws IOException {
        write(str, 0, str.length());
    }

    public void write(String str, int off, int len) throws IOException {
        synchronized (lock) {
            char[] buf = new char[len];
            str.getChars(off, off + len, buf, 0);
            write(buf, 0, len);
        }
    }

    @Override
    public Writer append(CharSequence csq) throws IOException {
        write(String.valueOf(csq));
        return this;
    }

    @Override
    public Writer append(CharSequence csq, int start, int end) throws IOException {
        CharSequence s = csq == null ? "null" : csq;
        return append(s.subSequence(start, end));
    }

    @Override
    public Writer append(char c) throws IOException {
        write(c);
        return this;
    }

    @Override
    public abstract void flush() throws IOException;

    @Override
    public abstract void close() throws IOException;
}
