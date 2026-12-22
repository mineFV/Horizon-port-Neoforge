package com.google.gson;

/** The stand-in for Gson's JsonParseException (Apache 2.0): what reading JSON that isn't what was expected throws. */
public class JsonParseException extends RuntimeException {
    public JsonParseException(String msg) {
        super(msg);
    }

    public JsonParseException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public JsonParseException(Throwable cause) {
        super(cause);
    }
}
