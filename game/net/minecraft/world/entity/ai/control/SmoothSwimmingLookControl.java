package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's SmoothSwimmingLookControl, after Horizon's mobs/control.rs (MIT). */
public class SmoothSwimmingLookControl extends LookControl {
    private final int maxYRotFromCenter;

    public SmoothSwimmingLookControl(Mob mob, int maxYRotFromCenter) {
        super(mob);
        this.maxYRotFromCenter = maxYRotFromCenter;
    }

    @Override
    public void tick() {
        if (lookAtCooldown > 0) {
            lookAtCooldown--;
            getYRotD().ifPresent(yaw -> mob.setYHeadRot(rotateTowards(mob.getYHeadRot(), yaw + 20.0F, yMaxRotSpeed)));
            getXRotD().ifPresent(pitch -> mob.setXRot(rotateTowards(mob.getXRot(), pitch + 10.0F, xMaxRotAngle)));
        } else {
            if (mob.getNavigation().isDone()) mob.setXRot(rotateTowards(mob.getXRot(), 0.0F, 5.0F));
            mob.setYHeadRot(rotateTowards(mob.getYHeadRot(), mob.horizonField_yBodyRot(), yMaxRotSpeed));
        }
        float aside = Mth.wrapDegrees(mob.getYHeadRot() - mob.horizonField_yBodyRot());
        if (aside < -maxYRotFromCenter) mob.horizonPut_yBodyRot(mob.horizonField_yBodyRot() - 4.0F);
        else if (aside > maxYRotFromCenter) mob.horizonPut_yBodyRot(mob.horizonField_yBodyRot() + 4.0F);
    }
}
