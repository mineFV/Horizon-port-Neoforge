package net.minecraft.world.entity;

import java.util.function.Consumer;

/** The stand-in for the game's AnimationState: since when something moves, and how far on it is, after Horizon's mobs/keyframes.rs (MIT; compared: probe/BeingMoreProbe). */
public class AnimationState {
    private static final long STOPPED = Long.MAX_VALUE;
    private long last = STOPPED;
    private long accumulated;

    public AnimationState() {}

    public void start(int tickCount) {
        last = tickCount * 1000L / 20L;
        accumulated = 0L;
    }

    public void startIfStopped(int tickCount) {
        if (!isStarted()) start(tickCount);
    }

    public void animateWhen(boolean condition, int tickCount) {
        if (condition) startIfStopped(tickCount);
        else stop();
    }

    public void stop() {
        last = STOPPED;
    }

    public void ifStarted(Consumer<AnimationState> action) {
        if (isStarted()) action.accept(this);
    }

    public void updateTime(float ageInTicks, float speed) {
        if (!isStarted()) return;
        long now = net.minecraft.util.Mth.lfloor(ageInTicks * 1000.0F / 20.0F);
        accumulated += (long) ((float) (now - last) * speed);
        last = now;
    }

    public void fastForward(int duration, float speed) {
        if (isStarted()) accumulated += (long) ((float) (duration * 1000) * speed) / 20L;
    }

    /** In thousandths of a second. */
    public long getAccumulatedTime() {
        return accumulated;
    }

    public boolean isStarted() {
        return last != STOPPED;
    }
}
