package java.nio.channels;

import java.io.Closeable;
import java.io.IOException;

/** The model of java.nio.channels.Channel. */
public interface Channel extends Closeable {
    boolean isOpen();

    @Override
    void close() throws IOException;
}
