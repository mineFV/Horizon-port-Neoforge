package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.Mob;

/** The stand-in for the game's JumpControl: a mob is to jump at its next step. */
public class JumpControl implements Control {
    private final Mob mob;
    protected boolean jump;

    public JumpControl(Mob mob) {
        this.mob = mob;
    }

    public void jump() {
        jump = true;
        if (mob.horizonTheirs()) mob.horizonWants("jump", "");
    }

    public void tick() {
        mob.setJumping(jump);
        jump = false;
    }
}
