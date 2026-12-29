package net.minecraft.client.animation;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/** The stand-in for the game's KeyframeAnimations: a model's parts moved as an animation has them at a time, after Horizon's mobs/keyframes.rs (MIT; compared: probe/client/ClientProbe). */
public class KeyframeAnimations {
    public KeyframeAnimations() {}

    public static void animate(HierarchicalModel<?> model, AnimationDefinition animationDefinition, long accumulatedTime, float scale, Vector3f animationVecCache) {
        float seconds = (float) accumulatedTime / 1000.0F;
        if (animationDefinition.looping()) seconds %= animationDefinition.lengthInSeconds();
        for (Map.Entry<String, List<AnimationChannel>> bone : animationDefinition.boneAnimations().entrySet()) {
            Optional<ModelPart> part = model.getAnyDescendantWithName(bone.getKey());
            if (part.isEmpty()) continue;
            for (AnimationChannel channel : bone.getValue()) {
                Keyframe[] all = channel.keyframes();
                int first = 0;
                while (first < all.length && seconds > all[first].timestamp()) first++;
                int now = Math.max(0, first - 1), next = Math.min(all.length - 1, now + 1);
                float how = next == now ? 0.0F : Mth.clamp((seconds - all[now].timestamp()) / (all[next].timestamp() - all[now].timestamp()), 0.0F, 1.0F);
                all[next].interpolation().apply(animationVecCache, how, all, now, next, scale);
                channel.target().apply(part.get(), animationVecCache);
            }
        }
    }

    /** Up, as those who make animations have it, is down in a model. */
    public static Vector3f posVec(float x, float y, float z) {
        return new Vector3f(x, -y, z);
    }

    public static Vector3f degreeVec(float xDegrees, float yDegrees, float zDegrees) {
        return new Vector3f(xDegrees * (float) (Math.PI / 180.0), yDegrees * (float) (Math.PI / 180.0), zDegrees * (float) (Math.PI / 180.0));
    }

    /** By how much more than its size. */
    public static Vector3f scaleVec(double xScale, double yScale, double zScale) {
        return new Vector3f((float) (xScale - 1.0), (float) (yScale - 1.0), (float) (zScale - 1.0));
    }
}
