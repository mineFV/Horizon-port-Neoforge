package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;

/** The stand-in for the game's WallClimberNavigation: the way of one that climbs walls, straight to where it goes once its way ends (after Horizon's mobs/nav.rs, MIT). */
public class WallClimberNavigation extends GroundPathNavigation {
    private BlockPos pathToPosition;

    public WallClimberNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    public Path createPath(BlockPos pos, int accuracy) {
        pathToPosition = pos;
        return super.createPath(pos, accuracy);
    }

    @Override
    public Path createPath(Entity entity, int accuracy) {
        pathToPosition = entity.blockPosition();
        return super.createPath(entity, accuracy);
    }

    @Override
    public boolean moveTo(Entity entity, double speed) {
        Path way = createPath(entity, 0);
        if (way != null) return moveTo(way, speed);
        pathToPosition = entity.blockPosition();
        speedModifier = speed;
        return true;
    }

    @Override
    public void tick() {
        if (!isDone()) {
            super.tick();
            return;
        }
        if (pathToPosition == null) return;
        BlockPos beside = BlockPos.containing(pathToPosition.getX(), mob.getY(), pathToPosition.getZ());
        // Observed (probe/BeingProbe): no nearer than a block, however narrow it is.
        double near = Math.max(mob.getBbWidth(), 1.0);
        if (!pathToPosition.closerToCenterThan(mob.position(), near) && (!(mob.getY() > pathToPosition.getY()) || !beside.closerToCenterThan(mob.position(), near))) {
            mob.getMoveControl().setWantedPosition(pathToPosition.getX(), pathToPosition.getY(), pathToPosition.getZ(), speedModifier);
        } else {
            pathToPosition = null;
        }
    }
}
