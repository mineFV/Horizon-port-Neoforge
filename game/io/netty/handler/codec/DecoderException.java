package io.netty.handler.codec;

/** The stand-in for Netty's DecoderException: a CodecException whose message and cause are those it is given (observed). */
public class DecoderException extends CodecException {
    private static final long serialVersionUID = 1L;

    public DecoderException() {}

    public DecoderException(String message, Throwable cause) {
        super(message, cause);
    }

    public DecoderException(String message) {
        super(message);
    }

    public DecoderException(Throwable cause) {
        super(cause);
    }
}
