package net.minecraft.client.animation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The stand-in for the game's AnimationDefinition: how long it lasts, whether it begins again, and what each part does. */
public record AnimationDefinition(float lengthInSeconds, boolean looping, Map<String, List<AnimationChannel>> boneAnimations) {
    /** The stand-in for AnimationDefinition.Builder. */
    public static class Builder {
        private final float length;
        private final Map<String, List<AnimationChannel>> parts = new HashMap<>();
        private boolean looping;

        private Builder(float length) {
            this.length = length;
        }

        public static Builder withLength(float lengthInSeconds) {
            return new Builder(lengthInSeconds);
        }

        public Builder looping() {
            looping = true;
            return this;
        }

        public Builder addAnimation(String bone, AnimationChannel animationChannel) {
            parts.computeIfAbsent(bone, b -> new ArrayList<>()).add(animationChannel);
            return this;
        }

        public AnimationDefinition build() {
            return new AnimationDefinition(length, looping, parts);
        }
    }
}
