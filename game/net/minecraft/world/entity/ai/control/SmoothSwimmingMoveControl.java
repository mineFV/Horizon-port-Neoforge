package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** The stand-in for the game's SmoothSwimmingMoveControl: how a mob swims where it is to go, after Horizon's mobs/control.rs (MIT; compared: probe/MoveProbe). */
public class SmoothSwimmingMoveControl extends MoveControl {
    private final int maxTurnX;
    private final int maxTurnY;
    private final float inWaterSpeedModifier;
    private final float outsideWaterSpeedModifier;
    private final boolean applyGravity;

    public SmoothSwimmingMoveControl(Mob mob, int maxTurnX, int maxTurnY, float inWaterSpeedModifier, float outsideWaterSpeedModifier, boolean applyGravity) {
        super(mob);
        this.maxTurnX = maxTurnX;
        this.maxTurnY = maxTurnY;
        this.inWaterSpeedModifier = inWaterSpeedModifier;
        this.outsideWaterSpeedModifier = outsideWaterSpeedModifier;
        this.applyGravity = applyGravity;
    }

    @Override
    public void tick() {
        if (applyGravity && mob.isInWater()) mob.setDeltaMovement(mob.getDeltaMovement().add(0.0, 0.005, 0.0));
        if (operation != Operation.MOVE_TO || mob.getNavigation().isDone()) {
            mob.setSpeed(0.0F);
            mob.setXxa(0.0F);
            mob.setYya(0.0F);
            mob.setZza(0.0F);
            return;
        }
        double x = wantedX - mob.getX(), y = wantedY - mob.getY(), z = wantedZ - mob.getZ();
        if (x * x + y * y + z * z < MIN_SPEED_SQR) {
            mob.setZza(0.0F);
            return;
        }
        float to = (float) (Mth.atan2(z, x) * (180.0F / (float) Math.PI)) - 90.0F;
        mob.setYRot(rotlerp(mob.getYRot(), to, maxTurnY));
        mob.setYBodyRot(mob.getYRot());
        mob.setYHeadRot(mob.getYRot());
        float speed = (float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
        if (!mob.isInWater()) {
            float left = Math.abs(Mth.wrapDegrees(mob.getYRot() - to));
            mob.setSpeed(speed * outsideWaterSpeedModifier * (1.0F - Mth.clamp((left - 10.0F) / 50.0F, 0.0F, 1.0F)));
            return;
        }
        mob.setSpeed(speed * inWaterSpeedModifier);
        double flat = Math.sqrt(x * x + z * z);
        if (Math.abs(y) > 1.0E-5F || Math.abs(flat) > 1.0E-5F) {
            float pitch = Mth.clamp(Mth.wrapDegrees(-((float) (Mth.atan2(y, flat) * (180.0F / (float) Math.PI)))), -maxTurnX, maxTurnX);
            mob.setXRot(rotlerp(mob.getXRot(), pitch, 5.0F));
        }
        float cos = Mth.cos(mob.getXRot() * (float) (Math.PI / 180.0)), sin = Mth.sin(mob.getXRot() * (float) (Math.PI / 180.0));
        mob.zza = cos * speed;
        mob.yya = -sin * speed;
    }
}
