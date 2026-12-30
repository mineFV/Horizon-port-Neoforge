package java.io;

/** The model of java.io.InterruptedIOException. */
public class InterruptedIOException extends IOException {
    public int bytesTransferred = 0;

    public InterruptedIOException() {}

    public InterruptedIOException(String s) {
        super(s);
    }
}
