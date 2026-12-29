package net.minecraft.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;

/** The stand-in for the game's AnimationChannel: what of a part moves, and by which keyframes, after Horizon's mobs/keyframes.rs (MIT; compared: probe/client/ClientProbe). */
public record AnimationChannel(Target target, Keyframe... keyframes) {
    /** The stand-in for AnimationChannel.Interpolation. */
    public interface Interpolation {
        Vector3f apply(Vector3f animationVecCache, float keyframeDelta, Keyframe[] keyframes, int currentKeyframeIdx, int nextKeyframeIdx, float scale);
    }

    /** The stand-in for AnimationChannel.Interpolations: straight from one to the next, or by those beside them too. */
    public static class Interpolations {
        public static final Interpolation LINEAR = (to, how, all, now, next, scale) -> all[now].target().lerp(all[next].target(), how, to).mul(scale);
        public static final Interpolation CATMULLROM = (to, how, all, now, next, scale) -> {
            Vector3f before = all[Math.max(0, now - 1)].target(), from = all[now].target(), until = all[next].target(), after = all[Math.min(all.length - 1, next + 1)].target();
            return to.set(net.minecraft.util.Mth.catmullrom(how, before.x(), from.x(), until.x(), after.x()) * scale,
                    net.minecraft.util.Mth.catmullrom(how, before.y(), from.y(), until.y(), after.y()) * scale,
                    net.minecraft.util.Mth.catmullrom(how, before.z(), from.z(), until.z(), after.z()) * scale);
        };

        public Interpolations() {}
    }

    /** The stand-in for AnimationChannel.Target. */
    public interface Target {
        void apply(ModelPart modelPart, Vector3f animationVec);
    }

    /** The stand-in for AnimationChannel.Targets. */
    public static class Targets {
        public static final Target POSITION = ModelPart::offsetPos;
        public static final Target ROTATION = ModelPart::offsetRotation;
        public static final Target SCALE = ModelPart::offsetScale;

        public Targets() {}
    }
}
