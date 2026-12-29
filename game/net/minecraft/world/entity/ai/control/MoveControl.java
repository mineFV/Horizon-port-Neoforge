package net.minecraft.world.entity.ai.control;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The stand-in for the game's MoveControl: how a mob walks where it is to go, after Horizon's mobs/control.rs (MIT; compared: probe/MoveProbe). */
public class MoveControl implements Control {
    public static final float MIN_SPEED = 5.0E-4F;
    public static final float MIN_SPEED_SQR = 2.5000003E-7F;
    protected static final int MAX_TURN = 90;
    protected final Mob mob;
    protected double wantedX;
    protected double wantedY;
    protected double wantedZ;
    protected double speedModifier;
    protected float strafeForwards;
    protected float strafeRight;
    protected Operation operation = Operation.WAIT;

    public MoveControl(Mob mob) {
        this.mob = mob;
    }

    public boolean hasWanted() {
        return operation == Operation.MOVE_TO;
    }

    public double getSpeedModifier() {
        return speedModifier;
    }

    public void setWantedPosition(double x, double y, double z, double speed) {
        wantedX = x;
        wantedY = y;
        wantedZ = z;
        speedModifier = speed;
        if (operation != Operation.JUMPING) operation = Operation.MOVE_TO;
        if (mob.horizonTheirs()) mob.horizonWants("wantedpos", x + " " + y + " " + z + " " + speed);
    }

    public void strafe(float forward, float strafe) {
        operation = Operation.STRAFE;
        strafeForwards = forward;
        strafeRight = strafe;
        speedModifier = 0.25;
    }

    public void tick() {
        switch (operation) {
            case STRAFE -> {
                float speed = (float) speedModifier * (float) mob.getAttributeValue(Attributes.MOVEMENT_SPEED), ahead = strafeForwards, aside = strafeRight;
                float long_ = Math.max(1.0F, Mth.sqrt(ahead * ahead + aside * aside));
                long_ = speed / long_;
                ahead *= long_;
                aside *= long_;
                float sin = Mth.sin(mob.getYRot() * (float) (Math.PI / 180.0)), cos = Mth.cos(mob.getYRot() * (float) (Math.PI / 180.0));
                if (!walkable(ahead * cos - aside * sin, aside * cos + ahead * sin)) {
                    strafeForwards = 1.0F;
                    strafeRight = 0.0F;
                }
                mob.setSpeed(speed);
                mob.setZza(strafeForwards);
                mob.setXxa(strafeRight);
                operation = Operation.WAIT;
            }
            case MOVE_TO -> {
                operation = Operation.WAIT;
                double x = wantedX - mob.getX(), z = wantedZ - mob.getZ(), y = wantedY - mob.getY();
                if (x * x + y * y + z * z < MIN_SPEED_SQR) {
                    mob.setZza(0.0F);
                    return;
                }
                float to = (float) (Mth.atan2(z, x) * (180.0F / (float) Math.PI)) - 90.0F;
                mob.setYRot(rotlerp(mob.getYRot(), to, 90.0F));
                mob.setSpeed((float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                BlockPos at = mob.blockPosition();
                BlockState state = mob.level().getBlockState(at);
                VoxelShape shape = state.getCollisionShape(mob.level(), at);
                if (y > mob.maxUpStep() && x * x + z * z < Math.max(1.0F, mob.getBbWidth())
                        || !shape.isEmpty() && mob.getY() < shape.max(net.minecraft.core.Direction.Axis.Y) + at.getY() && !state.is(BlockTags.DOORS) && !state.is(BlockTags.FENCES)) {
                    mob.getJumpControl().jump();
                    operation = Operation.JUMPING;
                }
            }
            case JUMPING -> {
                mob.setSpeed((float) (speedModifier * mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
                if (mob.onGround()) operation = Operation.WAIT;
            }
            default -> mob.setZza(0.0F);
        }
    }

    private boolean walkable(float x, float z) {
        PathNavigation navigation = mob.getNavigation();
        NodeEvaluator evaluator = navigation == null ? null : navigation.getNodeEvaluator();
        return evaluator == null || evaluator.getPathType(mob, BlockPos.containing(mob.getX() + x, mob.getBlockY(), mob.getZ() + z)) == PathType.WALKABLE;
    }

    /** Turned at most so far, from 0 to 360 degrees. */
    protected float rotlerp(float sourceAngle, float targetAngle, float maximumChange) {
        float turned = sourceAngle + Mth.clamp(Mth.wrapDegrees(targetAngle - sourceAngle), -maximumChange, maximumChange);
        return turned < 0.0F ? turned + 360.0F : turned > 360.0F ? turned - 360.0F : turned;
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

    /** What it is doing. */
    protected enum Operation {
        WAIT, MOVE_TO, STRAFE, JUMPING
    }
}
