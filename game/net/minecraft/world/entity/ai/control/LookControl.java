package net.minecraft.world.entity.ai.control;

import java.util.Optional;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's LookControl: how a mob turns its head to what it is to look at, after Horizon's mobs/control.rs (MIT; compared: probe/MoveProbe). */
public class LookControl implements Control {
    protected final Mob mob;
    protected float yMaxRotSpeed;
    protected float xMaxRotAngle;
    protected int lookAtCooldown;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;

    public LookControl(Mob mob) {
        this.mob = mob;
    }

    public void setLookAt(Vec3 lookVector) {
        setLookAt(lookVector.x, lookVector.y, lookVector.z);
    }

    public void setLookAt(Entity entity) {
        setLookAt(entity.getX(), eyes(entity), entity.getZ());
    }

    public void setLookAt(Entity entity, float deltaYaw, float deltaPitch) {
        setLookAt(entity.getX(), eyes(entity), entity.getZ(), deltaYaw, deltaPitch);
    }

    public void setLookAt(double x, double y, double z) {
        setLookAt(x, y, z, mob.getHeadRotSpeed(), mob.getMaxHeadXRot());
    }

    public void setLookAt(double x, double y, double z, float deltaYaw, float deltaPitch) {
        wantedX = x;
        wantedY = y;
        wantedZ = z;
        yMaxRotSpeed = deltaYaw;
        xMaxRotAngle = deltaPitch;
        lookAtCooldown = 2;
        if (mob.horizonTheirs()) mob.horizonWants("lookat", x + " " + y + " " + z);
    }

    public void tick() {
        if (resetXRotOnTick()) mob.setXRot(0.0F);
        if (lookAtCooldown > 0) {
            lookAtCooldown--;
            getYRotD().ifPresent(yaw -> mob.setYHeadRot(rotateTowards(mob.getYHeadRot(), yaw, yMaxRotSpeed)));
            getXRotD().ifPresent(pitch -> mob.setXRot(rotateTowards(mob.getXRot(), pitch, xMaxRotAngle)));
        } else {
            mob.setYHeadRot(rotateTowards(mob.getYHeadRot(), mob.horizonField_yBodyRot(), 10.0F));
        }
        clampHeadRotationToBody();
    }

    protected void clampHeadRotationToBody() {
        if (!mob.getNavigation().isDone()) mob.setYHeadRot(Mth.rotateIfNecessary(mob.getYHeadRot(), mob.horizonField_yBodyRot(), mob.getMaxHeadYRot()));
    }

    protected boolean resetXRotOnTick() {
        return true;
    }

    public boolean isLookingAtTarget() {
        return lookAtCooldown > 0;
    }

    public double getWantedX() {
        return wantedX;
    }

    public double getWantedY() {
        return wantedY;
    }

    public double getWantedZ() {
        return wantedZ;
    }

    protected Optional<Float> getXRotD() {
        double x = wantedX - mob.getX(), y = wantedY - mob.getEyeY(), z = wantedZ - mob.getZ(), flat = Math.sqrt(x * x + z * z);
        return !(Math.abs(y) > 1.0E-5F) && !(Math.abs(flat) > 1.0E-5F) ? Optional.empty() : Optional.of((float) -(Mth.atan2(y, flat) * (180.0F / (float) Math.PI)));
    }

    protected Optional<Float> getYRotD() {
        double x = wantedX - mob.getX(), z = wantedZ - mob.getZ();
        return !(Math.abs(z) > 1.0E-5F) && !(Math.abs(x) > 1.0E-5F) ? Optional.empty() : Optional.of((float) (Mth.atan2(z, x) * (180.0F / (float) Math.PI)) - 90.0F);
    }

    /** Turned at most so far. */
    protected float rotateTowards(float from, float to, float maxDelta) {
        return from + Mth.clamp(Mth.wrapDegrees(to - from), -maxDelta, maxDelta);
    }

    /** What lives, in its eyes; what doesn't, in its middle. */
    private static double eyes(Entity entity) {
        return entity instanceof LivingEntity ? entity.getEyeY() : (entity.getBoundingBox().minY + entity.getBoundingBox().maxY) / 2.0;
    }
}
