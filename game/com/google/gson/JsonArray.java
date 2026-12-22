package com.google.gson;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * The stand-in for Gson's JsonArray (Apache 2.0): elements in a list, a null one JsonNull; its value as each type its
 * single element's. Observed (JsonProbe). asList isn't here: Gson's own list refuses nulls.
 */
public final class JsonArray extends JsonElement implements Iterable<JsonElement> {
    private final ArrayList<JsonElement> elements;

    public JsonArray() {
        elements = new ArrayList<>();
    }

    public JsonArray(int capacity) {
        elements = new ArrayList<>(capacity);
    }

    @Override
    public JsonArray deepCopy() {
        JsonArray copy = new JsonArray(elements.size());
        for (JsonElement e : elements) copy.add(e.deepCopy());
        return copy;
    }

    public void add(Boolean bool) {
        elements.add(bool == null ? JsonNull.INSTANCE : new JsonPrimitive(bool));
    }

    public void add(Character character) {
        elements.add(character == null ? JsonNull.INSTANCE : new JsonPrimitive(character));
    }

    public void add(Number number) {
        elements.add(number == null ? JsonNull.INSTANCE : new JsonPrimitive(number));
    }

    public void add(String string) {
        elements.add(string == null ? JsonNull.INSTANCE : new JsonPrimitive(string));
    }

    public void add(JsonElement element) {
        elements.add(element == null ? JsonNull.INSTANCE : element);
    }

    public void addAll(JsonArray array) {
        elements.addAll(array.elements);
    }

    public JsonElement set(int index, JsonElement element) {
        return elements.set(index, element == null ? JsonNull.INSTANCE : element);
    }

    public boolean remove(JsonElement element) {
        return elements.remove(element);
    }

    public JsonElement remove(int index) {
        return elements.remove(index);
    }

    public boolean contains(JsonElement element) {
        return elements.contains(element);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    @Override
    public Iterator<JsonElement> iterator() {
        return elements.iterator();
    }

    public JsonElement get(int i) {
        return elements.get(i);
    }

    private JsonElement horizonSingle() {
        if (elements.size() != 1) throw new IllegalStateException("Array must have size 1, but has size " + elements.size());
        return elements.get(0);
    }

    @Override
    public Number getAsNumber() {
        return horizonSingle().getAsNumber();
    }

    @Override
    public String getAsString() {
        return horizonSingle().getAsString();
    }

    @Override
    public double getAsDouble() {
        return horizonSingle().getAsDouble();
    }

    @Override
    public float getAsFloat() {
        return horizonSingle().getAsFloat();
    }

    @Override
    public long getAsLong() {
        return horizonSingle().getAsLong();
    }

    @Override
    public int getAsInt() {
        return horizonSingle().getAsInt();
    }

    @Override
    public byte getAsByte() {
        return horizonSingle().getAsByte();
    }

    @Override
    public char getAsCharacter() {
        return horizonSingle().getAsCharacter();
    }

    @Override
    public short getAsShort() {
        return horizonSingle().getAsShort();
    }

    @Override
    public boolean getAsBoolean() {
        return horizonSingle().getAsBoolean();
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof JsonArray other && other.elements.equals(elements);
    }

    @Override
    public int hashCode() {
        return elements.hashCode();
    }
}
