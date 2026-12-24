package java.io;

/** The model of java.io.Closeable. */
public interface Closeable extends AutoCloseable {
    @Override
    void close() throws IOException;
}
