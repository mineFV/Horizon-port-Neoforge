package net.minecraft.world.entity.ai.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

/** Not the game's: the way of one of Horizon's own mobs, which Horizon's navigation finds and keeps to: where a mod sends it is told. */
public final class HorizonNavigation extends GroundPathNavigation {
    public HorizonNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    public boolean moveTo(Path pathentity, double speed) {
        if (pathentity == null) return false;
        BlockPos to = pathentity.getTarget();
        return mob.horizonAsked("navto", (to.getX() + 0.5) + " " + to.getY() + " " + (to.getZ() + 0.5) + " " + speed).equals("true");
    }

    @Override
    public boolean isDone() {
        return !mob.horizonAsked("navdone", "").equals("false");
    }

    @Override
    public void stop() {
        mob.horizonWants("navstop", "");
    }

    @Override
    public void setCanFloat(boolean canSwim) {
        super.setCanFloat(canSwim);
        mob.horizonWants("navfloat", Boolean.toString(canSwim));
    }

    @Override
    public void tick() {}

    @Override
    protected Vec3 getTempMobPos() {
        return mob.position();
    }
}
