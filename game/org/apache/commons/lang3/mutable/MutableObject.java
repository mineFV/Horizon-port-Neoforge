package org.apache.commons.lang3.mutable;

/** The stand-in for commons-lang3's MutableObject (Apache 2.0): a value that can be changed. */
public class MutableObject<T> implements Mutable<T>, java.io.Serializable {
    private T value;

    public MutableObject() {}

    public MutableObject(T value) {
        this.value = value;
    }

    @Override
    public T getValue() {
        return value;
    }

    @Override
    public void setValue(T value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object obj) {
        return obj != null && (this == obj || getClass() == obj.getClass() && value.equals(((MutableObject<?>) obj).value));
    }

    @Override
    public int hashCode() {
        return value == null ? 0 : value.hashCode();
    }

    @Override
    public String toString() {
        return value == null ? "null" : value.toString();
    }
}
