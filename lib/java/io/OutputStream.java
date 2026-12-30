package java.io;

import java.util.Objects;

/** The model of java.io.OutputStream: bytes written one after another, by its specification. */
public abstract class OutputStream implements Closeable, Flushable {
    public OutputStream() {}

    public static OutputStream nullOutputStream() {
        return new OutputStream() {
            private volatile boolean closed;

            private void verifyOpen() throws IOException {
                if (closed) throw new IOException("Stream closed");
            }

            @Override
            public void write(int b) throws IOException {
                verifyOpen();
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                Objects.checkFromIndexSize(off, len, b.length);
                verifyOpen();
            }

            @Override
            public void close() {
                closed = true;
            }
        };
    }

    public abstract void write(int b) throws IOException;

    public void write(byte[] b) throws IOException {
        write(b, 0, b.length);
    }

    public void write(byte[] b, int off, int len) throws IOException {
        Objects.checkFromIndexSize(off, len, b.length);
        for (int i = 0; i < len; i++) write(b[off + i]);
    }

    @Override
    public void flush() throws IOException {}

    @Override
    public void close() throws IOException {}
}
