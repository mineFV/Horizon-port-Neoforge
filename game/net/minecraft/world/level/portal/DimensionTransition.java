package net.minecraft.world.level.portal;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's DimensionTransition: where one goes, in which level, how it moves and looks there, and what is done then. */
public record DimensionTransition(ServerLevel newLevel, Vec3 pos, Vec3 speed, float yRot, float xRot, boolean missingRespawnBlock, PostDimensionTransition postDimensionTransition) {
    public static final PostDimensionTransition DO_NOTHING = entity -> {};

    public DimensionTransition(ServerLevel newLevel, Vec3 pos, Vec3 speed, float yRot, float xRot, PostDimensionTransition postDimensionTransition) {
        this(newLevel, pos, speed, yRot, xRot, false, postDimensionTransition);
    }

    /** What is done once it is there. */
    @FunctionalInterface
    public interface PostDimensionTransition {
        void onTransition(Entity entity);

        default PostDimensionTransition then(PostDimensionTransition after) {
            return entity -> {
                onTransition(entity);
                after.onTransition(entity);
            };
        }
    }
}
