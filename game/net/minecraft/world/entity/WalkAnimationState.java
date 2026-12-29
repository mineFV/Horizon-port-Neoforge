package net.minecraft.world.entity;

import net.minecraft.util.Mth;

/** The stand-in for the game's WalkAnimationState: how far one that walks has moved its legs (observed: essais' explore Living). */
public class WalkAnimationState {
    private float speedOld;
    private float speed;
    private float position;

    public WalkAnimationState() {}

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public void update(float newSpeed, float partialTick) {
        speedOld = speed;
        speed += (newSpeed - speed) * partialTick;
        position += speed;
    }

    public float speed() {
        return speed;
    }

    public float speed(float partialTick) {
        return Mth.lerp(partialTick, speedOld, speed);
    }

    public float position() {
        return position;
    }

    public float position(float partialTick) {
        return position - speed * (1.0F - partialTick);
    }

    public boolean isMoving() {
        return speed > 1.0E-5F;
    }
}
