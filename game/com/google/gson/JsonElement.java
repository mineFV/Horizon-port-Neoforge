package com.google.gson;

/**
 * The stand-in for Gson's JsonElement (Apache 2.0): what it is, and its value as each type, refused by the kinds that
 * have none. Its text is JSON's without spaces (HorizonJson). Observed against Gson (`standins`, JsonProbe). Its value
 * as a BigDecimal or a BigInteger isn't here: the library's model has neither.
 */
public abstract class JsonElement {
    public JsonElement() {}

    public abstract JsonElement deepCopy();

    public boolean isJsonArray() {
        return this instanceof JsonArray;
    }

    public boolean isJsonObject() {
        return this instanceof JsonObject;
    }

    public boolean isJsonPrimitive() {
        return this instanceof JsonPrimitive;
    }

    public boolean isJsonNull() {
        return this instanceof JsonNull;
    }

    public JsonObject getAsJsonObject() {
        if (isJsonObject()) return (JsonObject) this;
        throw new IllegalStateException("Not a JSON Object: " + this);
    }

    public JsonArray getAsJsonArray() {
        if (isJsonArray()) return (JsonArray) this;
        throw new IllegalStateException("Not a JSON Array: " + this);
    }

    public JsonPrimitive getAsJsonPrimitive() {
        if (isJsonPrimitive()) return (JsonPrimitive) this;
        throw new IllegalStateException("Not a JSON Primitive: " + this);
    }

    public JsonNull getAsJsonNull() {
        if (isJsonNull()) return (JsonNull) this;
        throw new IllegalStateException("Not a JSON Null: " + this);
    }

    public boolean getAsBoolean() {
        throw horizonNone();
    }

    public Number getAsNumber() {
        throw horizonNone();
    }

    public String getAsString() {
        throw horizonNone();
    }

    public double getAsDouble() {
        throw horizonNone();
    }

    public float getAsFloat() {
        throw horizonNone();
    }

    public long getAsLong() {
        throw horizonNone();
    }

    public int getAsInt() {
        throw horizonNone();
    }

    public byte getAsByte() {
        throw horizonNone();
    }

    public char getAsCharacter() {
        throw horizonNone();
    }

    public short getAsShort() {
        throw horizonNone();
    }

    @Override
    public String toString() {
        return HorizonJson.write(this);
    }

    private UnsupportedOperationException horizonNone() {
        return new UnsupportedOperationException(getClass().getSimpleName());
    }
}
