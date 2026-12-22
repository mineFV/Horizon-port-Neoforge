package com.google.gson;

/**
 * The stand-in for Gson's JsonParser (Apache 2.0), for plain JSON alone: what Gson, lenient there, also reads (comments,
 * bare words, an empty text...) is refused. Observed (JsonProbe).
 */
public final class JsonParser {
    @Deprecated
    public JsonParser() {}

    public static JsonElement parseString(String json) throws JsonSyntaxException {
        return HorizonJson.read(json);
    }
}
