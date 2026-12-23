package net.minecraft.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

/** The stand-in for the game's GsonHelper: what a file says, or what is wrong with it (observed: probe/PlacingProbe). */
public class GsonHelper {
    public static String getType(JsonElement json) {
        String said = String.valueOf(json);
        // Its middle left out, past ten letters (commons-lang3's abbreviateMiddle).
        if (said.length() > 10) said = said.substring(0, 4) + "..." + said.substring(said.length() - 3);
        if (json == null) return "null (missing)";
        if (json.isJsonNull()) return "null (json)";
        if (json.isJsonArray()) return "an array (" + said + ")";
        if (json.isJsonObject()) return "an object (" + said + ")";
        if (json.getAsJsonPrimitive().isNumber()) return "a number (" + said + ")";
        if (json.getAsJsonPrimitive().isBoolean()) return "a boolean (" + said + ")";
        return said;
    }

    public static String convertToString(JsonElement json, String memberName) {
        if (json.isJsonPrimitive()) return json.getAsString();
        throw new JsonSyntaxException("Expected " + memberName + " to be a string, was " + getType(json));
    }

    public static String getAsString(JsonObject json, String memberName) {
        if (json.has(memberName)) return convertToString(json.get(memberName), memberName);
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a string");
    }

    public static JsonArray convertToJsonArray(JsonElement json, String memberName) {
        if (json.isJsonArray()) return json.getAsJsonArray();
        throw new JsonSyntaxException("Expected " + memberName + " to be a JsonArray, was " + getType(json));
    }

    public static JsonArray getAsJsonArray(JsonObject json, String memberName) {
        if (json.has(memberName)) return convertToJsonArray(json.get(memberName), memberName);
        throw new JsonSyntaxException("Missing " + memberName + ", expected to find a JsonArray");
    }
}
