package org.joml;

/** The stand-in for JOML's Matrix4fc (MIT, shipped with the game): a 4 by 4 matrix read, column by column. */
public interface Matrix4fc {
    float m00();

    float m01();

    float m02();

    float m03();

    float m10();

    float m11();

    float m12();

    float m13();

    float m20();

    float m21();

    float m22();

    float m23();

    float m30();

    float m31();

    float m32();

    float m33();

    Vector4f transform(float x, float y, float z, float w, Vector4f dest);
}
