package net.minecraft.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's FleeSunGoal: one that burns in the sun looks for shade, after Horizon's mobs/goals.rs (MIT; compared: probe/MindProbe). */
public class FleeSunGoal extends Goal {
    protected final PathfinderMob mob;
    private Vec3 wanted;
    private final double speedModifier;
    private final Level level;

    public FleeSunGoal(PathfinderMob mob, double speedModifier) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.level = mob.level();
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return mob.getTarget() == null && level.isDay() && mob.isOnFire() && level.canSeeSky(mob.blockPosition()) && mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && setWantedPos();
    }

    protected boolean setWantedPos() {
        Vec3 to = getHidePos();
        if (to == null) return false;
        wanted = to;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(wanted.x, wanted.y, wanted.z, speedModifier);
    }

    protected Vec3 getHidePos() {
        BlockPos from = mob.blockPosition();
        for (int i = 0; i < 10; i++) {
            BlockPos pos = from.offset(mob.getRandom().nextInt(20) - 10, mob.getRandom().nextInt(6) - 3, mob.getRandom().nextInt(20) - 10);
            if (!level.canSeeSky(pos) && mob.getWalkTargetValue(pos) < 0.0F) return Vec3.atBottomCenterOf(pos);
        }
        return null;
    }
}
