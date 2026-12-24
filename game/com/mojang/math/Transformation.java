package com.mojang.math;

import java.util.Objects;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The stand-in for the game's Transformation: a matrix, given whole or as a move, a turn, a scale and another turn, in that order.
 * What a matrix is made of (its turns and scale taken out of it) isn't modelled.
 */
public final class Transformation implements net.neoforged.neoforge.common.extensions.ITransformationExtension {
    private static final Transformation IDENTITY = new Transformation(new Matrix4f());

    private final Matrix4f matrix;
    private Matrix3f normalTransform;

    public Transformation(Matrix4f matrix) {
        this.matrix = matrix == null ? new Matrix4f() : matrix;
    }

    public Transformation(Vector3f translation, Quaternionf leftRotation, Vector3f scale, Quaternionf rightRotation) {
        this.matrix = new Matrix4f();
        if (translation != null) matrix.translate(translation.x, translation.y, translation.z);
        if (leftRotation != null) matrix.rotate(leftRotation);
        if (scale != null) matrix.scale(scale.x, scale.y, scale.z);
        if (rightRotation != null) matrix.rotate(rightRotation);
    }

    public static Transformation identity() {
        return IDENTITY;
    }

    public Transformation compose(Transformation other) {
        return new Transformation(getMatrix().mul(other.matrix));
    }

    public Matrix4f getMatrix() {
        return new Matrix4f(matrix);
    }

    /** What turns a normal: the matrix's turn and scale, inverted and transposed. */
    public Matrix3f getNormalMatrix() {
        if (normalTransform == null) normalTransform = net.minecraft.client.renderer.block.model.HorizonModels.normals(matrix);
        return normalTransform;
    }

    public Transformation inverse() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.inverse");
    }

    public Vector3f getTranslation() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.getTranslation");
    }

    public Quaternionf getLeftRotation() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.getLeftRotation");
    }

    public Vector3f getScale() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.getScale");
    }

    public Quaternionf getRightRotation() {
        throw net.minecraft.HorizonRefused.of("com.mojang.math.Transformation.getRightRotation");
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Transformation t && Objects.equals(matrix, t.matrix);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matrix);
    }
}
