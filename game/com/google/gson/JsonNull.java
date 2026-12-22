package com.google.gson;

/** The stand-in for Gson's JsonNull (Apache 2.0): JSON's null, equal to any other. Observed (JsonProbe). */
public final class JsonNull extends JsonElement {
    public static final JsonNull INSTANCE = new JsonNull();

    @Deprecated
    public JsonNull() {}

    @Override
    public JsonNull deepCopy() {
        return INSTANCE;
    }

    /** Its class's, which the JVM gives: another each run. */
    @Override
    public int hashCode() {
        return JsonNull.class.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof JsonNull;
    }
}
