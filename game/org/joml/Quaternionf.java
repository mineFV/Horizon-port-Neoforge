package org.joml;

/** The stand-in for JOML's Quaternionf, a turn, after its code (MIT), observed against it (probe/client's DrawProbe). Its text isn't modelled. */
public class Quaternionf implements java.io.Externalizable, java.lang.Cloneable, Quaternionfc {
    public float x;
    public float y;
    public float z;
    public float w;

    public Quaternionf() {
        w = 1.0F;
    }

    public Quaternionf(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }

    public Quaternionf(Quaternionfc source) {
        set(source);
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

    public Quaternionf set(float x, float y, float z, float w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
        return this;
    }

    public Quaternionf set(Quaternionfc q) {
        return set(q.x(), q.y(), q.z(), q.w());
    }

    public Quaternionf identity() {
        return set(0.0F, 0.0F, 0.0F, 1.0F);
    }

    public Quaternionf setAngleAxis(float angle, float x, float y, float z) {
        float s = Math.sin(angle * 0.5F);
        return set(x * s, y * s, z * s, Math.cosFromSin(s, angle * 0.5F));
    }

    public Quaternionf rotationAxis(float angle, float axisX, float axisY, float axisZ) {
        float half = angle / 2.0F, sin = Math.sin(half), inverse = Math.invsqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
        return set(axisX * inverse * sin, axisY * inverse * sin, axisZ * inverse * sin, Math.cosFromSin(sin, half));
    }

    public Quaternionf rotationAxis(float angle, Vector3fc axis) {
        return rotationAxis(angle, axis.x(), axis.y(), axis.z());
    }

    public Quaternionf rotationX(float angle) {
        float sin = Math.sin(angle * 0.5F);
        return set(sin, 0.0F, 0.0F, Math.cosFromSin(sin, angle * 0.5F));
    }

    public Quaternionf rotationY(float angle) {
        float sin = Math.sin(angle * 0.5F);
        return set(0.0F, sin, 0.0F, Math.cosFromSin(sin, angle * 0.5F));
    }

    public Quaternionf rotationZ(float angle) {
        float sin = Math.sin(angle * 0.5F);
        return set(0.0F, 0.0F, sin, Math.cosFromSin(sin, angle * 0.5F));
    }

    public Quaternionf rotationXYZ(float angleX, float angleY, float angleZ) {
        float sx = Math.sin(angleX * 0.5F), cx = Math.cosFromSin(sx, angleX * 0.5F), sy = Math.sin(angleY * 0.5F), cy = Math.cosFromSin(sy, angleY * 0.5F),
                sz = Math.sin(angleZ * 0.5F), cz = Math.cosFromSin(sz, angleZ * 0.5F);
        float cycz = cy * cz, sysz = sy * sz, sycz = sy * cz, cysz = cy * sz;
        return set(sx * cycz + cx * sysz, cx * sycz - sx * cysz, cx * cysz + sx * sycz, cx * cycz - sx * sysz);
    }

    public Quaternionf rotationZYX(float angleZ, float angleY, float angleX) {
        float sx = Math.sin(angleX * 0.5F), cx = Math.cosFromSin(sx, angleX * 0.5F), sy = Math.sin(angleY * 0.5F), cy = Math.cosFromSin(sy, angleY * 0.5F),
                sz = Math.sin(angleZ * 0.5F), cz = Math.cosFromSin(sz, angleZ * 0.5F);
        float cycz = cy * cz, sysz = sy * sz, sycz = sy * cz, cysz = cy * sz;
        return set(sx * cycz - cx * sysz, cx * sycz + sx * cysz, cx * cysz - sx * sycz, cx * cycz + sx * sysz);
    }

    public Quaternionf rotateX(float angle) {
        return rotateX(angle, this);
    }

    public Quaternionf rotateX(float angle, Quaternionf dest) {
        float sin = Math.sin(angle * 0.5F), cos = Math.cosFromSin(sin, angle * 0.5F);
        return dest.set(w * sin + x * cos, y * cos + z * sin, z * cos - y * sin, w * cos - x * sin);
    }

    public Quaternionf rotateY(float angle) {
        return rotateY(angle, this);
    }

    public Quaternionf rotateY(float angle, Quaternionf dest) {
        float sin = Math.sin(angle * 0.5F), cos = Math.cosFromSin(sin, angle * 0.5F);
        return dest.set(x * cos - z * sin, w * sin + y * cos, x * sin + z * cos, w * cos - y * sin);
    }

    public Quaternionf rotateZ(float angle) {
        return rotateZ(angle, this);
    }

    public Quaternionf rotateZ(float angle, Quaternionf dest) {
        float sin = Math.sin(angle * 0.5F), cos = Math.cosFromSin(sin, angle * 0.5F);
        return dest.set(x * cos + y * sin, y * cos - x * sin, w * sin + z * cos, w * cos - z * sin);
    }

    public Quaternionf rotateXYZ(float angleX, float angleY, float angleZ) {
        return mul(new Quaternionf().rotationXYZ(angleX, angleY, angleZ));
    }

    public Quaternionf mul(Quaternionfc q) {
        return mul(q, this);
    }

    public Quaternionf mul(Quaternionfc q, Quaternionf dest) {
        return dest.set(w * q.x() + (x * q.w() + (y * q.z() + -z * q.y())), w * q.y() + (-x * q.z() + (y * q.w() + z * q.x())),
                w * q.z() + (x * q.y() + (-y * q.x() + z * q.w())), w * q.w() + (-x * q.x() + (-y * q.y() + -z * q.z())));
    }

    public Quaternionf premul(Quaternionfc q) {
        return new Quaternionf(q).mul(this, this);
    }

    public Quaternionf conjugate() {
        return set(-x, -y, -z, w);
    }

    public Quaternionf invert() {
        float inverse = 1.0F / (x * x + (y * y + (z * z + w * w)));
        return set(-x * inverse, -y * inverse, -z * inverse, w * inverse);
    }

    public Quaternionf normalize() {
        float inverse = Math.invsqrt(x * x + (y * y + (z * z + w * w)));
        return set(x * inverse, y * inverse, z * inverse, w * inverse);
    }

    @Override
    public Vector3f transform(Vector3f vec) {
        return transform(vec.x, vec.y, vec.z, vec);
    }

    public Vector3f transform(float vx, float vy, float vz, Vector3f dest) {
        float xx = x * x, yy = y * y, zz = z * z, ww = w * w, xy = x * y, xz = x * z, yz = y * z, xw = x * w, zw = z * w, yw = y * w;
        float k = 1.0F / (xx + yy + zz + ww);
        return dest.set((xx - yy - zz + ww) * k * vx + (2.0F * (xy - zw) * k * vy + 2.0F * (xz + yw) * k * vz),
                2.0F * (xy + zw) * k * vx + ((yy - xx - zz + ww) * k * vy + 2.0F * (yz - xw) * k * vz),
                2.0F * (xz - yw) * k * vx + (2.0F * (yz + xw) * k * vy + (zz - xx - yy + ww) * k * vz));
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
        return obj instanceof Quaternionf o && Float.floatToIntBits(x) == Float.floatToIntBits(o.x) && Float.floatToIntBits(y) == Float.floatToIntBits(o.y)
                && Float.floatToIntBits(z) == Float.floatToIntBits(o.z) && Float.floatToIntBits(w) == Float.floatToIntBits(o.w);
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("org.joml.Quaternionf.toString");
    }

    @Override
    public void readExternal(java.io.ObjectInput in) {
        throw net.minecraft.HorizonRefused.of("org.joml.Quaternionf.readExternal");
    }

    @Override
    public void writeExternal(java.io.ObjectOutput out) {
        throw net.minecraft.HorizonRefused.of("org.joml.Quaternionf.writeExternal");
    }

    /** JOML's: turned about y, then x, then z. */
    public Quaternionf rotateYXZ(float angleY, float angleX, float angleZ) {
        float sx = Math.sin(angleX * 0.5F), cx = Math.cosFromSin(sx, angleX * 0.5F), sy = Math.sin(angleY * 0.5F), cy = Math.cosFromSin(sy, angleY * 0.5F), sz = Math.sin(angleZ * 0.5F),
                cz = Math.cosFromSin(sz, angleZ * 0.5F);
        float a = cy * sx, b = sy * cx, c = sy * sx, d = cy * cx;
        float px = a * cz + b * sz, py = b * cz - a * sz, pz = d * sz - c * cz, pw = d * cz + c * sz;
        return set(Math.fma(w, px, Math.fma(x, pw, Math.fma(y, pz, -z * py))), Math.fma(w, py, Math.fma(-x, pz, Math.fma(y, pw, z * px))), Math.fma(w, pz, Math.fma(x, py, Math.fma(-y, px, z * pw))),
                Math.fma(w, pw, Math.fma(-x, px, Math.fma(-y, py, -z * pz))));
    }

    public Quaternionf setAngleAxis(double angle, double x, double y, double z) {
        double s = Math.sin(angle * 0.5);
        return set((float) (x * s), (float) (y * s), (float) (z * s), (float) Math.cosFromSin(s, angle * 0.5));
    }
}
