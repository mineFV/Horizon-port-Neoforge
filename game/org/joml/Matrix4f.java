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
        return dest.set(m00 * x + (m10 * y + (m20 * z + m30 * w)), m01 * x + (m11 * y + (m21 * z + m31 * w)), m02 * x + (m12 * y + (m22 * z + m32 * w)),
                m03 * x + (m13 * y + (m23 * z + m33 * w)));
    }

    public Vector4f transform(Vector4f v) {
        return transform(v.x, v.y, v.z, v.w, v);
    }

    public Vector3f transformPosition(float x, float y, float z, Vector3f dest) {
        return dest.set(m00 * x + (m10 * y + (m20 * z + m30)), m01 * x + (m11 * y + (m21 * z + m31)), m02 * x + (m12 * y + (m22 * z + m32)));
    }

    public Vector3f transformPosition(Vector3f v) {
        return transformPosition(v.x, v.y, v.z, v);
    }

    /** Turned by a quaternion, after what it does already. */
    public Matrix4f rotate(Quaternionfc quat) {
        float w2 = quat.w() * quat.w(), x2 = quat.x() * quat.x(), y2 = quat.y() * quat.y(), z2 = quat.z() * quat.z();
        float zw = quat.z() * quat.w(), dzw = zw + zw, xy = quat.x() * quat.y(), dxy = xy + xy, xz = quat.x() * quat.z(), dxz = xz + xz;
        float yw = quat.y() * quat.w(), dyw = yw + yw, yz = quat.y() * quat.z(), dyz = yz + yz, xw = quat.x() * quat.w(), dxw = xw + xw;
        float r00 = w2 + x2 - z2 - y2, r01 = dxy + dzw, r02 = dxz - dyw, r10 = -dzw + dxy, r11 = y2 - z2 + w2 - x2, r12 = dyz + dxw, r20 = dyw + dxz, r21 = dyz - dxw, r22 = z2 - y2 - x2 + w2;
        float n00 = m00 * r00 + m10 * r01 + m20 * r02;
        float n01 = m01 * r00 + m11 * r01 + m21 * r02;
        float n02 = m02 * r00 + m12 * r01 + m22 * r02;
        float n03 = m03 * r00 + m13 * r01 + m23 * r02;
        float n10 = m00 * r10 + m10 * r11 + m20 * r12;
        float n11 = m01 * r10 + m11 * r11 + m21 * r12;
        float n12 = m02 * r10 + m12 * r11 + m22 * r12;
        float n13 = m03 * r10 + m13 * r11 + m23 * r12;
        float n20 = m00 * r20 + m10 * r21 + m20 * r22;
        float n21 = m01 * r20 + m11 * r21 + m21 * r22;
        float n22 = m02 * r20 + m12 * r21 + m22 * r22;
        float n23 = m03 * r20 + m13 * r21 + m23 * r22;
        m00 = n00;
        m01 = n01;
        m02 = n02;
        m03 = n03;
        m10 = n10;
        m11 = n11;
        m12 = n12;
        m13 = n13;
        m20 = n20;
        m21 = n21;
        m22 = n22;
        m23 = n23;
        return this;
    }

    /** Turned about a point. */
    public Matrix4f rotateAround(Quaternionfc quat, float ox, float oy, float oz) {
        float x = m00 * ox + m10 * oy + m20 * oz + m30, y = m01 * ox + m11 * oy + m21 * oz + m31, z = m02 * ox + m12 * oy + m22 * oz + m32;
        rotate(quat);
        m30 = -m00 * ox - m10 * oy - m20 * oz + x;
        m31 = -m01 * ox - m11 * oy - m21 * oz + y;
        m32 = -m02 * ox - m12 * oy - m22 * oz + z;
        return this;
    }

    /** This one after another: what the other does, first. */
    public Matrix4f mul(Matrix4fc right) {
        Vector4f a = transform(right.m00(), right.m01(), right.m02(), right.m03(), new Vector4f()), b = transform(right.m10(), right.m11(), right.m12(), right.m13(), new Vector4f()),
                c = transform(right.m20(), right.m21(), right.m22(), right.m23(), new Vector4f()), d = transform(right.m30(), right.m31(), right.m32(), right.m33(), new Vector4f());
        m00 = a.x;
        m01 = a.y;
        m02 = a.z;
        m03 = a.w;
        m10 = b.x;
        m11 = b.y;
        m12 = b.z;
        m13 = b.w;
        m20 = c.x;
        m21 = c.y;
        m22 = c.z;
        m23 = c.w;
        m30 = d.x;
        m31 = d.y;
        m32 = d.z;
        m33 = d.w;
        return this;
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
