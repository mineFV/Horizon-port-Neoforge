package io.netty.handler.codec;

/** The stand-in for Netty's EncoderException: a CodecException whose message and cause are those it is given (observed). */
public class EncoderException extends CodecException {
    private static final long serialVersionUID = 1L;

    public EncoderException() {}

    public EncoderException(String message, Throwable cause) {
        super(message, cause);
    }

    public EncoderException(String message) {
        super(message);
    }

    public EncoderException(Throwable cause) {
        super(cause);
    }
}
