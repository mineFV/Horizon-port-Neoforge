package com.mojang.blaze3d.vertex;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import net.neoforged.neoforge.client.extensions.IPoseStackExtension;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The stand-in for the game's PoseStack: where a screen or a renderer draws, moved, turned and scaled (observed: probe/client's ClientProbe and DrawProbe). */
public class PoseStack implements IPoseStackExtension {
    private final List<Pose> poses = new ArrayList<>();

    public PoseStack() {
        poses.add(new Pose(new Matrix4f(), new Matrix3f(), true));
    }

    public void translate(double x, double y, double z) {
        translate((float) x, (float) y, (float) z);
    }

    public void translate(float x, float y, float z) {
        last().pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        Pose pose = last();
        pose.pose.scale(x, y, z);
        if (Math.abs(x) == Math.abs(y) && Math.abs(y) == Math.abs(z)) {
            if (x < 0.0F || y < 0.0F || z < 0.0F) pose.normal.scale(Math.signum(x), Math.signum(y), Math.signum(z));
        } else {
            pose.normal.scale(1.0F / x, 1.0F / y, 1.0F / z);
            pose.trustedNormals = false;
        }
    }

    public void mulPose(Quaternionf quaternion) {
        last().pose.rotate(quaternion);
        last().normal.rotate(quaternion);
    }

    public void rotateAround(Quaternionf quaternion, float x, float y, float z) {
        last().pose.rotateAround(quaternion, x, y, z);
        last().normal.rotate(quaternion);
    }

    public void pushPose() {
        poses.add(last().copy());
    }

    public void popPose() {
        if (poses.isEmpty()) throw new NoSuchElementException();
        poses.remove(poses.size() - 1);
    }

    public Pose last() {
        if (poses.isEmpty()) throw new NoSuchElementException();
        return poses.get(poses.size() - 1);
    }

    public boolean clear() {
        return poses.size() == 1;
    }

    public void setIdentity() {
        last().pose.identity();
        last().normal.identity();
        last().trustedNormals = true;
    }

    public static final class Pose {
        final Matrix4f pose;
        final Matrix3f normal;
        /** Whether what turns the normals keeps their length: not once it was scaled unevenly. */
        boolean trustedNormals;

        Pose(Matrix4f pose, Matrix3f normal, boolean trustedNormals) {
            this.pose = pose;
            this.normal = normal;
            this.trustedNormals = trustedNormals;
        }

        public Matrix4f pose() {
            return pose;
        }

        public Matrix3f normal() {
            return normal;
        }

        public Vector3f transformNormal(Vector3f vector, Vector3f destination) {
            return transformNormal(vector.x, vector.y, vector.z, destination);
        }

        public Vector3f transformNormal(float x, float y, float z, Vector3f destination) {
            Vector3f turned = normal.transform(x, y, z, destination);
            return trustedNormals ? turned : turned.normalize();
        }

        public Pose copy() {
            return new Pose(new Matrix4f(pose), new Matrix3f(normal), trustedNormals);
        }
    }
}
