package com.mojang.blaze3d.vertex;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import net.neoforged.neoforge.client.extensions.IPoseStackExtension;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** The stand-in for the game's PoseStack: where a screen draws, moved and scaled (observed, ClientProbe); turning isn't modelled. */
public class PoseStack implements IPoseStackExtension {
    private final List<Pose> poses = new ArrayList<>();

    public PoseStack() {
        poses.add(new Pose(new Matrix4f()));
    }

    public void translate(double x, double y, double z) {
        translate((float) x, (float) y, (float) z);
    }

    public void translate(float x, float y, float z) {
        last().pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        last().pose.scale(x, y, z);
    }

    public void mulPose(Quaternionf quaternion) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.PoseStack.mulPose");
    }

    public void rotateAround(Quaternionf quaternion, float x, float y, float z) {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.PoseStack.rotateAround");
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
    }

    public static final class Pose {
        final Matrix4f pose;

        Pose(Matrix4f pose) {
            this.pose = pose;
        }

        public Matrix4f pose() {
            return pose;
        }

        public Matrix3f normal() {
            throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.PoseStack$Pose.normal");
        }

        public Pose copy() {
            return new Pose(new Matrix4f(pose));
        }
    }
}
