package net.minecraft.client.renderer.block.model;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The stand-in for the game's ItemTransform: how a model is placed where an item is shown (in a hand, in the interface...). */
public class ItemTransform {
    public static final ItemTransform NO_TRANSFORM = new ItemTransform(new Vector3f(), new Vector3f(), new Vector3f(1.0F, 1.0F, 1.0F));

    public final Vector3f rotation;
    public final Vector3f translation;
    public final Vector3f scale;
    public final Vector3f rightRotation;

    public ItemTransform(Vector3f rotation, Vector3f translation, Vector3f scale) {
        this(rotation, translation, scale, new Vector3f());
    }

    public ItemTransform(Vector3f rotation, Vector3f translation, Vector3f scale, Vector3f rightRotation) {
        this.rotation = new Vector3f(rotation);
        this.translation = new Vector3f(translation);
        this.scale = new Vector3f(scale);
        this.rightRotation = new Vector3f(rightRotation);
    }

    /** In the left hand, what it moves across and turns about the two other axes goes the other way. */
    public void apply(boolean leftHand, PoseStack poseStack) {
        if (this == NO_TRANSFORM) return;
        int way = leftHand ? -1 : 1;
        poseStack.translate((float) way * translation.x(), translation.y(), translation.z());
        poseStack.mulPose(new Quaternionf().rotationXYZ(rotation.x() * (float) (Math.PI / 180.0), way * rotation.y() * (float) (Math.PI / 180.0), way * rotation.z() * (float) (Math.PI / 180.0)));
        poseStack.scale(scale.x(), scale.y(), scale.z());
        poseStack.mulPose(new Quaternionf().rotationXYZ(rightRotation.x() * (float) (Math.PI / 180.0), way * rightRotation.y() * (float) (Math.PI / 180.0), way * rightRotation.z() * (float) (Math.PI / 180.0)));
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o != null && getClass() == o.getClass() && rotation.equals(((ItemTransform) o).rotation) && scale.equals(((ItemTransform) o).scale) && translation.equals(((ItemTransform) o).translation);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * rotation.hashCode() + translation.hashCode()) + scale.hashCode();
    }
}
