package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

/** The stand-in for the game's GroundPathNavigation: that of one that walks. */
public class GroundPathNavigation extends PathNavigation {
    public GroundPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected boolean canUpdatePath() {
        return mob.onGround() || mob.isInWater() || mob.isInLava() || mob.isPassenger();
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        return super.createPath(pos, accuracy);
    }

    @Override
    public Path createPath(Entity entity, int accuracy) {
        return super.createPath(entity, accuracy);
    }
}
