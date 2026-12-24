package java.io;

/** The model of java.io.OutputStream: bytes written one after another, by its specification. */
public abstract class OutputStream implements Closeable, Flushable {
    public OutputStream() {}

    public abstract void write(int b) throws IOException;

    public void write(byte[] b) throws IOException {
        write(b, 0, b.length);
    }

    public void write(byte[] b, int off, int len) throws IOException {
        java.util.Objects.checkFromIndexSize(off, len, b.length);
        for (int i = 0; i < len; i++) write(b[off + i]);
    }

    @Override
    public void flush() throws IOException {}

    @Override
    public void close() throws IOException {}
}
