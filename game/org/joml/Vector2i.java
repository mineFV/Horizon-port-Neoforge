package org.joml;

/** The stand-in for JOML's Vector2i (MIT, shipped with the game): two whole numbers. Its arithmetic isn't modelled. */
public class Vector2i implements java.io.Externalizable, Cloneable, Vector2ic {
    public int x;
    public int y;

    public Vector2i() {}

    public Vector2i(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public int x() {
        return x;
    }

    @Override
    public int y() {
        return y;
    }

    @Override
    public int hashCode() {
        return 31 * (31 + x) + y;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof Vector2i v && x == v.x && y == v.y;
    }

    /** JOML writes a vector with a locale's NumberFormat (joml.format), as Vector3f's stand-in says. */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("a Vector2i's text isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public void writeExternal(java.io.ObjectOutput out) throws java.io.IOException {
        throw new UnsupportedOperationException("serializing a vector isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void readExternal(java.io.ObjectInput in) throws java.io.IOException, ClassNotFoundException {
        throw new UnsupportedOperationException("serializing a vector isn't modelled (horizon-port-neoforge)");
    }
}
