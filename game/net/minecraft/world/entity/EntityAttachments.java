package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's EntityAttachments: where on a being others sit and its name is shown (observed: essais' explore Living). */
public class EntityAttachments {
    private final Map<EntityAttachment, List<Vec3>> attachments;

    EntityAttachments(Map<EntityAttachment, List<Vec3>> attachments) {
        this.attachments = attachments;
    }

    public static EntityAttachments createDefault(float width, float height) {
        return builder().build(width, height);
    }

    public static Builder builder() {
        return new Builder();
    }

    public EntityAttachments scale(float xScale, float yScale, float zScale) {
        Map<EntityAttachment, List<Vec3>> all = new EnumMap<>(EntityAttachment.class);
        for (Map.Entry<EntityAttachment, List<Vec3>> e : attachments.entrySet()) {
            List<Vec3> points = new ArrayList<>();
            for (Vec3 at : e.getValue()) points.add(at.multiply(xScale, yScale, zScale));
            all.put(e.getKey(), points);
        }
        return new EntityAttachments(all);
    }

    public Vec3 getNullable(EntityAttachment attachment, int index, float yRot) {
        List<Vec3> points = attachments.get(attachment);
        return index >= 0 && index < points.size() ? turned(points.get(index), yRot) : null;
    }

    public Vec3 get(EntityAttachment attachment, int index, float yRot) {
        Vec3 at = getNullable(attachment, index, yRot);
        if (at == null) throw new IllegalStateException("Had no attachment point of type: " + attachment + " for index: " + index);
        return at;
    }

    public Vec3 getClamped(EntityAttachment attachment, int index, float yRot) {
        List<Vec3> points = attachments.get(attachment);
        if (points.isEmpty()) throw new IllegalStateException("Had no attachment points of type: " + attachment);
        return turned(points.get(Math.max(0, Math.min(index, points.size() - 1))), yRot);
    }

    private static Vec3 turned(Vec3 at, float yRot) {
        return at.yRot(-yRot * (float) (Math.PI / 180.0));
    }

    /** The stand-in for EntityAttachments.Builder. */
    public static class Builder {
        private final Map<EntityAttachment, List<Vec3>> attachments = new EnumMap<>(EntityAttachment.class);

        Builder() {}

        public Builder attach(EntityAttachment attachment, float x, float y, float z) {
            return attach(attachment, new Vec3(x, y, z));
        }

        public Builder attach(EntityAttachment attachment, Vec3 pos) {
            attachments.computeIfAbsent(attachment, a -> new ArrayList<>(1)).add(pos);
            return this;
        }

        public EntityAttachments build(float width, float height) {
            Map<EntityAttachment, List<Vec3>> all = new EnumMap<>(EntityAttachment.class);
            for (EntityAttachment a : EntityAttachment.values()) {
                List<Vec3> points = attachments.get(a);
                all.put(a, points == null ? a.createFallbackPoints(width, height) : new ArrayList<>(points));
            }
            return new EntityAttachments(all);
        }
    }
}
