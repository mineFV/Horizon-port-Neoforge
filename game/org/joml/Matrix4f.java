package org.joml;

/**
 * The stand-in for JOML's Matrix4f (MIT, shipped with the game): the matrix a screen is drawn under, moved and scaled as JOML does
 * (observed against JOML, ClientProbe: the products summed innermost first, as it runs them without `joml.useMathFma`). Its other
 * operations, its text and its serialization aren't modelled.
 */
public class Matrix4f implements java.io.Externalizable, Cloneable, Matrix4fc {
    float m00 = 1.0F, m01, m02, m03;
    float m10, m11 = 1.0F, m12, m13;
    float m20, m21, m22 = 1.0F, m23;
    float m30, m31, m32, m33 = 1.0F;

    public Matrix4f() {}

    public Matrix4f(Matrix4fc mat) {
        set(mat);
    }

    @Override
    public float m00() {
        return m00;
    }

    @Override
    public float m01() {
        return m01;
    }

    @Override
    public float m02() {
        return m02;
    }

    @Override
    public float m03() {
        return m03;
    }

    @Override
    public float m10() {
        return m10;
    }

    @Override
    public float m11() {
        return m11;
    }

    @Override
    public float m12() {
        return m12;
    }

    @Override
    public float m13() {
        return m13;
    }

    @Override
    public float m20() {
        return m20;
    }

    @Override
    public float m21() {
        return m21;
    }

    @Override
    public float m22() {
        return m22;
    }

    @Override
    public float m23() {
        return m23;
    }

    @Override
    public float m30() {
        return m30;
    }

    @Override
    public float m31() {
        return m31;
    }

    @Override
    public float m32() {
        return m32;
    }

    @Override
    public float m33() {
        return m33;
    }

    public Matrix4f set(Matrix4fc m) {
        m00 = m.m00();
        m01 = m.m01();
        m02 = m.m02();
        m03 = m.m03();
        m10 = m.m10();
        m11 = m.m11();
        m12 = m.m12();
        m13 = m.m13();
        m20 = m.m20();
        m21 = m.m21();
        m22 = m.m22();
        m23 = m.m23();
        m30 = m.m30();
        m31 = m.m31();
        m32 = m.m32();
        m33 = m.m33();
        return this;
    }

    public Matrix4f identity() {
        return set(new Matrix4f());
    }

    public Matrix4f translate(float x, float y, float z) {
        m30 = m00 * x + (m10 * y + (m20 * z + m30));
        m31 = m01 * x + (m11 * y + (m21 * z + m31));
        m32 = m02 * x + (m12 * y + (m22 * z + m32));
        m33 = m03 * x + (m13 * y + (m23 * z + m33));
        return this;
    }

    public Matrix4f scale(float x, float y, float z) {
        m00 *= x;
        m01 *= x;
        m02 *= x;
        m03 *= x;
        m10 *= y;
        m11 *= y;
        m12 *= y;
        m13 *= y;
        m20 *= z;
        m21 *= z;
        m22 *= z;
        m23 *= z;
        return this;
    }

    @Override
    public Vector4f transform(float x, float y, float z, float w, Vector4f dest) {
        throw new UnsupportedOperationException("a Vector4f under a matrix isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("a matrix's hash isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof Matrix4f m && m00 == m.m00 && m01 == m.m01 && m02 == m.m02 && m03 == m.m03 && m10 == m.m10 && m11 == m.m11 && m12 == m.m12 && m13 == m.m13
                && m20 == m.m20 && m21 == m.m21 && m22 == m.m22 && m23 == m.m23 && m30 == m.m30 && m31 == m.m31 && m32 == m.m32 && m33 == m.m33;
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("a matrix's text isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public void writeExternal(java.io.ObjectOutput out) throws java.io.IOException {
        throw new UnsupportedOperationException("serializing a matrix isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void readExternal(java.io.ObjectInput in) throws java.io.IOException {
        throw new UnsupportedOperationException("serializing a matrix isn't modelled (horizon-port-neoforge)");
    }
}
