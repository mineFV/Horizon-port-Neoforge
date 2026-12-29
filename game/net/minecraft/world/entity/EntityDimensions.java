package net.minecraft.world.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's EntityDimensions: how large a being is (observed: essais' explore Living). */
public record EntityDimensions(float width, float height, float eyeHeight, EntityAttachments attachments, boolean fixed) {
    private EntityDimensions(float width, float height, boolean fixed) {
        this(width, height, height * 0.85F, EntityAttachments.createDefault(width, height), fixed);
    }

    public AABB makeBoundingBox(Vec3 pos) {
        return makeBoundingBox(pos.x, pos.y, pos.z);
    }

    public AABB makeBoundingBox(double x, double y, double z) {
        float half = width / 2.0F, high = height;
        return new AABB(x - half, y, z - half, x + half, y + high, z + half);
    }

    public EntityDimensions scale(float factor) {
        return scale(factor, factor);
    }

    public EntityDimensions scale(float widthFactor, float heightFactor) {
        return fixed || widthFactor == 1.0F && heightFactor == 1.0F ? this
                : new EntityDimensions(width * widthFactor, height * heightFactor, eyeHeight * heightFactor, attachments.scale(widthFactor, heightFactor, widthFactor), false);
    }

    public static EntityDimensions scalable(float width, float height) {
        return new EntityDimensions(width, height, false);
    }

    public static EntityDimensions fixed(float width, float height) {
        return new EntityDimensions(width, height, true);
    }

    public EntityDimensions withEyeHeight(float eyeHeight) {
        return new EntityDimensions(width, height, eyeHeight, attachments, fixed);
    }

    public EntityDimensions withAttachments(EntityAttachments.Builder attachments) {
        return new EntityDimensions(width, height, eyeHeight, attachments.build(width, height), fixed);
    }
}
