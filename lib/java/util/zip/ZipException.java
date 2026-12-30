package java.util.zip;

import java.io.IOException;

/** The model of java.util.zip.ZipException. */
public class ZipException extends IOException {
    public ZipException() {}

    public ZipException(String s) {
        super(s);
    }
}
