package org.joml;

/** The stand-in for JOML's Quaternionfc (MIT, shipped with the game): a turn, read. */
public interface Quaternionfc {
    float x();

    float y();

    float z();

    float w();

    Vector3f transform(Vector3f vec);

    Vector3f transform(float x, float y, float z, Vector3f dest);
}
