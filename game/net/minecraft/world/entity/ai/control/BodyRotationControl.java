package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** The stand-in for the game's BodyRotationControl: how a mob's body turns after it and after its head, after Horizon's mobs/control.rs (MIT; compared: probe/MoveProbe). */
public class BodyRotationControl implements Control {
    private final Mob mob;
    private int headStableTime;
    private float lastStableYHeadRot;

    public BodyRotationControl(Mob mob) {
        this.mob = mob;
    }

    public void clientTick() {
        double x = mob.getX() - mob.xo, z = mob.getZ() - mob.zo;
        if (x * x + z * z > 2.5000003E-7F) {
            mob.horizonPut_yBodyRot(mob.getYRot());
            mob.setYHeadRot(Mth.rotateIfNecessary(mob.getYHeadRot(), mob.horizonField_yBodyRot(), mob.getMaxHeadYRot()));
            lastStableYHeadRot = mob.getYHeadRot();
            headStableTime = 0;
        } else if (Math.abs(mob.getYHeadRot() - lastStableYHeadRot) > 15.0F) {
            headStableTime = 0;
            lastStableYHeadRot = mob.getYHeadRot();
            mob.horizonPut_yBodyRot(Mth.rotateIfNecessary(mob.horizonField_yBodyRot(), mob.getYHeadRot(), mob.getMaxHeadYRot()));
        } else if (++headStableTime > 10) {
            float turned = Mth.clamp((headStableTime - 10) / 10.0F, 0.0F, 1.0F);
            mob.horizonPut_yBodyRot(Mth.rotateIfNecessary(mob.horizonField_yBodyRot(), mob.getYHeadRot(), mob.getMaxHeadYRot() * (1.0F - turned)));
        }
    }
}
