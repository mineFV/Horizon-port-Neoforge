package net.minecraft.world.entity.ai.goal;

import net.minecraft.world.entity.Mob;

/** The stand-in for the game's OpenDoorGoal: one opens a door on its way, and closes it behind it a second later, after Horizon's mobs/doors.rs (MIT; compared: probe/MindProbe). */
public class OpenDoorGoal extends DoorInteractGoal {
    private final boolean closeDoor;
    private int forgetTime;

    public OpenDoorGoal(Mob mob, boolean closeDoor) {
        super(mob);
        this.mob = mob;
        this.closeDoor = closeDoor;
    }

    @Override
    public boolean canContinueToUse() {
        return closeDoor && forgetTime > 0 && super.canContinueToUse();
    }

    @Override
    public void start() {
        forgetTime = 20;
        setOpen(true);
    }

    @Override
    public void stop() {
        setOpen(false);
    }

    @Override
    public void tick() {
        forgetTime--;
        super.tick();
    }
}
