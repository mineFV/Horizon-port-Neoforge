package net.minecraft.client.player;

/** The stand-in for the game's Input: which of the keys a player moves by are down, and how much they go each way by them, as Horizon's client says each tick (HorizonEvents). */
public class Input {
    public float leftImpulse;
    public float forwardImpulse;
    public boolean up;
    public boolean down;
    public boolean left;
    public boolean right;
    public boolean jumping;
    public boolean shiftKeyDown;

    public Input() {}

    /** What reads the keys is Horizon's. */
    public void tick(boolean isSneaking, float sneakingSpeedMultiplier) {}

    public net.minecraft.world.phys.Vec2 getMoveVector() {
        return new net.minecraft.world.phys.Vec2(leftImpulse, forwardImpulse);
    }

    public boolean hasForwardImpulse() {
        return forwardImpulse > 1.0E-5F;
    }

    /** Not the game's: as they are now. */
    public void horizonNow(boolean jumping, boolean shiftKeyDown) {
        this.jumping = jumping;
        this.shiftKeyDown = shiftKeyDown;
    }
}
