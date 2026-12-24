package com.google.gson;

/** The stand-in for Gson's JsonDeserializationContext: what reads the values within one, of types of one's own. */
public interface JsonDeserializationContext {
    <T> T deserialize(JsonElement json, java.lang.reflect.Type typeOfT) throws JsonParseException;
}
