package io.netty.handler.codec;

/** The stand-in for Netty's CodecException: a RuntimeException whose message and cause are those it is given (observed). */
public class CodecException extends java.lang.RuntimeException {
    private static final long serialVersionUID = 1L;

    public CodecException() {}

    public CodecException(String message, Throwable cause) {
        super(message, cause);
    }

    public CodecException(String message) {
        super(message);
    }

    public CodecException(Throwable cause) {
        super(cause);
    }
}
