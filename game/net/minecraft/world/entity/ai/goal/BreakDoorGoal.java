package net.minecraft.world.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.EventHooks;

/** The stand-in for the game's BreakDoorGoal: one breaks a door on its way, where the world is as hard as it needs, after Horizon's mobs/doors.rs (MIT; compared: probe/MindProbe). */
public class BreakDoorGoal extends DoorInteractGoal {
    private static final int DEFAULT_DOOR_BREAK_TIME = 240;
    private final Predicate<Difficulty> validDifficulties;
    protected int breakTime;
    protected int lastBreakProgress = -1;
    protected int doorBreakTime = -1;

    public BreakDoorGoal(Mob mob, Predicate<Difficulty> validDifficulties) {
        super(mob);
        this.validDifficulties = validDifficulties;
    }

    public BreakDoorGoal(Mob mob, int doorBreakTime, Predicate<Difficulty> validDifficulties) {
        this(mob, validDifficulties);
        this.doorBreakTime = doorBreakTime;
    }

    protected int getDoorBreakTime() {
        return Math.max(DEFAULT_DOOR_BREAK_TIME, doorBreakTime);
    }

    private boolean hardEnough() {
        return validDifficulties.test(mob.level().getDifficulty());
    }

    @Override
    public boolean canUse() {
        return super.canUse() && EventHooks.canEntityGrief(mob.level(), mob) && hardEnough() && !isOpen();
    }

    @Override
    public void start() {
        super.start();
        breakTime = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return breakTime <= getDoorBreakTime() && !isOpen() && doorPos.closerToCenterThan(mob.position(), 2.0) && hardEnough();
    }

    @Override
    public void stop() {
        super.stop();
        mob.level().destroyBlockProgress(mob.getId(), doorPos, -1);
    }

    @Override
    public void tick() {
        super.tick();
        if (mob.getRandom().nextInt(20) == 0) {
            mob.level().levelEvent(1019, doorPos, 0);
            if (!mob.swinging) mob.swing(mob.getUsedItemHand());
        }
        breakTime++;
        int progress = (int) ((float) breakTime / getDoorBreakTime() * 10.0F);
        if (progress != lastBreakProgress) {
            mob.level().destroyBlockProgress(mob.getId(), doorPos, progress);
            lastBreakProgress = progress;
        }
        if (breakTime == getDoorBreakTime() && hardEnough()) {
            mob.level().removeBlock(doorPos, false);
            mob.level().levelEvent(1021, doorPos, 0);
            mob.level().levelEvent(2001, doorPos, Block.getId(mob.level().getBlockState(doorPos)));
        }
    }
}
