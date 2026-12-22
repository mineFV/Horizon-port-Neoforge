package com.google.gson;

import com.google.gson.internal.LazilyParsedNumber;
import java.util.Objects;

/**
 * The stand-in for Gson's JsonPrimitive (Apache 2.0): a boolean, a number or a string (a character is its string). A
 * number's value as another type is its own (Number's), another's is its text parsed. Two numbers are equal by their
 * long when both are of a type of integers, else by their double. Observed (JsonProbe).
 */
public final class JsonPrimitive extends JsonElement {
    private final Object value;

    public JsonPrimitive(Boolean bool) {
        value = Objects.requireNonNull(bool);
    }

    public JsonPrimitive(Number number) {
        value = Objects.requireNonNull(number);
    }

    public JsonPrimitive(String string) {
        value = Objects.requireNonNull(string);
    }

    public JsonPrimitive(Character c) {
        value = Objects.requireNonNull(c).toString();
    }

    @Override
    public JsonPrimitive deepCopy() {
        return this;
    }

    public boolean isBoolean() {
        return value instanceof Boolean;
    }

    public boolean isNumber() {
        return value instanceof Number;
    }

    public boolean isString() {
        return value instanceof String;
    }

    @Override
    public boolean getAsBoolean() {
        return value instanceof Boolean b ? b.booleanValue() : Boolean.parseBoolean(getAsString());
    }

    @Override
    public Number getAsNumber() {
        if (value instanceof Number n) return n;
        if (value instanceof String s) return new LazilyParsedNumber(s);
        throw new UnsupportedOperationException("Primitive is neither a number nor a string");
    }

    @Override
    public String getAsString() {
        return value instanceof String s ? s : value instanceof Number n ? n.toString() : ((Boolean) value).toString();
    }

    @Override
    public double getAsDouble() {
        return value instanceof Number n ? n.doubleValue() : Double.parseDouble(getAsString());
    }

    @Override
    public float getAsFloat() {
        return value instanceof Number n ? n.floatValue() : Float.parseFloat(getAsString());
    }

    @Override
    public long getAsLong() {
        return value instanceof Number n ? n.longValue() : Long.parseLong(getAsString());
    }

    @Override
    public short getAsShort() {
        return value instanceof Number n ? n.shortValue() : Short.parseShort(getAsString());
    }

    @Override
    public int getAsInt() {
        return value instanceof Number n ? n.intValue() : Integer.parseInt(getAsString());
    }

    @Override
    public byte getAsByte() {
        return value instanceof Number n ? n.byteValue() : Byte.parseByte(getAsString());
    }

    @Override
    public char getAsCharacter() {
        String s = getAsString();
        if (s.isEmpty()) throw new UnsupportedOperationException("String value is empty");
        return s.charAt(0);
    }

    @Override
    public int hashCode() {
        if (value instanceof Number n) return Long.hashCode(horizonInteger(n) ? n.longValue() : Double.doubleToLongBits(n.doubleValue()));
        return value.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof JsonPrimitive p)) return false;
        if (value instanceof Number a && p.value instanceof Number b) {
            if (horizonInteger(a) && horizonInteger(b)) return a.longValue() == b.longValue();
            double x = a.doubleValue(), y = b.doubleValue();
            return x == y || Double.isNaN(x) && Double.isNaN(y);
        }
        return value.equals(p.value);
    }

    /** Whether it is of a type of integers (Gson's BigInteger isn't modelled; a number read from JSON is of none). */
    private static boolean horizonInteger(Number n) {
        return n instanceof Long || n instanceof Integer || n instanceof Short || n instanceof Byte;
    }
}
