package org.joml;

/**
 * The stand-in for JOML's Matrix3f (MIT, shipped with the game): its elements, the identity first, equality and hash
 * (observed against JOML, `standins`). Its operations, its text and its serialization aren't modelled.
 */
public class Matrix3f implements java.io.Externalizable, Cloneable, Matrix3fc {
    public float m00;
    public float m01;
    public float m02;
    public float m10;
    public float m11;
    public float m12;
    public float m20;
    public float m21;
    public float m22;

    public Matrix3f() {
        m00 = 1.0F;
        m11 = 1.0F;
        m22 = 1.0F;
    }

    public Matrix3f(float m00, float m01, float m02, float m10, float m11, float m12, float m20, float m21, float m22) {
        this.m00 = m00;
        this.m01 = m01;
        this.m02 = m02;
        this.m10 = m10;
        this.m11 = m11;
        this.m12 = m12;
        this.m20 = m20;
        this.m21 = m21;
        this.m22 = m22;
    }

    public Matrix3f set(Matrix3fc m) {
        m00 = m.m00();
        m01 = m.m01();
        m02 = m.m02();
        m10 = m.m10();
        m11 = m.m11();
        m12 = m.m12();
        m20 = m.m20();
        m21 = m.m21();
        m22 = m.m22();
        return this;
    }

    public Matrix3f identity() {
        return set(new Matrix3f());
    }

    /** What a quaternion turns by. */
    public Matrix3f set(Quaternionfc quat) {
        return rotation(quat);
    }

    public Matrix3f rotation(Quaternionfc quat) {
        float w2 = quat.w() * quat.w(), x2 = quat.x() * quat.x(), y2 = quat.y() * quat.y(), z2 = quat.z() * quat.z();
        float zw = quat.z() * quat.w(), dzw = zw + zw, xy = quat.x() * quat.y(), dxy = xy + xy, xz = quat.x() * quat.z(), dxz = xz + xz;
        float yw = quat.y() * quat.w(), dyw = yw + yw, yz = quat.y() * quat.z(), dyz = yz + yz, xw = quat.x() * quat.w(), dxw = xw + xw;
        float r00 = w2 + x2 - z2 - y2, r01 = dxy + dzw, r02 = dxz - dyw, r10 = -dzw + dxy, r11 = y2 - z2 + w2 - x2, r12 = dyz + dxw, r20 = dyw + dxz, r21 = dyz - dxw, r22 = z2 - y2 - x2 + w2;
        m00 = r00;
        m01 = r01;
        m02 = r02;
        m10 = r10;
        m11 = r11;
        m12 = r12;
        m20 = r20;
        m21 = r21;
        m22 = r22;
        return this;
    }

    /** Turned by a quaternion, after what it does already. */
    public Matrix3f rotate(Quaternionfc quat) {
        float w2 = quat.w() * quat.w(), x2 = quat.x() * quat.x(), y2 = quat.y() * quat.y(), z2 = quat.z() * quat.z();
        float zw = quat.z() * quat.w(), dzw = zw + zw, xy = quat.x() * quat.y(), dxy = xy + xy, xz = quat.x() * quat.z(), dxz = xz + xz;
        float yw = quat.y() * quat.w(), dyw = yw + yw, yz = quat.y() * quat.z(), dyz = yz + yz, xw = quat.x() * quat.w(), dxw = xw + xw;
        float r00 = w2 + x2 - z2 - y2, r01 = dxy + dzw, r02 = dxz - dyw, r10 = -dzw + dxy, r11 = y2 - z2 + w2 - x2, r12 = dyz + dxw, r20 = dyw + dxz, r21 = dyz - dxw, r22 = z2 - y2 - x2 + w2;
        float n00 = m00 * r00 + m10 * r01 + m20 * r02;
        float n01 = m01 * r00 + m11 * r01 + m21 * r02;
        float n02 = m02 * r00 + m12 * r01 + m22 * r02;
        float n10 = m00 * r10 + m10 * r11 + m20 * r12;
        float n11 = m01 * r10 + m11 * r11 + m21 * r12;
        float n12 = m02 * r10 + m12 * r11 + m22 * r12;
        float n20 = m00 * r20 + m10 * r21 + m20 * r22;
        float n21 = m01 * r20 + m11 * r21 + m21 * r22;
        float n22 = m02 * r20 + m12 * r21 + m22 * r22;
        m00 = n00;
        m01 = n01;
        m02 = n02;
        m10 = n10;
        m11 = n11;
        m12 = n12;
        m20 = n20;
        m21 = n21;
        m22 = n22;
        return this;
    }

