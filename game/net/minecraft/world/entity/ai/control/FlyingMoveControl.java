package net.minecraft.world.entity.ai.control;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** The stand-in for the game's FlyingMoveControl: how a mob flies where it is to go, after Horizon's mobs/control.rs (MIT; compared: probe/MoveProbe). */
public class FlyingMoveControl extends MoveControl {
    private final int maxTurn;
    private final boolean hoversInPlace;

    public FlyingMoveControl(Mob mob, int maxTurn, boolean hoversInPlace) {
        super(mob);
        this.maxTurn = maxTurn;
        this.hoversInPlace = hoversInPlace;
    }

    @Override
    public void tick() {
        if (operation != Operation.MOVE_TO) {
            if (!hoversInPlace) mob.setNoGravity(false);
            mob.setYya(0.0F);
            mob.setZza(0.0F);
            return;
        }
        operation = Operation.WAIT;
        mob.setNoGravity(true);
        double x = wantedX - mob.getX(), y = wantedY - mob.getY(), z = wantedZ - mob.getZ();
        if (x * x + y * y + z * z < MIN_SPEED_SQR) {
            mob.setYya(0.0F);
            mob.setZza(0.0F);
            return;
        }
        float to = (float) (Mth.atan2(z, x) * (180.0F / (float) Math.PI)) - 90.0F;
        mob.setYRot(rotlerp(mob.getYRot(), to, 90.0F));
        float speed = (float) (speedModifier * mob.getAttributeValue(mob.onGround() ? Attributes.MOVEMENT_SPEED : Attributes.FLYING_SPEED));
        mob.setSpeed(speed);
        double flat = Math.sqrt(x * x + z * z);
        if (Math.abs(y) > 1.0E-5F || Math.abs(flat) > 1.0E-5F) {
            float pitch = (float) -(Mth.atan2(y, flat) * (180.0F / (float) Math.PI));
            mob.setXRot(rotlerp(mob.getXRot(), pitch, maxTurn));
            mob.setYya(y > 0.0 ? speed : -speed);
        }
    }
}
