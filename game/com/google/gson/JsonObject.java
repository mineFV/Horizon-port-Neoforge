package com.google.gson;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * The stand-in for Gson's JsonObject (Apache 2.0): members in the order they came, one added again keeping its place;
 * a null value is JsonNull, a null name refused. Observed (JsonProbe). asMap isn't here: Gson's own map refuses null
 * values, which this one wouldn't.
 */
public final class JsonObject extends JsonElement {
    private final LinkedHashMap<String, JsonElement> members = new LinkedHashMap<>();

    public JsonObject() {}

    @Override
    public JsonObject deepCopy() {
        JsonObject copy = new JsonObject();
        for (Map.Entry<String, JsonElement> e : members.entrySet()) copy.add(e.getKey(), e.getValue().deepCopy());
        return copy;
    }

    public void add(String property, JsonElement value) {
        if (property == null) throw new NullPointerException("key == null");
        members.put(property, value == null ? JsonNull.INSTANCE : value);
    }

    /** A view of its members, in their order. */
    public Map<String, JsonElement> asMap() {
        return members;
    }

    public JsonElement remove(String property) {
        return members.remove(property);
    }

    public void addProperty(String property, String value) {
        add(property, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
    }

    public void addProperty(String property, Number value) {
        add(property, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
    }

    public void addProperty(String property, Boolean value) {
        add(property, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
    }

    public void addProperty(String property, Character value) {
        add(property, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
    }

    public Set<Map.Entry<String, JsonElement>> entrySet() {
        return members.entrySet();
    }

    public Set<String> keySet() {
        return members.keySet();
    }

    public int size() {
        return members.size();
    }

    public boolean isEmpty() {
        return members.isEmpty();
    }

    public boolean has(String memberName) {
        return members.containsKey(memberName);
    }

    public JsonElement get(String memberName) {
        return members.get(memberName);
    }

    public JsonPrimitive getAsJsonPrimitive(String memberName) {
        return (JsonPrimitive) members.get(memberName);
    }

    public JsonArray getAsJsonArray(String memberName) {
        return (JsonArray) members.get(memberName);
    }

    public JsonObject getAsJsonObject(String memberName) {
        return (JsonObject) members.get(memberName);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof JsonObject other && other.members.equals(members);
    }

    @Override
    public int hashCode() {
        return members.hashCode();
    }
}