    public Matrix3f scale(float x, float y, float z) {
        m00 *= x;
        m01 *= x;
        m02 *= x;
        m10 *= y;
        m11 *= y;
        m12 *= y;
        m20 *= z;
        m21 *= z;
        m22 *= z;
        return this;
    }

    public Vector3f transform(float x, float y, float z, Vector3f dest) {
        return dest.set(m00 * x + (m10 * y + m20 * z), m01 * x + (m11 * y + m21 * z), m02 * x + (m12 * y + m22 * z));
    }

    public Vector3f transform(Vector3f v) {
        return transform(v.x, v.y, v.z, v);
    }

    public Matrix3f(Matrix3fc m) {
        this(m.m00(), m.m01(), m.m02(), m.m10(), m.m11(), m.m12(), m.m20(), m.m21(), m.m22());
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

    /** Observed: each element's bits, row by row of columns, folded by 31 from 1. */
    @Override
    public int hashCode() {
        int result = 1;
        result = 31 * result + Float.floatToIntBits(m00);
        result = 31 * result + Float.floatToIntBits(m01);
        result = 31 * result + Float.floatToIntBits(m02);
        result = 31 * result + Float.floatToIntBits(m10);
        result = 31 * result + Float.floatToIntBits(m11);
        result = 31 * result + Float.floatToIntBits(m12);
        result = 31 * result + Float.floatToIntBits(m20);
        result = 31 * result + Float.floatToIntBits(m21);
        result = 31 * result + Float.floatToIntBits(m22);
        return result;
    }

    /** Observed: a Matrix3f (of that very class) whose elements have the same bits. */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Matrix3f other = (Matrix3f) obj;
        return Float.floatToIntBits(m00) == Float.floatToIntBits(other.m00) && Float.floatToIntBits(m01) == Float.floatToIntBits(other.m01) && Float.floatToIntBits(m02) == Float.floatToIntBits(other.m02) && Float.floatToIntBits(m10) == Float.floatToIntBits(other.m10) && Float.floatToIntBits(m11) == Float.floatToIntBits(other.m11) && Float.floatToIntBits(m12) == Float.floatToIntBits(other.m12) && Float.floatToIntBits(m20) == Float.floatToIntBits(other.m20) && Float.floatToIntBits(m21) == Float.floatToIntBits(other.m21) && Float.floatToIntBits(m22) == Float.floatToIntBits(other.m22);
    }

    /** JOML writes it with a NumberFormat: not modelled. */
    @Override
    public String toString() {
        throw new UnsupportedOperationException("a Matrix3f's text isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public void writeExternal(java.io.ObjectOutput out) {
        throw new UnsupportedOperationException("serializing a Matrix3f isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public void readExternal(java.io.ObjectInput in) {
        throw new UnsupportedOperationException("serializing a Matrix3f isn't modelled (horizon-port-neoforge)");
    }

    public Matrix3f(Matrix4fc mat) {
        m00 = mat.m00();
        m01 = mat.m01();
        m02 = mat.m02();
        m10 = mat.m10();
        m11 = mat.m11();
        m12 = mat.m12();
        m20 = mat.m20();
        m21 = mat.m21();
        m22 = mat.m22();
    }

    public Matrix3f invert() {
        float a = Math.fma(m00, m11, -m01 * m10), b = Math.fma(m02, m10, -m00 * m12), c = Math.fma(m01, m12, -m02 * m11);
        float s = 1.0F / Math.fma(a, m22, Math.fma(b, m21, c * m20));
        return put(Math.fma(m11, m22, -m21 * m12) * s, Math.fma(m21, m02, -m01 * m22) * s, c * s, Math.fma(m20, m12, -m10 * m22) * s, Math.fma(m00, m22, -m20 * m02) * s, b * s,
                Math.fma(m10, m21, -m20 * m11) * s, Math.fma(m20, m01, -m00 * m21) * s, a * s);
    }

    public Matrix3f transpose() {
        return put(m00, m10, m20, m01, m11, m21, m02, m12, m22);
    }

    private Matrix3f put(float n00, float n01, float n02, float n10, float n11, float n12, float n20, float n21, float n22) {
        m00 = n00;
        m01 = n01;
        m02 = n02;
        m10 = n10;
        m11 = n11;
        m12 = n12;
        m20 = n20;
        m21 = n21;
        m22 = n22;
        return this;
    }
}
