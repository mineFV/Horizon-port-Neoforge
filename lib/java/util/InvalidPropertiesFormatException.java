package java.util;

import java.io.IOException;

/** The model of java.util.InvalidPropertiesFormatException. */
public class InvalidPropertiesFormatException extends IOException {
    public InvalidPropertiesFormatException(Throwable cause) {
        super(cause == null ? null : cause.toString(), cause);
    }

    public InvalidPropertiesFormatException(String message) {
        super(message);
    }
}
