package java.lang;

import java.io.IOException;
import java.nio.CharBuffer;

/** The model of java.lang.Readable. */
public interface Readable {
    int read(CharBuffer cb) throws IOException;
}
