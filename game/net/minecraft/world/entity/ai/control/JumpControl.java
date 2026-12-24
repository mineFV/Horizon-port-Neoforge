package net.minecraft.world.entity.ai.control;

import net.minecraft.world.entity.Mob;

/** The stand-in for the game's JumpControl: a mob is to jump, which its body in Horizon's world does. */
public class JumpControl implements Control {
    private final Mob mob;

    public JumpControl(Mob mob) {
        this.mob = mob;
    }

    public void jump() {
        mob.horizonWants("jump", "");
    }
}
