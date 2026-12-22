package com.google.gson;

/** The stand-in for Gson's JsonSyntaxException (Apache 2.0): what reading a text that isn't JSON throws. */
public final class JsonSyntaxException extends JsonParseException {
    public JsonSyntaxException(String msg) {
        super(msg);
    }

    public JsonSyntaxException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public JsonSyntaxException(Throwable cause) {
        super(cause);
    }
}
