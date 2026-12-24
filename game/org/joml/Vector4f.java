package org.joml;

/** The stand-in for JOML's Vector4f, after its code (MIT). Its text isn't modelled. */
public class Vector4f implements java.io.Externalizable, java.lang.Cloneable, Vector4fc {
    public float x;
    public float y;
    public float z;
    public float w;

    public Vector4f() {
        w = 1.0F;
    }

    public Vector4f(float x, float y, float z, float w) {
        set(x, y, z, w);
    }

    @Override
    public float x() {
        return x;
    }

    @Override
    public float y() {
        return y;
    }

    @Override
    public float z() {
        return z;
    }

    @Override
    public float w() {
        return w;
    }

    public Vector4f set(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        return this;
    }

    public Vector4f mul(Matrix4fc mat) {
        return mat.transform(x, y, z, w, this);
    }

    @Override
    public int hashCode() {
        int result = 31 + Float.floatToIntBits(w);
        result = 31 * result + Float.floatToIntBits(x);
        result = 31 * result + Float.floatToIntBits(y);
        return 31 * result + Float.floatToIntBits(z);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Vector4f o && Float.floatToIntBits(x) == Float.floatToIntBits(o.x) && Float.floatToIntBits(y) == Float.floatToIntBits(o.y)
                && Float.floatToIntBits(z) == Float.floatToIntBits(o.z) && Float.floatToIntBits(w) == Float.floatToIntBits(o.w);
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.toString");
    }

    @Override
    public void readExternal(java.io.ObjectInput in) {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.readExternal");
    }

    @Override
    public void writeExternal(java.io.ObjectOutput out) {
        throw net.minecraft.HorizonRefused.of("org.joml.Vector4f.writeExternal");
    }
}
